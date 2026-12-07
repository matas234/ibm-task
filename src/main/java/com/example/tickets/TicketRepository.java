package com.example.tickets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {

    private final JdbcClient jdbc;

    public TicketRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(long commentId, TicketAnalysis analysis) {
        jdbc.sql("""
                INSERT INTO tickets (comment_id, title, category, priority, summary)
                VALUES (:commentId, :title, :category, :priority, :summary)
                """)
                .param("commentId", commentId)
                .param("title", analysis.title())
                .param("category", analysis.category().name())
                .param("priority", analysis.priority().name())
                .param("summary", analysis.summary())
                .update();
    }

    public List<Ticket> findAll() {
        return jdbc.sql("SELECT * FROM tickets ORDER BY id")
                .query(this::toTicket)
                .list();
    }

    public Optional<Ticket> findById(long id) {
        return jdbc.sql("SELECT * FROM tickets WHERE id = :id")
                .param("id", id)
                .query(this::toTicket)
                .optional();
    }

    private Ticket toTicket(ResultSet row, int rowNumber) throws SQLException {
        return new Ticket(
                row.getLong("id"),
                row.getLong("comment_id"),
                row.getString("title"),
                Category.valueOf(row.getString("category")),
                Priority.valueOf(row.getString("priority")),
                row.getString("summary"));
    }
}