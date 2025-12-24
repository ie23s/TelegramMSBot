package com.ie23s.telegram.botrunner.listeners;

import com.ie23s.telegram.botrunner.events.TelegramReplyRequestedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class ReplySenderListener {

    private final TelegramClient telegramClient;
    private final Logger log = LogManager.getLogger();

    public ReplySenderListener(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @EventListener
    public void onReply(TelegramReplyRequestedEvent event) {
        if (event.chatId() == null || event.text() == null) {
            return;
        }

        SendMessage.SendMessageBuilder<?, ?> msg = SendMessage.builder()
                .chatId(event.chatId().toString())
                .parseMode(ParseMode.MARKDOWNV2)
                .text(event.text());

        if (event.replay()) {
            msg.replyToMessageId(event.messageId());
        }

        try {
            telegramClient.execute(msg.build());
        } catch (TelegramApiException e) {
            log.warn(e);
        }
    }
}
