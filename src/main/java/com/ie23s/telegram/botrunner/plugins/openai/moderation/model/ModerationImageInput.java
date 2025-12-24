package com.ie23s.telegram.botrunner.plugins.openai.moderation.model;

import java.util.Objects;

/**
 * Image moderation input.
 *
 * <p>OpenAI moderations accepts images as an {@code image_url} object:
 * <ul>
 *   <li>public URL: {@code https://...}</li>
 *   <li>base64 data URL: {@code data:image/jpeg;base64,...}</li>
 * </ul>
 *
 * <p>This class stores the final URL string that will be sent as {@code image_url.url}.
 *
 * <p>Important:
 * <ul>
 *   <li>This implementation intentionally does not read {@code Resource} or files.</li>
 *   <li>If you need to moderate a Telegram-downloaded image, convert it to a base64 data URL outside this module.</li>
 * </ul>
 */
public final class ModerationImageInput implements ModerationInput {

    private final String imageUrl;

    private ModerationImageInput(String imageUrl) {
        this.imageUrl = Objects.requireNonNull(imageUrl, "imageUrl must not be null");
        if (this.imageUrl.isBlank()) {
            throw new IllegalArgumentException("imageUrl must not be blank");
        }
    }

    /**
     * Creates an image moderation input from a URL.
     *
     * @param imageUrl public URL ({@code https://...}) or base64 data URL ({@code data:image/...;base64,...})
     * @return validated image input
     * @throws NullPointerException     if {@code imageUrl} is null
     * @throws IllegalArgumentException if {@code imageUrl} is blank
     */
    public static ModerationImageInput fromUrl(String imageUrl) {
        return new ModerationImageInput(imageUrl);
    }

    /**
     * Returns the URL string to be used as {@code image_url.url}.
     *
     * @return public URL or base64 data URL
     */
    public String imageUrl() {
        return imageUrl;
    }
}
