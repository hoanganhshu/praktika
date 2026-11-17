package com.nanova.language.meliya.repository;

import com.nanova.language.meliya.entity.VocabularyImageEntity;
import com.nanova.language.meliya.entity.VocabularyImageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VocabularyImageRepository extends JpaRepository<VocabularyImageEntity, UUID> {
    Optional<VocabularyImageEntity> findByDictionaryWord_IdAndSenseKeyAndStatus(Long wordId, String senseKey, VocabularyImageStatus status);
    Optional<VocabularyImageEntity> findByDictionaryWord_IdAndSenseKey(Long wordId, String senseKey);
    List<VocabularyImageEntity> findByStatusOrderByCreatedAtAsc(VocabularyImageStatus status);
}
