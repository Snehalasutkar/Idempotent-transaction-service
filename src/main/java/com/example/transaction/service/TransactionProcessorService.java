package com.example.transaction.service;

import com.example.transaction.dto.*;
import com.example.transaction.model.*;
import com.example.transaction.repository.InMemoryTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j @Service @RequiredArgsConstructor
public class TransactionProcessorService {
    private final ValidationService validationService;
    private final IdempotencyService idempotencyService;
    private final TransactionQueueService queueService;
    private final InMemoryTransactionRepository repository;

    public ProcessingSummaryResponse processTransactions(List<TransactionRequest> requests) {
        List<TransactionResult> results = new ArrayList<>();
        int failed = 0, duplicates = 0, accepted = 0;
        if (requests == null || requests.isEmpty()) return buildSummary(0, 0, 0, results);

        for (TransactionRequest request : requests) {
            String validationError = validationService.validate(request);
            if (validationError != null) {
                failed++;
                results.add(TransactionResult.builder()
                        .transactionId(request == null ? null : request.getTransactionId())
                        .requestId(request == null ? null : request.getRequestId())
                        .status(TransactionStatus.FAILED)
                        .message(validationError)
                        .retryCount(0)
                        .build());
                log.warn("Validation failed: {}", validationError);
                continue;
            }
            if (idempotencyService.isDuplicate(request)) {
                duplicates++;
                results.add(TransactionResult.builder()
                        .transactionId(request.getTransactionId())
                        .requestId(request.getRequestId())
                        .status(TransactionStatus.DUPLICATE)
                        .message("Duplicate transaction detected")
                        .retryCount(0)
                        .build());
                log.info("Duplicate transaction detected {}", request.getTransactionId());
                continue;
            }
            TransactionRecord record = TransactionRecord.builder()
                    .transactionId(request.getTransactionId())
                    .requestId(request.getRequestId())
                    .accountId(request.getAccountId())
                    .transactionType(request.getTransactionType())
                    .amount(request.getAmount())
                    .currency(request.getCurrency())
                    .sequenceNumber(request.getSequenceNumber())
                    .simulateFailure(request.isSimulateFailure())
                    .failureReason(request.isAlwaysFail() ? "ALWAYS_FAIL" : null)
                    .status(TransactionStatus.RECEIVED)
                    .retryCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            boolean saved = repository.saveIfAbsent(record);
            if (!saved) {
                duplicates++;
                results.add(TransactionResult.builder().transactionId(request.getTransactionId()).requestId(request.getRequestId()).status(TransactionStatus.DUPLICATE).message("Duplicate transaction detected").retryCount(0).build());
                continue;
            }
            queueService.addToQueue(record);
            accepted++;
            results.add(TransactionResult.builder()
                    .transactionId(record.getTransactionId())
                    .requestId(record.getRequestId())
                    .status(TransactionStatus.QUEUED)
                    .message("Transaction accepted and queued for background processing")
                    .retryCount(0)
                    .build());
        }
        return buildSummary(requests.size(), accepted, duplicates, results, failed);
    }

    public ProcessingSummaryResponse getSummary() {
        return buildSummary(repository.findAll().size(), 0, 0, new ArrayList<>());
    }

    private ProcessingSummaryResponse buildSummary(int totalRequests, int accepted, int duplicates, List<TransactionResult> results) {
        return buildSummary(totalRequests, accepted, duplicates, results, 0);
    }

    private ProcessingSummaryResponse buildSummary(int totalRequests, int accepted, int duplicates, List<TransactionResult> results, int immediateFailed) {
        int processed = 0, failed = immediateFailed, retryPending = 0, pendingOutOfOrder = 0, queued = 0;
        for (TransactionRecord record : repository.findAll()) {
            if (record.getStatus() == TransactionStatus.PROCESSED) processed++;
            else if (record.getStatus() == TransactionStatus.FAILED) failed++;
            else if (record.getStatus() == TransactionStatus.RETRY_PENDING) retryPending++;
            else if (record.getStatus() == TransactionStatus.PENDING_OUT_OF_ORDER) pendingOutOfOrder++;
            else if (record.getStatus() == TransactionStatus.QUEUED || record.getStatus() == TransactionStatus.RECEIVED) queued++;
        }
        return ProcessingSummaryResponse.builder()
                .totalRequests(totalRequests)
                .accepted(accepted)
                .processed(processed)
                .duplicates(duplicates)
                .failed(failed)
                .retryPending(retryPending)
                .pendingOutOfOrder(pendingOutOfOrder)
                .queued(queued)
                .results(results)
                .build();
    }
}
