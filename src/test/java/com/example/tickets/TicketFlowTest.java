package com.example.tickets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository tickets;

    @MockitoBean
    private AiClient aiClient;

    @Test
    void ticketCommentCreatesTicket() throws Exception {
        aiReplies(
            new TicketAnalysis(
                true,
                "Login fails",
                Category.BUG,
                Priority.HIGH,
                "Cannot log in."
            )
        );

        postComment("I cannot log in");

        assertEquals(
            "Login fails",
            tickets.findAll().getLast().title()
        );
    }

    @Test
    void praiseCreatesNoTicket() throws Exception {
        aiReplies(
            new TicketAnalysis(
                false,
                null,
                null,
                null,
                null
            )
        );

        postComment("Love it");

        assertEquals(0, tickets.findAll().size());
    }


    // The AI says "ticket" but leaves out fields, so nothing should be saved.
    @Test
    void incompleteAnalysisCreatesNoTicket() throws Exception {
        aiReplies(
            new TicketAnalysis(
                true,
                "Login fails",
                null,
                null,
                null
            )
        );

        postComment("I cannot log in");

        assertEquals(0, tickets.findAll().size());
    }

    // Sets the fake AI's answer for later calls; the text sent to it is ignored.
    private void aiReplies(TicketAnalysis analysis) {
        when(aiClient
            .analyze(anyString()))
            .thenReturn(Optional.of(analysis)
        );
    }

    private void postComment(String text) throws Exception {
        mockMvc.perform(
            post("/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\": \"" + text + "\"}")
        ).andExpect(status().isCreated());
    }
}