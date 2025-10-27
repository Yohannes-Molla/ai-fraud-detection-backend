package com.example.Fraud.Detection.Demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudResult {
    private boolean isFraud;
    private double score;
    private String reason;
}

