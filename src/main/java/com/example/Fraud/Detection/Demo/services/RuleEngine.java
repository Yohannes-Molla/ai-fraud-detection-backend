package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.FraudStatus;
import com.example.Fraud.Detection.Demo.dto.Rule;
import com.example.Fraud.Detection.Demo.model.Customer;
import com.example.Fraud.Detection.Demo.model.FraudLog;
import com.example.Fraud.Detection.Demo.model.Loan;
import com.example.Fraud.Detection.Demo.model.LoanApplication;
import com.example.Fraud.Detection.Demo.repositories.CustomerRepository;
import com.example.Fraud.Detection.Demo.repositories.LoanApplicationRepository;
import com.example.Fraud.Detection.Demo.repositories.LoanRepository;
import com.example.Fraud.Detection.Demo.repositories.NationalIDRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@AllArgsConstructor
public class RuleEngine {
    private NationalIDRepository nationalIDRepository;
    private CustomerRepository customerRepository;
    private LoanRepository loanRepository;
    private LoanApplicationRepository loanApplicationRepository;
    private FraudLogService fraudLogService;

    public Rule detectFraud(Customer customer) {
        Rule rule;

        rule = checkHasActiveLoan(customer);
        if (rule != Rule.ALL_GOOD) return rule;

        rule = checkMultipleApplications(customer);
        if (rule != Rule.ALL_GOOD) return rule;

        rule = checkFuzzySimilarity(customer);
        if (rule != Rule.ALL_GOOD) return rule;

        rule = checkIfBlacklisted(customer);
        if (rule != Rule.ALL_GOOD) return rule;

        rule = checkTIN(customer);
        if (rule != Rule.ALL_GOOD) return rule;

        rule = checkNID(customer);

        return rule;
    }

    private Rule checkHasActiveLoan(Customer customer) {
        Optional<Loan> loanOptional = loanRepository.findByCustomerId(customer.getId());
        if (loanOptional.isPresent()) {
            return Rule.HAS_ACTIVE_LOAN;
        }else {
            return Rule.ALL_GOOD;
        }
    }

    private Rule checkFuzzySimilarity(Customer customer) {
       Optional<Customer> optionalCustomer = customerRepository.findCustomerByPhoneNumber(customer.getPhoneNumber());
       if (optionalCustomer.isPresent() && !optionalCustomer.get().getId().equals(customer.getId())) {
           return Rule.FUZZY_SIMILARITY;
       }
        List<Customer> customers = customerRepository.findSimilarCustomers(customer.getFirstName(), customer.getLastName(), customer.getPhoneNumber());
       if (!customers.isEmpty() && customers.size() > 1) {
           return Rule.FUZZY_SIMILARITY;
       }
       return Rule.ALL_GOOD;
    }

    private Rule checkMultipleApplications(Customer customer) {
        List<LoanApplication> applications = loanApplicationRepository.findAllByCustomerId(customer.getId());
        if (applications.isEmpty()) {
            return Rule.ALL_GOOD;
        }else {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime twentyFourHoursAgo = now.minusHours(24);

            List<LoanApplication> recentApps = loanApplicationRepository.findApplicationsWithin24Hours(
                    customer.getId(),
                    twentyFourHoursAgo,
                    now
            );
            return recentApps.size() > 1 ? Rule.MULTIPLE_APPLICATION : Rule.ALL_GOOD;
        }

    }

    private Rule checkIfBlacklisted(Customer customer) {
        FraudLog fraudLog = fraudLogService.checkExistingFraudLog(customer);

        if (fraudLog == null) {
            return Rule.ALL_GOOD;
        }

        if(fraudLog.getFraudStatus().equals(FraudStatus.BLACKLISTED.name())) {
            return Rule.BLACKLISTED;
        }

        return Rule.ALL_GOOD;
    }

    private Rule checkTIN(Customer customer) {
        Optional<Customer> optionalCustomer = customerRepository.findCustomerByTIN(customer.getTIN());
        return optionalCustomer.isPresent() && !Objects.equals(optionalCustomer.get().getId(), customer.getId()) ? Rule.REGISTERED_TIN : Rule.ALL_GOOD;
    }

    private Rule checkNID(Customer customer) {
        Optional<Customer> optionalCustomer = customerRepository.findCustomerByNID(customer.getNID());
        return optionalCustomer.isPresent() && !Objects.equals(optionalCustomer.get().getId(), customer.getId()) ?  Rule.REGISTERED_NID : Rule.ALL_GOOD;
    }
}
