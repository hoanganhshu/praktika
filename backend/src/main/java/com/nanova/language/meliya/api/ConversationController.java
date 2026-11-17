package com.nanova.language.meliya.api;

import com.nanova.language.meliya.conversation.GeminiConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/conversation")
public class ConversationController {
    private final GeminiConversationService gemini;

    public ConversationController(GeminiConversationService gemini) { this.gemini = gemini; }

    @PostMapping("/messages")
    public Map<String, String> message(@RequestBody ConversationRequest request) {
        String text = required(request.text(), "text", 1_000);
        String prompt = required(request.systemPrompt(), "systemPrompt", 12_000);
        try {
            return Map.of("text", gemini.reply(text, prompt));
        } catch (IllegalStateException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, error.getMessage());
        } catch (Exception error) {
            String detail = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to generate Leo's reply: " + detail);
        }
    }

    private String required(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is too long");
        return trimmed;
    }

    public record ConversationRequest(String text, String systemPrompt) {}
}
