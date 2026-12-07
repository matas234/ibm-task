package com.example.tickets;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class HuggingFaceClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(HuggingFaceClient.class);

    private static final String INSTRUCTIONS = """
            You triage user comments for a software product.
            A comment is a ticket if it reports a problem or asks for a change or help.
            Praise and small talk are not tickets.
            Reply with only a JSON object with these fields:
            "isTicket": true or false
            "title": short title
            "category": one of bug, feature, billing, account, other
            "priority": one of low, medium, high
            "summary": one or two sentences
            If isTicket is false, set the other fields to null.
            """;

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final String token;
    private final String model;

    public HuggingFaceClient(
            RestClient.Builder builder,
            JsonMapper jsonMapper,
            @Value("${huggingface.url}") String url,
            @Value("${huggingface.token}") String token,
            @Value("${huggingface.model}") String model) {
        this.restClient = builder.baseUrl(url).build();
        this.jsonMapper = jsonMapper;
        this.token = token;
        this.model = model;
    }

    @Override
    public Optional<TicketAnalysis> analyze(String comment) {
        if (token.isBlank()) {
            log.warn("No Hugging Face token set, skipping analysis");
            return Optional.empty();
        }
        try {
            return Optional.of(parse(askModel(comment)));
        } catch (RestClientException | JacksonException e) {
            log.warn("Could not analyze comment: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String askModel(String comment) {
        var request = Map.of(
                "model", model,
                "messages", List.of(
                        new Message("system", INSTRUCTIONS),
                        new Message("user", comment)));
        ChatResponse response = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + token)
                .body(request)
                .retrieve()
                .body(ChatResponse.class);
        return firstReply(response);
    }

    private String firstReply(ChatResponse response) {
        if (response == null || response.choices() == null
                || response.choices().isEmpty()) {
            throw new RestClientException("Empty reply from model");
        }
        String content = response.choices().getFirst().message().content();
        if (content == null) {
            throw new RestClientException("Reply has no content");
        }
        return content;
    }
    
    // The reply's "content" is itself JSON, sometimes with extra text around it
    private TicketAnalysis parse(String reply) {
        int start = reply.indexOf('{');
        int end = reply.lastIndexOf('}');
        if (start < 0 || end < start) {
            throw new RestClientException("Reply is not JSON");
        }
        String json = reply.substring(start, end + 1);
        return jsonMapper.readValue(json, TicketAnalysis.class);
    }
    
    // Request:
    // {
    //   "model": "...",
    //   "messages": [
    //     {
    //       "role": "...",
    //       "content": "..."
    //     }
    //   ]
    // }
    private record Message(String role, String content) {
    }

    // Reply:
    // {
    //   "choices": [
    //     {
    //       "message": {
    //         "content": "..."
    //       }
    //     }
    //   ]
    // }
    private record Choice(Message message) {
    }

    private record ChatResponse(List<Choice> choices) {
    }
}