package com.example.Fraud.Detection.Demo.controllers;

import com.example.Fraud.Detection.Demo.dto.request.CustomerRequest;
import com.example.Fraud.Detection.Demo.dto.request.LoanApplicationRequest;
import com.example.Fraud.Detection.Demo.dto.response.CustomerResponse;
import com.example.Fraud.Detection.Demo.dto.response.LoanApplicationResponse;
import com.example.Fraud.Detection.Demo.services.LoanApplicationService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loan")
@AllArgsConstructor
public class LoanController {
    private LoanApplicationService loanApplicationService;

    @GetMapping("/applications")
    public ResponseEntity<List<LoanApplicationResponse>> getAllLoanApplications() {
        return ResponseEntity.status(HttpStatus.OK).body(loanApplicationService.getAllLoanApplications());
    }

    @PostMapping("/application/create")
    public ResponseEntity<LoanApplicationResponse> createCustomer(@RequestBody LoanApplicationRequest loanApplicationRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanApplicationService.createLoanApplication(loanApplicationRequest));
    }

}
