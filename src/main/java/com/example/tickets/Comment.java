package com.example.tickets;

import java.time.Instant;

public record Comment(long id, String text, Instant createdAt) {
}
