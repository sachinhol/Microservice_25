package com.holsync.notification.service;

import com.holsync.notification.entity.ProcessedEvent;
import com.holsync.notification.event.StudentPlacedEvent;
import com.holsync.notification.exceptions.NotRetryableException;
import com.holsync.notification.exceptions.RetryableException;
import com.holsync.notification.repository.ProcessedEventRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Service
@KafkaListener(topics = "student-added-event-topic")
public class NotificationListener {

    Logger logger = LoggerFactory.getLogger(NotificationListener.class);

    @Autowired
    private ProcessedEventRepository processedEventRepository;


    // 👇 Maine parameter ko 'ConsumerRecord' se badal kar simple 'String' kar diya hai
   @KafkaHandler
   @Transactional
    public void handleNotification(StudentPlacedEvent studentPlacedEvent, @Header("messageId")String messageId) throws InterruptedException {
        // Logger bhi fix kar diya
      // if(true)throw new RetryableException("Retry consume this message");

       if(processedEventRepository.existsById(messageId)){
           logger.warn("Duplicate message detected! Skipping processing for ID: {}", messageId);
           return;
       }

// 2. Main Logic (Simulation)
       logger.info("Processing Message ID: {}", messageId);
       logger.info("Payload: {}", studentPlacedEvent.getEmail());

       Thread.sleep(15000); // Wahi sleep jo humne test kiya tha

       // 3. Save to DB (Mark as processed)
       processedEventRepository.save(new ProcessedEvent(messageId));
       logger.info("Successfully processed and committed to DB.");
    }
}