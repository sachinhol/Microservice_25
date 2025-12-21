package com.holsync.student.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PaymentEvent {
    private Long id;          // Payment ID
    private Long studentId;   // Isse hum Student dhundenge
    private Double amount;
    private String status;    // SUCCESS / FAILED
}