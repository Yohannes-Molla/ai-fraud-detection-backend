package com.example.Fraud.Detection.Demo.dto.request;

import com.example.Fraud.Detection.Demo.dto.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {
    private String firstName;
    private String middleName;
    private String lastName;
    private String phoneNumber;
    private String username;
    private String password;
    private Role role;
}
