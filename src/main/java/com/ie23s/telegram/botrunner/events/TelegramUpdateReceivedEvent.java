package com.ie23s.telegram.botrunner.events;

import org.telegram.telegrambots.meta.api.objects.Update;

public record TelegramUpdateReceivedEvent(Update update) {
}
