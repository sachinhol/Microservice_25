package com.holsync.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListener {

    Logger logger = LoggerFactory.getLogger(NotificationListener.class);

    public NotificationListener() {
        System.out.println("=============================================");
        System.out.println("🚨 NOTIFICATION LISTENER BEAN CREATED! 🚨");
    }

    // 👇 Maine parameter ko 'ConsumerRecord' se badal kar simple 'String' kar diya hai
    @KafkaListener(topics = "notification-topic", groupId = "notification-group-v6")
    public void handleNotification(String message) {

        // Console mein Red/Blue color mein print hoga
        System.out.println("🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥");
        System.out.println("MESSAGE RECEIVED FROM KAFKA: " + message);
        System.out.println("🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥🔥");

        // Logger bhi fix kar diya
        logger.info("Notification Received with payload: {}", message);
    }
}