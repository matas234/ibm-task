package com.example.tickets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseActions;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

class HuggingFaceClientTest {

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server =
            MockRestServiceServer.bindTo(builder).build();
    private final AiClient client = new HuggingFaceClient(
        builder,
        new JsonMapper(),
        "http://hf.test",
        "token",
        "model"
    );

    @Test
    void readsTicketFromReply() {
        modelReplies(
            """
            {"isTicket": true, "title": "T", "category": "bug",
                "priority": "low", "summary": "S"}
            """
        );

        TicketAnalysis analysis = client.analyze("broken").orElseThrow();

        assertEquals(Category.BUG, analysis.category());
    }

    @Test
    void unknownCategoryGivesNoAnalysis() {
        modelReplies("{\"isTicket\": true, \"category\": \"nonsense\"}");

        assertTrue(client.analyze("broken").isEmpty());
    }

    @Test
    void plainTextGivesNoAnalysis() {
        modelReplies("Sure, happy to help!");

        assertTrue(client.analyze("broken").isEmpty());
    }

    @Test
    void serverErrorGivesNoAnalysis() {
        expectCall().andRespond(withServerError());

        assertTrue(client.analyze("broken").isEmpty());
    }

    // Fakes Hugging Face's HTTP reply, with `content` as the model's answer.
    private void modelReplies(String content) {
        String body = new JsonMapper().writeValueAsString(content);
        String json = "{\"choices\": [{\"message\": {\"content\": " + body + "}}]}";
        expectCall().andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }

    private ResponseActions expectCall() {
        return server.expect(requestTo("http://hf.test/chat/completions"));
    }
}