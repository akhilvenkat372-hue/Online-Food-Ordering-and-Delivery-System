package com.wipro.payment.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.payment.dto.PaymentRequest;
import com.wipro.payment.entity.Payment;
import com.wipro.payment.kafka.PaymentKafkaProducer;
import com.wipro.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @Mock
    private PaymentKafkaProducer kafkaProducer;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest cardRequest() {
        return new PaymentRequest(1L, 100L, 29.99, "CREDIT_CARD",
                "4111111111111111", "12/28", "123", null);
    }

    private PaymentRequest codRequest() {
        return new PaymentRequest(1L, 100L, 29.99, "CASH_ON_DELIVERY",
                null, null, null, null);
    }

    @Test
    void processPayment_card_success() {
        when(repository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Payment result = paymentService.processPayment(cardRequest());

        assertEquals(Payment.Status.SUCCESS, result.getStatus());
        assertNotNull(result.getTransactionRef());
        verify(kafkaProducer).publishPaymentProcessed(any());
    }

    @Test
    void processPayment_cod_success() {
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentService.processPayment(codRequest());

        assertEquals(Payment.Status.PENDING, result.getStatus());
        verify(kafkaProducer, never()).publishPaymentProcessed(any());
    }

    @Test
    void processPayment_card_failed_throws() {
        PaymentRequest bad = new PaymentRequest(1L, 100L, 29.99, "CREDIT_CARD",
                "000", null, null, null); // card number too short
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(BusinessException.class,
                () -> paymentService.processPayment(bad));
    }

    @Test
    void getPaymentsForOrder_returns_list() {
        when(repository.findByOrderId(1L)).thenReturn(List.of());
        List<Payment> payments = paymentService.getPaymentsForOrder(1L);
        assertTrue(payments.isEmpty());
    }

    @Test
    void refund_no_payment_throws() {
        when(repository.findByOrderId(99L)).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class,
                () -> paymentService.refund(99L, "test"));
    }

    @Test
    void refund_non_success_throws() {
        Payment pending = new Payment();
        pending.setStatus(Payment.Status.PENDING);
        pending.setOrderId(1L);
        when(repository.findByOrderId(1L)).thenReturn(List.of(pending));

        assertThrows(BusinessException.class,
                () -> paymentService.refund(1L, "test"));
    }

    @Test
    void refund_success() {
        Payment success = new Payment();
        success.setStatus(Payment.Status.SUCCESS);
        success.setOrderId(1L);
        success.setId(1L);
        when(repository.findByOrderId(1L)).thenReturn(List.of(success));
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment refunded = paymentService.refund(1L, "customer_requested");
        assertEquals(Payment.Status.REFUNDED, refunded.getStatus());
    }
}
