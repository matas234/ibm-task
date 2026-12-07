package com.example.tickets;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository

public class CommentRepository {

    private final JdbcClient jdbc;

    public CommentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Comment save(String text, Instant createdAt) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO comments (text, created_at) VALUES (:text, :createdAt)")
                .param("text", text)
                .param("createdAt", createdAt.atOffset(ZoneOffset.UTC))
                .update(keys, "id");
        long id = keys.getKey().longValue();
        return new Comment(id, text, createdAt);
    }

    public List<Comment> findAll() {
        return jdbc.sql("SELECT id, text, created_at FROM comments ORDER BY id")
                .query((row, rowNumber) -> new Comment(
                        row.getLong("id"),
                        row.getString("text"),
                        row.getObject("created_at", OffsetDateTime.class).toInstant()))
                .list();
    }
}