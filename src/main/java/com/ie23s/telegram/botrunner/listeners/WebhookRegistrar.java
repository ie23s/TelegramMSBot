package com.ie23s.telegram.botrunner.listeners;

import com.ie23s.telegram.botrunner.config.BotProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class WebhookRegistrar implements ApplicationRunner {

    private final BotProperties props;
    private final TelegramClient telegramClient;

    public WebhookRegistrar(BotProperties props, TelegramClient telegramClient) {
        this.props = props;
        this.telegramClient = telegramClient;
    }

    @Override
    public void run(ApplicationArguments args) throws TelegramApiException {
        if (!props.registerWebhook()) {
            return;
        }
        if (props.webhookBaseUrl() == null || props.webhookBaseUrl().isBlank()) {
            // Not registering automatically: no public URL configured.
            return;
        }

        String base = props.webhookBaseUrl().endsWith("/")
                ? props.webhookBaseUrl().substring(0, props.webhookBaseUrl().length() - 1)
                : props.webhookBaseUrl();

        String path = (props.webhookPath() == null || props.webhookPath().isBlank())
                ? "/telegram/webhook"
                : props.webhookPath();

        String fullUrl = base + path;

        SetWebhook setWebhook = SetWebhook.builder()
                .url(fullUrl)
                .build();

        telegramClient.execute(setWebhook);
    }
}
