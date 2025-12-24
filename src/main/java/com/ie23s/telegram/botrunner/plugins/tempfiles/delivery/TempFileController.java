package com.ie23s.telegram.botrunner.plugins.tempfiles.delivery;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * One-time temporary file delivery endpoint.
 *
 * <h2>Contract</h2>
 * <ul>
 *   <li>URL contains a one-time token.</li>
 *   <li>First successful request streams the file and then deletes it.</li>
 *   <li>Token is consumed (removed) at the start of request handling.</li>
 * </ul>
 *
 * <h2>Endpoint</h2>
 * <p>{@code GET /tmpfiles/once/{token}} by default (see {@code tempfiles.path-prefix}).</p>
 *
 * <h2>Deletion</h2>
 * <p>Deletion happens in a {@code finally} block inside the streaming callback, after bytes are copied.</p>
 */
@Controller
public class TempFileController {

    private final InMemoryTempFilePublisher publisher;

    public TempFileController(InMemoryTempFilePublisher publisher) {
        this.publisher = publisher;
    }

    private static void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (Exception ignored) {
            // Best-effort cleanup.
        }
    }

    /**
     * Streams and deletes a registered tmp file.
     *
     * <p>If token is missing/expired/unknown, returns 404.
     * If the file is already gone, returns 404.</p>
     *
     * @param token one-time token
     * @return response that streams file bytes
     */
    @GetMapping("/tmpfiles/once/{token}")
    public ResponseEntity<StreamingResponseBody> getOnce(@PathVariable("token") String token) {
        publisher.cleanupExpired();

        InMemoryTempFilePublisher.Entry entry = publisher.consume(token);
        if (entry == null) {
            return ResponseEntity.notFound().build();
        }

        if (entry.expiresAt().isBefore(Instant.now())) {
            deleteQuietly(entry.file());
            return ResponseEntity.notFound().build();
        }

        Path file = entry.file();
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            return ResponseEntity.notFound().build();
        }

        StreamingResponseBody body = outputStream -> {
            try (InputStream in = Files.newInputStream(file)) {
                in.transferTo(outputStream);
                outputStream.flush();
            } finally {
                deleteQuietly(file);
            }
        };

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(entry.contentType());
        } catch (Exception ignored) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .contentType(mediaType)
                .body(body);
    }
}
