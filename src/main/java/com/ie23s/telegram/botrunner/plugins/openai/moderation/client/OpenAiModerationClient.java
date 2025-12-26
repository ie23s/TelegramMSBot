package com.ie23s.telegram.botrunner.plugins.openai.moderation.client;

import com.ie23s.telegram.botrunner.plugins.moderation.api.OpenAiModerationRequest;
import com.ie23s.telegram.botrunner.plugins.moderation.api.OpenAiModerationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Minimal OpenAI Moderations HTTP client.
 *
 * <p>This client calls {@code POST https://api.openai.com/v1/moderations}.
 *
 * <p>Configuration:
 * <ul>
 *   <li>API key: {@code spring.ai.openai.api-key}</li>
 *   <li>Model: {@code openai.moderation.model} (default {@code omni-moderation-latest})</li>
 * </ul>
 *
 * <p>Thread-safety: this component is stateless after construction and safe for concurrent use.
 */
@Component
public class OpenAiModerationClient {

    private final RestClient restClient;
    private final String model;

    /**
     * Creates the client with an internally configured {@link RestClient}.
     *
     * @param restClientBuilder RestClient builder from Spring (spring-boot-starter-web)
     * @param apiKey            OpenAI API key
     * @param model             moderation model name
     */
    public OpenAiModerationClient(
            RestClient.Builder restClientBuilder,
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${openai.moderation.model:omni-moderation-latest}") String model
    ) {
        this.restClient = restClientBuilder
                .baseUrl("https://api.openai.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.model = model;
    }

    /**
     * Moderates text-only input.
     *
     * @param text non-empty text
     * @return OpenAI response dto
     */
    public OpenAiModerationResponse moderateText(String text) {
        return post(OpenAiModerationRequest.text(model, text));
    }

    /**
     * Moderates an image-only input.
     *
     * @param imageUrl public URL or base64 data URL
     * @return OpenAI response dto
     */
    public OpenAiModerationResponse moderateImage(String imageUrl) {
        return post(OpenAiModerationRequest.imageOnly(model, imageUrl));
    }

    /**
     * Moderates combined text + image input.
     *
     * @param text     non-empty text
     * @param imageUrl public URL or base64 data URL
     * @return OpenAI response dto
     */
    public OpenAiModerationResponse moderateTextAndImage(String text, String imageUrl) {
        return post(OpenAiModerationRequest.textAndImage(model, text, imageUrl));
    }

    private OpenAiModerationResponse post(OpenAiModerationRequest req) {
        return restClient.post()
                .uri("/v1/moderations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(req)
                .retrieve()
                .body(OpenAiModerationResponse.class);
    }
}
