package com.nanova.language.meliya.api;

import com.nanova.language.meliya.conversation.GeminiConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    private final GeminiConversationService gemini;

    @Autowired
    public AuthoredLearningController(JdbcTemplate jdbc, GeminiConversationService gemini) {
        this.jdbc = jdbc;
        this.gemini = gemini;
    }

    /** Compatibility constructor for read-only controller tests. */
    public AuthoredLearningController(JdbcTemplate jdbc) {
        this(jdbc, null);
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

    /**
     * Mobile entry roadmap: one curated node per learning topic, rather than
     * rendering every vocabulary/grammar/reading activity as an app-home node.
     */
    @GetMapping("/courses/{courseId}/roadmap")
    public Map<String, Object> roadmap(@PathVariable String courseId) {
        List<Map<String, Object>> courses = jdbc.queryForList(
                "SELECT " + COURSE_COLUMNS + " FROM learning_courses WHERE id=CAST(? AS uuid) AND is_published=true",
                courseId);
        if (courses.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning course not found");
        }
        Map<String, Object> course = copy(courses.get(0));
        List<Map<String, Object>> nodes = jdbc.queryForList("""
                SELECT n.id, n.node_key AS slug, n.title, n.description, n.icon_url, n.cover_image_url,
                       n.lesson_count, n.estimated_minutes, n.display_order,
                       (SELECT COUNT(*) FROM learning_roadmap_node_scenes s WHERE s.roadmap_node_id=n.id) AS scene_count,
                       (SELECT COUNT(*) FROM learning_roadmap_node_vocabulary v WHERE v.roadmap_node_id=n.id) AS new_word_count
                FROM learning_roadmap_nodes n WHERE n.course_id=CAST(? AS uuid) ORDER BY n.display_order
                """, courseId).stream().map(this::copy).toList();
        if (nodes.isEmpty()) nodes = jdbc.queryForList("""
                SELECT c.id, c.slug, c.title, c.description, c.display_order,
                       COUNT(l.id) FILTER (WHERE l.publish_status='PUBLISHED') AS lesson_count,
                       COALESCE(SUM(l.estimated_minutes) FILTER (WHERE l.publish_status='PUBLISHED'), 0) AS estimated_minutes
                FROM learning_categories c
                LEFT JOIN learning_units u ON u.category_id=c.id
                LEFT JOIN learning_lessons l ON l.unit_id=u.id
                WHERE c.course_id=CAST(? AS uuid)
                GROUP BY c.id, c.slug, c.title, c.description, c.display_order
                ORDER BY c.display_order
                """, courseId).stream().map(this::copy).toList();
        for (int index = 0; index < nodes.size(); index++) {
            nodes.get(index).put("status", index == 0 ? "AVAILABLE" : "LOCKED");
        }
        course.put("nodes", nodes);
        return course;
    }

    /** Detail for the scene-based speaking screen opened from one roadmap node. */
    @GetMapping("/roadmap/nodes/{nodeId}")
    public Map<String, Object> roadmapNode(@PathVariable String nodeId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT n.id, n.node_key AS slug, n.title, n.description, n.icon_url, n.cover_image_url,
                       n.lesson_count, n.estimated_minutes, n.display_order
                FROM learning_roadmap_nodes n
                JOIN learning_courses c ON c.id=n.course_id
                WHERE n.id=CAST(? AS uuid) AND c.is_published=true
                """, nodeId);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Roadmap node not found");
        Map<String, Object> node = copy(rows.get(0));
        node.put("scenes", jdbc.queryForList("""
                SELECT id, image_url, image_description, interaction_goal, tutor_opening,
                       tutor_opening_translation, actions, display_order
                FROM learning_roadmap_node_scenes WHERE roadmap_node_id=CAST(? AS uuid) ORDER BY display_order
                """, nodeId).stream().map(this::copy).toList());
        node.put("vocabulary", jdbc.queryForList("""
                SELECT d.id AS word_id, d.word, d.pinyin, d.meaning_text AS meaning, v.display_order, v.is_core
                FROM learning_roadmap_node_vocabulary v
                JOIN dictionary_words d ON d.id=v.dictionary_word_id
                WHERE v.roadmap_node_id=CAST(? AS uuid) ORDER BY v.display_order
                """, nodeId).stream().map(this::copy).toList());
        return node;
    }

    /** Dictionary entry point: an HSK parent deck with its authored child decks. */
    @GetMapping("/vocabulary/decks/{deckKey}")
    public Map<String, Object> vocabularyDeck(@PathVariable String deckKey) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT id, parent_id, course_id, roadmap_node_id, deck_key, title, description, hsk_band, display_order
                FROM vocabulary_decks WHERE deck_key=? ORDER BY display_order LIMIT 1
                """, deckKey);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vocabulary deck not found");
        Map<String, Object> deck = copy(rows.get(0));
        String deckId = deck.get("id").toString();
        deck.put("children", jdbc.queryForList("""
                SELECT d.id, d.deck_key, d.title, d.description, d.roadmap_node_id, d.display_order,
                       COUNT(w.dictionary_word_id) AS word_count
                FROM vocabulary_decks d LEFT JOIN vocabulary_deck_words w ON w.deck_id=d.id
                WHERE d.parent_id=CAST(? AS uuid)
                GROUP BY d.id, d.deck_key, d.title, d.description, d.roadmap_node_id, d.display_order
                ORDER BY d.display_order
                """, deckId).stream().map(this::copy).toList());
        deck.put("vocabulary", jdbc.queryForList("""
                SELECT w.id AS word_id, w.word, w.pinyin, w.meaning_text AS meaning, dw.display_order
                FROM vocabulary_deck_words dw JOIN dictionary_words w ON w.id=dw.dictionary_word_id
                WHERE dw.deck_id=CAST(? AS uuid) ORDER BY dw.display_order
                """, deckId).stream().map(this::copy).toList());
        return deck;
    }

    /** Server-owned tutor prompt: the client cannot replace scene vocabulary or system rules. */
    @PostMapping("/roadmap/nodes/{nodeId}/conversation")
    public Map<String, String> sceneConversation(
            @PathVariable String nodeId,
            @RequestBody(required = false) SceneConversationRequest request) {
        if (gemini == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Conversation provider is unavailable");
        Map<String, Object> node = roadmapNode(nodeId);
        List<Map<String, Object>> scenes = castRows(node.get("scenes"));
        if (scenes.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "This node has no published scene yet");
        int sceneIndex = request == null || request.sceneIndex() == null ? 0 : request.sceneIndex();
        if (sceneIndex < 0 || sceneIndex >= scenes.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sceneIndex");
        Map<String, Object> scene = scenes.get(sceneIndex);
        List<Map<String, Object>> vocabulary = castRows(node.get("vocabulary"));
        String learnerText = request == null || request.text() == null || request.text().isBlank()
                ? "Begin the scene. Greet the learner first." : request.text().trim();
        if (learnerText.length() > 1000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "text is too long");
        String words = vocabulary.stream().map(word -> word.get("word") + " (" + word.get("pinyin") + ", " + word.get("meaning") + ")")
                .collect(java.util.stream.Collectors.joining("; "));
        String prompt = "You are a warm Mandarin tutor leading a speaking scene. "
                + "Level: beginner Chinese. Scene: " + scene.get("image_description") + ". "
                + "Goal: " + scene.get("interaction_goal") + ". "
                + "Visible actions: " + scene.get("actions") + ". "
                + "Target vocabulary: " + words + ". "
                + "Use two or three target words naturally when appropriate. Speak concise Chinese, then one short Vietnamese support line. "
                + "If the learner has not spoken, begin exactly from this intent: " + scene.get("tutor_opening") + ". "
                + "Return only words the avatar says aloud; no markdown, labels, or stage directions.";
        try {
            return Map.of("text", gemini.reply(learnerText, prompt));
        } catch (IllegalStateException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, error.getMessage());
        } catch (Exception error) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to generate scene reply");
        }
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

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> castRows(Object value) {
        return value instanceof List<?> rows ? (List<Map<String, Object>>) (List<?>) rows : List.of();
    }

    public record SceneConversationRequest(String text, Integer sceneIndex) {}
}
