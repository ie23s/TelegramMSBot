/**
 * Temporary file delivery plugin.
 *
 * <p>Provides an HTTPS endpoint that can serve a local file by a one-time token URL and delete the file after serving.
 *
 * <h2>Use-cases</h2>
 * <ul>
 *   <li>Expose Telegram-downloaded images as a one-time HTTPS URL for external services that require URL access.</li>
 *   <li>Avoid sending large files as base64 inside JSON requests.</li>
 * </ul>
 *
 * <h2>Core types</h2>
 * <ul>
 *   <li>{@link com.ie23s.telegram.botrunner.plugins.tempfiles.delivery.TempFilePublisher}</li>
 *   <li>{@link com.ie23s.telegram.botrunner.plugins.tempfiles.delivery.InMemoryTempFilePublisher}</li>
 *   <li>{@link com.ie23s.telegram.botrunner.plugins.tempfiles.delivery.TempFileController}</li>
 * </ul>
 */
package com.ie23s.telegram.botrunner.plugins.tempfiles;
