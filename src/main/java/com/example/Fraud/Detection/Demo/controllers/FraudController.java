package com.example.Fraud.Detection.Demo.controllers;

import com.example.Fraud.Detection.Demo.model.FraudLog;
import com.example.Fraud.Detection.Demo.services.FraudLogService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fraud")
@AllArgsConstructor
public class FraudController {
    private final FraudLogService fraudLogService;

    @GetMapping("/logs")
    public ResponseEntity<List<FraudLog>> getFraudLogs() {
        return ResponseEntity.status(HttpStatus.OK).body(fraudLogService.getAllFraudLogs());
    }

}
