package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    Optional<Loan> findLoanByApplicationId(Long applicationId);

    Optional<Loan> findByCustomerId(Long customerId);
}
