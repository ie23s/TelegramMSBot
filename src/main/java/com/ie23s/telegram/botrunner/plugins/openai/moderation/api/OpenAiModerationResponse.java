package com.ie23s.telegram.botrunner.plugins.moderation.api;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * DTO for OpenAI moderation response returned by {@code POST /v1/moderations}.
 *
 * <p>Most callers read {@code results.get(0)}.
 *
 * @param id      response id
 * @param model   model name
 * @param results list of results (usually size 1)
 */
public record OpenAiModerationResponse(
        @JsonProperty("id") String id,
        @JsonProperty("model") String model,
        @JsonProperty("results") List<Result> results
) {

    /**
     * One moderation result.
     *
     * @param flagged                   true if input is flagged
     * @param categories                boolean flags per category
     * @param categoryScores            numeric scores per category
     * @param categoryAppliedInputTypes which input types contributed to each category
     */
    public record Result(
            @JsonProperty("flagged") boolean flagged,
            @JsonProperty("categories") Map<String, Boolean> categories,
            @JsonProperty("category_scores") Map<String, Double> categoryScores,
            @JsonProperty("category_applied_input_types") Map<String, List<String>> categoryAppliedInputTypes
    ) {
    }
}
