package com.nanova.language.meliya.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** A small server-owned practice discovery surface derived from authored learning content. */
@RestController
@RequestMapping("/api/v1/practice")
public class PracticeDashboardController {
    private final JdbcTemplate jdbc;

    public PracticeDashboardController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        List<Map<String, Object>> topics = jdbc.queryForList("""
                SELECT c.id::text AS id, c.title, c.description AS category,
                       COUNT(l.id)::int AS lesson_count
                FROM learning_categories c
                JOIN learning_units u ON u.category_id=c.id
                JOIN learning_lessons l ON l.unit_id=u.id AND l.publish_status='PUBLISHED'
                GROUP BY c.id, c.title, c.description, c.display_order
                ORDER BY c.display_order
                """).stream().map(row -> Map.<String, Object>of(
                        "id", row.get("id"),
                        "title", row.get("title"),
                        "category", row.get("category"),
                        "tutorName", "Leo",
                        "tutorAvatarUrl", "",
                        "lessonCount", row.get("lesson_count"),
                        "accentTag", "Mandarin"
                )).toList();
        List<Map<String, Object>> scenarios = jdbc.queryForList("""
                SELECT id::text AS id, title, estimated_minutes
                FROM learning_lessons WHERE publish_status='PUBLISHED'
                ORDER BY display_order LIMIT 6
                """).stream().map(row -> Map.<String, Object>of(
                        "id", row.get("id"),
                        "title", row.get("title"),
                        "durationText", row.get("estimated_minutes") + " min",
                        "level", "HSK 1",
                        "iconEmoji", "💬"
                )).toList();
        return Map.of(
                "modalities", List.of(
                        Map.of("id", "conversation", "title", "Conversation", "subtitle", "Practise a real Chinese dialogue", "iconEmoji", "💬"),
                        Map.of("id", "speaking", "title", "Pronunciation", "subtitle", "Repeat concise model sentences", "iconEmoji", "🎙️"),
                        Map.of("id", "vocabulary", "title", "Vocabulary", "subtitle", "Review words from completed lessons", "iconEmoji", "🗂️")
                ),
                "scenarios", scenarios,
                "topics", topics
        );
    }
}
