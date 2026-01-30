package com.example.leadRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Customer;
import com.example.entity.Lead;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    Lead findTopByCustomerIdOrderByIdDesc(Long customerId);

    void deleteByCustomer(Customer customer);
    
    Optional<Lead> findByCustomer(Customer customer);
    
}
