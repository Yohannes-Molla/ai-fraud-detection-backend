package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.LoanApplicationDecision;
import com.example.Fraud.Detection.Demo.dto.request.LoanApplicationRequest;
import com.example.Fraud.Detection.Demo.dto.request.LoanRequest;
import com.example.Fraud.Detection.Demo.dto.response.LoanApplicationResponse;
import com.example.Fraud.Detection.Demo.dto.response.LoanResponse;
import com.example.Fraud.Detection.Demo.model.Loan;
import com.example.Fraud.Detection.Demo.model.LoanApplication;
import com.example.Fraud.Detection.Demo.repositories.LoanApplicationRepository;
import com.example.Fraud.Detection.Demo.repositories.LoanRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class LoanApplicationService {
    private LoanApplicationRepository loanApplicationRepository;
    private LoanRepository loanRepository;
    private Orchestrator orchestrator;


    public List<LoanApplicationResponse> getAllLoanApplications() {
        List<LoanApplication> loanApplications = loanApplicationRepository.findAll();

        return loanApplications.stream().map(loanApplication -> {
            Optional<Loan> loanOptional = loanRepository.findLoanByApplicationId(loanApplication.getId());
            if (loanOptional.isPresent()) {
                return getLoanApplicationResponse(loanApplication, mapLoanToLoanResponse(loanOptional.get()));
            }else{
                return getLoanApplicationResponse(loanApplication, null);
            }
        }).toList();
    }

    public LoanApplicationResponse createLoanApplication(LoanApplicationRequest loanApplicationRequest) {

        LoanApplication loanApplication = loanApplicationRepository.save(getLoanApplication(loanApplicationRequest));
        LoanApplicationResponse response = getLoanApplicationResponse(loanApplication, null);
        response.setFraudLog(orchestrator.analyze(loanApplication));
        return response;
    }

    public LoanResponse creatLoan(LoanRequest loanRequest) {
        return mapLoanToLoanResponse(loanRepository.save(mapLoanRequestToLoan(loanRequest)));
    }

    private LoanApplicationResponse getLoanApplicationResponse(LoanApplication loanApplication, LoanResponse loanResponse) {
        return LoanApplicationResponse.builder()
                .applicationId(loanApplication.getId())
                .applicationDate(loanApplication.getApplicationDate())
                .customerId(loanApplication.getCustomerId())
                .loanAmount(loanApplication.getLoanAmount())
                .loanPurpose(loanApplication.getLoanPurpose())
                .decision(loanApplication.getDecision())
                .decisionReason(loanApplication.getDecisionReason())
                .evaluationDate(loanApplication.getEvaluationDate())
                .build();
    }

    private LoanApplication getLoanApplication(LoanApplicationRequest loanApplicationRequest) {
        return LoanApplication.builder()
                .applicationDate(LocalDateTime.now())
                .customerId(loanApplicationRequest.getCustomerId())
                .loanAmount(loanApplicationRequest.getLoanAmount())
                .loanPurpose(loanApplicationRequest.getLoanPurpose())
                .decision(LoanApplicationDecision.PENDING)
                .decisionReason(null)
                .evaluationDate(null)
                .build();
    }

    private LoanResponse mapLoanToLoanResponse(Loan loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .applicationId(loan.getApplicationId())
                .customerId(loan.getCustomerId())
                .loanAmount(loan.getLoanAmount())
                .loanPurpose(loan.getLoanPurpose())
                .applicationDate(loan.getApplicationDate())
                .approvalDate(loan.getApprovalDate())
                .loanStatus(loan.getLoanStatus())
                .creditScore(loan.getCreditScore())
                .outstandingBalance(loan.getOutstandingBalance())
                .interestRate(loan.getInterestRate())
                .build();
    }

    private Loan mapLoanRequestToLoan(LoanRequest loanRequest) {
        return Loan.builder()
                .applicationId(loanRequest.getApplicationId())
                .customerId(loanRequest.getCustomerId())
                .loanAmount(loanRequest.getLoanAmount())
                .loanPurpose(loanRequest.getLoanPurpose())
                .applicationDate(loanRequest.getApplicationDate())
                .approvalDate(loanRequest.getApprovalDate())
                .loanStatus(loanRequest.getLoanStatus())
                .creditScore(loanRequest.getCreditScore())
                .outstandingBalance(loanRequest.getOutstandingBalance())
                .interestRate(loanRequest.getInterestRate())
                .build();
    }
}
