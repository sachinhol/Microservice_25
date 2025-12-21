package com.holsync.payment.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.holsync.payment.entity.Payment;
import com.holsync.payment.event.PaymentEvent;
import com.holsync.payment.event.StudentEvent;
import com.holsync.payment.repository.PaymentRepository;
import com.holsync.payment.utility.Constant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentConsumerService {

    Logger logger = LoggerFactory.getLogger("PaymentConsumerService.class");

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private KafkaTemplate kafkaTemplate;

    private ObjectMapper objectMapper;

    @KafkaListener(topics = "student-events", groupId = "payment-group")
    public void processStudentEvent(StudentEvent studentEvent){
        try {
            logger.info("Event received in payment service : {}",studentEvent);

            //2. Process payment for now always success
            Payment payment = new Payment();
            payment.setStudentId(studentEvent.getId());
            payment.setAmount(1000.0); // Default amount
            payment.setPaymentMode("UPI");
            payment.setStatus("SUCCESS");

            paymentRepository.save(payment);
            logger.info("Payment saved in db");

            //3. Publish even back
            PaymentEvent paymentEvent = new PaymentEvent();
            paymentEvent.setId(payment.getId());
            paymentEvent.setStudentId(payment.getStudentId());
            paymentEvent.setAmount(payment.getAmount());
            paymentEvent.setStatus(payment.getStatus());

            kafkaTemplate.send(Constant.PAYMENTEVENTS,paymentEvent);
            logger.info("Payment event sent to kafka");

        } catch (Exception e) {
            e.printStackTrace();
            logger.error("Error While processing event");
        }


    }
}
