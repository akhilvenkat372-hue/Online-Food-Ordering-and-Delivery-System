package com.wipro.common.kafka;

/**
 * Central Kafka topic registry — every producer / consumer references these constants.
 */
public final class KafkaTopics {
    private KafkaTopics() {
    }

    public static final String ORDER_CREATED = "order-created";
    public static final String PAYMENT_PROCESSED = "payment-processed";
    public static final String ORDER_TRACKING_UPDATE = "order-tracking-update";
    public static final String INVENTORY_RESERVATION = "inventory-reservation";
    public static final String INVENTORY_RELEASED = "inventory-released";
    public static final String NOTIFICATION = "notification";
    public static final String DELIVERY_STATUS = "delivery-status";
}
