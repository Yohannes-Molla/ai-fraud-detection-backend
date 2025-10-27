package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
