package com.holsync.notification.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class ProcessedEvent {
    @Id
    private String messageId;
    private LocalDateTime localDateTime;

    public ProcessedEvent() {
    }

    public ProcessedEvent(String messageId) {
        this.messageId = messageId;
        this.localDateTime = LocalDateTime.now();
    }
}
