package com.wipro.order.repository;

import com.wipro.order.entity.OrderReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderReviewRepository extends JpaRepository<OrderReview, Long> {
    List<OrderReview> findByOrderId(Long orderId);
    List<OrderReview> findByProductId(Long productId);
}
