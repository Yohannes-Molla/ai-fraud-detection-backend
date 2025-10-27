package com.example.Fraud.Detection.Demo.repositories;

import com.example.Fraud.Detection.Demo.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findCustomerByPhoneNumber(String phoneNumber);
    @Query("""
        SELECT c FROM CUSTOMER c 
        WHERE (:firstName IS NULL AND LOWER(c.firstName) LIKE LOWER(CONCAT('%', :firstName, '%')))
          AND (:lastName IS NULL AND LOWER(c.lastName) LIKE LOWER(CONCAT('%', :lastName, '%')))
          AND (:gender IS NULL AND LOWER(c.gender) = LOWER(:gender))
        """)
    List<Customer> findSimilarCustomers(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("gender") String gender
    );

    Optional<Customer> findCustomerByTIN(String tin);
    Optional<Customer> findCustomerByNID(String nid);
}
