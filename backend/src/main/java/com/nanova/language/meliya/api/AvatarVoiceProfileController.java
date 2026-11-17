package com.nanova.language.meliya.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Public metadata only; provider configuration and secrets remain server-side. */
@RestController
@RequestMapping("/api/v1/avatars")
public class AvatarVoiceProfileController {
    private final JdbcTemplate jdbc;

    public AvatarVoiceProfileController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<Map<String, Object>> activeProfiles() {
        return jdbc.queryForList("""
                SELECT avatar_key, display_name, learning_language_code, speaking_rate,
                       prompt_style, system_prompt, lipsync_model_key,
                       idle_video_key, preview_cache_key
                FROM avatar_voice_profiles WHERE is_active=true ORDER BY avatar_key
                """).stream().<Map<String, Object>>map(row -> new LinkedHashMap<>(row)).toList();
    }
}
