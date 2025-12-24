package com.ie23s.telegram.botrunner.events;

public record TelegramReplyRequestedEvent(Long chatId, Integer messageId, String text, boolean replay) {
}
