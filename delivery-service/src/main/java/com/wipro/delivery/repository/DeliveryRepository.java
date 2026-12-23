package com.wipro.delivery.repository;

import com.wipro.delivery.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderNumber(String orderNumber);
    List<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByStatus(Delivery.Status status);
}
