package com.example.tickets;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private final CommentRepository repository;

    public CommentService(CommentRepository repository) {
        this.repository = repository;
    }

    public Comment create(String text) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        return repository.save(text, now);
    }

    public List<Comment> list() {
        return repository.findAll();
    }
}