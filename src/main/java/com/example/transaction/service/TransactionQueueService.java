package com.example.transaction.service;

import com.example.transaction.model.TransactionRecord;
import com.example.transaction.model.TransactionStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Slf4j @Service
public class TransactionQueueService {
    private final BlockingQueue<TransactionRecord> queue = new LinkedBlockingQueue<>();
    public void addToQueue(TransactionRecord record) {
        record.setStatus(TransactionStatus.QUEUED);
        queue.offer(record);
        log.info("Transaction {} added to queue", record.getTransactionId());
    }
    public TransactionRecord takeFromQueue() throws InterruptedException { return queue.take(); }
    public int queueSize() { return queue.size(); }
}
