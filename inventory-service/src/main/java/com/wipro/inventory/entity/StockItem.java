package com.wipro.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stock_items")
@Data @Setter @Getter
public class StockItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    private String productName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int reservedQuantity;
}
