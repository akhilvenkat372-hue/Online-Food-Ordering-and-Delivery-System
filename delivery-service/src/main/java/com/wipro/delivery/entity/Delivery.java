package com.wipro.delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "deliveries")
@Data @Setter @Getter
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private String orderNumber;

    private String deliveryPartnerName;
    private String deliveryPartnerPhone;

    @Enumerated(EnumType.STRING)
    private Status status;

    private String currentStage; // PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, RETURNED

    private Instant scheduledFor;
    private Instant completedAt;
    private Instant createdAt;

    public enum Status {
        ASSIGNED, IN_PROGRESS, COMPLETED, FAILED
    }
}
