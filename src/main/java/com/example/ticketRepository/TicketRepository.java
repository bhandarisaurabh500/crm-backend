package com.example.ticketRepository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.Ticket;
import com.example.entity.User;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByUser(User user);

    List<Ticket> findByStatus(String status);
}

