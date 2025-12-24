package com.ie23s.telegram.botrunner.plugins.moderation.listeners;

import com.ie23s.telegram.botrunner.events.TelegramTextMessageReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.services.ModerationService;
import com.ie23s.telegram.botrunner.plugins.openai.moderation.services.OpenAiAssistantModerationService;
import com.ie23s.telegram.botrunner.plugins.voicetotext.entities.Transcription;
import com.ie23s.telegram.botrunner.plugins.voicetotext.events.TranscriptionEndedEvent;
import com.ie23s.telegram.botrunner.services.LangService;
import com.ie23s.telegram.botrunner.utils.MarkdownUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class VoiceReceivedEvent {
    private final ModerationService moderationService;
    private final OpenAiAssistantModerationService openAiAssistantModerationService;
    private final LangService langService;
    private final TelegramClient telegramClient;
    private final Logger log = LogManager.getLogger();

    public VoiceReceivedEvent(ModerationService moderationService, OpenAiAssistantModerationService openAiAssistantModerationService, LangService langService, TelegramClient telegramClient) {
        this.moderationService = moderationService;
        this.openAiAssistantModerationService = openAiAssistantModerationService;
        this.langService = langService;
        this.telegramClient = telegramClient;
    }

    @Order(10)
    @EventListener
    public void onText(TranscriptionEndedEvent event) {
        Transcription transcription = event.transcription();
        while (!transcription.getScheduledFuture().isDone()) ;

        MessageData messageData = event.transcription().getMessageData();
        if (messageData.getChat().getModeration() == Chat.ModerationTypes.none) {
            return;
        }

        if(messageData.getChat().getModeration() == Chat.ModerationTypes.selected
            && !messageData.getChatUser().getParam("moderation.moderated").getBoolean(false)) {
            return;
        }

        OpenAiAssistantModerationService.ProfanityCheckResult profanityCheckResult =
                openAiAssistantModerationService.checkText(event.transcription().getTranscription());
        if (profanityCheckResult.profanity()) {
            String message = messageData.getChatUser().getParam("moderation.message",
                    langService.t(messageData.getChat().getLang(), "moderation.default_message")).getString();
            message = MarkdownUtils.sterilizeMarkdown(message);
            message = message.replace("\\{user\\}", messageData.getChatUser().getMention());


            DeleteMessage deleteMessage = DeleteMessage.builder()
                    .messageId(messageData.getMessage().getMessageId())
                    .chatId(messageData.getChat().getChatId())
                    .build();
            DeleteMessage deleteBotMessage = DeleteMessage.builder()
                    .messageId(event.transcription().getSentMessageId())
                    .chatId(messageData.getChat().getChatId())
                    .build();
            SendMessage msg = SendMessage.builder()
                    .chatId(messageData.getChat().getChatId())
                    .parseMode(ParseMode.MARKDOWNV2)
                    .text(message)
                    .build();
            try {
                telegramClient.execute(deleteMessage);
            } catch (TelegramApiException e) {
                log.warn(e);
            }
            try {
                telegramClient.execute(deleteBotMessage);
            } catch (TelegramApiException e) {
                log.warn(e);
            }
            try {
                telegramClient.execute(msg);
            } catch (TelegramApiException e) {
                log.warn(e);
            }
        }
    }
}
