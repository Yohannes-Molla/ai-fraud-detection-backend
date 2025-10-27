package com.example.Fraud.Detection.Demo.dto.response;

import com.example.Fraud.Detection.Demo.dto.LoanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanResponse {
    private Long id;
    private Long customerId;
    private Long applicationId;

    private Double loanAmount;
    private String loanPurpose;
    private Double interestRate;
    private LoanStatus loanStatus;
    private Double creditScore;
    private Double outstandingBalance;

    private LocalDateTime applicationDate;
    private LocalDateTime approvalDate;
}
