package com.ie23s.telegram.botrunner.plugins.openai.moderation.services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Calls an OpenAI Assistant (Assistants API v2) and parses a strict JSON output:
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
public class OpenAiAssistantModerationService {

    private static final String DEFAULT_BASE_URL = "https://api.openai.com/v1";
    private static final String OPENAI_BETA_HEADER_VALUE = "assistants=v2";

    private final RestClient rest;
    private final ObjectMapper objectMapper;
    private final ModerationAssistantProperties props;

    public OpenAiAssistantModerationService(
            ModerationAssistantProperties props,
            ObjectMapper objectMapper,
            @Value("${spring.ai.openai.api-key:${OPENAI_API_KEY:}}") String apiKey,
            @Value("${spring.ai.openai.base-url:" + DEFAULT_BASE_URL + "}") String baseUrl
    ) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("OpenAI API key is missing. Set spring.ai.openai.api-key or OPENAI_API_KEY.");
        }
        this.props = props;
        this.objectMapper = objectMapper;
        this.rest = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("OpenAI-Beta", OPENAI_BETA_HEADER_VALUE)
                .build();
    }

    /**
     * Sends {@code userText} to the configured assistant and returns parsed JSON result.
     *
     * @param userText plain user text
     * @return parsed assistant output
     */
    public ProfanityCheckResult checkText(String userText) {
        if (!StringUtils.hasText(userText)) {
            return new ProfanityCheckResult(false, List.of());
        }

        CreateThreadAndRunRequest req = CreateThreadAndRunRequest.forUserMessage(
                props.getAssistantId(),
                "Return ONLY valid JSON matching the schema. Analyze the user's text and detect profanity. " +
                        "If profanity is present, set profanity=true and list exact matched substrings in matches.",
                userText
        );

        RunObject run = rest.post()
                .uri("/threads/runs")
                .body(req)
                .retrieve()
                .body(RunObject.class);

        if (run == null || !StringUtils.hasText(run.thread_id) || !StringUtils.hasText(run.id)) {
            throw new IllegalStateException("OpenAI returned empty run/thread identifiers.");
        }

        RunObject finalRun = waitForTerminalRun(run.thread_id, run.id);

        if ("failed".equals(finalRun.status) || "cancelled".equals(finalRun.status) || "incomplete".equals(finalRun.status)) {
            String err = (finalRun.last_error != null) ? (finalRun.last_error.code + ": " + finalRun.last_error.message) : "unknown";
            throw new IllegalStateException("Run did not complete successfully. status=" + finalRun.status + ", error=" + err);
        }
        if (!"completed".equals(finalRun.status)) {
            throw new IllegalStateException("Unexpected terminal run status: " + finalRun.status);
        }

        String assistantJson = fetchAssistantJsonFromMessages(run.thread_id, run.id);
        return parseStrictJson(assistantJson);
    }

    private RunObject waitForTerminalRun(String threadId, String runId) {
        long deadlineNanos = System.nanoTime() + props.getTimeout().toNanos();

        while (System.nanoTime() < deadlineNanos) {
            RunObject r = rest.get()
                    .uri("/threads/{thread_id}/runs/{run_id}", threadId, runId)
                    .retrieve()
                    .body(RunObject.class);

            if (r == null || !StringUtils.hasText(r.status)) {
                throw new IllegalStateException("OpenAI returned empty run status.");
            }

            if (isTerminal(r.status)) {
                return r;
            }

            if ("requires_action".equals(r.status)) {
                throw new IllegalStateException("Run requires_action. This service does not handle tool calls.");
            }

            sleep(props.getPollInterval());
        }

        throw new IllegalStateException("Timed out waiting for run completion (timeout=" + props.getTimeout() + ").");
    }

    private boolean isTerminal(String status) {
        return "completed".equals(status) || "failed".equals(status) || "cancelled".equals(status) || "incomplete".equals(status) || "expired".equals(status);
    }

    private String fetchAssistantJsonFromMessages(String threadId, String runId) {
        MessageListResponse list = rest.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/threads/{thread_id}/messages")
                        .queryParam("run_id", runId)
                        .queryParam("order", "desc")
                        .queryParam("limit", 20)
                        .build(threadId))
                .retrieve()
                .body(MessageListResponse.class);

        if (list.data == null || list.data.isEmpty()) {
            throw new IllegalStateException("No messages returned for run_id=" + runId);
        }

        for (ThreadMessage m : list.data) {
            if (!"assistant".equals(m.role) || m.content == null) {
                continue;
            }
            String text = extractAllText(m.content);
            if (StringUtils.hasText(text)) {
                return text.trim();
            }
        }

        throw new IllegalStateException("Assistant message not found for run_id=" + runId);
    }

    private String extractAllText(List<MessageContent> content) {
        StringBuilder sb = new StringBuilder();
        for (MessageContent c : content) {
            if (c == null || !"text".equals(c.type) || c.text == null || c.text.value == null) {
                continue;
            }
            if (!sb.isEmpty()) sb.append('\n');
            sb.append(c.text.value);
        }
        return sb.toString();
    }

    private ProfanityCheckResult parseStrictJson(String assistantOutput) {
        String json = assistantOutput;

        // Fallback: strip non-JSON wrappers if the assistant still returned extra text.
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

    private void sleep(Duration d) {
        try {
            Thread.sleep(Math.max(1L, d.toMillis()));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for run completion.", ie);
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

    // ---------------- OpenAI DTOs (minimal) ----------------

    /**
     * POST /v1/threads/runs request payload.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class CreateThreadAndRunRequest {
        public String assistant_id;
        public String instructions;
        public Object response_format;
        public ThreadCreateOptions thread;

        public static CreateThreadAndRunRequest forUserMessage(String assistantId, String instructions, String userText) {
            CreateThreadAndRunRequest r = new CreateThreadAndRunRequest();
            r.assistant_id = assistantId;
            r.instructions = instructions;
            r.response_format = ResponseFormat.jsonSchema(
                    "profanity_check",
                    Map.of(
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
                    )
            );
            r.thread = ThreadCreateOptions.withMessages(List.of(
                    new ThreadMessageInput("user", userText)
            ));
            return r;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class ResponseFormat {
        public String type;
        public Object json_schema;

        public static ResponseFormat jsonSchema(String name, Object schema) {
            ResponseFormat rf = new ResponseFormat();
            rf.type = "json_schema";
            rf.json_schema = Map.of(
                    "name", name,
                    "strict", true,
                    "schema", schema
            );
            return rf;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class ThreadCreateOptions {
        public List<ThreadMessageInput> messages;

        public static ThreadCreateOptions withMessages(List<ThreadMessageInput> messages) {
            ThreadCreateOptions t = new ThreadCreateOptions();
            t.messages = messages;
            return t;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class ThreadMessageInput {
        public String role;
        public Object content;

        public ThreadMessageInput() {
        }

        public ThreadMessageInput(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }

    /**
     * Run object returned by /threads/runs and /threads/{thread}/runs/{run}.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class RunObject {
        public String id;
        public String thread_id;
        public String status;
        public RunLastError last_error;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class RunLastError {
        public String code;
        public String message;
    }

    /**
     * GET /threads/{thread}/messages list response.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class MessageListResponse {
        public List<ThreadMessage> data;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class ThreadMessage {
        public String id;
        public String role;
        public List<MessageContent> content;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class MessageContent {
        public String type;
        public MessageText text;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class MessageText {
        public String value;
    }
}
