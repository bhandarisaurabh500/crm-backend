package com.example.feedbackRepository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.entity.Customer;
import com.example.entity.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByCustomer(Customer customer);
}
