package com.ie23s.telegram.botrunner.plugins.tempfiles.delivery;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Publishes a local temporary file as a one-time HTTPS URL.
 *
 * <h2>Contract</h2>
 * <ul>
 *   <li>{@link #publish(Path, String, Duration)} registers an existing local file and returns a token URL.</li>
 *   <li>The first successful GET to that URL must stream the file, then delete it.</li>
 *   <li>Tokens may expire; expired unused registrations should be cleaned up (best-effort).</li>
 * </ul>
 */
public interface TempFilePublisher {

    /**
     * Registers a local file for one-time delivery.
     *
     * @param file        path to an existing local file
     * @param contentType response MIME type (e.g. {@code image/jpeg})
     * @param ttl         time-to-live for unused token; if null, implementation default is applied
     * @return one-time HTTPS URL
     */
    URI publish(Path file, String contentType, Duration ttl);

    /**
     * Best-effort cleanup for expired (unused) registrations.
     */
    void cleanupExpired();
}
