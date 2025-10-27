package com.example.Fraud.Detection.Demo.components;

import com.example.Fraud.Detection.Demo.dto.Role;
import com.example.Fraud.Detection.Demo.model.User;
import com.example.Fraud.Detection.Demo.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DefaultDataInitializer {
    @Bean
    CommandLineRunner initDefaultAdmin(UserRepository userRepository) {
        return args -> {
            String adminEmail = "yomolla@kifiya.com";
            String ezraEmail = "ezra@kifiya.com";
            String dagiEmail = "dagi@kifiya.com";

            if (userRepository.findByUsername(adminEmail).isEmpty()) {
                User admin = new User();
                admin.setFirstName("Yohannes");
                admin.setMiddleName("Molla");
                admin.setLastName("Ayalew");
                admin.setPhoneNumber("+251943861894");
                admin.setRole(Role.SYSTEM_ADMIN.name());
                admin.setUsername(adminEmail);

                // Encrypt the password
                String rawPassword = "password"; // Set a strong default
                String encrypted = new BCryptPasswordEncoder().encode(rawPassword);
                admin.setEncryptedPassword(encrypted);

                userRepository.save(admin);
                System.out.println("ℹ️ Admin user created.");
            } else {
                System.out.println("ℹ️ Admin user already exists.");
            }

            if (userRepository.findByUsername(ezraEmail).isEmpty()) {
                User admin = new User();
                admin.setFirstName("Ezra");
                admin.setMiddleName("Dev");
                admin.setLastName("Front");
                admin.setPhoneNumber("+251943861893");
                admin.setRole(Role.FRAUD_ANALYST.name());
                admin.setUsername(ezraEmail);

                // Encrypt the password
                String rawPassword = "password"; // Set a strong default
                String encrypted = new BCryptPasswordEncoder().encode(rawPassword);
                admin.setEncryptedPassword(encrypted);

                userRepository.save(admin);
                System.out.println("ℹ️ Admin user created.");
            } else {
                System.out.println("ℹ️ Admin user already exists.");
            }

            if (userRepository.findByUsername(dagiEmail).isEmpty()) {
                User admin = new User();
                admin.setFirstName("Dagi");
                admin.setMiddleName("Dev");
                admin.setLastName("Front");
                admin.setPhoneNumber("+251943861833");
                admin.setRole(Role.FRAUD_ANALYST.name());
                admin.setUsername(dagiEmail);

                // Encrypt the password
                String rawPassword = "password"; // Set a strong default
                String encrypted = new BCryptPasswordEncoder().encode(rawPassword);
                admin.setEncryptedPassword(encrypted);

                userRepository.save(admin);
                System.out.println("ℹ️ Admin user created.");
            } else {
                System.out.println("ℹ️ Admin user already exists.");
            }





        };
    }
}
