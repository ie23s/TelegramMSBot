package com.ie23s.telegram.botrunner.events;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public record TelegramMessageReceivedEvent(Message message) {
}
