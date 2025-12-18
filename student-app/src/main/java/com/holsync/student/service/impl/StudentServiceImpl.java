package com.holsync.student.service.impl;

import com.holsync.student.client.AddressClient;
import com.holsync.student.entity.Student;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudentServiceImpl implements StudentService {

    Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    @Autowired
    StudentRepository studentRepository;

    @Autowired
    CommonService commonService;

    @Autowired
    KafkaTemplate<String,String> kafkaTemplate;


    @Override
    public StudentResponse createStudent(StudentRequest studentRequest) {
        logger.info("Create Student initiated");

        AddressRequest addressRequest = new AddressRequest(studentRequest.getStreet(),studentRequest.getCity());

        logger.info("Calling address service");
        AddressResponse addressResponse;
        try {
            addressResponse = commonService.addAddress(addressRequest);
        }catch (FeignException fe){
            logger.error("Address service call failed: {}", fe.getMessage(), fe);
            // map to your domain exception or return a controlled error
            throw new RuntimeException("Failed to create address", fe);
        }


        logger.info("Recieved address response : {}" , addressResponse);

        if (addressResponse == null){
            throw new RuntimeException("Address service did not return id");
        }

        Student student = new Student();
        student.setFirstName(studentRequest.getFirstName());
        student.setLastName(studentRequest.getLastName());
        student.setEmail(studentRequest.getEmail());
        student.setPhone(studentRequest.getPhone());
        student.setAddressId(addressResponse.getAddressId());
        Student savedStudent = studentRepository.save(student);

        try{
            StudentPlacedEvent studentPlacedEvent = new StudentPlacedEvent(savedStudent.getId(),savedStudent.getEmail());
            kafkaTemplate.send("notification-topic","student saved "+ savedStudent.getFirstName());

            logger.info("Msg send to kafka : {}",studentPlacedEvent.getEmail());
        }catch (Exception e){
            logger.error("Msg failed too sent kafka : {}", e);
        }


        logger.info("Student saved successfully");

        StudentResponse studentResponse = new StudentResponse();
        studentResponse.setStudentId(savedStudent.getId());
        studentResponse.setFirstName(savedStudent.getFirstName());
        studentResponse.setAddressId(savedStudent.getAddressId());

        return studentResponse;
    }

    @Override
    public StudentResponse getStudentById(int id) {
        Student studentById = studentRepository.getReferenceById(id);
        if(studentById == null) throw new RuntimeException("No Student found");

        StudentResponse studentResponse = new StudentResponse();
        studentResponse.setFirstName(studentById.getFirstName());
        studentResponse.setAddressId(studentById.getAddressId());
        studentResponse.setStudentId(studentById.getId());
        AddressResponse studentAddressById = commonService.getStudentAddressById(studentResponse.getAddressId());

        studentResponse.setCity(studentAddressById.getCity());
        studentResponse.setStreet(studentAddressById.getStreet());
        return studentResponse;
    }

}
