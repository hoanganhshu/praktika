package com.nanova.language.meliya.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Imports Meliya-authored lesson JSON. This deliberately does not import reference-app content. */
@Service
public class AuthoredLearningSeedImporter {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public AuthoredLearningSeedImporter(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    /** Imports explicitly listed resources because directory scans are not reliable once the app is packaged as a jar. */
    public Map<String, Long> importAuthoredSeeds() throws IOException {
        JsonNode manifest = mapper.readTree(new ClassPathResource("seed/authored_manifest.json").getInputStream());
        Map<String, Long> totals = new LinkedHashMap<>();
        for (JsonNode seed : manifest.path("seeds")) {
            importSeed(new ClassPathResource(seed.asText())).forEach((key, value) -> totals.merge(key, value, Long::sum));
        }
        if (totals.isEmpty()) throw new IllegalStateException("Authored seed manifest has no seeds");
        return totals;
    }

    private Map<String, Long> importSeed(ClassPathResource resource) throws IOException {
        JsonNode root = mapper.readTree(resource.getInputStream());
        JsonNode course = root.path("course");
        jdbc.update("""
                INSERT INTO learning_courses(id,learning_language_code,native_language_code,hsk_band,title,description,display_order,is_published)
                VALUES(CAST(? AS uuid),?,?,?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET
                title=excluded.title,description=excluded.description,display_order=excluded.display_order,is_published=excluded.is_published,updated_at=now()
                """, text(course, "id"), text(course, "learningLanguage"), text(course, "nativeLanguage"),
                text(course, "hskBand"), text(course, "title"), text(course, "description"), course.path("displayOrder").asInt(), course.path("published").asBoolean());

        long categories = 0, units = 0, lessons = 0, vocabulary = 0, sentences = 0, grammar = 0, activities = 0, dialogue = 0;
        for (JsonNode category : root.path("categories")) {
            jdbc.update("""
                    INSERT INTO learning_categories(id,course_id,slug,title,description,display_order)
                    VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,?,?) ON CONFLICT(id) DO UPDATE SET
                    slug=excluded.slug,title=excluded.title,description=excluded.description,display_order=excluded.display_order
                    """, text(category, "id"), text(course, "id"), text(category, "slug"), text(category, "title"),
                    text(category, "description"), category.path("displayOrder").asInt());
            categories++;
            for (JsonNode unit : category.path("units")) {
                jdbc.update("""
                        INSERT INTO learning_units(id,category_id,slug,title,learning_objective,display_order,required_xp)
                        VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET
                        slug=excluded.slug,title=excluded.title,learning_objective=excluded.learning_objective,display_order=excluded.display_order,required_xp=excluded.required_xp
                        """, text(unit, "id"), text(category, "id"), text(unit, "slug"), text(unit, "title"),
                        text(unit, "objective"), unit.path("displayOrder").asInt(), unit.path("requiredXp").asInt());
                units++;
                for (JsonNode lesson : unit.path("lessons")) {
                    jdbc.update("""
                            INSERT INTO learning_lessons(id,unit_id,slug,title,subtitle,learning_objective,estimated_minutes,award_xp,display_order,publish_status)
                            VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET
                            slug=excluded.slug,title=excluded.title,subtitle=excluded.subtitle,learning_objective=excluded.learning_objective,
                            estimated_minutes=excluded.estimated_minutes,award_xp=excluded.award_xp,display_order=excluded.display_order,publish_status=excluded.publish_status
                            """, text(lesson, "id"), text(unit, "id"), text(lesson, "slug"), text(lesson, "title"),
                            text(lesson, "subtitle"), text(lesson, "objective"), lesson.path("estimatedMinutes").asInt(), lesson.path("awardXp").asInt(),
                            lesson.path("displayOrder").asInt(), text(lesson, "publishStatus"));
                    lessons++;
                    vocabulary += importVocabulary(lesson);
                    sentences += importSentences(lesson);
                    grammar += importGrammar(lesson);
                    activities += importActivities(lesson);
                    dialogue += importDialogue(lesson);
                }
            }
        }
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("learning_courses", 1L); counts.put("learning_categories", categories); counts.put("learning_units", units);
        counts.put("learning_lessons", lessons); counts.put("lesson_vocabulary", vocabulary); counts.put("lesson_sentences", sentences);
        counts.put("lesson_grammar_items", grammar); counts.put("lesson_activities", activities); counts.put("lesson_dialogue_lines", dialogue);
        return counts;
    }

    private long importVocabulary(JsonNode lesson) {
        long count = 0;
        for (JsonNode item : lesson.path("vocabulary")) {
            Long wordId = jdbc.query("SELECT id FROM dictionary_words WHERE word=? ORDER BY id LIMIT 1",
                    resultSet -> resultSet.next() ? resultSet.getLong("id") : null, text(item, "simplified"));
            jdbc.update("""
                    INSERT INTO lesson_vocabulary(lesson_id,dictionary_word_id,simplified,pinyin,vietnamese_meaning,example_zh,example_pinyin,example_vi,display_order,is_core)
                    VALUES(CAST(? AS uuid),?,?,?,?,?,?,?,?,?) ON CONFLICT(lesson_id,display_order) DO UPDATE SET
                    dictionary_word_id=excluded.dictionary_word_id,simplified=excluded.simplified,pinyin=excluded.pinyin,vietnamese_meaning=excluded.vietnamese_meaning,
                    example_zh=excluded.example_zh,example_pinyin=excluded.example_pinyin,example_vi=excluded.example_vi,is_core=excluded.is_core
                    """, text(lesson, "id"), wordId, text(item, "simplified"), text(item, "pinyin"), text(item, "vietnameseMeaning"),
                    text(item, "exampleZh"), text(item, "examplePinyin"), text(item, "exampleVi"), item.path("displayOrder").asInt(), item.path("core").asBoolean(true));
            count++;
        }
        return count;
    }

    private long importSentences(JsonNode lesson) { return importSimpleItems(lesson, "sentences", """
            INSERT INTO lesson_sentences(id,lesson_id,chinese_text,pinyin,vietnamese_text,display_order)
            VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET chinese_text=excluded.chinese_text,pinyin=excluded.pinyin,vietnamese_text=excluded.vietnamese_text,display_order=excluded.display_order
            """, new String[]{"id","zh","pinyin","vi","displayOrder"}); }
    private long importGrammar(JsonNode lesson) { return importSimpleItems(lesson, "grammar", """
            INSERT INTO lesson_grammar_items(id,lesson_id,title,explanation_vi,pattern,display_order)
            VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET title=excluded.title,explanation_vi=excluded.explanation_vi,pattern=excluded.pattern,display_order=excluded.display_order
            """, new String[]{"id","title","explanationVi","pattern","displayOrder"}); }
    private long importActivities(JsonNode lesson) { return importSimpleItems(lesson, "activities", """
            INSERT INTO lesson_activities(id,lesson_id,activity_type,instruction_vi,content,display_order,xp_award,pass_score)
            VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,CAST(? AS jsonb),?,?,?) ON CONFLICT(id) DO UPDATE SET activity_type=excluded.activity_type,instruction_vi=excluded.instruction_vi,content=excluded.content,display_order=excluded.display_order,xp_award=excluded.xp_award,pass_score=excluded.pass_score
            """, new String[]{"id","type","instructionVi","content","displayOrder","xp","passScore"}); }
    private long importDialogue(JsonNode lesson) { return importSimpleItems(lesson, "dialogue", """
            INSERT INTO lesson_dialogue_lines(id,lesson_id,scene_key,speaker_key,chinese_text,pinyin,vietnamese_text,learner_turn,expected_intents,display_order)
            VALUES(CAST(? AS uuid),CAST(? AS uuid),?,?,?,?,?,?,CAST(? AS jsonb),?) ON CONFLICT(id) DO UPDATE SET scene_key=excluded.scene_key,speaker_key=excluded.speaker_key,chinese_text=excluded.chinese_text,pinyin=excluded.pinyin,vietnamese_text=excluded.vietnamese_text,learner_turn=excluded.learner_turn,expected_intents=excluded.expected_intents,display_order=excluded.display_order
            """, new String[]{"id","scene","speaker","zh","pinyin","vi","learnerTurn","expectedIntents","displayOrder"}); }

    private long importSimpleItems(JsonNode lesson, String field, String sql, String[] keys) {
        long count = 0;
        for (JsonNode item : lesson.path(field)) {
            Object[] args = new Object[keys.length + 1]; args[0] = text(item, keys[0]); args[1] = text(lesson, "id");
            for (int index = 1; index < keys.length; index++) {
                JsonNode value = item.path(keys[index]);
                args[index + 1] = value.isValueNode() ? value.asText() : value.toString();
                if (keys[index].equals("expectedIntents") && value.isMissingNode()) args[index + 1] = "[]";
                if (keys[index].equals("displayOrder") || keys[index].equals("xp") || keys[index].equals("passScore")) args[index + 1] = value.asInt();
                if (keys[index].equals("learnerTurn")) args[index + 1] = value.asBoolean();
            }
            jdbc.update(sql, args); count++;
        }
        return count;
    }

    private String text(JsonNode node, String field) { return node.path(field).asText(); }
}
