package com.nanova.language.meliya.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthoredSeedJsonTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void starterLessonHasManuallyAuthoredVietnameseLearningContent() throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/seed/zh_vi_hsk1_starter.json")) {
            assertNotNull(input, "Starter seed must be packaged with the backend");
            JsonNode root = mapper.readTree(input);
            JsonNode lesson = root.path("categories").get(0).path("units").get(0).path("lessons").get(0);

            assertEquals("Xin chào!", lesson.path("title").asText());
            assertEquals(5, lesson.path("vocabulary").size());
            assertFalse(lesson.path("vocabulary").get(0).path("vietnameseMeaning").asText().isBlank());
            assertEquals(2, lesson.path("activities").size());
            assertEquals(2, lesson.path("dialogue").size());
        }
    }

    @Test
    void manifestListsPackagedAuthoredSeedFiles() throws Exception {
        Map<String, String> categoryDefinitionById = new HashMap<>();
        Set<Integer> categoryOrders = new HashSet<>();
        Set<String> lessonIds = new HashSet<>();
        Set<String> activityIds = new HashSet<>();
        Set<String> dialogueIds = new HashSet<>();
        try (InputStream input = getClass().getResourceAsStream("/seed/authored_manifest.json")) {
            assertNotNull(input, "Authored seed manifest must be packaged with the backend");
            JsonNode manifest = mapper.readTree(input);
            assertFalse(manifest.path("seeds").isEmpty());
            for (JsonNode seed : manifest.path("seeds")) {
                try (InputStream seedInput = getClass().getResourceAsStream("/" + seed.asText())) {
                    assertNotNull(seedInput, "Missing authored seed: " + seed.asText());
                    JsonNode root = mapper.readTree(seedInput);
                    for (JsonNode category : root.path("categories")) {
                        String categoryId = category.path("id").asText();
                        String definition = category.path("slug").asText() + "|" + category.path("displayOrder").asInt();
                        String existing = categoryDefinitionById.putIfAbsent(categoryId, definition);
                        if (existing == null) categoryOrders.add(category.path("displayOrder").asInt());
                        else assertEquals(existing, definition, "Repeated category IDs must describe the same category");
                        for (JsonNode unit : category.path("units")) {
                            for (JsonNode lesson : unit.path("lessons")) {
                                assertFalse(lesson.path("title").asText().isBlank());
                                assertFalse(lesson.path("objective").asText().isBlank());
                                assertFalse(lesson.path("vocabulary").isEmpty());
                                assertTrue(lessonIds.add(lesson.path("id").asText()), "Lesson IDs must be unique across authored seed files");
                                for (JsonNode vocabulary : lesson.path("vocabulary")) {
                                    assertFalse(vocabulary.path("simplified").asText().isBlank());
                                    assertFalse(vocabulary.path("pinyin").asText().isBlank());
                                    assertFalse(vocabulary.path("vietnameseMeaning").asText().isBlank());
                                    assertFalse(vocabulary.path("exampleVi").asText().isBlank());
                                }
                                assertFalse(lesson.path("sentences").isEmpty(), "Every runnable lesson needs a sentence model");
                                for (JsonNode sentence : lesson.path("sentences")) {
                                    assertFalse(sentence.path("zh").asText().isBlank());
                                    assertFalse(sentence.path("pinyin").asText().isBlank());
                                    assertFalse(sentence.path("vi").asText().isBlank());
                                }
                                assertFalse(lesson.path("grammar").isEmpty(), "Every runnable lesson needs a concise grammar note");
                                for (JsonNode grammar : lesson.path("grammar")) {
                                    assertFalse(grammar.path("title").asText().isBlank());
                                    assertFalse(grammar.path("explanationVi").asText().isBlank());
                                }
                                boolean hasSpeaking = false;
                                for (JsonNode activity : lesson.path("activities")) {
                                    String type = activity.path("type").asText();
                                    assertTrue(
                                            type.equals("FLASHCARD") || type.equals("SPEAK_REPEAT") || type.equals("MULTIPLE_CHOICE"),
                                            "Unsupported authored activity type: " + type
                                    );
                                    assertTrue(activityIds.add(activity.path("id").asText()), "Activity IDs must be unique across authored seed files");
                                    hasSpeaking |= type.equals("SPEAK_REPEAT");
                                    assertFalse(activity.path("instructionVi").asText().isBlank());
                                    assertTrue(activity.path("passScore").asInt(-1) >= 0 && activity.path("passScore").asInt(-1) <= 100);
                                }
                                assertTrue(hasSpeaking, "Every runnable lesson needs a speaking activity");
                                assertFalse(lesson.path("dialogue").isEmpty(), "Every runnable lesson needs dialogue");
                                for (JsonNode line : lesson.path("dialogue")) {
                                    assertTrue(dialogueIds.add(line.path("id").asText()), "Dialogue IDs must be unique across authored seed files");
                                    assertFalse(line.path("zh").asText().isBlank());
                                    assertFalse(line.path("pinyin").asText().isBlank());
                                    assertFalse(line.path("vi").asText().isBlank());
                                }
                                assertTrue(
                                        java.util.stream.StreamSupport.stream(lesson.path("dialogue").spliterator(), false)
                                                .anyMatch(line -> line.path("learnerTurn").asBoolean()),
                                        "Every runnable lesson needs a learner dialogue turn"
                                );
                            }
                        }
                    }
                }
            }
        }
        assertEquals(Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12), categoryOrders);
    }
}
