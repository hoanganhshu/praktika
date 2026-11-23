package com.nanova.language.meliya.conversation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class GeminiConversationService {
    private final String apiKey;
    private final String model;
    private final ObjectMapper mapper;
    private final HttpClient client = HttpClient.newHttpClient();

    public GeminiConversationService(
            @Value("${meliya.gemini.api-key:}") String apiKey,
            @Value("${meliya.gemini.chat-model:gemini-flash-lite-latest}") String model,
            ObjectMapper mapper
    ) {
        this.apiKey = apiKey;
        this.model = model;
        this.mapper = mapper;
    }

    public String reply(String learnerText, String systemPrompt) throws IOException, InterruptedException {
        if (apiKey.isBlank()) throw new IllegalStateException("Gemini API key is not configured on the server");
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", new Object[]{Map.of("text", systemPrompt)}),
                "contents", new Object[]{Map.of("role", "user", "parts", new Object[]{Map.of("text", learnerText)})},
                "generationConfig", Map.of("temperature", 0.45, "maxOutputTokens", 180)
        );
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(java.time.Duration.ofSeconds(60))
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) throw new IOException("Gemini returned HTTP " + response.statusCode());
        JsonNode parts = mapper.readTree(response.body()).path("candidates").path(0).path("content").path("parts");
        StringBuilder reply = new StringBuilder();
        for (JsonNode part : parts) reply.append(part.path("text").asText());
        if (reply.toString().isBlank()) throw new IOException("Gemini returned no conversation text");
        return reply.toString().trim();
    }
}
