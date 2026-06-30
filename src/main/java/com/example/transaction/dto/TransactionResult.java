package com.example.transaction.dto;

import com.example.transaction.model.TransactionStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionResult {
    private String transactionId;
    private String requestId;
    private TransactionStatus status;
    private String message;
    private int retryCount;
}
