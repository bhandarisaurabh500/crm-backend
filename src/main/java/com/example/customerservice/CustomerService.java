package com.example.customerservice;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.customerRepository.CustomerRepository;
import com.example.entity.Customer;
import com.example.entity.User;
import com.example.userRepository.UserRepository;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private UserRepository userRepo;

    // ✅ CREATE CUSTOMER (Logged-in User)
    public Customer createCustomer(Customer customer, String username) {

        User user = userRepo.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        customer.setUser(user);
        return customerRepo.save(customer);
    }

    // ✅ GET ALL CUSTOMERS OF LOGGED USER
    public List<Customer> getCustomersByUsername(String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return customerRepo.findByUser(user);
    }

    // ✅ GET SINGLE CUSTOMER
    public Optional<Customer> getCustomerForUser(Long id, String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return customerRepo.findByIdAndUser(id, user);
    }

    // ✅ UPDATE CUSTOMER
    public Customer updateCustomerForUser(
            Long id, Customer details, String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepo.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Not allowed"));

        customer.setName(details.getName());
        customer.setEmail(details.getEmail());
        customer.setPhone(details.getPhone());
        customer.setCompany(details.getCompany());

        return customerRepo.save(customer);
    }

    // ✅ DELETE CUSTOMER
    public void deleteCustomerForUser(Long id, String username) {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepo.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Not allowed"));

        customerRepo.delete(customer);
    }
}
