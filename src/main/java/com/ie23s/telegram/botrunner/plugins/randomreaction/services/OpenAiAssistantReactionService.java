package com.ie23s.telegram.botrunner.plugins.randomreaction.services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ie23s.telegram.botrunner.plugins.openai.services.OpenAIAssistantService;
import com.ie23s.telegram.botrunner.plugins.randomreaction.ReactionsProperties;
import org.apache.logging.log4j.LogManager;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calls a configured OpenAI Assistant (Assistants API v2) and parses a strict JSON output:
 * {"profanity": true, "matches": ["f u c k"]}.
 *
 * <p>Config:
 * <ul>
 *   <li>{@code moderation.assistant_id} (required)</li>
 *   <li>{@code spring.ai.openai.api-key} or env {@code OPENAI_API_KEY} (required)</li>
 *   <li>{@code spring.ai.openai.base-url} (optional, defaults to https://api.openai.com/v1)</li>
 * </ul>
 */
@Service
public class OpenAiAssistantReactionService {

    private static final Map<String, Object> REACTION_SCHEMA = Map.of(
            "type", "object",
            "properties", Map.of(
                    "reaction", Map.of(
                            "type", "string",
                            "description", "The reaction as a string."
                    )
            ),
            "required", List.of("reaction"),
            "additionalProperties", false
    );

    private final OpenAIAssistantService assistant;
    private final ObjectMapper objectMapper;
    private final ReactionsProperties props;

    public OpenAiAssistantReactionService(
            OpenAIAssistantService assistant,
            ReactionsProperties props,
            ObjectMapper objectMapper
    ) {
        this.assistant = assistant;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    /**
     * Sends {@code userText} to the configured assistant and returns parsed JSON result.
     *
     * @param message   plain user text
     * @param reactions plain user text
     * @return parsed assistant output
     */
    public ReactionCheckResult checkText(String message, List<String> reactions) {
        if (!props.isAiUsing()) {
            return null;
        }

        if (!StringUtils.hasText(message)) {
            return new ReactionCheckResult(null);
        }

        if (!StringUtils.hasText(props.getAssistantId())) {
            throw new IllegalStateException("moderation.assistant_id is missing.");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("message", message);
        map.put("available_reactions", reactions);

        String textForAssistant = null;
        try {
            textForAssistant = objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            LogManager.getLogger().warn("Failed to serialize payload to JSON", e);
            return new ReactionCheckResult(null);
        }
        OpenAIAssistantService.CreateThreadAndRunRequest req =
                OpenAIAssistantService.CreateThreadAndRunRequest.forSingleUserMessageJsonSchema(
                        props.getAssistantId(),
                        "Return ONLY valid JSON. Analyze the user's text and select a reaction",
                        "reaction",
                        REACTION_SCHEMA,
                        textForAssistant
                );

        String assistantJson = assistant.runAndGetAssistantText(req, props.getTimeout(), props.getPollInterval());
        return parseStrictJson(assistantJson);
    }

    private ReactionCheckResult parseStrictJson(String assistantOutput) {
        String json = assistantOutput;

        int start = json.indexOf('{');
        int end = json.lastIndexOf('}');
        if (start >= 0 && end > start) {
            json = json.substring(start, end + 1);
        }

        try {
            return objectMapper.readValue(json, ReactionCheckResult.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse assistant JSON: " + json, e);
        }
    }

    /**
     * Expected assistant output schema.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ReactionCheckResult(String reaction) {
    }

}
