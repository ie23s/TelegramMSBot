package com.ie23s.telegram.botrunner.plugins.openai.moderation.model;

/**
 * Marker interface for inputs supported by the moderation module.
 *
 * <p>This module supports three input shapes:
 * <ul>
 *   <li>{@link ModerationTextInput}: text-only moderation</li>
 *   <li>{@link ModerationImageInput}: image-only moderation (URL or base64 data URL)</li>
 *   <li>{@link ModerationTextWithImageInput}: text + image moderation</li>
 * </ul>
 *
 * <p>Design notes:
 * <ul>
 *   <li>Use this sealed hierarchy to keep public API strict and explicit.</li>
 *   <li>Validation is done at construction time for predictable failures.</li>
 * </ul>
 */
public sealed interface ModerationInput permits ModerationImageInput, ModerationTextInput, ModerationTextWithImageInput {
}
