package com.example.ticketService;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.example.customerRepository.CustomerRepository;
import com.example.entity.Customer;
import com.example.entity.Ticket;
import com.example.ticketRepository.TicketRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository = null;
    private final CustomerRepository customerRepository = null;

    public Ticket createTicket(Ticket ticket, Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        ticket.setCustomer(customer);
        ticket.setStatus("OPEN");

        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public void closeTicket(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow();
        ticket.setStatus("CLOSED");
        ticketRepository.save(ticket);
    }
}
