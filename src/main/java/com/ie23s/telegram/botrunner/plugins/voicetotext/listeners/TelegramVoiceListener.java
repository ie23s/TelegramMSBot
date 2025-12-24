package com.ie23s.telegram.botrunner.plugins.voicetotext.listeners;

import com.ethlo.time.DateTime;
import com.ie23s.telegram.botrunner.events.TelegramVideonoteReceivedEvent;
import com.ie23s.telegram.botrunner.events.TelegramVoiceReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.openai.services.TranscriptionService;
import com.ie23s.telegram.botrunner.plugins.voicetotext.entities.RTranscription;
import com.ie23s.telegram.botrunner.plugins.voicetotext.entities.Transcription;
import com.ie23s.telegram.botrunner.plugins.voicetotext.entities.TranscriptionType;
import com.ie23s.telegram.botrunner.plugins.voicetotext.events.TranscriptionEndedEvent;
import com.ie23s.telegram.botrunner.plugins.voicetotext.repositories.TranscriptionRepository;
import com.ie23s.telegram.botrunner.services.LangService;
import com.ie23s.telegram.botrunner.services.TelegramFileService;
import com.ie23s.telegram.botrunner.utils.AsyncEventPublisher;
import com.ie23s.telegram.botrunner.utils.MarkdownUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class TelegramVoiceListener {

    private final TelegramClient telegramClient;
    private final TelegramFileService telegramFileService;
    private final TranscriptionService transcriptionService;
    private final Logger log = LogManager.getLogger();
    private final AsyncEventPublisher publisher;
    private final LangService lang;

    private final TranscriptionRepository transcriptionRepository;

    public TelegramVoiceListener(TelegramClient telegramClient, TelegramFileService telegramFileService, TranscriptionService transcriptionService, AsyncEventPublisher publisher, LangService lang, TranscriptionRepository transcriptionRepository) {
        this.telegramClient = telegramClient;
        this.telegramFileService = telegramFileService;
        this.transcriptionService = transcriptionService;
        this.publisher = publisher;
        this.lang = lang;
        this.transcriptionRepository = transcriptionRepository;
    }

    @EventListener
    public void onVoice(TelegramVoiceReceivedEvent event) {
        int messageId = 0;
        try {
            messageId = sendMessage(event.chat().getId().toString(),
                    event.messageId(), lang.t(event.messageData().getChat().getLang(), "transcription.waiting"));
        } catch (TelegramApiException e) {
            log.log(Level.ALL, e);
            return;
        }
        Transcription transcription = new Transcription(event.chat(),
                event.messageId(),
                event.sender().getId(),
                messageId,
                event.duration(),
                TranscriptionType.voice,
                event.messageData());

        updateWaitingMessage(transcription);

        String text = null;

        try {
            Resource r = telegramFileService.downloadAsResource(event.fileId());
            text = transcriptionService.transcribeAudio(r);
        } catch (TelegramApiException e) {
            log.log(Level.ALL, e);
        }

        RTranscription rTranscription = transcription.end(text);
        transcriptionRepository.save(rTranscription).subscribe(
                saved -> log.debug("transcription inserted id={}", saved.getId()),
                err -> log.error("transcription insert failed", err)
        );

        publisher.publishAsync(new TranscriptionEndedEvent(transcription));

    }

    @EventListener
    public void onVideo(TelegramVideonoteReceivedEvent event)
            throws TelegramApiException {

        int messageId = 0;
        try {
            messageId = sendMessage(event.chat().getId().toString(),
                    event.messageId(), lang.t(event.messageData().getChat().getLang(), "transcription.waiting"));
        } catch (TelegramApiException e) {
            log.log(Level.ALL, e);
            return;
        }

        Transcription transcription = new Transcription(event.chat(),
                event.messageId(),
                event.sender().getId(),
                messageId,
                event.duration(),
                TranscriptionType.voice,
                event.messageData());

        updateWaitingMessage(transcription);

        String text = null;

        try {
            Resource r = telegramFileService.downloadAsResource(event.fileId());
            text = transcriptionService.transcribeAudio(r);
        } catch (TelegramApiException e) {
            log.log(Level.ALL, e);
        }

        RTranscription rTranscription = transcription.end(text);
        transcriptionRepository.save(rTranscription).subscribe(
                saved -> log.debug("transcription inserted id={}", saved.getId()),
                err -> log.error("transcription insert failed", err)
        );

        publisher.publishAsync(new TranscriptionEndedEvent(transcription));


    }

    @EventListener
    public void onTranscriptionEnded(TranscriptionEndedEvent event) {

        Transcription transcription = event.transcription();
        while (!transcription.getScheduledFuture().isDone()) ;
        try {
            editMessage(transcription.getChat().getId().toString(),
                    transcription.getSentMessageId(), transcription.getTranscription(), true);
        } catch (TelegramApiException e) {
            log.log(Level.ALL, e);
        }
    }

    private void updateWaitingMessage(Transcription transcription) {
        ThreadPoolTaskScheduler ts = new ThreadPoolTaskScheduler();
        ts.setPoolSize(1); // sequential execution
        ts.initialize();

        int maxRuns = 11;
        AtomicInteger runs = new AtomicInteger(0);

        final ScheduledFuture<?>[] ref = new ScheduledFuture<?>[1];

        ref[0] = ts.scheduleWithFixedDelay(() -> {
            int n = runs.incrementAndGet();
            try {
                editMessage(transcription.getChat().getId().toString(), transcription.getSentMessageId(), lang.t(transcription.getMessageData().getChat().getLang(), "transcription.waiting_dots", "\\.".repeat(Math.max(0, ((n + 1) % 4)))), false);
            } catch (TelegramApiException e) {
                log.warn(e);
            } finally {
                if (n >= maxRuns) {
                    ref[0].cancel(false);
                }
            }
        }, Instant.now().plusMillis(700), Duration.ofMillis(700));

        transcription.setScheduledFuture(ref[0]);
    }

    private String prepareText(String text) {

        if (text == null || text.trim().isEmpty()) {
            text = "_Not recognized_";
        } else {
            text = MarkdownUtils.sterilizeMarkdown(text);
            text = MarkdownUtils.quoteLines(text);
        }
        return text;
    }

    private int sendMessage(String chatId, int messageId, String text) throws TelegramApiException {
        SendMessage msg = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyToMessageId(messageId)
                .parseMode(ParseMode.MARKDOWNV2)
                .build();

        return telegramClient.execute(msg).getMessageId();
    }

    private void editMessage(String chatId, int messageId, String text, boolean isQuote) throws TelegramApiException {
        if (isQuote) {
            text = prepareText(text);
        }
        EditMessageText msg =
                EditMessageText.builder()
                        .chatId(chatId)
                        .messageId(messageId)
                        .parseMode(ParseMode.MARKDOWNV2)
                        .text(text)
                        .build();

        telegramClient.execute(msg);
    }
}
