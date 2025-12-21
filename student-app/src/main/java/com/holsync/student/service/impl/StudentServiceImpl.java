package com.holsync.student.service.impl;

import com.holsync.student.client.AddressClient;
import com.holsync.student.entity.Student;
import com.holsync.student.enums.Status;
import com.holsync.student.event.StudentEvent;
import com.holsync.student.event.StudentPlacedEvent;
import com.holsync.student.exception.AddressNotFoundException;
import com.holsync.student.exception.AddressServiceException;
import com.holsync.student.repository.StudentRepository;
import com.holsync.student.request.AddressRequest;
import com.holsync.student.request.StudentRequest;
import com.holsync.student.response.AddressResponse;
import com.holsync.student.response.StudentResponse;
import com.holsync.student.service.StudentService;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.backoff.FixedBackOff;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class StudentServiceImpl implements StudentService {

    Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    @Autowired
    StudentRepository studentRepository;

    @Autowired
    CommonService commonService;

    @Autowired
    KafkaTemplate kafkaTemplate;


    @Transactional
    @Override
    public StudentResponse createStudent(StudentRequest studentRequest) {
        logger.info("Create Student initiated");
        AddressResponse addressResponse = getAddressResponse(studentRequest);
        logger.info("Recieved address response : {}" , addressResponse);
        return getStudentResponse(studentRequest, addressResponse);
    }


    @Transactional
    private StudentResponse getStudentResponse(StudentRequest studentRequest, AddressResponse addressResponse) {
        //Save student
        Student savedStudent = getSavedStudent(studentRequest, addressResponse);

        sendMessageToKafka(savedStudent);

        // 3. ARTIFICIAL FAILURE (Yahan error phenko)
        if(false) {
            throw new RuntimeException("Simulated Transaction Failure!");
        }

        return createStudentResp(addressResponse, savedStudent);
    }

    private static StudentResponse createStudentResp(AddressResponse addressResponse, Student savedStudent) {
        StudentResponse studentResponse = new StudentResponse();
        studentResponse.setStudentId(savedStudent.getId());
        studentResponse.setFirstName(savedStudent.getFirstName());
        studentResponse.setAddressResponse(addressResponse);
        return studentResponse;
    }

    private void sendMessageToKafka(Student savedStudent) {
        String messageId = UUID.randomUUID().toString();
        StudentEvent studentEvent = new StudentEvent(Long.valueOf(savedStudent.getId()), savedStudent.getFirstName(),savedStudent.getEmail());

        ProducerRecord<String,Object>record =
                new ProducerRecord<>("student-events",studentEvent);
        //add Id in header
        record.headers().add("messageId", messageId.getBytes(StandardCharsets.UTF_8));
        try {
            Object o = kafkaTemplate.send(record).get();
            logger.info("Kafka Record : {}", o);
        } catch (InterruptedException |ExecutionException e) {
            throw new RuntimeException(e);
        }
        logger.info("Success msg : {}");

        logger.info("Student saved successfully");
    }

    private Student getSavedStudent(StudentRequest studentRequest, AddressResponse addressResponse) {
        Student student = new Student();
        student.setFirstName(studentRequest.getFirstName());
        student.setLastName(studentRequest.getLastName());
        student.setEmail(studentRequest.getEmail());
        student.setPhone(studentRequest.getPhone());
        student.setAddressId(addressResponse.getAddressId());
        student.setStatus(Status.PENDING);
        Student savedStudent = studentRepository.save(student);
        return savedStudent;
    }

    private AddressResponse getAddressResponse(StudentRequest studentRequest) {
        AddressRequest addressRequest = new AddressRequest(studentRequest.getStreet(), studentRequest.getCity());
        logger.info("Calling address service");
        AddressResponse addressResponse;
        try {
            addressResponse = commonService.addAddress(addressRequest);
        }catch (FeignException fe){
            logger.error("Address service call failed: {}", fe.getMessage(), fe);
            // map to your domain exception or return a controlled error
            throw new RuntimeException("Failed to create address", fe);
        }
        return addressResponse;
    }

    @Override
    public StudentResponse getStudentById(int id) {
        Student studentById = studentRepository.getReferenceById(id);
        if(studentById == null) throw new RuntimeException("No Student found");

        StudentResponse studentResponse = new StudentResponse();
        studentResponse.setFirstName(studentById.getFirstName());
        studentResponse.getAddressResponse().setAddressId(studentById.getAddressId());
        studentResponse.setStudentId(studentById.getId());
        AddressResponse studentAddressById = commonService.getStudentAddressById(studentResponse.getAddressResponse().getAddressId());
        studentResponse.setAddressResponse(studentAddressById);
        return studentResponse;
    }


}
