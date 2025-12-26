package com.ie23s.telegram.botrunner.plugins.openai.moderation.services;

import com.ie23s.telegram.botrunner.plugins.moderation.api.OpenAiModerationResponse;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.client.OpenAiModerationClient;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.model.ModerationImageInput;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.model.ModerationTextInput;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.model.ModerationTextWithImageInput;
import org.springframework.ai.moderation.ModerationModel;
import org.springframework.ai.moderation.ModerationPrompt;
import org.springframework.ai.moderation.ModerationResponse;
import org.springframework.stereotype.Service;

/**
 * Public facade for moderation in this plugin.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Text moderation via Spring AI {@link ModerationModel}</li>
 *   <li>Image and text+image moderation via {@link OpenAiModerationClient}</li>
 * </ul>
 *
 * <p>Why two implementations:
 * <ul>
 *   <li>Spring AI moderation path provides a portable API for text moderation.</li>
 *   <li>OpenAI moderation endpoint supports images; this plugin uses a dedicated REST client for that.</li>
 * </ul>
 *
 * <p>Thread-safety: stateless after construction; safe for concurrent use.
 */
@Service
public class ModerationService {

    private final ModerationModel moderationModel;
    private final OpenAiModerationClient openAiClient;

    /**
     * Creates the moderation facade.
     *
     * @param moderationModel Spring AI moderation model bean
     * @param openAiClient    OpenAI REST moderation client
     */
    public ModerationService(ModerationModel moderationModel, OpenAiModerationClient openAiClient) {
        this.moderationModel = moderationModel;
        this.openAiClient = openAiClient;
    }

    /**
     * Moderates text using Spring AI.
     *
     * @param input validated input
     * @return Spring AI moderation response
     */
    public ModerationResponse moderateText(ModerationTextInput input) {
        return moderationModel.call(new ModerationPrompt(input.text()));
    }

    /**
     * Moderates an image using OpenAI {@code /v1/moderations}.
     *
     * @param input validated input
     * @return OpenAI moderation response dto
     */
    public OpenAiModerationResponse moderateImage(ModerationImageInput input) {
        return openAiClient.moderateImage(input.imageUrl());
    }

    /**
     * Moderates combined text + image using OpenAI {@code /v1/moderations}.
     *
     * @param input validated input
     * @return OpenAI moderation response dto
     */
    public OpenAiModerationResponse moderateTextWithImage(ModerationTextWithImageInput input) {
        return openAiClient.moderateTextAndImage(input.text().text(), input.image().imageUrl());
    }
}
