package com.example.transaction.repository;

import com.example.transaction.model.TransactionRecord;
import com.example.transaction.model.TransactionStatus;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InMemoryTransactionRepository {
    private final Map<String, TransactionRecord> transactionStore = new ConcurrentHashMap<>();
    private final Map<String, String> requestStore = new ConcurrentHashMap<>();
    private final Map<String, Integer> accountLastSequence = new ConcurrentHashMap<>();

    public synchronized boolean saveIfAbsent(TransactionRecord record) {
        if (transactionStore.containsKey(record.getTransactionId()) || requestStore.containsKey(record.getRequestId())) return false;
        save(record);
        return true;
    }
    public void save(TransactionRecord record) {
        transactionStore.put(record.getTransactionId(), record);
        requestStore.put(record.getRequestId(), record.getTransactionId());
    }
    public boolean existsByTransactionId(String transactionId) { return transactionStore.containsKey(transactionId); }
    public boolean existsByRequestId(String requestId) { return requestStore.containsKey(requestId); }
    public Optional<TransactionRecord> findByTransactionId(String transactionId) { return Optional.ofNullable(transactionStore.get(transactionId)); }
    public int getLastSequence(String accountId) { return accountLastSequence.getOrDefault(accountId, 0); }
    public void updateLastSequence(String accountId, int sequenceNumber) { accountLastSequence.put(accountId, sequenceNumber); }
    public List<TransactionRecord> findPendingByAccount(String accountId) {
        return transactionStore.values().stream()
                .filter(r -> accountId.equals(r.getAccountId()))
                .filter(r -> r.getStatus() == TransactionStatus.PENDING_OUT_OF_ORDER)
                .sorted(Comparator.comparing(TransactionRecord::getSequenceNumber))
                .collect(Collectors.toList());
    }
    public List<TransactionRecord> findAll() { return new ArrayList<>(transactionStore.values()); }
    public void clear() { transactionStore.clear(); requestStore.clear(); accountLastSequence.clear(); }
}
