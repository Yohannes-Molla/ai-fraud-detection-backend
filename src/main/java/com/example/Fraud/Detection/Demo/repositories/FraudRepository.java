package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.FraudLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FraudRepository extends JpaRepository<FraudLog, Long> {
    Optional<FraudLog> findFraudByCustomerId(Long customerId);
}
