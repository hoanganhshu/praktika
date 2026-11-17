package com.nanova.language.meliya.worker;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanova.language.meliya.dictionary.VocabularyImageService;
import com.nanova.language.meliya.entity.MediaJobEntity;
import com.nanova.language.meliya.entity.MediaJobStatus;
import com.nanova.language.meliya.entity.MediaJobType;
import com.nanova.language.meliya.media.MediaUrlService;
import com.nanova.language.meliya.repository.MediaJobRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Imports a reviewed Muse batch without trusting filenames as the database identity. */
@Component
public class ImageImportWorker {
    private final MediaJobRepository jobs; private final VocabularyImageService images; private final ObjectMapper json;
    private final MediaUrlService urls; private final Path objectRoot; private final boolean enabled;
    public ImageImportWorker(MediaJobRepository jobs, VocabularyImageService images, ObjectMapper json, MediaUrlService urls,
            @Value("${meliya.media.object-root:./build/object-storage}") String objectRoot,
            @Value("${meliya.workers.enabled:true}") boolean enabled) {
        this.jobs = jobs; this.images = images; this.json = json; this.urls = urls; this.enabled = enabled;
        this.objectRoot = Path.of(objectRoot).toAbsolutePath().normalize();
    }
    @Scheduled(fixedDelayString = "${meliya.workers.image-import-delay-ms:2000}")
    public void runOnce() {
        if (!enabled) return;
        List<MediaJobEntity> queued = jobs.findTop20ByJobTypeAndStatusOrderByCreatedAtAsc(MediaJobType.IMAGE_IMPORT, MediaJobStatus.QUEUED);
        if (!queued.isEmpty()) process(queued.get(0));
    }
    @Transactional
    protected void process(MediaJobEntity job) {
        job.claim(); jobs.save(job);
        try {
            Map<String, String> payload = json.readValue(job.getPayload(), new TypeReference<>() {});
            importArchive(Path.of(payload.get("manifest")), Path.of(payload.get("archive")));
            job.complete(); jobs.save(job);
        } catch (Exception exception) {
            job.fail(exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage()); jobs.save(job);
        }
    }
    private void importArchive(Path manifest, Path archive) throws IOException {
        if (!Files.isRegularFile(manifest) || !Files.isRegularFile(archive)) throw new IOException("Missing manifest or images zip");
        Map<String, Long> rows = manifestRows(manifest);
        try (ZipFile zip = new ZipFile(archive.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement(); if (entry.isDirectory()) continue;
                String filename = Path.of(entry.getName()).getFileName().toString(); Long wordId = rows.get(filename);
                if (wordId == null) continue; // Files not listed in the manifest never enter the catalogue.
                String safeName = filename.replaceAll("[^A-Za-z0-9._-]", "_");
                String key = "vocabulary/" + wordId + "/primary/" + safeName;
                Path destination = objectRoot.resolve(key).normalize();
                if (!destination.startsWith(objectRoot)) throw new IOException("Unsafe image path");
                Files.createDirectories(destination.getParent());
                try (var in = zip.getInputStream(entry)) { Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING); }
                String url = urls.publicUrl(key);
                images.upsertPending(wordId, key, "muse", url, url);
            }
        }
    }
    private Map<String, Long> manifestRows(Path manifest) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(manifest)) {
            String header = reader.readLine(); if (header == null) throw new IOException("Empty TSV manifest");
            String[] columns = header.split("\\t", -1); int wordId = -1, filename = -1;
            for (int i = 0; i < columns.length; i++) { if (columns[i].equalsIgnoreCase("word_id")) wordId = i; if (columns[i].equalsIgnoreCase("filename")) filename = i; }
            if (wordId < 0 || filename < 0) throw new IOException("Manifest needs word_id and filename columns");
            Map<String, Long> rows = new HashMap<>(); String line;
            while ((line = reader.readLine()) != null) { String[] row = line.split("\\t", -1); if (row.length <= Math.max(wordId, filename)) continue;
                try { rows.put(row[filename].trim(), Long.parseLong(row[wordId].trim())); } catch (NumberFormatException ignored) { }
            }
            return rows;
        }
    }
}
