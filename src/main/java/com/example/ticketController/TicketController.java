package com.example.ticketController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.customerRepository.CustomerRepository;
import com.example.entity.Customer;
import com.example.entity.Ticket;
import com.example.entity.TicketDTO;
import com.example.entity.User;
import com.example.ticketRepository.TicketRepository;
import com.example.userRepository.UserRepository;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "http://localhost:3000")
public class TicketController {

    @Autowired
    private TicketRepository ticketRepo;

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private UserRepository userRepo;

    // ================= CREATE TICKET =================
    @PostMapping("/{customerId}")
    public TicketDTO createTicket(
            @PathVariable Long customerId,
            @RequestBody Ticket ticket,
            Authentication auth) {

        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (ticket.getTitle() == null || ticket.getTitle().isBlank()) {
            ticket.setTitle("General Issue");
        }

        ticket.setCustomer(customer);
        ticket.setUser(user);
        ticket.setStatus("OPEN");

        Ticket saved = ticketRepo.save(ticket);
        return mapToDTO(saved);
    }

    // ================= GET TICKETS =================
    @GetMapping
    public List<TicketDTO> getTickets(Authentication auth) {

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Ticket> tickets =
                "ROLE_ADMIN".equals(user.getRole())
                        ? ticketRepo.findAll()
                        : ticketRepo.findByUser(user);

        return tickets.stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ================= CLOSE TICKET =================
    @PutMapping("/{id}/close")
    public Ticket closeTicket(@PathVariable Long id,
                              Authentication auth) {

        Ticket ticket = ticketRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        User user = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("ROLE_USER".equals(user.getRole())) {
            if (ticket.getUser() == null ||
                !ticket.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Access denied");
            }
        }

        ticket.setStatus("CLOSED");
        return ticketRepo.save(ticket);
    }

    // ================= DTO MAPPER =================
    private TicketDTO mapToDTO(Ticket ticket) {

        TicketDTO dto = new TicketDTO();
        dto.setId(ticket.getId());
        dto.setSubject(ticket.getTitle());
        dto.setDescription(ticket.getDescription());
        dto.setStatus(ticket.getStatus());

        if (ticket.getCustomer() != null) {
            dto.setCustomerName(ticket.getCustomer().getName());
        }

        return dto;
    }
}
