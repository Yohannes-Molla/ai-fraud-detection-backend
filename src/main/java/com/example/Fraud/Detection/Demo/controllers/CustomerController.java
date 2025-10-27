package com.example.Fraud.Detection.Demo.controllers;

import com.example.Fraud.Detection.Demo.dto.request.CustomerRequest;
import com.example.Fraud.Detection.Demo.dto.request.UserRequest;
import com.example.Fraud.Detection.Demo.dto.response.CustomerResponse;
import com.example.Fraud.Detection.Demo.dto.response.UserResponse;
import com.example.Fraud.Detection.Demo.services.CustomerService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@AllArgsConstructor
public class CustomerController {

    private CustomerService customerService;

    @PostMapping("/onboarding")
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest customerRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(customerRequest));
    }

    @GetMapping("/info/{id}")
    public ResponseEntity<CustomerResponse> getCustomerInfo(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getCustomerResponse(id));
    }

}
