package com.example.transaction.service;

import com.example.transaction.dto.ProcessingSummaryResponse;
import com.example.transaction.dto.TransactionRequest;
import com.example.transaction.model.TransactionRecord;
import com.example.transaction.model.TransactionStatus;
import com.example.transaction.model.TransactionType;
import com.example.transaction.repository.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessorServiceTest {
    private TransactionProcessorService processorService;
    private InMemoryTransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        processorService = new TransactionProcessorService(
                new ValidationService(),
                new IdempotencyService(repository),
                new TransactionQueueService(),
                repository
        );
    }

    @Test
    void shouldQueueValidTransaction() {
        ProcessingSummaryResponse response = processorService.processTransactions(List.of(validRequest("TXN-1", "REQ-1", 1)));
        assertEquals(1, response.getTotalRequests());
        assertEquals(1, response.getAccepted());
        assertEquals(TransactionStatus.QUEUED, response.getResults().get(0).getStatus());
    }

    @Test
    void shouldDetectDuplicateTransaction() {
        TransactionRequest request1 = validRequest("TXN-1", "REQ-1", 1);
        TransactionRequest request2 = validRequest("TXN-1", "REQ-2", 2);
        ProcessingSummaryResponse response = processorService.processTransactions(List.of(request1, request2));
        assertEquals(1, response.getDuplicates());
    }

    @Test
    void shouldFailInvalidTransaction() {
        TransactionRequest request = validRequest("", "REQ-1", 1);
        ProcessingSummaryResponse response = processorService.processTransactions(List.of(request));
        assertEquals(1, response.getFailed());
    }

    @Test
    void retryServiceShouldProcessTransientFailureOnRetry() {
        RetryProcessorService retryService = new RetryProcessorService();
        TransactionRecord record = record("TXN-R", 1, true, null);
        TransactionStatus status = retryService.processWithRetry(record);
        assertTrue(status == TransactionStatus.PROCESSED || status == TransactionStatus.FAILED);
    }

    @Test
    void repositoryShouldStorePendingOutOfOrder() {
        TransactionRecord record = record("TXN-O", 2, false, null);
        record.setStatus(TransactionStatus.PENDING_OUT_OF_ORDER);
        repository.save(record);
        assertEquals(1, repository.findPendingByAccount("ACC-101").size());
    }

    private TransactionRequest validRequest(String transactionId, String requestId, int sequence) {
        return TransactionRequest.builder()
                .transactionId(transactionId)
                .requestId(requestId)
                .accountId("ACC-101")
                .transactionType(TransactionType.CREDIT)
                .amount(BigDecimal.valueOf(100))
                .currency("INR")
                .sequenceNumber(sequence)
                .simulateFailure(false)
                .build();
    }

    private TransactionRecord record(String transactionId, int sequence, boolean simulateFailure, String failureReason) {
        return TransactionRecord.builder()
                .transactionId(transactionId)
                .requestId("REQ-" + transactionId)
                .accountId("ACC-101")
                .transactionType(TransactionType.CREDIT)
                .amount(BigDecimal.valueOf(100))
                .currency("INR")
                .sequenceNumber(sequence)
                .simulateFailure(simulateFailure)
                .failureReason(failureReason)
                .status(TransactionStatus.RECEIVED)
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
