package com.wipro.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
@Data @Setter @Getter
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String type; // ORDER_PLACED, PAYMENT_SUCCESS, PAYMENT_FAILED, DELIVERY_UPDATE, ORDER_DELIVERED

    @Column(nullable = false)
    private String message;

    private String referenceId; // order number or transaction ref

    @Enumerated(EnumType.STRING)
    private Channel channel;

    private Instant createdAt;

    public enum Channel {
        EMAIL, SMS, PUSH
    }
}
