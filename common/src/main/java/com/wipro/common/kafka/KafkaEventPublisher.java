package com.wipro.common.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Map;

/**
 * Generic helper for publishing events to arbitrary Kafka topics.
 * NOT a Spring bean — instantiate manually in services that need a
 * topic-agnostic publisher, or use the service-specific producers instead.
 */
@Slf4j
@RequiredArgsConstructor
public class KafkaEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publish(String topic, Map<String, Object> event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, payload);
            log.info("Published to [{}]: {}", topic, payload);
        } catch (Exception e) {
            log.error("Failed to publish to [{}]", topic, e);
        }
    }
}
