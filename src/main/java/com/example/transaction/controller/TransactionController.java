package com.example.transaction.controller;

import com.example.transaction.dto.ProcessingSummaryResponse;
import com.example.transaction.dto.TransactionRequest;
import com.example.transaction.service.TransactionProcessorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionProcessorService transactionsProcessorService;

    @PostMapping("/process")
    public ProcessingSummaryResponse processTransactions(@RequestBody List<TransactionRequest> requests) {
        return transactionProcessorService.processTransactions(requests);
    }

    @GetMapping("/summary")
    public ProcessingSummaryResponse getSummary() {
        return transactionProcessorService.getSummary();
    }
}
