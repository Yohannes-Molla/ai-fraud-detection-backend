package com.example.Fraud.Detection.Demo.dto.response;

import com.example.Fraud.Detection.Demo.model.FraudLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long customerId;
    private double amount;
    private String terminalId;
    private String location;
    private int accountAge;
    // ground truth (for testing)
    private LocalDateTime timestamp;

    private FraudLog fraudLog;
}
