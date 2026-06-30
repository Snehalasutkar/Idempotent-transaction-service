package com.example.transaction.service;

import com.example.transaction.dto.TransactionRequest;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class ValidationService {
    public String validate(TransactionRequest request) {
        if (request == null) return "Transaction request cannot be null";
        if (request.getTransactionId() == null || request.getTransactionId().isBlank()) return "transactionId is mandatory";
        if (request.getRequestId() == null || request.getRequestId().isBlank()) return "requestId is mandatory";
        if (request.getAccountId() == null || request.getAccountId().isBlank()) return "accountId is mandatory";
        if (request.getTransactionType() == null) return "transactionType is mandatory";
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) return "amount must be greater than zero";
        return null;
    }
}
