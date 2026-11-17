package com.nanova.language.meliya.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanova.language.meliya.dictionary.VocabularyImageService;
import com.nanova.language.meliya.entity.MediaJobEntity;
import com.nanova.language.meliya.entity.MediaJobType;
import com.nanova.language.meliya.entity.VocabularyImageEntity;
import com.nanova.language.meliya.repository.MediaJobRepository;
import jakarta.validation.constraints.NotBlank;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Admin-only routes. Add Spring Security before exposing these routes publicly. */
@RestController
@RequestMapping("/api/v1/admin/vocabulary-images")
public class AdminVocabularyImageController {
    private final VocabularyImageService images;
    private final MediaJobRepository jobs;
    private final ObjectMapper objectMapper;
    private final Path importRoot;
    public AdminVocabularyImageController(VocabularyImageService images, MediaJobRepository jobs, ObjectMapper objectMapper,
            @Value("${meliya.media.image-import-root:./build/image-import}") String importRoot) {
        this.images = images; this.jobs = jobs; this.objectMapper = objectMapper;
        this.importRoot = Path.of(importRoot).toAbsolutePath().normalize();
    }
    @GetMapping
    public List<Map<String, Object>> pending() {
        return images.pending().stream().map(this::json).toList();
    }
    @PostMapping("/{id}/approve")
    public Map<String, Object> approve(@PathVariable UUID id) { return json(images.approve(id)); }
    @PostMapping("/{id}/reject")
    public Map<String, Object> reject(@PathVariable UUID id, @RequestBody(required = false) RejectRequest request) {
        return json(images.reject(id, request == null ? null : request.reason()));
    }
    @PostMapping(value = "/imports", consumes = "multipart/form-data")
    public ResponseEntity<?> enqueueImport(@RequestPart("manifest") MultipartFile manifest, @RequestPart("imagesZip") MultipartFile imagesZip) throws IOException {
        if (manifest.isEmpty() || imagesZip.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "manifest and imagesZip are required"));
        UUID batch = UUID.randomUUID(); Path batchDir = importRoot.resolve(batch.toString()).normalize();
        if (!batchDir.startsWith(importRoot)) return ResponseEntity.badRequest().build();
        Files.createDirectories(batchDir);
        Path manifestPath = batchDir.resolve("manifest.tsv"); Path archivePath = batchDir.resolve("images.zip");
        manifest.transferTo(manifestPath); imagesZip.transferTo(archivePath);
        MediaJobEntity job = jobs.save(new MediaJobEntity(MediaJobType.IMAGE_IMPORT,
            objectMapper.writeValueAsString(Map.of("manifest", manifestPath.toString(), "archive", archivePath.toString(), "batch", batch.toString()))));
        return ResponseEntity.accepted().body(Map.of("jobId", job.getId(), "status", job.getStatus()));
    }
    private Map<String, Object> json(VocabularyImageEntity image) {
        return Map.of("id", image.getId(), "wordId", image.getDictionaryWord().getId(), "word", image.getDictionaryWord().getWord(),
            "status", image.getStatus(), "url", image.getImageUrl() == null ? "" : image.getImageUrl(),
            "thumbnailUrl", image.getThumbnailUrl() == null ? "" : image.getThumbnailUrl(), "reason", image.getRejectionReason() == null ? "" : image.getRejectionReason());
    }
    public record RejectRequest(@NotBlank String reason) {}
}
