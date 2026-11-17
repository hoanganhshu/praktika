package com.nanova.language.meliya.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;

@Service
public class LearningDataImporter {
    private static final int BATCH_SIZE = 1_000;

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public LearningDataImporter(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public Map<String, Long> importAll(Path root) throws IOException {
        validateRoot(root);
        Map<String, Long> counts = new LinkedHashMap<>();
        importCourseMap(root.resolve("course_map"), counts);
        Path json = root.resolve("hanzii_dictionary").resolve("jsonl_gz");
        counts.put("dictionary_words", importGzip(json.resolve("cnvi.jsonl.gz"), WORD_SQL, this::wordArgs));
        counts.put("dictionary_word_details", importGzip(json.resolve("cnvi_json.jsonl.gz"), DETAIL_SQL, this::detailArgs));
        counts.put("dictionary_reverse_entries", importGzip(json.resolve("e_cnvi.jsonl.gz"), REVERSE_SQL, this::reverseArgs));
        counts.put("grammar_points", importGzip(json.resolve("grammar.jsonl.gz"), GRAMMAR_SQL, this::grammarArgs));
        counts.put("chinese_characters", importGzip(json.resolve("svg.jsonl.gz"), CHARACTER_SQL, this::characterArgs));
        counts.put("han_viet_readings", importGzip(json.resolve("hanviet.jsonl.gz"), HAN_VIET_SQL, this::hanVietArgs));
        counts.put("zhuyin_readings", importGzip(json.resolve("zhuyin.jsonl.gz"), ZHUYIN_SQL, this::zhuyinArgs));
        counts.put("dictionary_audio_assets", importDictionaryAudioAssets(root));
        return counts;
    }

    /**
     * Builds a manifest only. Audio bytes remain outside PostgreSQL so they can later be
     * served from local storage in development or an object/CDN store in production.
     * The source download uses dictionary word IDs as filenames; source_audio_id is not
     * a reliable filename key.
     */
    private long importDictionaryAudioAssets(Path root) throws IOException {
        Path audioRoot = root.resolve("hanzii_dictionary").resolve("audio").resolve("cnvi");
        if (Files.notExists(audioRoot)) return 0;

        Set<Long> dictionaryIds = new HashSet<>();
        jdbc.query("SELECT id FROM dictionary_words",
                (org.springframework.jdbc.core.RowCallbackHandler) resultSet -> dictionaryIds.add(resultSet.getLong("id")));
        List<Object[]> batch = new ArrayList<>(BATCH_SIZE);
        long imported = 0;
        for (int variant = 0; variant <= 1; variant++) {
            Path voiceDirectory = audioRoot.resolve(Integer.toString(variant));
            if (Files.notExists(voiceDirectory)) continue;
            try (var files = Files.list(voiceDirectory)) {
                for (Path file : files.filter(Files::isRegularFile).toList()) {
                    String name = file.getFileName().toString();
                    if (!name.endsWith(".mp3")) continue;
                    Long dictionaryId;
                    try {
                        dictionaryId = Long.valueOf(name.substring(0, name.length() - 4));
                    } catch (NumberFormatException ignored) {
                        continue;
                    }
                    if (!dictionaryIds.contains(dictionaryId)) continue;
                    String relativePath = "hanzii_dictionary/audio/cnvi/" + variant + "/" + name;
                    String source = "{\"source\":\"hanzii_dictionary_local\",\"filenameKey\":\"dictionary_word_id\"}";
                    batch.add(new Object[]{dictionaryId, variant, relativePath, Files.size(file), source});
                    if (batch.size() == BATCH_SIZE) {
                        jdbc.batchUpdate(AUDIO_ASSET_SQL, batch);
                        imported += batch.size();
                        batch.clear();
                    }
                }
            }
        }
        if (!batch.isEmpty()) {
            jdbc.batchUpdate(AUDIO_ASSET_SQL, batch);
            imported += batch.size();
        }
        return imported;
    }

    public Map<String, Long> importPraktikaCurriculum(Path root) throws IOException {
        Path manifestFile = root.resolve("manifest.json");
        Path courseFile = root.resolve("course.json");
        Path planFile = root.resolve("study_plan.json");
        List<Path> required = List.of(manifestFile, courseFile, planFile, root.resolve("units"), root.resolve("lessons"));
        required.stream().filter(Files::notExists).findFirst().ifPresent(path -> {
            throw new IllegalArgumentException("Missing Praktika curriculum source: " + path);
        });

        Map<String, Long> counts = new LinkedHashMap<>();
        JsonNode course = mapper.readTree(courseFile.toFile()).path("body");
        JsonNode plan = mapper.readTree(planFile.toFile()).path("body");
        String courseId = text(course, "id");
        jdbc.update(CURRICULUM_SQL, courseId, "praktika_export", text(course, "lang"), text(course, "caption"),
                value(course, "description"), course.path("displayOrder").asInt(), text(course, "homeScreenType"),
                value(course, "thumbnailLink"), course.path("isDefault").asBoolean(), course.toString());

        Map<String, JsonNode> lessonById = new LinkedHashMap<>();
        try (var paths = Files.list(root.resolve("lessons"))) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                JsonNode lesson = mapper.readTree(path.toFile()).path("body");
                lessonById.put(text(lesson, "id"), lesson);
            }
        }

