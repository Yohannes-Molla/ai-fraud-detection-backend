package com.example.Fraud.Detection.Demo.model;

import com.example.Fraud.Detection.Demo.dto.LoanApplicationDecision;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity(name = "FRAUD_LOG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FraudLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Customer Info
    private Long customerId;

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String gender;
    private String NID;
    private String TIN;

    // Loan Application Info
    private Double loanAmount;
    private String loanPurpose;
    private Integer totalLoanYears;

    private LoanApplicationDecision decision;
    private String decisionReason;

    private LocalDateTime applicationDate;
    private LocalDateTime evaluationDate;


    //Transaction Info
    private Long transactionId;
    private double amount;
    private String terminalId;
    private String location;
    private LocalDateTime timestamp;

    private String fraudStatus;
    private Integer riskScore;
    private String signal;
    private String reason;
    private String finalDecision;

}
