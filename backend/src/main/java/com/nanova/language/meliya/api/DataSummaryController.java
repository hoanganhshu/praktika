package com.nanova.language.meliya.api;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/data")
public class DataSummaryController {
    private final JdbcTemplate jdbc;

    public DataSummaryController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("referenceCourseLevels", count("reference_course_levels"));
        result.put("referenceLessons", count("reference_lessons"));
        result.put("dictionaryWords", count("dictionary_words"));
        result.put("dictionaryWordDetails", count("dictionary_word_details"));
        result.put("dictionaryReverseEntries", count("dictionary_reverse_entries"));
        result.put("grammarPoints", count("grammar_points"));
        result.put("chineseCharacters", count("chinese_characters"));
        result.put("hanVietReadings", count("han_viet_readings"));
        result.put("zhuyinReadings", count("zhuyin_readings"));
        result.put("curricula", count("curricula"));
        result.put("curriculumCategories", count("curriculum_categories"));
        result.put("curriculumUnits", count("curriculum_units"));
        result.put("curriculumActivities", count("curriculum_activities"));
        result.put("curriculumUnitActivityRelations", count("curriculum_unit_activities"));
        result.put("activityContents", count("activity_contents"));
        result.put("activityMaterialReferences", count("activity_material_references"));
        result.put("curriculumAssets", count("curriculum_assets"));
        result.put("hskVocabularyEntries", count("hsk_vocabulary_entries"));
        result.put("hsk3DictionaryMappings", count("dictionary_hsk_level_mappings"));
        return result;
    }

    private long count(String table) {
        Long value = jdbc.queryForObject("SELECT count(*) FROM " + table, Long.class);
        return value == null ? 0 : value;
    }
}
