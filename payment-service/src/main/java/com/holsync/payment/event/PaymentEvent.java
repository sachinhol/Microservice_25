package com.holsync.payment.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent {
    private Long id;          // Payment ID
    private Long studentId;   // Kiska payment tha
    private Double amount;
    private String status;    // "SUCCESS" or "FAILED"
}
