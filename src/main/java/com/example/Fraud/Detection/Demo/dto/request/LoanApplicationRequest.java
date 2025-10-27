package com.example.Fraud.Detection.Demo.dto.request;

import com.example.Fraud.Detection.Demo.dto.LoanApplicationDecision;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplicationRequest {
    private Long customerId;
    private Double loanAmount;
    private String loanPurpose;
    private Integer totalLoanYears;

}
