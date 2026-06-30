package com.example.transaction.model;

public enum TransactionStatus {
    RECEIVED,
    QUEUED,
    PROCESSING,
    PROCESSED,
    DUPLICATE,
    FAILED,
    RETRY_PENDING,
    PENDING_OUT_OF_ORDER
}
