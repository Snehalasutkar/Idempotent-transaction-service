package com.example.transaction.dto;

import com.example.transaction.model.TransactionType;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequest {
    private String transactionId;
    private String requestId;
    private String accountId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private String currency;
    private Integer sequenceNumber;
    private boolean simulateFailure;
    private boolean alwaysFail;
}
