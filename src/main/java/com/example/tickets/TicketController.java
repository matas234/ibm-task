package com.example.tickets;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketRepository repository;

    public TicketController(TicketRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Ticket> list() {
        return repository.findAll();
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<Ticket> get(@PathVariable long ticketId) {
        return ResponseEntity.of(repository.findById(ticketId));
    }
}