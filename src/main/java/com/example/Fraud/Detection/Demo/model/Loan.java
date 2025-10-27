package com.example.Fraud.Detection.Demo.model;

import com.example.Fraud.Detection.Demo.dto.LoanStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity(name = "LOAN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private Long applicationId;

    private Double loanAmount;
    private String loanPurpose;
    private Double interestRate;
    private LoanStatus loanStatus;
    private Double creditScore;
    private Double outstandingBalance;
    private Integer totalLoanYears;

    private LocalDateTime applicationDate;
    private LocalDateTime approvalDate;
}
