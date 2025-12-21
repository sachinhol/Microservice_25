package com.holsync.payment.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    // Student ID jo 'student-events' topic se aayega
    private Long StudentId;

    private Double amount;

    private String paymentMode; // e.g., "UPI", "CARD"

    // Status: "PENDING", "SUCCESS", "FAILED"
    private String status;
}
