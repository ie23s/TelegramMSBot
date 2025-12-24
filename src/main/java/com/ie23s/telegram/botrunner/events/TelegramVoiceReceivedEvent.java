package com.ie23s.telegram.botrunner.events;

import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;

public record TelegramVoiceReceivedEvent(
        Chat chat,
        org.telegram.telegrambots.meta.api.objects.User sender,
        int messageId,
        String fileId,
        Integer duration,
        String mimeType,
        MessageData messageData) {
}
