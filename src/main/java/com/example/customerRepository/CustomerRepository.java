package com.example.customerRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Customer;
import com.example.entity.User;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByUser(User user);

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByIdAndUser(Long id, User user);
    
    

}
