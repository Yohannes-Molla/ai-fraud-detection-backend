package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.repositories.TransactionEmbeddingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.openai.OpenAiEmbeddingClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final OpenAiEmbeddingClient embeddingModel; // Spring AI bean
    private final TransactionEmbeddingRepository repo;
    private final JdbcTemplate jdbcTemplate;

    public Float[] createAndStoreEmbedding(String txId, String summary, boolean isFraud) {
        // Wrap summary in a List as required by EmbeddingRequest
        EmbeddingRequest request = new EmbeddingRequest(List.of(summary), null);

        // Call the embedding model
        EmbeddingResponse response = embeddingModel.call(request);

        // Extract the embedding vector from the first Embedding object
        Embedding embeddingResult = response.getResult();
        List<Double> vec = embeddingResult.getOutput(); // assuming getValues() returns List<Double>

        // Convert to Float[]
        Float[] embedding = new Float[vec.size()];
        for (int i = 0; i < vec.size(); i++) embedding[i] = vec.get(i).floatValue();

        // Convert to pgvector literal string: '[0.123,0.456,...]'
        String vecLiteral = Arrays.stream(embedding)
                .map(f -> f == null ? "0.0" : f.toString())
                .collect(Collectors.joining(", ", "[", "]"));

        // Store in database
        String sql = "INSERT INTO transaction_embedding (tx_id,label,summary,embedding,created_at) VALUES (?, ?, ?, ?, now())";
        jdbcTemplate.update(sql, txId, isFraud, summary, vecLiteral);

        return embedding;
    }
}
