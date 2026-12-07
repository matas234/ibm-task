package com.example.tickets;

public record Ticket(
        long id,
        long commentId,
        String title,
        Category category,
        Priority priority,
        String summary) {
}