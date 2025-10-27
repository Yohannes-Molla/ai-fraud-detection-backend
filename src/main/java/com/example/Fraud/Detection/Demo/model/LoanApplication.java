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

@Entity(name = "LOAN_APPLICATION")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Double loanAmount;
    private String loanPurpose;
    private Integer totalLoanYears;

    private LoanApplicationDecision decision;
    private String decisionReason;

    private LocalDateTime applicationDate;
    private LocalDateTime evaluationDate;
}
