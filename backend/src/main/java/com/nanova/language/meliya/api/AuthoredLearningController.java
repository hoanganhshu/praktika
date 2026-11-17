package com.nanova.language.meliya.api;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read API for Meliya-authored learning content, independent of reference/imported curricula. */
@RestController
@RequestMapping("/api/v1/learning")
public class AuthoredLearningController {
    private static final String COURSE_COLUMNS =
            "id, learning_language_code, native_language_code, hsk_band, title, description, display_order, is_published";

    private final JdbcTemplate jdbc;

    public AuthoredLearningController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses() {
        // Draft curricula are editorial material, not navigable mobile content.
        return jdbc.queryForList("SELECT " + COURSE_COLUMNS + " FROM learning_courses WHERE is_published=true ORDER BY display_order")
                .stream()
                .map(this::copy)
                .toList();
    }

    @GetMapping("/courses/{courseId}/tree")
    public Map<String, Object> tree(@PathVariable String courseId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT " + COURSE_COLUMNS + " FROM learning_courses WHERE id = CAST(? AS uuid) AND is_published=true",
                courseId
        );
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning course not found");
        }

        Map<String, Object> course = copy(rows.get(0));
        List<Map<String, Object>> categories = jdbc.queryForList(
                "SELECT id, slug, title, description, display_order FROM learning_categories " +
                        "WHERE course_id = CAST(? AS uuid) ORDER BY display_order",
                courseId
        ).stream().map(category -> {
            Map<String, Object> node = copy(category);
            node.put("units", units(category.get("id").toString()));
            return node;
        }).toList();
        course.put("categories", categories);
        return course;
    }

    @GetMapping("/lessons/{lessonId}")
    public Map<String, Object> lesson(@PathVariable String lessonId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id, slug, title, subtitle, learning_objective, estimated_minutes, award_xp, display_order, publish_status " +
                "FROM learning_lessons WHERE id = CAST(? AS uuid) AND publish_status='PUBLISHED'",
                lessonId
        );
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found");
        }

        Map<String, Object> lesson = copy(rows.get(0));
        lesson.put("vocabulary", childRows(
                "SELECT dictionary_word_id, simplified, pinyin, vietnamese_meaning, example_zh, example_pinyin, example_vi, display_order, is_core " +
                        "FROM lesson_vocabulary WHERE lesson_id = CAST(? AS uuid) ORDER BY display_order",
                lessonId
        ));
        lesson.put("sentences", childRows(
                "SELECT id, chinese_text, pinyin, vietnamese_text, display_order, audio_cache_key " +
                        "FROM lesson_sentences WHERE lesson_id = CAST(? AS uuid) ORDER BY display_order",
                lessonId
        ));
        lesson.put("grammar", childRows(
                "SELECT id, title, explanation_vi, pattern, display_order FROM lesson_grammar_items " +
                        "WHERE lesson_id = CAST(? AS uuid) ORDER BY display_order",
                lessonId
        ));
        lesson.put("activities", childRows(
                "SELECT id, activity_type, instruction_vi, content, display_order, xp_award, pass_score " +
                        "FROM lesson_activities WHERE lesson_id = CAST(? AS uuid) ORDER BY display_order",
                lessonId
        ));
        lesson.put("dialogue", childRows(
                "SELECT id, scene_key, speaker_key, chinese_text, pinyin, vietnamese_text, learner_turn, expected_intents, " +
                        "display_order, audio_cache_key FROM lesson_dialogue_lines WHERE lesson_id = CAST(? AS uuid) " +
                        "ORDER BY scene_key, display_order",
                lessonId
        ));
        return lesson;
    }

    private List<Map<String, Object>> units(String categoryId) {
        return jdbc.queryForList(
                "SELECT id, slug, title, learning_objective, display_order, required_xp FROM learning_units " +
                        "WHERE category_id = CAST(? AS uuid) ORDER BY display_order",
                categoryId
        ).stream().map(unit -> {
            Map<String, Object> node = copy(unit);
            node.put("lessons", childRows(
                    "SELECT id, slug, title, subtitle, learning_objective, estimated_minutes, award_xp, display_order, publish_status " +
                            "FROM learning_lessons WHERE unit_id = CAST(? AS uuid) AND publish_status='PUBLISHED' ORDER BY display_order",
                    unit.get("id").toString()
            ));
            return node;
        }).toList();
    }

    private List<Map<String, Object>> childRows(String query, String parentId) {
        return jdbc.queryForList(query, parentId).stream().map(this::copy).toList();
    }

    private Map<String, Object> copy(Map<String, Object> row) {
        return new LinkedHashMap<>(row);
    }
}
