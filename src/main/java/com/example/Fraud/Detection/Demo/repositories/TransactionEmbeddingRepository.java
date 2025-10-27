package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.TransactionEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionEmbeddingRepository extends JpaRepository<TransactionEmbedding, Long> {
    Optional<TransactionEmbedding> findByTxId(String txId);
}