        long categories = 0, units = 0, lessonRelations = 0;
        for (JsonNode category : plan.path("categories")) {
            String categoryId = text(category, "id");
            jdbc.update(CATEGORY_SQL, categoryId, courseId, category.path("displayOrder").asInt(), text(category, "name"),
                    value(category, "description"), category.toString());
            categories++;
            for (JsonNode unit : category.path("units")) {
                String unitId = text(unit, "id");
                jdbc.update(UNIT_SQL, unitId, categoryId, unit.path("displayOrder").asInt(), text(unit, "name"),
                        value(unit, "subtitle"), value(unit, "description"), value(unit, "type"), value(unit, "emoji"),
                        unit.path("numLessons").asInt(), unit.toString());
                units++;
                Path unitFile = root.resolve("units").resolve(unitId + ".json");
                JsonNode unitResponse = mapper.readTree(unitFile.toFile()).path("body");
                int unitLessonOrder = 0;
                for (JsonNode unitLesson : unitResponse.path("data")) {
                    String lessonId = text(unitLesson, "id");
                    JsonNode lesson = lessonById.getOrDefault(lessonId, unitLesson);
                    jdbc.update(CURRICULUM_LESSON_SQL, lessonId, nullableLong(lesson, "activityId"),
                            lesson.path("displayOrder").asInt(), text(lesson, "caption"), value(lesson, "subtitle"),
                            value(lesson, "level"), value(lesson, "lessonType"), value(lesson, "activityUnitCurriculumType"),
                            value(lesson, "thumbnailLink"), value(lesson, "imageLink"), lesson.path("isReplayable").asBoolean(),
                            contentStatus(lesson), lesson.toString());
                    jdbc.update(ACTIVITY_CONTENT_SQL, lessonId, contentStatus(lesson));
                    for (JsonNode material : lesson.path("materials")) {
                        jdbc.update(ACTIVITY_MATERIAL_SQL, lessonId, text(material, "materialId"),
                                text(material, "materialType"), nullableInt(material, "numberOfWords"),
                                value(material, "header"), value(material, "status"), material.toString());
                    }
                    jdbc.update(UNIT_LESSON_SQL, unitId, lessonId, ++unitLessonOrder);
                    lessonRelations++;
                }
            }
        }

