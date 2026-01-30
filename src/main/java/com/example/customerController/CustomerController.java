package com.example.customerController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.customerRepository.CustomerRepository;
import com.example.entity.Customer;
import com.example.entity.User;
import com.example.leadRepository.LeadRepository;
import com.example.userRepository.UserRepository;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private LeadRepository leadRepo;

    // ================= CREATE =================
    @PostMapping
    public Customer saveCustomer(@RequestBody Customer customer, Authentication auth) {
        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        customer.setUser(user);
        return customerRepo.save(customer);
    }

    // ================= GET ALL =================
    @GetMapping
    public List<Customer> getCustomers(Authentication auth) {
        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return "ROLE_ADMIN".equals(user.getRole())
                ? customerRepo.findAll()
                : customerRepo.findByUser(user);
    }

    // ================= GET BY ID (VIEW) =================
    @GetMapping("/{id}")
    public Customer getCustomer(@PathVariable Long id, Authentication auth) {

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return "ROLE_ADMIN".equals(user.getRole())
                ? customerRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Customer not found"))
                : customerRepo.findByIdAndUser(id, user)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable Long id, Authentication auth) {

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer =
                "ROLE_ADMIN".equals(user.getRole())
                        ? customerRepo.findById(id).orElseThrow()
                        : customerRepo.findByIdAndUser(id, user).orElseThrow();

        leadRepo.deleteByCustomer(customer);
        customerRepo.delete(customer);
    }
 // ================= UPDATE CUSTOMER =================
    @PutMapping("/{id}")
    public Customer updateCustomer(
            @PathVariable Long id,
            @RequestBody Customer updatedCustomer,
            Authentication auth) {

        if (auth == null || auth.getName() == null) {
            throw new RuntimeException("Unauthorized");
        }

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer;

        // 👑 ADMIN can edit anyone
        if ("ROLE_ADMIN".equals(user.getRole())) {
            customer = customerRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
        }
        // 👤 USER can edit only own customer
        else {
            customer = customerRepo.findByIdAndUser(id, user)
                    .orElseThrow(() -> new RuntimeException("Access denied"));
        }

        // ✅ UPDATE FIELDS
        customer.setName(updatedCustomer.getName());
        customer.setEmail(updatedCustomer.getEmail());
        customer.setPhone(updatedCustomer.getPhone());
        customer.setCompany(updatedCustomer.getCompany());

        return customerRepo.save(customer);
    }

}
	