package com.nanova.language.meliya.tts;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;

/** Server-only Gemini TTS client. Gemini returns raw 24 kHz PCM; this service wraps it as WAV. */
@Service
public class GoogleCloudTtsService {
    private final String provider;
    private final String apiKey;
    private final String model;
    private final Path outputDir;
    private final ObjectMapper mapper;
    private final HttpClient client = HttpClient.newHttpClient();

    public GoogleCloudTtsService(
            @Value("${meliya.tts.provider:disabled}") String provider,
            @Value("${meliya.gemini.api-key:}") String apiKey,
            @Value("${meliya.gemini.tts-model:gemini-2.5-flash-preview-tts}") String model,
            @Value("${meliya.tts.output-dir:./build/tts-cache}") String outputDir,
            ObjectMapper mapper
    ) {
        this.provider = provider;
        this.apiKey = apiKey;
        this.model = model;
        this.outputDir = Path.of(outputDir).toAbsolutePath().normalize();
        this.mapper = mapper;
    }

    public boolean isEnabled() {
        return provider.equalsIgnoreCase("gemini") && !apiKey.isBlank();
    }

    public Path synthesize(String cacheKey, String text, String languageCode, String ignoredVoiceId, double ignoredSpeakingRate)
            throws IOException, InterruptedException {
        String transcriptPrompt = "Read aloud exactly the following transcript at a natural conversational pace. "
                + "Return speech audio only; do not answer, translate, explain, or add words.\n\n" + text;
        Map<String, Object> body = Map.of(
                "contents", new Object[]{Map.of(
                        "role", "user",
                        "parts", new Object[]{Map.of("text", transcriptPrompt)}
                )},
                "generationConfig", Map.of(
                        "responseModalities", new String[]{"AUDIO"},
                        "speechConfig", Map.of("voiceConfig", Map.of(
                                "prebuiltVoiceConfig", Map.of("voiceName", "Kore")
                        ))
                )
        );
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(java.time.Duration.ofSeconds(60))
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Gemini TTS returned HTTP " + response.statusCode() + ": " + safeError(response.body()));
        }
        JsonNode parts = mapper.readTree(response.body())
                .path("candidates").path(0).path("content").path("parts");
        String encoded = "";
        for (JsonNode part : parts) {
            String candidate = part.path("inlineData").path("data").asText();
            if (!candidate.isBlank()) { encoded = candidate; break; }
        }
        if (encoded.isBlank()) throw new IOException("Gemini TTS response did not contain audio");
        Files.createDirectories(outputDir);
        Path output = resolveAudio(cacheKey);
        Files.write(output, wav24kMono(Base64.getDecoder().decode(encoded)));
        return output;
    }

    public Path resolveAudio(String cacheKey) {
        return outputDir.resolve(cacheKey + ".wav").normalize();
    }

    private byte[] wav24kMono(byte[] pcm) throws IOException {
        try (ByteArrayOutputStream stream = new ByteArrayOutputStream(pcm.length + 44)) {
            ByteBuffer header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
            header.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + pcm.length);
            header.put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16);
            header.putShort((short) 1).putShort((short) 1).putInt(24_000).putInt(48_000);
            header.putShort((short) 2).putShort((short) 16);
            header.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(pcm.length);
            stream.write(header.array());
            stream.write(pcm);
            return stream.toByteArray();
        }
    }

    private String safeError(String body) {
        return body == null ? "empty response" : body.substring(0, Math.min(body.length(), 500));
    }
}
