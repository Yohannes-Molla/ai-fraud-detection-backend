package com.example.Fraud.Detection.Demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponse {
    private String customerId;
    private String firstName;
    private String lastName;
    private String gender;
    private String phoneNumber;
    private String NID;
    private String TIN;
}
