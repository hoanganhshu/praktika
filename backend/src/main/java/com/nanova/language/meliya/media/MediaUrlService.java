package com.nanova.language.meliya.media;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Produces public CDN URLs.  File storage stays behind this boundary. */
@Service
public class MediaUrlService {
    private final String cdnBaseUrl;

    public MediaUrlService(@Value("${meliya.media.cdn-base-url:}") String cdnBaseUrl) {
        this.cdnBaseUrl = cdnBaseUrl == null ? "" : cdnBaseUrl.replaceAll("/+$", "");
    }

    public String publicUrl(String storageKey) {
        String encoded = String.join("/", storageKey.replace('\\', '/').split("/"));
        if (!cdnBaseUrl.isBlank()) return cdnBaseUrl + "/" + encoded;
        return "/api/v1/media/" + URLEncoder.encode(encoded, StandardCharsets.UTF_8).replace("%2F", "/");
    }
}
