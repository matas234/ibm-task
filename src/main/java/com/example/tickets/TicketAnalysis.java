package com.example.tickets;

public record TicketAnalysis(
        boolean isTicket,
        String title,
        Category category,
        Priority priority,
        String summary) {

    public boolean isComplete() {
        return hasText(title) 
             && hasText(summary)
             && category != null 
             && priority != null;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}