package com.example.Fraud.Detection.Demo.components;

import com.example.Fraud.Detection.Demo.dto.FraudResult;
import com.example.Fraud.Detection.Demo.model.Transaction;
import com.example.Fraud.Detection.Demo.services.AIFraudDetectionService;
import com.example.Fraud.Detection.Demo.services.CsvIngestService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataPipelineRunner implements CommandLineRunner {

    private final CsvIngestService csvIngestService;
    private final AIFraudDetectionService aiFraudDetectionService;

    @Override
    public void run(String... args) throws Exception {
//        Path csv;
//        try {
//            csv = Paths.get(new ClassPathResource("balanced_credit.csv").getURI());
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to load CSV from resources", e);
//        }
//        csvIngestService.ingestCsv(csv);
//
        // Build a fake transaction or pick one from DB and test
//        Transaction tx = new Transaction();
//        tx.setAmount(200.50);
//        tx.setTimestamp(LocalDateTime.now().minusHours(1));
//        tx.setLocation("Addis Ababa");
//
//        FraudResult fr = aiFraudDetectionService.analyzeTransactionWithRAG(tx, 5);
//        System.out.println("AI flag: " + fr);
    }
}

