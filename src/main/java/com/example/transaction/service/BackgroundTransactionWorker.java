package com.example.transaction.service;

import com.example.transaction.model.TransactionRecord;
import com.example.transaction.model.TransactionStatus;
import com.example.transaction.repository.InMemoryTransactionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j @Service @RequiredArgsConstructor
public class BackgroundTransactionWorker {
    private final TransactionQueueService queueService;
    private final RetryProcessorService retryProcessorService;
    private final InMemoryTransactionRepository repository;

    @PostConstruct
    public void startWorker() {
        Thread worker = new Thread(this::processQueue, "transaction-background-worker");
        worker.setDaemon(true);
        worker.start();
        log.info("Background transaction worker started");
    }

    private void processQueue() {
        while (true) {
            try {
                TransactionRecord record = queueService.takeFromQueue();
                processRecord(record);
                processPendingRecords(record.getAccountId());
            } catch (Exception ex) {
                log.error("Worker error", ex);
            }
        }
    }

    public synchronized void processRecord(TransactionRecord record) {
        Integer sequenceNumber = record.getSequenceNumber();
        if (sequenceNumber != null) {
            int lastSequence = repository.getLastSequence(record.getAccountId());
            if (sequenceNumber != lastSequence + 1) {
                record.setStatus(TransactionStatus.PENDING_OUT_OF_ORDER);
                record.setUpdatedAt(LocalDateTime.now());
                repository.save(record);
                log.warn("Out-of-order transaction {}. Expected {}, received {}", record.getTransactionId(), lastSequence + 1, sequenceNumber);
                return;
            }
        }
        TransactionStatus finalStatus = retryProcessorService.processWithRetry(record);
        record.setStatus(finalStatus);
        record.setUpdatedAt(LocalDateTime.now());
        repository.save(record);
        if (finalStatus == TransactionStatus.PROCESSED && sequenceNumber != null) {
            repository.updateLastSequence(record.getAccountId(), sequenceNumber);
        }
    }

    private void processPendingRecords(String accountId) {
        List<TransactionRecord> pendingRecords = repository.findPendingByAccount(accountId);
        for (TransactionRecord pending : pendingRecords) {
            int lastSequence = repository.getLastSequence(accountId);
            if (pending.getSequenceNumber() != null && pending.getSequenceNumber() == lastSequence + 1) {
                processRecord(pending);
            }
        }
    }
}
