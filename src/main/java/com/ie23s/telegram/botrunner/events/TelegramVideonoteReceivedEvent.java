package com.ie23s.telegram.botrunner.events;

import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;

public record TelegramVideonoteReceivedEvent(
        Chat chat,
        User sender,
        int messageId,
        String fileId,
        Integer duration,
        MessageData messageData) {
}
