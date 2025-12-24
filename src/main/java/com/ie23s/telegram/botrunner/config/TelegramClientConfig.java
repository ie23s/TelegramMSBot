package com.ie23s.telegram.botrunner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Configuration
public class TelegramClientConfig {

    @Bean
    public TelegramClient telegramClient(BotProperties props) {
        if (props.token() == null || props.token().isBlank()) {
            throw new IllegalStateException("bot.token is empty. Set BOT_TOKEN environment variable.");
        }
        return new OkHttpTelegramClient(props.token());
    }
}
