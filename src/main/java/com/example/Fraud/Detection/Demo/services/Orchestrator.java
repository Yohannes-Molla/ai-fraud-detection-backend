package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.DecisionEnum;
import com.example.Fraud.Detection.Demo.dto.FraudStatus;
import com.example.Fraud.Detection.Demo.dto.Rule;
import com.example.Fraud.Detection.Demo.dto.Signal;
import com.example.Fraud.Detection.Demo.dto.response.CustomerResponse;
import com.example.Fraud.Detection.Demo.model.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
public class Orchestrator {

    private final RuleEngine ruleEngine;
    private final AIFraudDetectionService aifraudDetectionService;
    private final CustomerService customerService;
    private final FraudLogService logService;
    private final FraudLogService fraudLogService;

    public FraudLog analyze(Object data) {
        FraudLog fraudLog = FraudLog.builder().build();
        if (data instanceof Transaction transaction) {
            fraudLog =  analyzeTransaction(transaction);
        } else if (data instanceof Customer customer) {
            fraudLog = kycLookup(customer);
            if (fraudLog.getSignal().equals(Signal.KYC_NOT_FOUND.name())) {
                fraudLog = checkFraudHistory(customer);
            }
        } else if (data instanceof LoanApplication loanApplication) {
            fraudLog = analyzeLoanApplication(loanApplication);
        }

        fraudLogService.saveFraudLog(fraudLog);
        return fraudLog;
    }

    private FraudLog analyzeTransaction(Transaction transaction) {
        TransactionAnalysisResult result = aifraudDetectionService.analyzeTransaction(transaction);
        Customer customer = customerService.getCustomer(transaction.getCustomerId());

        return FraudLog.builder()
                .customerId(transaction.getCustomerId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .gender(customer.getGender())
                .phoneNumber(customer.getPhoneNumber())
                .NID(customer.getNID())
                .TIN(customer.getTIN())

                .transactionId(transaction.getId())
                .terminalId(transaction.getTerminalId())
                .location(transaction.getLocation())
                .timestamp(transaction.getTimestamp())

                .fraudStatus(result.isFlagged() ? FraudStatus.WATCHLIST.name() : FraudStatus.WHITELISTED.name())
                .riskScore(result.getRiskScore())
                .reason(result.getReason())
                .signal(result.isFlagged() ? Signal.MODEL_RISK.name() : null)
                .finalDecision(result.isFlagged() ? DecisionEnum.UNDER_REVIEW.name() : DecisionEnum.APPROVED.name())
                .build();
    }

    private FraudLog kycLookup(Customer customer) {
        Signal signal = customerService.kycLookup(customer);
        return FraudLog.builder()
                .customerId(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .gender(customer.getGender())
                .phoneNumber(customer.getPhoneNumber())
                .NID(customer.getNID())
                .TIN(customer.getTIN())
                .fraudStatus(signal == Signal.KYC_NOT_FOUND ? FraudStatus.BLACKLISTED.name() : FraudStatus.WHITELISTED.name())
                .reason(signal == Signal.KYC_NOT_FOUND ? "KYC NOT FOUND" : "KYC MATCHED")
                .signal(signal.name())
                .finalDecision(signal == Signal.KYC_NOT_FOUND ? DecisionEnum.REJECTED.name() : DecisionEnum.UNDER_REVIEW.name())
                .build();
    }

    private FraudLog analyzeLoanApplication(LoanApplication loanApplication) {
        Customer customer = customerService.getCustomer(loanApplication.getCustomerId());

        if (customer == null) {
            return FraudLog.builder()
                    .customerId(loanApplication.getCustomerId())
                    .fraudStatus(FraudStatus.BLACKLISTED.name())
                    .reason("KYC NOT FOUND")
                    .signal(Signal.KYC_NOT_FOUND.name())
                    .finalDecision(DecisionEnum.REJECTED.name())
                    .build();
        }

        Rule rule = ruleEngine.detectFraud(customer);

        return FraudLog.builder()
                .customerId(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .gender(customer.getGender())
                .phoneNumber(customer.getPhoneNumber())
                .NID(customer.getNID())
                .TIN(customer.getTIN())

                .loanAmount(loanApplication.getLoanAmount())
                .loanPurpose(loanApplication.getLoanPurpose())
                .totalLoanYears(loanApplication.getTotalLoanYears())
                .applicationDate(loanApplication.getApplicationDate())
                .decision(loanApplication.getDecision())
                .decisionReason(loanApplication.getDecisionReason())

                .fraudStatus(rule == Rule.ALL_GOOD ? FraudStatus.WHITELISTED.name() : FraudStatus.BLACKLISTED.name())
                .reason(getRuleBasedReason(rule))
                .signal(rule != Rule.ALL_GOOD ? Signal.RULE_FLAGS.name() : null)
                .finalDecision(rule != Rule.ALL_GOOD ? DecisionEnum.REJECTED.name() : DecisionEnum.APPROVED.name())
                .build();
    }

    private FraudLog checkFraudHistory(Customer customer) {
        Signal signal = fraudLogService.checkFraudHistory(customer);

        return FraudLog.builder()
                .customerId(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .gender(customer.getGender())
                .phoneNumber(customer.getPhoneNumber())
                .NID(customer.getNID())
                .TIN(customer.getTIN())
                .fraudStatus(signal == Signal.LIST_HIT ? FraudStatus.BLACKLISTED.name() : FraudStatus.WATCHLIST.name())
                .reason(signal == Signal.LIST_HIT ? "LIST_HIT" : "NO PREVIOUS FRAUD HISTORY")
                .signal(signal.name())
                .finalDecision(signal == Signal.LIST_HIT ? DecisionEnum.REJECTED.name() : DecisionEnum.UNDER_REVIEW.name())
                .build();
    }

    private String getRuleBasedReason(Rule rule) {
        return switch (rule) {
            case ALL_GOOD -> "All Good";
            case BLACKLISTED -> "Customer has already been Blacklisted";
            case REGISTERED_TIN -> "There is a customer with the same TIN number";
            case REGISTERED_NID -> "There is a customer with the same NID";
            case HAS_ACTIVE_LOAN -> "Customer has active loan";
            case FUZZY_SIMILARITY -> "Fuzzy Similarity issue";
            case MULTIPLE_APPLICATION -> "Customer has requested multiple applications in 24 hours";
            case DATA_ALTERING -> "Customer tried applying load by altering loan information";
        };
    }
}
