package com.wipro.order.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "order_reviews")
@Data @Setter @Getter
public class OrderReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private int rating;

    private String comment;

    @Column(nullable = false)
    private Long userId;

    private Instant createdAt;
}
