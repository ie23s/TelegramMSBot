package com.ie23s.telegram.botrunner.events;

import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

public record TelegramCallbackQueryReceived(CallbackQuery callbackQuery) {
}
