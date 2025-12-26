package com.ie23s.telegram.botrunner.plugins.openai.moderation.services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ie23s.telegram.botrunner.plugins.openai.services.OpenAIAssistantService;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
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
 *   <li>{@code spring.ai.openai.base-url} (optional, defaults to <a href="https://api.openai.com/v1">...</a>)</li>
 * </ul>
 */
@Service
public class OpenAiAssistantModerationService {

    private static final Map<String, Object> PROFANITY_CHECK_SCHEMA = Map.of(
            "type", "object",
            "additionalProperties", false,
            "properties", Map.of(
                    "profanity", Map.of("type", "boolean"),
                    "matches", Map.of(
                            "type", "array",
                            "items", Map.of("type", "string")
                    )
            ),
            "required", List.of("profanity", "matches")
    );

    private final OpenAIAssistantService assistant;
    private final ObjectMapper objectMapper;
    private final ModerationAssistantProperties props;

    public OpenAiAssistantModerationService(
            OpenAIAssistantService assistant,
            ModerationAssistantProperties props,
            ObjectMapper objectMapper
    ) {
        this.assistant = assistant;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    /**
     * Sends {@code userText} to the configured assistant and returns parsed JSON result.
     *
     * @param userText plain user text
     * @return parsed assistant output
     */
    public ProfanityCheckResult checkText(String userText) throws IllegalStateException {
        if (!StringUtils.hasText(userText)) {
            return new ProfanityCheckResult(false, List.of());
        }
        if (!StringUtils.hasText(props.getAssistantId())) {
            throw new IllegalStateException("moderation.assistant_id is missing.");
        }

        OpenAIAssistantService.CreateThreadAndRunRequest req =
                OpenAIAssistantService.CreateThreadAndRunRequest.forSingleUserMessageJsonSchema(
                        props.getAssistantId(),
                        "Return ONLY valid JSON matching the schema. Analyze the user's text and detect profanity. " +
                                "If profanity is present, set profanity=true and list exact matched substrings in matches.",
                        "profanity_check",
                        PROFANITY_CHECK_SCHEMA,
                        userText
                );

        String assistantJson = assistant.runAndGetAssistantText(req, props.getTimeout(), props.getPollInterval());
        return parseStrictJson(assistantJson);
    }

    private ProfanityCheckResult parseStrictJson(String assistantOutput) {
        String json = assistantOutput;

        int start = json.indexOf('{');
        int end = json.lastIndexOf('}');
        if (start >= 0 && end > start) {
            json = json.substring(start, end + 1);
        }

        try {
            return objectMapper.readValue(json, ProfanityCheckResult.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse assistant JSON: " + json, e);
        }
    }

    /**
     * Expected assistant output schema.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ProfanityCheckResult(boolean profanity, List<String> matches) {
        public ProfanityCheckResult {
            matches = (matches == null) ? List.of() : List.copyOf(matches);
        }
    }

    /**
     * moderation.* properties.
     */
    @Component
    @ConfigurationProperties(prefix = "moderation")
    public static class ModerationAssistantProperties {

        /**
         * OpenAI assistant id, e.g. "asst_xxx".
         */
        private String assistantId;

        /**
         * Max time to wait for a run to finish.
         */
        private Duration timeout = Duration.ofSeconds(30);

        /**
         * Poll interval for run status.
         */
        private Duration pollInterval = Duration.ofMillis(250);

        public String getAssistantId() {
            return assistantId;
        }

        public void setAssistantId(String assistantId) {
            this.assistantId = assistantId;
        }

        public Duration getTimeout() {
            return timeout;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }

        public Duration getPollInterval() {
            return pollInterval;
        }

        public void setPollInterval(Duration pollInterval) {
            this.pollInterval = pollInterval;
        }
    }
}
