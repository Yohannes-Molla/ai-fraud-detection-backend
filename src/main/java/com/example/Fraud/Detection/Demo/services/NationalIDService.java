package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.model.NationalID;
import com.example.Fraud.Detection.Demo.repositories.NationalIDRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class NationalIDService {

    private final NationalIDRepository nationalIDRepository;

    public NationalIDService(NationalIDRepository nationalIDRepository) {
        this.nationalIDRepository = nationalIDRepository;
    }

    public void generateAndSaveNationalIDs(int count) {
        List<NationalID> nationalIDs = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < count; i++) {
            // Example pattern: 12-digit random number (you can customize)
            String nationalIDValue = String.format("%012d", random.nextLong(1_000_000_000_000L));
            nationalIDs.add(NationalID.builder()
                            .nationalID(nationalIDValue)
                    .build());
        }

        nationalIDRepository.saveAll(nationalIDs);
    }
}
