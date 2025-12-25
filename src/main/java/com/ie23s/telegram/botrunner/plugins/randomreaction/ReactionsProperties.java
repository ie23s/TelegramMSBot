package com.ie23s.telegram.botrunner.plugins.randomreaction;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * reactions.* properties.
 */
@Component
@ConfigurationProperties(prefix = "reactions")
public class ReactionsProperties {

    private boolean enabled;
    private float probability;
    private boolean aiUsing;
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public float getProbability() {
        return probability;
    }

    public void setProbability(float probability) {
        this.probability = probability;
    }

    public boolean isAiUsing() {
        return aiUsing;
    }

    public void setAiUsing(boolean aiUsing) {
        this.aiUsing = aiUsing;
    }
}