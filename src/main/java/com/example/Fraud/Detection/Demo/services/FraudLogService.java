package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.FraudStatus;
import com.example.Fraud.Detection.Demo.dto.Rule;
import com.example.Fraud.Detection.Demo.dto.Signal;
import com.example.Fraud.Detection.Demo.model.Customer;
import com.example.Fraud.Detection.Demo.model.FraudLog;
import com.example.Fraud.Detection.Demo.repositories.FraudRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class FraudLogService {
    private final FraudRepository fraudRepository;

    public FraudLog saveFraudLog(FraudLog fraudLog) {
        return fraudRepository.save(fraudLog);
    }

    public FraudLog checkExistingFraudLog(Customer customer) {
        Optional<FraudLog> optionalFraud = fraudRepository.findFraudByCustomerId(customer.getId());
        return optionalFraud.orElse(null);
    }

    public Signal checkFraudHistory(Customer customer) {
        FraudLog fraudLog = checkExistingFraudLog(customer);

        if (fraudLog == null) {
            return null;
        }

        return Signal.LIST_HIT;
    }

    public List<FraudLog> getAllFraudLogs() {
        return fraudRepository.findAll();
    }
}
