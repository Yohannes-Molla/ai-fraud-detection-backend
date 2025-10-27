package com.example.Fraud.Detection.Demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "transaction_embedding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionEmbedding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String txId;
    private Boolean label; // true => fraud

    @Column(columnDefinition = "text")
    private String summary;

    // Use Postgres vector column — map as byte[] or String depending on your JDBC driver;
    // we'll store as Float[] for simplicity and write native queries to bind to pgvector
    @Column(name = "embedding", columnDefinition = "text")
    private List<Float> embedding;

    private LocalDateTime createdAt = LocalDateTime.now();
}
