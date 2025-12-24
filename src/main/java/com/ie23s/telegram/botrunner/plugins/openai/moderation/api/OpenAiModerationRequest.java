package com.ie23s.telegram.botrunner.plugins.moderation.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO for OpenAI {@code POST /v1/moderations}.
 *
 * <p>Request schema:
 * <ul>
 *   <li>{@code model}: moderation model name</li>
 *   <li>{@code input}: either a plain string (text-only) or a list of typed items (text/image)</li>
 * </ul>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OpenAiModerationRequest(
        @JsonProperty("model") String model,
        @JsonProperty("input") Object input
) {

    /**
     * Creates a text-only request where {@code input} is a plain string.
     *
     * @param model model name
     * @param text  text input
     * @return request dto
     */
    public static OpenAiModerationRequest text(String model, String text) {
        return new OpenAiModerationRequest(model, text);
    }

    /**
     * Creates an image-only request.
     *
     * @param model    model name
     * @param imageUrl image URL (public URL or base64 data URL)
     * @return request dto
     */
    public static OpenAiModerationRequest imageOnly(String model, String imageUrl) {
        return new OpenAiModerationRequest(model, List.of(ModInputItem.image(imageUrl)));
    }

    /**
     * Creates a combined text + image request.
     *
     * @param model    model name
     * @param text     text input
     * @param imageUrl image URL (public URL or base64 data URL)
     * @return request dto
     */
    public static OpenAiModerationRequest textAndImage(String model, String text, String imageUrl) {
        return new OpenAiModerationRequest(model, List.of(
                ModInputItem.text(text),
                ModInputItem.image(imageUrl)
        ));
    }

    /**
     * One element of a typed {@code input} list.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ModInputItem(
            @JsonProperty("type") String type,
            @JsonProperty("text") String text,
            @JsonProperty("image_url") ImageUrl imageUrl
    ) {
        /**
         * Creates an item with {@code type="text"}.
         */
        public static ModInputItem text(String text) {
            return new ModInputItem("text", text, null);
        }

        /**
         * Creates an item with {@code type="image_url"}.
         */
        public static ModInputItem image(String url) {
            return new ModInputItem("image_url", null, new ImageUrl(url));
        }
    }

    /**
     * Wrapper object for {@code image_url}.
     *
     * @param url public URL or base64 data URL
     */
    public record ImageUrl(@JsonProperty("url") String url) {
    }
}
