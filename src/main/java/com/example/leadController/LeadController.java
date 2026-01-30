package com.example.leadController;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.customerRepository.CustomerRepository;
import com.example.entity.Customer;
import com.example.entity.EmailService;
import com.example.entity.Lead;
import com.example.entity.LeadDTO;
import com.example.entity.User;
import com.example.leadRepository.LeadRepository; // ✅ FIXED
import com.example.userRepository.UserRepository;

@RestController
@RequestMapping("/api/leads")
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*")
public class LeadController {

    @Autowired
    private LeadRepository leadRepo;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private EmailService emailService;

    // ================= CREATE LEAD =================
    @PostMapping("/{customerId}")
    public LeadDTO createLead(
            @PathVariable Long customerId,
            @RequestBody Lead lead,
            Authentication auth) {

        if (auth == null || auth.getName() == null) {
            throw new RuntimeException("Unauthorized");
        }

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // ✅ SAFE SECURITY CHECK
        if ("ROLE_USER".equals(user.getRole())) {
            if (customer.getUser() != null &&
                !customer.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Access denied");
            }
        }

        if (lead.getStatus() == null || lead.getStatus().isBlank()) {
            lead.setStatus("NEW");
        }

        lead.setCustomer(customer);
        Lead saved = leadRepo.save(lead);

        emailService.sendCustomerInfoMail(
                customer.getEmail(),
                customer.getName(),
                "Your appointment is scheduled on " +
                        saved.getAppointmentDate() +
                        (saved.getAppointmentTime() != null
                                ? " at " + saved.getAppointmentTime()
                                : "")
        );

        return mapToDTO(saved);
    }

    // ================= GET LEAD BY CUSTOMER (USED BY REACT) =================
    @GetMapping("/customer/{customerId}")
    public LeadDTO getLeadByCustomer(
            @PathVariable Long customerId,
            Authentication auth) {

        if (auth == null || auth.getName() == null) {
            throw new RuntimeException("Unauthorized");
        }

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // ✅ SAME SAFE SECURITY
        if ("ROLE_USER".equals(user.getRole())) {
            if (customer.getUser() != null &&
                !customer.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Access denied");
            }
        }

        Lead lead = leadRepo.findByCustomer(customer).orElse(null);
        return lead != null ? mapToDTO(lead) : null;
    }

    // ================= ADMIN: ALL LEADS =================
    @GetMapping
    public List<LeadDTO> getAllLeads(Authentication auth) {

        if (auth == null || auth.getName() == null) {
            throw new RuntimeException("Unauthorized");
        }

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"ROLE_ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Access denied");
        }

        return leadRepo.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= ENTITY → DTO =================
    private LeadDTO mapToDTO(Lead lead) {

        LeadDTO dto = new LeadDTO();
        dto.setId(lead.getId());
        dto.setStatus(lead.getStatus());
        dto.setAppointmentDate(lead.getAppointmentDate());
        dto.setAppointmentTime(lead.getAppointmentTime());
        dto.setDescription(lead.getDescription());

        Customer customer = lead.getCustomer();
        if (customer != null) {
            dto.setName(customer.getName());
            dto.setEmail(customer.getEmail());
            dto.setPhone(customer.getPhone());
            dto.setCompany(customer.getCompany());
        }

        return dto;
    }
}
