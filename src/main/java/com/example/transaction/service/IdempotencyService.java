package com.example.transaction.service;

import com.example.transaction.dto.TransactionRequest;
import com.example.transaction.repository.InMemoryTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class IdempotencyService {
    private final InMemoryTransactionRepository repository;
    public boolean isDuplicate(TransactionRequest request) {
        return repository.existsByTransactionId(request.getTransactionId()) || repository.existsByRequestId(request.getRequestId());
    }
}
