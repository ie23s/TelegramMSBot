package com.ie23s.telegram.botrunner.plugins.openai.moderation.model;

/**
 * Text-only moderation input.
 *
 * <p>Constraints:
 * <ul>
 *   <li>{@code text} must be non-null and non-blank</li>
 * </ul>
 *
 * @param text text to be moderated
 */
public record ModerationTextInput(String text) implements ModerationInput {

    /**
     * Creates a validated {@link ModerationTextInput}.
     *
     * @throws IllegalArgumentException if {@code text} is null or blank
     */
    public ModerationTextInput {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text must not be null/blank");
        }
    }
}
