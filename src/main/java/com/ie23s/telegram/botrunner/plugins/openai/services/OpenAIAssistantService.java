package com.ie23s.telegram.botrunner.plugins.openai.services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Low-level OpenAI Assistants API v2 client.
 *
 * <p>Config:
 * <ul>
 *   <li>{@code spring.ai.openai.api-key} or env {@code OPENAI_API_KEY} (required)</li>
 *   <li>{@code spring.ai.openai.base-url} (optional, defaults to <a href="https://api.openai.com/v1">...</a>)</li>
 * </ul>
 */
@Service
public class OpenAIAssistantService {

    private static final String DEFAULT_BASE_URL = "https://api.openai.com/v1";
    private static final String OPENAI_BETA_HEADER_VALUE = "assistants=v2";

    private final RestClient rest;

    public OpenAIAssistantService(
            @Value("${spring.ai.openai.api-key:${OPENAI_API_KEY:}}") String apiKey,
            @Value("${spring.ai.openai.base-url:" + DEFAULT_BASE_URL + "}") String baseUrl
    ) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("OpenAI API key is missing. Set spring.ai.openai.api-key or OPENAI_API_KEY.");
        }
        this.rest = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("OpenAI-Beta", OPENAI_BETA_HEADER_VALUE)
                .build();
    }

    /**
     * Creates a thread+run, waits until completion, and returns the assistant text for the run.
     *
     * @param req          request payload for POST /v1/threads/runs
     * @param timeout      max time to wait for terminal status
     * @param pollInterval run status polling interval
     * @return assistant text (raw, as returned by the assistant)
     */
    public String runAndGetAssistantText(CreateThreadAndRunRequest req, Duration timeout, Duration pollInterval)
            throws IllegalStateException {
        if (req == null || !StringUtils.hasText(req.assistant_id)) {
            throw new IllegalArgumentException("assistant_id is required.");
        }
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("timeout must be positive.");
        }
        if (pollInterval == null || pollInterval.isZero() || pollInterval.isNegative()) {
            throw new IllegalArgumentException("pollInterval must be positive.");
        }

        RunObject run = rest.post()
                .uri("/threads/runs")
                .body(req)
                .retrieve()
                .body(RunObject.class);

        if (!StringUtils.hasText(run.thread_id) || !StringUtils.hasText(run.id)) {
            throw new IllegalStateException("OpenAI returned empty run/thread identifiers.");
        }

        RunObject finalRun = waitForTerminalRun(run.thread_id, run.id, timeout, pollInterval);

        if ("failed".equals(finalRun.status) || "cancelled".equals(finalRun.status) || "incomplete".equals(finalRun.status)) {
            String err = (finalRun.last_error != null)
                    ? (finalRun.last_error.code + ": " + finalRun.last_error.message)
                    : "unknown";
            throw new IllegalStateException("Run did not complete successfully. status=" + finalRun.status + ", error=" + err);
        }
        if (!"completed".equals(finalRun.status)) {
            throw new IllegalStateException("Unexpected terminal run status: " + finalRun.status);
        }

        return fetchAssistantTextFromMessages(run.thread_id, run.id);
    }

    private RunObject waitForTerminalRun(String threadId, String runId, Duration timeout, Duration pollInterval)
            throws IllegalStateException {
        long deadlineNanos = System.nanoTime() + timeout.toNanos();

        while (System.nanoTime() < deadlineNanos) {
            RunObject r = rest.get()
                    .uri("/threads/{thread_id}/runs/{run_id}", threadId, runId)
                    .retrieve()
                    .body(RunObject.class);

            if (!StringUtils.hasText(r.status)) {
                throw new IllegalStateException("OpenAI returned empty run status.");
            }

            if (isTerminal(r.status)) {
                return r;
            }

            if ("requires_action".equals(r.status)) {
                throw new IllegalStateException("Run requires_action. This service does not handle tool calls.");
            }

            sleep(pollInterval);
        }

        throw new IllegalStateException("Timed out waiting for run completion (timeout=" + timeout + ").");
    }

    private boolean isTerminal(String status) {
        return "completed".equals(status)
                || "failed".equals(status)
                || "cancelled".equals(status)
                || "incomplete".equals(status)
                || "expired".equals(status);
    }

    private String fetchAssistantTextFromMessages(String threadId, String runId) {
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

    private void sleep(Duration d) {
        try {
            Thread.sleep(Math.max(1L, d.toMillis()));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for run completion.", ie);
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

        public static CreateThreadAndRunRequest forSingleUserMessage(
                String assistantId,
                String instructions,
                Object responseFormat,
                String userText
        ) {
            CreateThreadAndRunRequest r = new CreateThreadAndRunRequest();
            r.assistant_id = assistantId;
            r.instructions = instructions;
            r.response_format = responseFormat;
            r.thread = ThreadCreateOptions.withMessages(List.of(
                    new ThreadMessageInput("user", userText)
            ));
            return r;
        }

        public static CreateThreadAndRunRequest forSingleUserMessageJsonSchema(
                String assistantId,
                String instructions,
                String schemaName,
                Object schema,
                String userText
        ) {
            return forSingleUserMessage(
                    assistantId,
                    instructions,
                    ResponseFormat.jsonSchema(schemaName, schema),
                    userText
            );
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
