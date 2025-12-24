package com.ie23s.telegram.botrunner.plugins.tempfiles.delivery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of {@link TempFilePublisher}.
 *
 * <h2>Properties</h2>
 * <ul>
 *   <li>{@code tempfiles.public-base-url} - required public HTTPS base URL,
 *       e.g. {@code https://bot.example.com}</li>
 *   <li>{@code tempfiles.path-prefix} - optional URL path prefix
 *       (default {@code /tmpfiles/once})</li>
 *   <li>{@code tempfiles.default-ttl} - optional default TTL seconds (default 300)</li>
 * </ul>
 *
 * <h2>Deletion</h2>
 * <ul>
 *   <li>Served files are deleted by {@link TempFileController} after streaming.</li>
 *   <li>Expired unused registrations are deleted by {@link #cleanupExpired()}.</li>
 * </ul>
 *
 * <p>Thread-safety: registry is a {@link ConcurrentHashMap}; safe for concurrent use.</p>
 */
@Component
public class InMemoryTempFilePublisher implements TempFilePublisher {

    private final Map<String, Entry> registry = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final String publicBaseUrl;
    private final String pathPrefix;
    private final Duration defaultTtl;

    public InMemoryTempFilePublisher(
            //@Value("${tempfiles.public-base-url}") String publicBaseUrl,
            @Value("${bot.webhook-base-url}") String publicBaseUrl,
            @Value("${tempfiles.path-prefix:/tmpfiles/once}") String pathPrefix,
            @Value("${tempfiles.default-ttl:300}") long defaultTtlSeconds
    ) {
        if (publicBaseUrl == null || publicBaseUrl.isBlank()) {
            throw new IllegalArgumentException("tempfiles.public-base-url must be set to a public HTTPS URL");
        }
        this.publicBaseUrl = stripTrailingSlash(publicBaseUrl);
        this.pathPrefix = normalizePathPrefix(pathPrefix);
        this.defaultTtl = Duration.ofSeconds(defaultTtlSeconds);
    }

    private static String stripTrailingSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }

    private static String normalizePathPrefix(String s) {
        if (s == null || s.isBlank()) {
            return "/tmpfiles/once";
        }
        String p = s.startsWith("/") ? s : "/" + s;
        return p.endsWith("/") ? p.substring(0, p.length() - 1) : p;
    }

    private static void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (Exception ignored) {
            // Best-effort cleanup.
        }
    }

    @Override
    public URI publish(Path file, String contentType, Duration ttl) {
        Objects.requireNonNull(file, "file must not be null");
        Objects.requireNonNull(contentType, "contentType must not be null");

        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("file must exist and be a regular file: " + file);
        }

        Duration effectiveTtl = (ttl == null ? defaultTtl : ttl);
        Instant expiresAt = Instant.now().plus(effectiveTtl);

        String token = newToken();
        registry.put(token, new Entry(file, contentType, expiresAt));

        return URI.create(publicBaseUrl + pathPrefix + "/" + token);
    }

    /**
     * One-time consume: removes and returns the entry.
     *
     * @param token one-time token
     * @return entry or null if missing
     */
    public Entry consume(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return registry.remove(token);
    }

    @Override
    public void cleanupExpired() {
        Instant now = Instant.now();
        for (Map.Entry<String, Entry> e : registry.entrySet()) {
            Entry entry = e.getValue();
            if (entry.expiresAt().isBefore(now)) {
                if (registry.remove(e.getKey(), entry)) {
                    deleteQuietly(entry.file());
                }
            }
        }
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Registry entry.
     *
     * @param file        local path
     * @param contentType response content type
     * @param expiresAt   token expiry timestamp
     */
    public record Entry(Path file, String contentType, Instant expiresAt) {
    }
}
