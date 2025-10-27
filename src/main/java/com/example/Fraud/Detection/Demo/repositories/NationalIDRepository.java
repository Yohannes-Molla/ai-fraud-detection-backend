package com.example.Fraud.Detection.Demo.repositories;


import com.example.Fraud.Detection.Demo.model.NationalID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NationalIDRepository extends JpaRepository<NationalID, Long> {
}
