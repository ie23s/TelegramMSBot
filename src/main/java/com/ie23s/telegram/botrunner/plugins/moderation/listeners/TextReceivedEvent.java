package com.ie23s.telegram.botrunner.plugins.moderation.listeners;

import com.ie23s.telegram.botrunner.events.TelegramTextMessageReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.services.ModerationService;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.services.OpenAiAssistantModerationService;
import com.ie23s.telegram.botrunner.services.LangService;
import com.ie23s.telegram.botrunner.utils.MarkdownUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class TextReceivedEvent {
    private final ModerationService moderationService;
    private final OpenAiAssistantModerationService openAiAssistantModerationService;
    private final LangService langService;
    private final TelegramClient telegramClient;
    private final Logger log = LogManager.getLogger();

    public TextReceivedEvent(ModerationService moderationService, OpenAiAssistantModerationService openAiAssistantModerationService, LangService langService, TelegramClient telegramClient) {
        this.moderationService = moderationService;
        this.openAiAssistantModerationService = openAiAssistantModerationService;
        this.langService = langService;
        this.telegramClient = telegramClient;
    }

    @Order(10)
    @EventListener
    public void onText(TelegramTextMessageReceivedEvent event) {
        if (event.isCanceled()) {
            return;
        }

        if (event.messageData().getChat() == null || event.messageData().getChat().getModeration() == Chat.ModerationTypes.none) {
            return;
        }

        if (event.messageData().getChat().getModeration() == Chat.ModerationTypes.selected
                && !event.messageData().getChatUser().getParam("chat.moderation.moderated").getBoolean(false)) {
            return;
        }

        OpenAiAssistantModerationService.ProfanityCheckResult profanityCheckResult = openAiAssistantModerationService.checkText(event.text());
        if (profanityCheckResult.profanity()) {
            String message = event.messageData().getChatUser().getParam("chat.moderation.message",
                    langService.t(event.messageData().getChat().getLang(), "moderation.default_message")).getString();
            message = MarkdownUtils.sterilizeMarkdown(message);
            message = message.replace("\\{user\\}", event.messageData().getChatUser().getMention());
            event.setReplay(message);


            DeleteMessage deleteMessage = DeleteMessage.builder()
                    .messageId(event.messageId())
                    .chatId(event.messageData().getChat().getChatId())
                    .build();
            try {
                telegramClient.execute(deleteMessage);
            } catch (TelegramApiException e) {
                log.warn(e);
            }
        }
    }
}
