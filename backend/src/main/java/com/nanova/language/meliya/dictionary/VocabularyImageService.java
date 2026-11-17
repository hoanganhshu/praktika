package com.nanova.language.meliya.dictionary;

import com.nanova.language.meliya.entity.*;
import com.nanova.language.meliya.repository.DictionaryWordRepository;
import com.nanova.language.meliya.repository.VocabularyImageRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VocabularyImageService {
    private final VocabularyImageRepository images;
    private final DictionaryWordRepository words;
    public VocabularyImageService(VocabularyImageRepository images, DictionaryWordRepository words) {
        this.images = images; this.words = words;
    }
    @Transactional(readOnly = true)
    public VocabularyImageEntity readyFor(Long wordId) {
        return images.findByDictionaryWord_IdAndSenseKeyAndStatus(wordId, "primary", VocabularyImageStatus.READY).orElse(null);
    }
    @Transactional(readOnly = true)
    public List<VocabularyImageEntity> pending() { return images.findByStatusOrderByCreatedAtAsc(VocabularyImageStatus.PENDING); }
    @Transactional
    public VocabularyImageEntity upsertPending(Long wordId, String storageKey, String source, String imageUrl, String thumbnailUrl) {
        DictionaryWordEntity word = words.findById(wordId).orElseThrow(() -> new IllegalArgumentException("Unknown dictionary word: " + wordId));
        VocabularyImageEntity image = images.findByDictionaryWord_IdAndSenseKey(wordId, "primary")
            .orElseGet(() -> new VocabularyImageEntity(word, "primary", storageKey, source));
        image.refreshImportedAsset(storageKey, source, imageUrl, thumbnailUrl);
        return images.save(image);
    }
    @Transactional
    public VocabularyImageEntity approve(UUID id) {
        VocabularyImageEntity image = images.findById(id).orElseThrow(() -> new IllegalArgumentException("Image not found"));
        if (image.getImageUrl() == null || image.getImageUrl().isBlank()
                || image.getThumbnailUrl() == null || image.getThumbnailUrl().isBlank()) {
            throw new IllegalStateException("Cannot approve an image without image and thumbnail URLs");
        }
        image.markReady(); return image;
    }
    @Transactional
    public VocabularyImageEntity reject(UUID id, String reason) {
        VocabularyImageEntity image = images.findById(id).orElseThrow(() -> new IllegalArgumentException("Image not found"));
        image.reject(reason == null || reason.isBlank() ? "Rejected by reviewer" : reason); return image;
    }
}
