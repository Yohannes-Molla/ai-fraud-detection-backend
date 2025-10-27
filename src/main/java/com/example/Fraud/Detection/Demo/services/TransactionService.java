package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.request.TransactionRequest;
import com.example.Fraud.Detection.Demo.dto.response.TransactionResponse;
import com.example.Fraud.Detection.Demo.model.Customer;
import com.example.Fraud.Detection.Demo.model.Transaction;
import com.example.Fraud.Detection.Demo.repositories.CustomerRepository;
import com.example.Fraud.Detection.Demo.repositories.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@AllArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final Orchestrator orchestrator;

    public TransactionResponse createTransaction(TransactionRequest transactionRequest) {
        Random random = new Random();
        String terminalId = "TERM" + (1000 + random.nextInt(9000));
        Transaction transaction = Transaction.builder()
                .customerId(transactionRequest.getCustomerId())
                .accountAge(random.nextInt(21))
                .timestamp(LocalDateTime.now())
                .amount(transactionRequest.getAmount())
                .location(transactionRequest.getLocation())
                .terminalId(terminalId)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        return TransactionResponse.builder()
                .accountAge(savedTransaction.getAccountAge())
                .timestamp(savedTransaction.getTimestamp())
                .amount(savedTransaction.getAmount())
                .location(savedTransaction.getLocation())
                .terminalId(savedTransaction.getTerminalId())
                .customerId(savedTransaction.getCustomerId())
                .fraudLog(orchestrator.analyze(transaction))
                .build();
    }

    public void generateTransactionsForAllCustomers(int transactionsPerCustomer) {
        List<Customer> customers = customerRepository.findAll();
        Random random = new Random();

        List<String> locations = Arrays.asList(
                "Addis Ababa", "Bahir Dar", "Adama", "Hawassa", "Jimma", "Dire Dawa", "Mekelle", "Gondar"
        );

        List<Transaction> allTransactions = new ArrayList<>();

        for (Customer customer : customers) {
            for (int i = 0; i < transactionsPerCustomer; i++) {
                double amount = 10 + (5000 - 10) * random.nextDouble(); // between 10 and 5000
                String terminalId = "TERM" + (1000 + random.nextInt(9000));
                String location = locations.get(random.nextInt(locations.size()));

                boolean isFraud = random.nextDouble() < 0.05; // 5% chance of fraud
                LocalDateTime timestamp = LocalDateTime.now()
                        .minusDays(random.nextInt(30))
                        .minusHours(random.nextInt(24))
                        .minusMinutes(random.nextInt(60));

                Transaction transaction = Transaction.builder()
                        .amount(Math.round(amount * 100.0) / 100.0)
                        .terminalId(terminalId)
                        .location(location)
                        .timestamp(timestamp)
                        .accountAge(random.nextInt(21))
                        .customerId(customer.getId())
                        .build();

                allTransactions.add(transaction);
            }
        }

        transactionRepository.saveAll(allTransactions);
        allTransactions.forEach(orchestrator::analyze);
        System.out.println("✅ Generated " + allTransactions.size() + " transactions (" + transactionsPerCustomer + " per customer).");
    }
}
