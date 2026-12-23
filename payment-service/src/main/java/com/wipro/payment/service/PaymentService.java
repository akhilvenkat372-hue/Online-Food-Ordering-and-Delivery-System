package com.wipro.payment.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.payment.dto.PaymentRequest;
import com.wipro.payment.entity.Payment;
import com.wipro.payment.entity.Payment.Status;
import com.wipro.payment.kafka.PaymentKafkaProducer;
import com.wipro.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentKafkaProducer kafkaProducer;

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        if (request.method().equalsIgnoreCase("CASH_ON_DELIVERY")) {
            Payment p = new Payment();
            p.setOrderId(request.orderId());
            p.setUserId(request.userId());
            p.setAmount(request.amount());
            p.setMethod("CASH_ON_DELIVERY");
            p.setStatus(Status.PENDING);
            p.setTransactionRef(UUID.randomUUID().toString());
            p.setProcessedAt(Instant.now());
            Payment saved = repository.save(p);
            log.info("COD payment registered for order {} : {}", request.orderId(), saved.getTransactionRef());
            return saved;
        }

        // Simulate gateway authorisation — in production swap for a real PSP call.
        boolean approved = simulateGateway(request);

        Payment p = new Payment();
        p.setOrderId(request.orderId());
        p.setUserId(request.userId());
        p.setAmount(request.amount());
        p.setMethod(request.method().toUpperCase());
        p.setStatus(approved ? Status.SUCCESS : Status.FAILED);
        p.setTransactionRef(approved ? "TXN-" + UUID.randomUUID() : null);
        p.setProcessedAt(Instant.now());
        Payment saved = repository.save(p);

        if (approved) {
            kafkaProducer.publishPaymentProcessed(Map.of(
                    "orderId", request.orderId(),
                    "userId", request.userId(),
                    "amount", request.amount(),
                    "method", request.method(),
                    "status", "SUCCESS",
                    "transactionRef", saved.getTransactionRef()));
        } else {
            kafkaProducer.publishPaymentProcessed(Map.of(
                    "orderId", request.orderId(),
                    "userId", request.userId(),
                    "amount", request.amount(),
                    "method", request.method(),
                    "status", "FAILED"));
        }

        if (!approved) {
            throw new BusinessException("Payment gateway declined the transaction");
        }
        log.info("Payment processed: {}", saved.getTransactionRef());
        return saved;
    }

    private boolean simulateGateway(PaymentRequest request) {
        // For card methods require a plausible cardNumber (last 4 non-null)
        if ((request.method().toUpperCase().startsWith("CARD")
                || request.method().equalsIgnoreCase("CREDIT_CARD")
                || request.method().equalsIgnoreCase("DEBIT_CARD"))
                && (request.cardNumber() == null || request.cardNumber().length() < 4)) {
            return false;
        }
        return true;
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsForOrder(Long orderId) {
        return repository.findByOrderId(orderId);
    }

    @Transactional(readOnly = true)
    public List<Payment> getPaymentsForUser(Long userId) {
        return repository.findByUserId(userId);
    }

    @Transactional
    public Payment refund(Long orderId, String reason) {
        List<Payment> payments = repository.findByOrderId(orderId);
        if (payments.isEmpty()) {
            throw new ResourceNotFoundException("No payment found for order " + orderId);
        }
        Payment p = payments.get(payments.size() - 1);
        if (p.getStatus() != Status.SUCCESS) {
            throw new BusinessException("Only successful payments can be refunded");
        }
        p.setStatus(Status.REFUNDED);
        repository.save(p);
        log.info("Refund issued for order {} : {}", orderId, reason);
        return p;
    }
}
