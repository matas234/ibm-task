package com.example.tickets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;

@JdbcTest
@Import(CommentRepository.class)
class CommentRepositoryTest {

    @Autowired
    private CommentRepository repository;

    @Test
    void savedCommentCanBeReadBack() {
        Instant createdAt = Instant.parse("2026-12-08T10:15:30.123456Z");

        Comment saved = repository.save("It's broken", createdAt);

        assertEquals(List.of(saved), repository.findAll());
    }
}