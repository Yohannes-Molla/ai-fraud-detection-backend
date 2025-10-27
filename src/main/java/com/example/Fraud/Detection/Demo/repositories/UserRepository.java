package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
