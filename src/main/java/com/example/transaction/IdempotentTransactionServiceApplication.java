package com.example.transaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class IdempotentTransactionServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdempotentTransactionServiceApplication.class, args);
    }
}
