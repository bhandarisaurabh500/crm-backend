package com.example.feedbackController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.entity.Customer;
import com.example.entity.Feedback;
import com.example.entity.User;
import com.example.feedbackService.FeedbackService;
import com.example.customerRepository.CustomerRepository;
import com.example.userRepository.UserRepository;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "http://localhost:3000")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private CustomerRepository customerRepo;

    // ================= CREATE FEEDBACK =================
    @PostMapping("/{customerId}")
    public Feedback createFeedback(
            @PathVariable Long customerId,
            @RequestBody Feedback feedback,
            Authentication auth) {

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        feedback.setUser(user);
        feedback.setCustomer(customer);

        return feedbackService.createFeedback(feedback, customerId);
    }

    // ================= GET ALL FEEDBACK (ADMIN ONLY) =================
    @GetMapping
    public List<Feedback> getAllFeedback(Authentication auth) {

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!"ROLE_ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Access denied");
        }

        return feedbackService.getAllFeedback();
    }
}
