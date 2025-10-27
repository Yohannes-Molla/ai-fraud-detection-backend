package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.repositories.TransactionEmbeddingRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class CsvIngestService {

    private final TransactionEmbeddingRepository repo;
    private final EmbeddingService embeddingService; // we'll implement next

    public void ingestCsv(Path csvPath) throws IOException {
        try (Reader in = Files.newBufferedReader(csvPath);
             CSVParser parser = CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .parse(in)) {

            for (CSVRecord record : parser) {
                String txId = UUID.randomUUID().toString();
                String time = record.get("Time");
                String amount = record.get("Amount");
                String clazz = record.get("Class");

                // collect V1..V28 values
                List<String> pca = IntStream.rangeClosed(1, 28)
                        .mapToObj(i -> record.get("V" + i))
                        .collect(Collectors.toList());

                String summary = buildSummary(txId, time, amount, pca, clazz);

                boolean isFraud = "1".equals(clazz);

                Float[] embedding = embeddingService.createAndStoreEmbedding(txId, summary, isFraud);

                // Optionally log progress
            }
        }
    }

    private String buildSummary(String txId, String time, String amount, List<String> pca, String clazz) {
        return String.format("TXID:%s; Time:%s; Amount:%s; PCA:%s; Label:%s",
                txId, time, amount, pca.subList(0, Math.min(8, pca.size())), clazz);
        // note: include a subset of PCA or full; including all 28 increases prompt/context size.
    }
}

