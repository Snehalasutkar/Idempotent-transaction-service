package com.example.transaction.model;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRecord {
    private String transactionId;
    private String requestId;
    private String accountId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private String currency;
    private Integer sequenceNumber;
    private boolean simulateFailure;
    private TransactionStatus status;
    private int retryCount;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
