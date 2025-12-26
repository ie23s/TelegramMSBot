package com.ie23s.telegram.botrunner.events;

public record TelegramCallbackReceived(int callbackId, long chatId, long userId, int messageId) {
}
