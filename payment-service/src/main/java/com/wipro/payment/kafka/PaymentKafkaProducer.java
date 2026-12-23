package com.wipro.payment.kafka;

import com.wipro.common.kafka.KafkaTopics;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishPaymentProcessed(Object paymentEvent) {
        try {
            String payload = objectMapper.writeValueAsString(paymentEvent);
            kafkaTemplate.send(KafkaTopics.PAYMENT_PROCESSED, payload);
            log.info("Published payment-processed event: {}", payload);
        } catch (Exception e) {
            log.error("Failed to publish payment-processed event", e);
        }
    }
}
