package com.wipro.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Data @Setter @Getter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private double amount;

    @Column(nullable = false)
    private String method; // CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, CASH_ON_DELIVERY

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(unique = true)
    private String transactionRef;

    private Instant processedAt;

    public enum Status {
        PENDING, SUCCESS, FAILED, REFUNDED
    }
}
