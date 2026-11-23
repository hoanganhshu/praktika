package com.nanova.language.meliya.api;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Server-owned model catalogue. Clients receive URLs and integrity metadata,
 * never model files packaged in an APK. */
@RestController
@RequestMapping("/api/v1/avatar-runtime")
public class AvatarRuntimeManifestController {
    private final Path objectRoot;
    private final String publicBaseUrl;

    public AvatarRuntimeManifestController(
            @Value("${meliya.media.object-root:./build/object-storage}") String objectRoot,
            @Value("${meliya.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.objectRoot = Path.of(objectRoot).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl.replaceAll("/$", "");
    }

    @GetMapping("/{avatarKey}")
    public Map<String, Object> manifest(@PathVariable String avatarKey) throws IOException {
        var files = switch (avatarKey) {
            case "leo" -> List.of(
                    new Definition("leo_224", 224, "models/leo/leo_224.tflite"),
                    new Definition("leo_128", 128, "models/leo/leo_128.tflite"));
            case "stella" -> List.of(
                    new Definition("stella_224", 224, "models/stella/stella_224.tflite"),
                    new Definition("stella_128", 128, "models/stella/stella_128.tflite"));
            default -> throw new RuntimeNotFoundException();
        };
        var models = files.stream().map(this::toArtifact).toList();
        var response = new LinkedHashMap<String, Object>();
        response.put("avatarKey", avatarKey);
        response.put("version", models.stream().map(m -> (String) m.get("sha256")).reduce("", (a, b) -> a + b).hashCode() + "");
        response.put("models", models);
        return response;
    }

    private Map<String, Object> toArtifact(Definition definition) {
        try {
            Path path = objectRoot.resolve(definition.storageKey()).normalize();
            if (!path.startsWith(objectRoot) || !Files.isRegularFile(path)) throw new RuntimeNotFoundException();
            var result = new LinkedHashMap<String, Object>();
            result.put("id", definition.id());
            result.put("resolution", definition.resolution());
            result.put("url", publicBaseUrl + "/api/v1/media/" + definition.storageKey());
            result.put("bytes", Files.size(path));
            result.put("sha256", sha256(path));
            return result;
        } catch (IOException exception) {
            throw new RuntimeNotFoundException();
        }
    }

    private static String sha256(Path path) throws IOException {
        try (InputStream input = Files.newInputStream(path)) {
            var digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = new byte[8192];
            for (int read; (read = input.read(bytes)) >= 0;) digest.update(bytes, 0, read);
            return java.util.HexFormat.of().formatHex(digest.digest());
        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private record Definition(String id, int resolution, String storageKey) {}

    @ResponseStatus(HttpStatus.NOT_FOUND)
    private static final class RuntimeNotFoundException extends RuntimeException {}
}
