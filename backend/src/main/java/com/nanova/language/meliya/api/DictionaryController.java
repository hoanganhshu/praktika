package com.nanova.language.meliya.api;

import com.nanova.language.meliya.dictionary.VocabularyImageService;
import com.nanova.language.meliya.entity.DictionaryWordEntity;
import com.nanova.language.meliya.entity.VocabularyImageEntity;
import com.nanova.language.meliya.repository.DictionaryWordRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dictionary")
public class DictionaryController {
    private final DictionaryWordRepository words;
    private final VocabularyImageService images;
    public DictionaryController(DictionaryWordRepository words, VocabularyImageService images) { this.words = words; this.images = images; }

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
