package com.example.Fraud.Detection.Demo.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

@Data
public class TransactionAnalysisResult {
    private boolean flagged;
    private int riskScore;
    private String reason;

    // Getters and setters

    public static TransactionAnalysisResult fromJson(String json) {
        try {
            return new ObjectMapper().readValue(json, TransactionAnalysisResult.class);
        } catch (Exception e) {
            TransactionAnalysisResult fallback = new TransactionAnalysisResult();
            fallback.setFlagged(true);
            fallback.setRiskScore(70);
            fallback.setReason("AI parsing error – possible fraud.");
            return fallback;
        }
    }
}

