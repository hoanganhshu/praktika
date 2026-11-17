package com.nanova.language.meliya.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "vocabulary_images", uniqueConstraints = @UniqueConstraint(columnNames = {"dictionary_word_id", "sense_key"}))
public class VocabularyImageEntity {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "dictionary_word_id", nullable = false)
    private DictionaryWordEntity dictionaryWord;

    @Column(name = "sense_key", nullable = false)
    private String senseKey = "primary";
    @Column(name = "image_url") private String imageUrl;
    @Column(name = "thumbnail_url") private String thumbnailUrl;
    @Column(name = "storage_key", nullable = false) private String storageKey;
    @Column(nullable = false) private String source;
    @Column(name = "source_asset_id") private String sourceAssetId;
    private String license;
    @Column(name = "attribution_text") private String attributionText;
    @Column(name = "prompt_version") private String promptVersion;
    @Column(name = "quality_score") private BigDecimal qualityScore;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false) private VocabularyImageStatus status = VocabularyImageStatus.PENDING;
    @Column(name = "rejection_reason") private String rejectionReason;
    @Column(name = "reviewed_by") private UUID reviewedBy;
    @Column(name = "reviewed_at") private Instant reviewedAt;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();

    protected VocabularyImageEntity() {}

    public VocabularyImageEntity(DictionaryWordEntity dictionaryWord, String senseKey, String storageKey, String source) {
        this.id = UUID.randomUUID();
        this.dictionaryWord = dictionaryWord;
        this.senseKey = senseKey;
        this.storageKey = storageKey;
        this.source = source;
    }

    @PreUpdate void touch() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public DictionaryWordEntity getDictionaryWord() { return dictionaryWord; }
    public String getSenseKey() { return senseKey; }
    public String getImageUrl() { return imageUrl; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public String getStorageKey() { return storageKey; }
    public String getSource() { return source; }
    public VocabularyImageStatus getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public void setUrls(String imageUrl, String thumbnailUrl) { this.imageUrl = imageUrl; this.thumbnailUrl = thumbnailUrl; }
    public void refreshImportedAsset(String storageKey, String source, String imageUrl, String thumbnailUrl) {
        this.storageKey = storageKey;
        this.source = source;
        this.imageUrl = imageUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.status = VocabularyImageStatus.PENDING;
        this.rejectionReason = null;
        this.reviewedAt = null;
    }
    public void markReady() { this.status = VocabularyImageStatus.READY; this.rejectionReason = null; this.reviewedAt = Instant.now(); }
    public void reject(String reason) { this.status = VocabularyImageStatus.REJECTED; this.rejectionReason = reason; this.reviewedAt = Instant.now(); }
    public void fail(String reason) { this.status = VocabularyImageStatus.FAILED; this.rejectionReason = reason; }
}
