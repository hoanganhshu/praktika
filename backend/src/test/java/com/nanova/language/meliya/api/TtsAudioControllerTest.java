package com.nanova.language.meliya.api;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import com.nanova.language.meliya.tts.GoogleCloudTtsService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TtsAudioControllerTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final GoogleCloudTtsService googleTts = mock(GoogleCloudTtsService.class);
    private final TtsAudioController controller = new TtsAudioController(jdbc, googleTts);

    @Test
    void resolvesAvatarToInternalVoiceBeforeCreatingCacheRequest() {
        when(jdbc.queryForObject(anyString(), eq(String.class), eq("meliya-guide"))).thenReturn("internal-voice-01");
        when(jdbc.queryForMap(anyString(), org.mockito.ArgumentMatchers.any(Object[].class)))
                .thenReturn(Map.of("cache_key", "a".repeat(64), "status", "PENDING"));
        when(jdbc.queryForObject(anyString(), eq(String.class),
                eq("你好！"), eq("cmn-CN"), eq("internal-voice-01"), eq(0.9), eq("friendly")))
                .thenReturn("PENDING");

        Map<String, Object> response = controller.request(
                new TtsAudioController.TtsRequest("你好！", "cmn-CN", "meliya-guide", 0.9, "friendly")
        );

        assertEquals("PENDING", response.get("status"));
    }

    @Test
    void rejectsMissingAvatarKeyBeforeDatabaseWork() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.request(new TtsAudioController.TtsRequest("你好！", "cmn-CN", "", 1.0, null)));
        assertEquals(400, error.getStatusCode().value());
    }
}
