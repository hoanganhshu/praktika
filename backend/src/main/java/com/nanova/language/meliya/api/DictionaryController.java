package com.nanova.language.meliya.api;

import com.nanova.language.meliya.dictionary.VocabularyImageService;
import com.nanova.language.meliya.entity.DictionaryWordEntity;
import com.nanova.language.meliya.entity.VocabularyImageEntity;
import com.nanova.language.meliya.repository.DictionaryWordRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dictionary")
public class DictionaryController {
    private final DictionaryWordRepository words;
    private final VocabularyImageService images;
    public DictionaryController(DictionaryWordRepository words, VocabularyImageService images) { this.words = words; this.images = images; }

    /** Public, compact catalogue used by the mobile Dictionary landing screen. */
    @GetMapping("/words")
    public Map<String, Object> words(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "30") int size) {
        int safeSize = Math.max(1, Math.min(size, 100));
        var result = words.findAll(PageRequest.of(Math.max(0, page), safeSize));
        List<Map<String, Object>> items = result.getContent().stream().map(item -> Map.<String, Object>of(
                "id", item.getId(),
                "word", item.getWord(),
                "pinyin", item.getPinyin() == null ? "" : item.getPinyin(),
                "meaning", item.getMeaningText() == null ? "" : item.getMeaningText())).toList();
        return Map.of("items", items, "total", result.getTotalElements());
    }

    @GetMapping("/words/{wordId}")
    public ResponseEntity<?> word(@PathVariable Long wordId) {
        DictionaryWordEntity word = words.findById(wordId).orElse(null);
        if (word == null) return ResponseEntity.notFound().build();
        VocabularyImageEntity image = images.readyFor(wordId);
        Map<String, Object> imageJson = image == null ? null : Map.of(
            "id", image.getId(), "url", image.getImageUrl(), "thumbnailUrl", image.getThumbnailUrl(), "source", image.getSource());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", word.getId()); body.put("word", word.getWord());
        body.put("pinyin", word.getPinyin() == null ? "" : word.getPinyin());
        body.put("meaning", word.getMeaningText() == null ? "" : word.getMeaningText());
        body.put("image", imageJson);
        return ResponseEntity.ok(body);
    }
}
