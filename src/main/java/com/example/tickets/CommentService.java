package com.example.tickets;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private final CommentRepository comments;
    private final TicketRepository tickets;
    private final AiClient aiClient;

    public CommentService(
        CommentRepository comments,
        TicketRepository tickets,
        AiClient aiClient
    ) {
        this.comments = comments;
        this.tickets = tickets;
        this.aiClient = aiClient;
    }

    public Comment create(String text) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Comment comment = comments.save(text, now);
        aiClient.analyze(text)
                .filter(analysis 
                    -> analysis.isTicket() 
                    && analysis.isComplete()
                )
                .ifPresent(analysis 
                    -> tickets.save(comment.id(), analysis)
                );
        return comment;
    }

    public List<Comment> list() {
        return comments.findAll();
    }
}