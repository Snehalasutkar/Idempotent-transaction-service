package com.example.transaction.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProcessingSummaryResponse {
    private int totalRequests;
    private int accepted;
    private int processed;
    private int duplicates;
    private int failed;
    private int retryPending;
    private int pendingOutOfOrder;
    private int queued;
    private List<TransactionResult> results;
}
