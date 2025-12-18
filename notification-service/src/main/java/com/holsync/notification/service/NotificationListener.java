package com.holsync.notification.service;

import com.holsync.notification.event.StudentPlacedEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListener {

    Logger logger = LoggerFactory.getLogger(NotificationListener.class);

    // 👇 Constructor add karo check karne ke liye
    public NotificationListener() {
        System.out.println("=============================================");
        System.out.println("🚨 NOTIFICATION LISTENER BEAN CREATED! 🚨");
    }

    @KafkaListener(topics = "notification-topic", groupId = "notification-group-v5")
    public void handleNotification(ConsumerRecord<String,String> studentPlacedEvent){
        logger.info("-----------------------------------------");
        logger.info("Notification Received");
        logger.info("Student Id : {} and Student email : {}",studentPlacedEvent);
    }
}
