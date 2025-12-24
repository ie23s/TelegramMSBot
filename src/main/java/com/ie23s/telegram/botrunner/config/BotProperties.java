package com.ie23s.telegram.botrunner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bot")
public record BotProperties(
        String token,
        String webhookBaseUrl,
        String webhookPath,
        boolean registerWebhook
) {
}
