package com.example.tickets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CommentRepository comments;

    @Autowired
    private TicketRepository tickets;

    @Test
    void savedTicketCanBeFetchedById() throws Exception {
        Comment comment = comments.save("I cannot log in", Instant.now());
        tickets.save(
            comment.id(), 
            new TicketAnalysis(
                true,
                "Login fails",
                Category.BUG,
                Priority.HIGH,
                "Cannot log in."
            )
        );
        long ticketId = tickets.findAll().getLast().id();

        mockMvc.perform(get("/tickets/" + ticketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commentId").value(comment.id()))
                .andExpect(jsonPath("$.title")    .value("Login fails"))
                .andExpect(jsonPath("$.category") .value("bug"))
                .andExpect(jsonPath("$.priority") .value("high"))
                .andExpect(jsonPath("$.summary")  .value("Cannot log in."));
    }

    @Test
    void missingTicketReturnsNotFound() throws Exception {
        mockMvc.perform(get("/tickets/999999"))
                .andExpect(status().isNotFound());
    }
}