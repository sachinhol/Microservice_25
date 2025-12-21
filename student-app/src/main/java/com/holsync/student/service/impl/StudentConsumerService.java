package com.holsync.student.service.impl;

import com.holsync.student.entity.Student;
import com.holsync.student.enums.Status;
import com.holsync.student.event.PaymentEvent;
import com.holsync.student.event.StudentEvent;
import com.holsync.student.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class StudentConsumerService {

    Logger logger = LoggerFactory.getLogger("StudentConsumerService.class");

    @Autowired
    private StudentRepository studentRepository;


    @KafkaListener(topics = "payment-events" , groupId = "student-group")
    public void updateStudentPaymentStatus(PaymentEvent paymentEvent) {
        try {
            logger.info("Payment status recieved : {}", paymentEvent);

            Student student =
                    studentRepository.findById(Math.toIntExact(paymentEvent.getStudentId())).
                            orElseThrow(()->new RuntimeException("Student not present"));
            if(paymentEvent.getStatus().equalsIgnoreCase("SUCCESS")){
                student.setStatus(Status.REGISTERED);
            }
            studentRepository.save(student);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }


    }
}
