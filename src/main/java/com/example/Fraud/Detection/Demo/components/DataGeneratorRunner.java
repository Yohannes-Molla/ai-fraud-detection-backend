package com.example.Fraud.Detection.Demo.components;

import com.example.Fraud.Detection.Demo.services.CustomerService;
import com.example.Fraud.Detection.Demo.services.NationalIDService;
import com.example.Fraud.Detection.Demo.services.TransactionService;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DataGeneratorRunner implements CommandLineRunner {

    private final NationalIDService nationalIDService;
    private final CustomerService customerService;
    private final TransactionService transactionService;

    @Override
    public void run(String... args) {
        nationalIDService.generateAndSaveNationalIDs(1000);

        customerService.generateCustomers();

//        transactionService.generateTransactionsForAllCustomers(2);
    }
}
