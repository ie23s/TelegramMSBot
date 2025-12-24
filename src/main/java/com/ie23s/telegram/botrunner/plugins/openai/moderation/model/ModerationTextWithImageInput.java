package com.ie23s.telegram.botrunner.plugins.openai.moderation.model;

import java.util.Objects;

/**
 * Combined moderation input: text + image.
 *
 * <p>Typical use-case: moderate an image with a textual context/caption.
 *
 * @param text  validated text input (non-null)
 * @param image validated image input (non-null)
 */
public record ModerationTextWithImageInput(ModerationTextInput text, ModerationImageInput image)
        implements ModerationInput {

    /**
     * Creates a validated combined input.
     *
     * @throws NullPointerException if any argument is null
     */
    public ModerationTextWithImageInput {
        Objects.requireNonNull(text, "text must not be null");
        Objects.requireNonNull(image, "image must not be null");
    }
}
