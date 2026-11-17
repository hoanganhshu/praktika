package com.nanova.language.meliya.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.MalformedURLException;

/** Local/read-only browser for the data that has been imported into PostgreSQL. */
@RestController
@RequestMapping("/api/v1/data")
public class ImportedDataBrowserController {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final Path mediaRoot;
    private final boolean allowExternalSourceAudio;

    public ImportedDataBrowserController(JdbcTemplate jdbc, ObjectMapper mapper,
                                         @org.springframework.beans.factory.annotation.Value("${meliya.media.root:}") String configuredMediaRoot,
                                         @org.springframework.beans.factory.annotation.Value("${meliya.media.allow-external-source-audio:false}") boolean allowExternalSourceAudio) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.mediaRoot = configuredMediaRoot == null || configuredMediaRoot.isBlank()
                ? null : Path.of(configuredMediaRoot).toAbsolutePath().normalize();
        this.allowExternalSourceAudio = allowExternalSourceAudio;
    }

    @GetMapping("/curriculum-tree")
    public List<Map<String, Object>> curriculumTree() {
        List<Map<String, Object>> courses = new ArrayList<>();
        for (Map<String, Object> courseRow : jdbc.queryForList("""
                SELECT id, language_code, caption, description, display_order, home_screen_type, is_default
                FROM curricula ORDER BY display_order, caption
                """)) {
            Map<String, Object> course = normalized(courseRow);
            List<Map<String, Object>> categories = new ArrayList<>();
            for (Map<String, Object> categoryRow : jdbc.queryForList("""
                    SELECT id, display_order, name, description FROM curriculum_categories
                    WHERE curriculum_id=CAST(? AS uuid) ORDER BY display_order
                    """, courseRow.get("id").toString())) {
                Map<String, Object> category = normalized(categoryRow);
                List<Map<String, Object>> units = new ArrayList<>();
                for (Map<String, Object> unitRow : jdbc.queryForList("""
                        SELECT id, display_order, name, subtitle, description, unit_type, emoji, expected_lesson_count
                        FROM curriculum_units WHERE category_id=CAST(? AS uuid) ORDER BY display_order
                        """, categoryRow.get("id").toString())) {
                    Map<String, Object> unit = normalized(unitRow);
                    unit.put("activities", activitiesForUnit(unitRow.get("id").toString()));
                    units.add(unit);
                }
                category.put("units", units);
                categories.add(category);
            }
            course.put("categories", categories);
            courses.add(course);
        }
        return courses;
    }

    @GetMapping("/activities/{activityId}")
    public Map<String, Object> activity(@PathVariable String activityId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT a.id, a.activity_id AS source_activity_id, a.display_order, a.caption, a.subtitle,
                       a.level_code, a.lesson_type, a.curriculum_type, a.thumbnail_url, a.image_url,
                       a.is_replayable, a.content_status, c.activity_type, c.content_version,
                       c.content, c.source_type, c.source_reference, c.updated_at
                FROM curriculum_activities a
                LEFT JOIN activity_contents c ON c.activity_id=a.id
                WHERE a.id=CAST(? AS uuid)
                """, activityId);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found");

        Map<String, Object> result = normalized(rows.get(0));
        result.put("materials", jdbc.queryForList("""
                SELECT material_id, material_type, word_count, header, source_status
                FROM activity_material_references WHERE activity_id=CAST(? AS uuid) ORDER BY material_type, material_id
                """, activityId).stream().map(this::normalized).toList());
        return result;
    }

    @GetMapping("/dictionary/words")
    public Map<String, Object> words(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        int safePage = Math.max(0, page);
        int safeSize = clamp(size, 1, 100);
        String pattern = "%" + query.trim() + "%";
        Long total = jdbc.queryForObject("""
                SELECT count(*) FROM dictionary_words
                WHERE word ILIKE ? OR pinyin ILIKE ? OR meaning_text ILIKE ?
                """, Long.class, pattern, pattern, pattern);
        List<Map<String, Object>> items = jdbc.queryForList("""
                SELECT id, word, pinyin, phonetic, word_kind, topic, word_rank, meaning_text, source_audio_id
                FROM dictionary_words
                WHERE word ILIKE ? OR pinyin ILIKE ? OR meaning_text ILIKE ?
                ORDER BY word_rank NULLS LAST, id LIMIT ? OFFSET ?
                """, pattern, pattern, pattern, safeSize, safePage * safeSize)
                .stream().map(this::normalized).toList();
        return Map.of("query", query, "page", safePage, "size", safeSize,
                "total", total == null ? 0L : total, "items", items);
    }

    /**
     * External-source audio is deliberately disabled by default. A local research environment may
     * opt in explicitly after rights review; production should use Meliya-owned generated audio.
     */
    @GetMapping("/dictionary/words/{wordId}/audio")
    public ResponseEntity<Resource> pronunciationAudio(
            @PathVariable long wordId,
            @RequestParam(defaultValue = "0") int voice) {
        if (voice < 0 || voice > 1 || mediaRoot == null || !allowExternalSourceAudio) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pronunciation audio is unavailable");
        }
        List<Integer> candidates = voice == 0 ? List.of(0) : List.of(voice, 0);
        for (int candidateVoice : candidates) {
            List<String> paths = jdbc.queryForList("""
                    SELECT local_relative_path FROM dictionary_audio_assets
                    WHERE dictionary_word_id=? AND voice_variant=? AND availability='LOCAL_AVAILABLE'
                    """, String.class, wordId, candidateVoice);
            if (paths.isEmpty()) continue;
            Path file = mediaRoot.resolve(paths.get(0)).normalize();
            if (!file.startsWith(mediaRoot) || Files.notExists(file) || !Files.isRegularFile(file)) continue;
            try {
                return ResponseEntity.ok()
                        .header("X-Meliya-Audio-Variant", String.valueOf(candidateVoice))
                        .contentType(MediaType.valueOf("audio/mpeg"))
                        .body(new UrlResource(file.toUri()));
            } catch (MalformedURLException ignored) {
                // Try the safe default voice before returning a controlled 404.
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pronunciation audio is unavailable");
    }

    @GetMapping("/grammar-points")
    public List<Map<String, Object>> grammarPoints(@RequestParam(defaultValue = "50") int size) {
        int safeSize = clamp(size, 1, 100);
        return jdbc.queryForList("""
                SELECT id, title, level_code, use_for, keywords, contents, examples
                FROM grammar_points ORDER BY id LIMIT ?
                """, safeSize).stream().map(this::normalized).toList();
    }

    @GetMapping("/hsk/levels/{level}")
    public Map<String, Object> hskLevel(
            @PathVariable int level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {
        if (level < 1 || level > 7) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "HSK level must be between 1 and 7 (7 means HSK 7-9)");
        }
        int safePage = Math.max(0, page);
        int safeSize = clamp(size, 1, 100);
        Long total = jdbc.queryForObject("""
                SELECT count(DISTINCT m.dictionary_word_id)
                FROM dictionary_hsk_level_mappings m
                WHERE m.hsk_standard='HSK_3_0' AND m.hsk_level=?
                """, Long.class, level);
        List<Map<String, Object>> items = jdbc.queryForList("""
                SELECT DISTINCT ON (w.id) w.id, w.word, w.pinyin, w.meaning_text,
                       e.traditional, e.frequency_rank, e.part_of_speech
                FROM dictionary_hsk_level_mappings m
                JOIN dictionary_words w ON w.id=m.dictionary_word_id
                JOIN hsk_vocabulary_entries e ON e.simplified=m.source_entry
                WHERE m.hsk_standard='HSK_3_0' AND m.hsk_level=?
                ORDER BY w.id, e.frequency_rank NULLS LAST
                LIMIT ? OFFSET ?
                """, level, safeSize, safePage * safeSize).stream().map(this::normalized).toList();
        return Map.of("hskStandard", "HSK_3_0", "hskLevel", level, "page", safePage,
                "size", safeSize, "total", total == null ? 0L : total, "items", items);
    }

    private List<Map<String, Object>> activitiesForUnit(String unitId) {
        return jdbc.queryForList("""
                SELECT a.id, uca.display_order AS unit_display_order, a.caption, a.subtitle, a.lesson_type,
                       a.content_status, c.activity_type, c.content_version
                FROM curriculum_unit_activities uca
                JOIN curriculum_activities a ON a.id=uca.activity_id
                LEFT JOIN activity_contents c ON c.activity_id=a.id
                WHERE uca.unit_id=CAST(? AS uuid)
                ORDER BY uca.display_order
                """, unitId).stream().map(this::normalized).toList();
    }

    private Map<String, Object> normalized(Map<String, Object> input) {
        Map<String, Object> output = new LinkedHashMap<>();
        input.forEach((key, value) -> output.put(key, normalizedValue(value)));
        return output;
    }

    private Object normalizedValue(Object value) {
        // The PostgreSQL driver is intentionally runtime-only. JdbcTemplate returns its
        // JSONB wrapper here, so use its stable textual representation without coupling
        // this controller to the driver's compile-time class.
        if (value != null && "org.postgresql.util.PGobject".equals(value.getClass().getName())) {
            try {
                JsonNode node = mapper.readTree(value.toString());
                return node;
            } catch (java.io.IOException exception) {
                throw new IllegalStateException("Invalid JSONB returned from database", exception);
            }
        }
        return value;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
