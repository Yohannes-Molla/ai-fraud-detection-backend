package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.FraudResult;
import com.example.Fraud.Detection.Demo.model.Transaction;
import com.example.Fraud.Detection.Demo.model.TransactionAnalysisResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.openai.OpenAiEmbeddingClient;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

@Service
public class AIFraudDetectionService {

    private final ChatClient aiClient;

    private final OpenAiEmbeddingClient embeddingModel;
    private final VectorSearchService vectorSearchService;
    private final ObjectMapper objectMapper;

    public AIFraudDetectionService(ChatClient aiClient, ExecutorService executorService, OpenAiEmbeddingClient embeddingModel, VectorSearchService vectorSearchService, ObjectMapper objectMapper) {
        this.aiClient = aiClient;
        this.embeddingModel = embeddingModel;
        this.vectorSearchService = vectorSearchService;
        this.objectMapper = objectMapper;
    }

    public TransactionAnalysisResult analyzeTransaction(Transaction transaction) {
        // Build the AI prompt using all relevant transaction fields
        String prompt = String.format("""
        You are a fraud detection AI system for a digital bank.
        You will assess the transaction details and assign a fraud RISK SCORE (0–100), where:
        - 0–30 = Low risk
        - 31–70 = Medium risk
        - 71–100 = High risk

        Return your answer strictly in JSON format:
        {
          "flagged": true/false,
          "riskScore": number,
          "reason": "Short explanation why it’s risky or safe"
        }

        Example:
        {
          "flagged": true,
          "riskScore": 85,
          "reason": "High-value transaction from a new account with limited history"
        }

        Transaction details:
        - Amount: %.2f
        - Location: %s
        - Terminal ID: %s
        - Account Age (months): %d
        - Timestamp: %s
        """,
                transaction.getAmount(),
                transaction.getLocation(),
                transaction.getTerminalId(),
                transaction.getAccountAge(),
                transaction.getTimestamp() != null ? transaction.getTimestamp().toString() : "N/A"
        );

        // Call the AI client
        String aiResponse = aiClient.call(new Prompt(prompt))
                .getResult()
                .getOutput()
                .getContent();

        // Convert AI JSON response to TransactionAnalysisResult
        return TransactionAnalysisResult.fromJson(aiResponse);
    }

    public FraudResult analyzeTransactionWithRAG(Transaction tx, int topK) throws JsonProcessingException, SQLException {
        String summary = buildSummaryFromTransaction(tx);

        // 1) embed the new transaction
        EmbeddingResponse er = embeddingModel.call(new EmbeddingRequest(List.of(summary), null));
        List<Double> qVec = er.getResult().getOutput();
        Float[] qEmbedding = qVec.stream().map(Double::valueOf).map(Double::floatValue).toArray(Float[]::new);

        // 2) retrieve similar historical cases
        List<Map<String, Object>> neighbors = vectorSearchService.searchSimilar(qEmbedding, topK);

        // 3) build context for the prompt
        StringBuilder context = new StringBuilder();
        for (Map<String, Object> n : neighbors) {
            context.append(String.format("Example: label=%s; summary=%s%n",
                    Objects.toString(n.get("label")), Objects.toString(n.get("summary"))));
        }

        // 4) create prompt asking for JSON output
        String prompt = """
            You are a fraud detection assistant. Given a new transaction and several labeled historical examples, return ONLY a JSON object with keys:
            { "isFraud": true|false, "score": 0.0-1.0, "reason": "short explanation" }

            New transaction:
            %s

            Similar historical transactions:
            %s

            Return only valid JSON.
            """.formatted(summary, context.toString());

        // extract text — adapt to Spring AI response shape
        String reply = aiClient.call(new Prompt(prompt))
                .getResult()
                .getOutput()
                .getContent();

        // parse JSON result to FraudResult
        FraudResult result = objectMapper.readValue(reply, FraudResult.class);
        return result;
    }

    private String buildSummaryFromTransaction(Transaction tx) {
        // Build a compact textual summary of the transaction — include PCA features as needed
        return String.format("TXID:%s; Amount:%.2f; Time:%s; Location:%s; V1..V5:%s",
                tx.getId(), tx.getAmount(), tx.getTimestamp(), tx.getLocation());
    }
}