        JsonNode assetList = mapper.readTree(root.resolve("assets.json").toFile());
        long assets = 0;
        for (JsonNode asset : assetList) {
            jdbc.update(ASSET_SQL, text(asset, "url"), value(asset, "file"), extension(value(asset, "file")),
                    text(asset, "status"), asset.toString());
            assets++;
        }
        counts.put("curricula", 1L);
        counts.put("curriculum_categories", categories);
        counts.put("curriculum_units", units);
        counts.put("curriculum_lessons", (long) lessonById.size());
        counts.put("curriculum_unit_lesson_relations", lessonRelations);
        counts.put("activity_contents", (long) lessonById.size());
        counts.put("activity_material_references", lessonById.values().stream()
                .mapToLong(lesson -> lesson.path("materials").size()).sum());
        counts.put("curriculum_assets", assets);
        return counts;
    }

    /**
     * Imports only activity bodies that were actually returned by the source export.
     * Files with a non-2xx status are deliberately kept out of {@code content}; their
     * activity remains MISSING so a future first-party authoring/import process can fill it.
     */
    public Map<String, Long> importPraktikaActivityContents(Path root) throws IOException {
        if (Files.notExists(root) || !Files.isDirectory(root)) {
            throw new IllegalArgumentException("Missing Praktika activity-content source: " + root);
        }

        long scanned = 0;
        long imported = 0;
        long skipped = 0;
        try (var paths = Files.list(root)) {
            for (Path path : paths.filter(file -> Files.isRegularFile(file)
                    && file.getFileName().toString().endsWith(".json")) .toList()) {
                JsonNode record = mapper.readTree(path.toFile());
                if (record.get("lessonId") == null) continue; // failures.json / manifest.json
                scanned++;
                if (record.path("status").asInt() != 200 || record.path("body").isMissingNode()) {
                    skipped++;
                    continue;
                }

                String activityId = text(record, "lessonId");
                JsonNode body = record.path("body");
                jdbc.update(ACTIVITY_CONTENT_BODY_SQL, activityId, text(record, "activityType"),
                        contentAvailability(body), body.toString(), path.getFileName().toString());
                imported++;
            }
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("activity_content_records_scanned", scanned);
        counts.put("activity_content_bodies_imported", imported);
        counts.put("activity_content_non_success_skipped", skipped);
        return counts;
    }

    /** Imports HSK metadata and only exact simplified-word links to the local dictionary. */
    public Map<String, Long> importHskVocabulary(Path root) throws IOException {
        Path source = root.resolve("complete.json");
        if (Files.notExists(source)) {
            throw new IllegalArgumentException("Missing HSK vocabulary source: " + source);
        }

        Map<String, List<Long>> dictionaryIdsByWord = new LinkedHashMap<>();
        jdbc.query("SELECT id, word FROM dictionary_words", resultSet -> {
            String word = resultSet.getString("word");
            dictionaryIdsByWord.computeIfAbsent(word, ignored -> new ArrayList<>()).add(resultSet.getLong("id"));
        });

        JsonNode entries = mapper.readTree(source.toFile());
        List<Object[]> vocabularyBatch = new ArrayList<>(BATCH_SIZE);
        List<Object[]> mappings = new ArrayList<>();
        Set<String> uniqueEntries = new HashSet<>();
        long matchedEntries = 0;

        jdbc.update("DELETE FROM dictionary_hsk_level_mappings WHERE hsk_standard='HSK_3_0'");
        for (JsonNode entry : entries) {
            String simplified = text(entry, "simplified");
            if (simplified.isBlank()) continue;
            JsonNode firstForm = entry.path("forms").isArray() && !entry.path("forms").isEmpty()
                    ? entry.path("forms").get(0) : mapper.createObjectNode();
            String pinyin = firstForm.path("transcriptions").path("pinyin").asText(null);
            vocabularyBatch.add(new Object[]{simplified, value(firstForm, "traditional"), pinyin,
                    value(entry, "radical"), nullableInt(entry, "frequency"), entry.path("pos").toString(),
                    entry.path("level").toString(), entry.toString()});
            uniqueEntries.add(simplified);

            boolean exactMatch = false;
            for (JsonNode levelNode : entry.path("level")) {
                Integer level = hsk3Level(levelNode.asText());
                if (level == null) continue;
                for (Long dictionaryId : dictionaryIdsByWord.getOrDefault(simplified, List.of())) {
                    mappings.add(new Object[]{dictionaryId, "HSK_3_0", level, simplified});
                    exactMatch = true;
                }
            }
            if (exactMatch) matchedEntries++;

            if (vocabularyBatch.size() == BATCH_SIZE) {
                jdbc.batchUpdate(HSK_ENTRY_SQL, vocabularyBatch);
                vocabularyBatch.clear();
            }
        }
        if (!vocabularyBatch.isEmpty()) jdbc.batchUpdate(HSK_ENTRY_SQL, vocabularyBatch);
        // The mapping table references hsk_vocabulary_entries. Insert all source entries
        // before any mapping batch so a foreign key never observes a half-flushed source batch.
        for (int from = 0; from < mappings.size(); from += BATCH_SIZE) {
            jdbc.batchUpdate(HSK_MAPPING_SQL, mappings.subList(from, Math.min(from + BATCH_SIZE, mappings.size())));
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        Long actualMappings = jdbc.queryForObject("""
                SELECT count(*) FROM dictionary_hsk_level_mappings WHERE hsk_standard='HSK_3_0'
                """, Long.class);
        counts.put("hsk_vocabulary_entries", (long) uniqueEntries.size());
        counts.put("hsk_3_0_dictionary_mappings", actualMappings == null ? 0L : actualMappings);
        counts.put("hsk_3_0_entries_matched_to_dictionary", matchedEntries);
        counts.put("hsk_3_0_entries_unmatched_to_dictionary", uniqueEntries.size() - matchedEntries);
        return counts;
    }

    private void validateRoot(Path root) {
        List<Path> required = List.of(
                root.resolve("course_map").resolve("level_01.json"),
                root.resolve("course_map").resolve("level_08.json"),
                root.resolve("hanzii_dictionary").resolve("jsonl_gz").resolve("cnvi.jsonl.gz"),
                root.resolve("hanzii_dictionary").resolve("jsonl_gz").resolve("svg.jsonl.gz")
        );
        required.stream().filter(Files::notExists).findFirst().ifPresent(path -> {
            throw new IllegalArgumentException("Missing required source file: " + path);
        });
    }

    private void importCourseMap(Path courseMap, Map<String, Long> counts) throws IOException {
        long lessons = 0;
        for (int level = 1; level <= 8; level++) {
            Path file = courseMap.resolve("level_%02d.json".formatted(level));
            JsonNode payload = mapper.readTree(file.toFile());
            JsonNode items = payload.path("items");
            jdbc.update(LEVEL_SQL, level, "Level " + level, level, items.size(), payload.toString());

            List<Object[]> batch = new ArrayList<>();
            for (JsonNode item : items) {
                batch.add(new Object[]{
                        item.path("id").asLong(), item.path("lid").asLong(), level,
                        item.path("num").asInt(), text(item, "location"), text(item, "title"),
                        text(item, "intro"), text(item, "itemType"), item.path("exp").asInt(),
                        text(item, "image"), item.toString()
                });
                lessons++;
            }
            jdbc.batchUpdate(LESSON_SQL, batch);
        }
        counts.put("course_levels", 8L);
        counts.put("lessons", lessons);
    }

    private long importGzip(Path file, String sql, Function<JsonNode, Object[]> mapping) throws IOException {
        long count = 0;
        List<Object[]> batch = new ArrayList<>(BATCH_SIZE);
        try (var input = new GZIPInputStream(Files.newInputStream(file));
             var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8), 128 * 1024)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                batch.add(mapping.apply(mapper.readTree(line)));
                count++;
                if (batch.size() == BATCH_SIZE) {
                    jdbc.batchUpdate(sql, batch);
                    batch.clear();
                }
            }
        }
        if (!batch.isEmpty()) jdbc.batchUpdate(sql, batch);
        return count;
    }

    private Object[] wordArgs(JsonNode n) {
        return new Object[]{number(n, "id"), text(n, "word"), text(n, "pinyin"), text(n, "phonetic"),
                value(n, "kind"), value(n, "topic"), value(n, "word_rank"), value(n, "status"),
                value(n, "audio_id"), value(n, "mean_text"), n.toString()};
    }

    private Object[] detailArgs(JsonNode n) {
        return new Object[]{number(n, "id"), value(n, "content"), value(n, "compound"), value(n, "measure"),
                value(n, "snym"), value(n, "compare"), value(n, "popularity"), n.toString()};
    }

    private Object[] reverseArgs(JsonNode n) {
        return new Object[]{number(n, "id"), value(n, "e"), value(n, "m"), value(n, "p_cn"),
                value(n, "p_vn"), value(n, "p"), value(n, "audio_id"), n.toString()};
    }

    private Object[] grammarArgs(JsonNode n) {
        return new Object[]{number(n, "id"), text(n, "title"), value(n, "level"), value(n, "use_for"),
                value(n, "keywords"), value(n, "contents"), value(n, "examples"), n.toString()};
    }

    private Object[] characterArgs(JsonNode n) {
        return new Object[]{number(n, "id"), text(n, "word"), value(n, "pinyin"), nullableInt(n, "count"),
                value(n, "strokes"), value(n, "medians"), value(n, "sets"), value(n, "cn_vi"),
                value(n, "glyph"), value(n, "strokes_tw"), nullableInt(n, "count_tw"), n.toString()};
    }

    private Object[] hanVietArgs(JsonNode n) {
        return new Object[]{text(n, "word"), value(n, "cn_vi"), n.toString()};
    }

    private Object[] zhuyinArgs(JsonNode n) {
        return new Object[]{number(n, "id"), text(n, "word"), value(n, "zhuyin"), n.toString()};
    }

    private Long number(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) throw new IllegalArgumentException("Missing numeric field " + field);
        return value.asLong();
    }

    private Integer nullableInt(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() || value.asText().isBlank() ? null : value.asInt();
    }

    private String text(JsonNode node, String field) {
        String result = value(node, field);
        return result == null ? "" : result;
    }

    private String value(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) return null;
        return value.isValueNode() ? value.asText() : value.toString();
    }

    private Long nullableLong(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asLong();
    }

    private String contentStatus(JsonNode lesson) {
        JsonNode material = lesson.get("contentMaterial");
        if (material == null || material.isNull()) return "MISSING";
        return text(material, "status").toUpperCase();
    }

    private String contentAvailability(JsonNode body) {
        return body.path("status").asText().equalsIgnoreCase("generated") ? "PARTIAL" : "AVAILABLE";
    }

    private Integer hsk3Level(String level) {
        if (!level.startsWith("new-")) return null;
        String value = level.substring("new-".length());
        return value.equals("7+") ? 7 : Integer.valueOf(value);
    }

    private String extension(String path) {
        if (path == null || !path.contains(".")) return null;
        return path.substring(path.lastIndexOf('.') + 1).toLowerCase();
    }

    private static final String LEVEL_SQL = """
            INSERT INTO reference_course_levels(id,title,position,lesson_count,source_payload)
            VALUES (?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET title=excluded.title,position=excluded.position,
            lesson_count=excluded.lesson_count,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String LESSON_SQL = """
            INSERT INTO reference_lessons(id,source_lid,level_id,position,location_code,title,introduction,item_type,
            experience_points,source_image,source_payload) VALUES (?,?,?,?,?,?,?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET source_lid=excluded.source_lid,level_id=excluded.level_id,
            position=excluded.position,location_code=excluded.location_code,title=excluded.title,
            introduction=excluded.introduction,item_type=excluded.item_type,
            experience_points=excluded.experience_points,source_image=excluded.source_image,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String WORD_SQL = """
            INSERT INTO dictionary_words(id,word,pinyin,phonetic,word_kind,topic,word_rank,source_status,
            source_audio_id,meaning_text,source_payload) VALUES (?,?,?,?,?,?,?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET word=excluded.word,pinyin=excluded.pinyin,phonetic=excluded.phonetic,
            word_kind=excluded.word_kind,topic=excluded.topic,word_rank=excluded.word_rank,
            source_status=excluded.source_status,source_audio_id=excluded.source_audio_id,
            meaning_text=excluded.meaning_text,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String DETAIL_SQL = """
            INSERT INTO dictionary_word_details(word_id,content,compounds,measure_words,synonyms,comparisons,
            popularity,source_payload) VALUES (?,?,?,?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(word_id) DO UPDATE SET content=excluded.content,compounds=excluded.compounds,
            measure_words=excluded.measure_words,synonyms=excluded.synonyms,comparisons=excluded.comparisons,
            popularity=excluded.popularity,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String REVERSE_SQL = """
            INSERT INTO dictionary_reverse_entries(id,search_text,meaning_text,pinyin_chinese,pinyin_vietnamese,
            pinyin,source_audio_id,source_payload) VALUES (?,?,?,?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET search_text=excluded.search_text,meaning_text=excluded.meaning_text,
            pinyin_chinese=excluded.pinyin_chinese,pinyin_vietnamese=excluded.pinyin_vietnamese,
            pinyin=excluded.pinyin,source_audio_id=excluded.source_audio_id,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String GRAMMAR_SQL = """
            INSERT INTO grammar_points(id,title,level_code,use_for,keywords,contents,examples,source_payload)
            VALUES (?,?,?,?,?,?,?,CAST(? AS jsonb)) ON CONFLICT(id) DO UPDATE SET title=excluded.title,
            level_code=excluded.level_code,use_for=excluded.use_for,keywords=excluded.keywords,
            contents=excluded.contents,examples=excluded.examples,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String CHARACTER_SQL = """
            INSERT INTO chinese_characters(id,character_text,pinyin,stroke_count,strokes,medians,character_sets,
            vietnamese_reading,glyph,traditional_strokes,traditional_stroke_count,source_payload)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,CAST(? AS jsonb)) ON CONFLICT(id) DO UPDATE SET
            character_text=excluded.character_text,pinyin=excluded.pinyin,stroke_count=excluded.stroke_count,
            strokes=excluded.strokes,medians=excluded.medians,character_sets=excluded.character_sets,
            vietnamese_reading=excluded.vietnamese_reading,glyph=excluded.glyph,
            traditional_strokes=excluded.traditional_strokes,
            traditional_stroke_count=excluded.traditional_stroke_count,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String HAN_VIET_SQL = """
            INSERT INTO han_viet_readings(word,reading,source_payload) VALUES (?,?,CAST(? AS jsonb))
            ON CONFLICT(word) DO UPDATE SET reading=excluded.reading,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String ZHUYIN_SQL = """
            INSERT INTO zhuyin_readings(id,word,zhuyin,source_payload) VALUES (?,?,?,CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET word=excluded.word,zhuyin=excluded.zhuyin,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String AUDIO_ASSET_SQL = """
            INSERT INTO dictionary_audio_assets(dictionary_word_id,voice_variant,local_relative_path,byte_size,source_payload)
            VALUES (?,?,?,?,CAST(? AS jsonb)) ON CONFLICT(dictionary_word_id,voice_variant) DO UPDATE SET
            local_relative_path=excluded.local_relative_path,byte_size=excluded.byte_size,
            availability='LOCAL_AVAILABLE',source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String CURRICULUM_SQL = """
            INSERT INTO curricula(id,source_system,language_code,caption,description,display_order,home_screen_type,
            thumbnail_url,is_default,source_payload) VALUES (CAST(? AS uuid), ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET source_system=excluded.source_system,language_code=excluded.language_code,
            caption=excluded.caption,description=excluded.description,display_order=excluded.display_order,
            home_screen_type=excluded.home_screen_type,thumbnail_url=excluded.thumbnail_url,is_default=excluded.is_default,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String CATEGORY_SQL = """
            INSERT INTO curriculum_categories(id,curriculum_id,display_order,name,description,source_payload)
            VALUES (CAST(? AS uuid),CAST(? AS uuid),?,?,?,CAST(? AS jsonb)) ON CONFLICT(id) DO UPDATE SET
            curriculum_id=excluded.curriculum_id,display_order=excluded.display_order,name=excluded.name,
            description=excluded.description,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String UNIT_SQL = """
            INSERT INTO curriculum_units(id,category_id,display_order,name,subtitle,description,unit_type,emoji,
            expected_lesson_count,source_payload) VALUES (CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(id) DO UPDATE SET category_id=excluded.category_id,display_order=excluded.display_order,
            name=excluded.name,subtitle=excluded.subtitle,description=excluded.description,unit_type=excluded.unit_type,
            emoji=excluded.emoji,expected_lesson_count=excluded.expected_lesson_count,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String CURRICULUM_LESSON_SQL = """
            INSERT INTO curriculum_activities(id,activity_id,display_order,caption,subtitle,level_code,lesson_type,
            curriculum_type,thumbnail_url,image_url,is_replayable,content_status,source_payload)
            VALUES (CAST(? AS uuid),?,?,?,?,?,?,?,?,?,?,?,CAST(? AS jsonb)) ON CONFLICT(id) DO UPDATE SET
            activity_id=excluded.activity_id,display_order=excluded.display_order,caption=excluded.caption,
            subtitle=excluded.subtitle,level_code=excluded.level_code,lesson_type=excluded.lesson_type,
            curriculum_type=excluded.curriculum_type,thumbnail_url=excluded.thumbnail_url,image_url=excluded.image_url,
            is_replayable=excluded.is_replayable,content_status=excluded.content_status,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String UNIT_LESSON_SQL = """
            INSERT INTO curriculum_unit_activities(unit_id,activity_id,display_order)
            VALUES (CAST(? AS uuid),CAST(? AS uuid),?) ON CONFLICT(unit_id,activity_id) DO UPDATE SET
            display_order=excluded.display_order
            """;
    private static final String ACTIVITY_CONTENT_SQL = """
            INSERT INTO activity_contents(activity_id,content_status,content,source_type)
            VALUES (CAST(? AS uuid),?,CAST('{}' AS jsonb),'API_DYNAMIC') ON CONFLICT(activity_id) DO UPDATE SET
            content_status=excluded.content_status,updated_at=now()
            """;
    private static final String ACTIVITY_CONTENT_BODY_SQL = """
            INSERT INTO activity_contents(activity_id,activity_type,content_status,content,source_type,source_reference)
            VALUES (CAST(? AS uuid),?,?,CAST(? AS jsonb),'SOURCE_EXPORT',?) ON CONFLICT(activity_id) DO UPDATE SET
            activity_type=excluded.activity_type,content_status=excluded.content_status,content=excluded.content,source_type=excluded.source_type,
            source_reference=excluded.source_reference,content_version=activity_contents.content_version+1,updated_at=now()
            """;
    private static final String ACTIVITY_MATERIAL_SQL = """
            INSERT INTO activity_material_references(activity_id,material_id,material_type,word_count,header,
            source_status,source_payload) VALUES (CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,CAST(? AS jsonb))
            ON CONFLICT(activity_id,material_id) DO UPDATE SET material_type=excluded.material_type,
            word_count=excluded.word_count,header=excluded.header,source_status=excluded.source_status,
            source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String ASSET_SQL = """
            INSERT INTO curriculum_assets(source_url,local_relative_path,media_type,import_status,source_payload)
            VALUES (?,?,?,?,CAST(? AS jsonb)) ON CONFLICT(source_url) DO UPDATE SET
            local_relative_path=excluded.local_relative_path,media_type=excluded.media_type,
            import_status=excluded.import_status,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String HSK_ENTRY_SQL = """
            INSERT INTO hsk_vocabulary_entries(simplified,traditional,pinyin,radical,frequency_rank,part_of_speech,
            hsk_levels,source_payload) VALUES (?,?,?,?,?,CAST(? AS jsonb),CAST(? AS jsonb),CAST(? AS jsonb))
            ON CONFLICT(simplified) DO UPDATE SET traditional=excluded.traditional,pinyin=excluded.pinyin,
            radical=excluded.radical,frequency_rank=excluded.frequency_rank,part_of_speech=excluded.part_of_speech,
            hsk_levels=excluded.hsk_levels,source_payload=excluded.source_payload,updated_at=now()
            """;
    private static final String HSK_MAPPING_SQL = """
            INSERT INTO dictionary_hsk_level_mappings(dictionary_word_id,hsk_standard,hsk_level,source_entry)
            VALUES (?, ?, ?, ?) ON CONFLICT(dictionary_word_id,hsk_standard,hsk_level) DO UPDATE SET
            source_entry=excluded.source_entry
            """;
}
