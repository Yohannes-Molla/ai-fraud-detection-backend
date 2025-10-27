package com.example.Fraud.Detection.Demo.controllers;

import com.example.Fraud.Detection.Demo.dto.FraudResult;
import com.example.Fraud.Detection.Demo.dto.request.TransactionRequest;
import com.example.Fraud.Detection.Demo.dto.response.TransactionResponse;
import com.example.Fraud.Detection.Demo.model.Transaction;
import com.example.Fraud.Detection.Demo.model.TransactionAnalysisResult;
import com.example.Fraud.Detection.Demo.services.AIFraudDetectionService;
import com.example.Fraud.Detection.Demo.services.Orchestrator;
import com.example.Fraud.Detection.Demo.services.TransactionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@AllArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/new")
    public ResponseEntity<TransactionResponse> newTransaction(@RequestBody TransactionRequest transactionRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createTransaction(transactionRequest));
    }
}

