package com.nanova.language.meliya.api;

import com.nanova.language.meliya.tts.GoogleCloudTtsService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Provider-neutral TTS cache boundary. A worker can later claim PENDING rows and call Google Cloud TTS
 * with credentials held on the server; the Android client never sends provider credentials.
 */
@RestController
@RequestMapping("/api/v1/tts")
public class TtsAudioController {
    private final JdbcTemplate jdbc;
    private final GoogleCloudTtsService googleTts;

    public TtsAudioController(JdbcTemplate jdbc, GoogleCloudTtsService googleTts) {
        this.jdbc = jdbc;
        this.googleTts = googleTts;
    }

    @PostMapping("/requests")
    public Map<String, Object> request(@RequestBody TtsRequest body) {
        String text = required(body.text(), "text");
        String languageCode = required(body.languageCode(), "languageCode");
        String avatarKey = required(body.avatarKey(), "avatarKey");
        String voiceId;
        try {
            voiceId = jdbc.queryForObject(
                    "SELECT tts_voice_id FROM avatar_voice_profiles WHERE avatar_key=? AND is_active=true",
                    String.class, avatarKey
            );
        } catch (org.springframework.dao.EmptyResultDataAccessException ignored) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active avatar not found");
        }
        if (voiceId == null || voiceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active avatar not found");
        }
        if (text.length() > 1_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "text must be at most 1000 characters");
        }
        double speakingRate = body.speakingRate() == null ? 1.0 : body.speakingRate();
        if (speakingRate < 0.25 || speakingRate > 4.0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "speakingRate must be between 0.25 and 4.0");
        }
        String emotion = body.emotion() == null || body.emotion().isBlank() ? "" : body.emotion().trim();
        String textHash = sha256(text);
        String cacheKey = sha256(textHash + "|" + languageCode + "|" + voiceId + "|" + speakingRate + "|" + emotion);

        jdbc.update(
                "INSERT INTO tts_audio_cache(cache_key, text_hash, language_code, voice_id, speaking_rate, emotion, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'PENDING') " +
                        "ON CONFLICT (text_hash, language_code, voice_id, speaking_rate, emotion) DO NOTHING",
                cacheKey, textHash, languageCode, voiceId, speakingRate, emotion
        );

        String currentStatus = jdbc.queryForObject(
                "SELECT status FROM tts_audio_cache WHERE text_hash=? AND language_code=? AND voice_id=? AND speaking_rate=? AND emotion=?",
                String.class, textHash, languageCode, voiceId, speakingRate, emotion
        );
        // A READY database row is not sufficient: containers can be replaced.
        // Regenerate when the durable audio object is absent.
        if ("READY".equals(currentStatus) && !Files.isRegularFile(googleTts.resolveAudio(cacheKey))) {
            jdbc.update(
                    "UPDATE tts_audio_cache SET status='PENDING', storage_url=NULL, error_message=NULL, updated_at=now() WHERE cache_key=?",
                    cacheKey
            );
            currentStatus = "PENDING";
        }
        if ("FAILED".equals(currentStatus)) {
            jdbc.update(
                    "UPDATE tts_audio_cache SET status='PENDING', storage_url=NULL, error_message=NULL, updated_at=now() WHERE cache_key=?",
                    cacheKey
            );
            currentStatus = "PENDING";
        }
        if ("PENDING".equals(currentStatus) && googleTts.isEnabled()) {
            try {
                googleTts.synthesize(cacheKey, text, languageCode, voiceId, speakingRate);
                jdbc.update(
                        "UPDATE tts_audio_cache SET status='READY', storage_url=?, error_message=NULL, updated_at=now() WHERE cache_key=?",
                        "/api/v1/tts/audio/" + cacheKey, cacheKey
                );
            } catch (Exception error) {
                String message = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
                jdbc.update(
                        "UPDATE tts_audio_cache SET status='FAILED', error_message=?, updated_at=now() WHERE cache_key=?",
                        message.substring(0, Math.min(message.length(), 1000)), cacheKey
                );
            }
        }

        Map<String, Object> row = jdbc.queryForMap(
                "SELECT cache_key, status, storage_url, error_message FROM tts_audio_cache " +
                        "WHERE text_hash=? AND language_code=? AND voice_id=? AND speaking_rate=? " +
                        "AND emotion = ?",
                textHash, languageCode, voiceId, speakingRate, emotion
        );
        return new LinkedHashMap<>(row);
    }

    @GetMapping(value = "/audio/{cacheKey}", produces = "audio/wav")
    public ResponseEntity<Resource> audio(@PathVariable String cacheKey) {
        if (!cacheKey.matches("[a-f0-9]{64}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cacheKey must be a SHA-256 key");
        }
        Path audio = googleTts.resolveAudio(cacheKey);
        if (!Files.isRegularFile(audio)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "TTS audio not found");
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("audio/wav"))
                .body(new FileSystemResource(audio));
    }

    @GetMapping("/requests/{cacheKey}")
    public Map<String, Object> status(@PathVariable String cacheKey) {
        if (!cacheKey.matches("[a-f0-9]{64}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cacheKey must be a SHA-256 key");
        }
        try {
            return new LinkedHashMap<>(jdbc.queryForMap(
                    "SELECT cache_key, status, storage_url, error_message FROM tts_audio_cache WHERE cache_key=?", cacheKey
            ));
        } catch (org.springframework.dao.EmptyResultDataAccessException ignored) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "TTS request not found");
        }
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return value.trim();
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public record TtsRequest(String text, String languageCode, String avatarKey, Double speakingRate, String emotion) {}
}
