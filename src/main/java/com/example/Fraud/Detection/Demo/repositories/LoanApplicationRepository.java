package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findAllByCustomerId(Long customerId);

    @Query("""
        SELECT la 
        FROM LOAN_APPLICATION la 
        WHERE la.customerId = :customerId
          AND la.applicationDate BETWEEN :start AND :end
        """)
    List<LoanApplication> findApplicationsWithin24Hours(
            @Param("customerId") Long customerId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
