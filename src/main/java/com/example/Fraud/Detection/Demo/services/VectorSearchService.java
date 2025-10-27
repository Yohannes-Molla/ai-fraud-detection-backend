package com.example.Fraud.Detection.Demo.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pgvector.PGvector;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VectorSearchService {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public List<Map<String, Object>> searchSimilar(Float[] queryEmbedding, int k) throws SQLException {
        float[] primitiveEmbedding = new float[queryEmbedding.length];
        for (int i = 0; i < queryEmbedding.length; i++) {
            primitiveEmbedding[i] = queryEmbedding[i]; // unboxing Float -> float
        }
        PGvector queryVector = new PGvector(primitiveEmbedding);

        String sql = "SELECT tx_id, label, embedding " +
                "FROM transaction_embedding " +
                "ORDER BY embedding <-> ? " +
                "LIMIT ?";

        return jdbcTemplate.query(
                sql,
                ps -> {
                    ps.setObject(1, queryVector); // bind PGvector safely
                    ps.setInt(2, k);           // bind limit
                },
                (ResultSet rs, int rowNum) -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("tx_id", rs.getLong("tx_id"));
                    row.put("label", rs.getBoolean("label"));
                    row.put("summary", rs.getString("summary"));
                    row.put("embedding", rs.getString("embedding")); // PGvector stored as text
                    row.put("customer_id", rs.getLong("customer_id"));
                    row.put("amount", rs.getDouble("amount"));
                    row.put("terminal_id", rs.getString("terminal_id"));
                    row.put("location", rs.getString("location"));
                    row.put("timestamp", rs.getTimestamp("timestamp").toLocalDateTime());
                    row.put("is_fraud", rs.getBoolean("is_fraud"));
                    return row;
                });
    }
}

