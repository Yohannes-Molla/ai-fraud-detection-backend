package com.example.Fraud.Detection.Demo.dto.response;

import com.example.Fraud.Detection.Demo.dto.LoanApplicationDecision;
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
public class LoanApplicationResponse {
    private Long applicationId;
    private Long customerId;
    private Double loanAmount;
    private String loanPurpose;
    private Integer totalLoanYears;

    private LoanApplicationDecision decision;
    private String decisionReason;

    private LocalDateTime applicationDate;
    private LocalDateTime evaluationDate;

    private LoanResponse loanResponse;

    private FraudLog fraudLog;
}
