package com.wipro.delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.wipro")
public class DeliveryServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(DeliveryServiceApp.class, args);
    }
}
