package com.example.transaction.service;

import com.example.transaction.model.TransactionRecord;
import com.example.transaction.model.TransactionStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j @Service
public class RetryProcessorService {
    @Value("${transaction.max-retry-count:3}")
    private int maxRetryCount;

    public TransactionStatus processWithRetry(TransactionRecord record) {
        while (record.getRetryCount() < maxRetryCount) {
            record.setStatus(TransactionStatus.PROCESSING);
            log.info("Processing transaction {}, attempt {}", record.getTransactionId(), record.getRetryCount() + 1);
            try {
                if (record.isSimulateFailure() && record.getRetryCount() < 1) {
                    throw new RuntimeException("Simulated transient failure");
                }
                if ("ALWAYS_FAIL".equals(record.getFailureReason())) {
                    throw new RuntimeException("Simulated permanent failure");
                }
                return TransactionStatus.PROCESSED;
            } catch (RuntimeException ex) {
                record.setRetryCount(record.getRetryCount() + 1);
                record.setStatus(TransactionStatus.RETRY_PENDING);
                log.warn("Transaction {} retry pending. Retry count {}, reason {}", record.getTransactionId(), record.getRetryCount(), ex.getMessage());
            }
        }
        return TransactionStatus.FAILED;
    }
}
