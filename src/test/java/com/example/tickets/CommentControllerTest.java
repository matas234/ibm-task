package com.example.tickets;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getReturnsSavedComments() throws Exception {
        postComment("Login is broken").andExpect(status().isCreated());
        postComment("Add dark mode").andExpect(status().isCreated());

        mockMvc.perform(get("/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].text")
                        .value(hasItems("Login is broken", "Add dark mode")));
    }

    @Test
    void blankCommentIsRejected() throws Exception {
        postComment("  ").andExpect(status().isBadRequest());
    }

    @Test
    void commentAtMaxSizeIsAccepted() throws Exception {
        postComment("a".repeat(2000)).andExpect(status().isCreated());
    }

    @Test
    void commentOverMaxSizeIsRejected() throws Exception {
        postComment("a".repeat(2001)).andExpect(status().isBadRequest());
    }

    private ResultActions postComment(String text) throws Exception {
        String json = "{\"text\": \"" + text + "\"}";
        return mockMvc.perform(post("/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}