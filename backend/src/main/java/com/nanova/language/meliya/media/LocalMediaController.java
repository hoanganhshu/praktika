package com.nanova.language.meliya.media;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Local-development fallback; production clients receive an R2/CDN URL instead. */
@RestController
public class LocalMediaController {
    private final Path objectRoot;
    public LocalMediaController(@Value("${meliya.media.object-root:./build/object-storage}") String objectRoot) {
        this.objectRoot = Path.of(objectRoot).toAbsolutePath().normalize();
    }

    @GetMapping("/api/v1/media/{*storageKey}")
    public ResponseEntity<FileSystemResource> get(@PathVariable String storageKey) {
        String relativeKey = storageKey == null ? "" : storageKey.replaceFirst("^[/\\\\]+", "");
        Path file = objectRoot.resolve(relativeKey).normalize();
        if (!file.startsWith(objectRoot) || !Files.isRegularFile(file)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new FileSystemResource(file));
    }
}
