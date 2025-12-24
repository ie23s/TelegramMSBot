package com.ie23s.telegram.botrunner.events;

import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;

public final class TelegramTextMessageReceivedEvent {
    private final Chat chat;
    private final Integer messageId;
    private final String text;
    private final MessageData messageData;

    private String replay;
    private boolean isCanceled = false;
    private boolean isReplayToMessage = false;

    public TelegramTextMessageReceivedEvent(Chat chat, Integer messageId, String text, MessageData messageData) {
        this.chat = chat;
        this.messageId = messageId;
        this.text = text;
        this.messageData = messageData;
    }

    public Chat chat() {
        return chat;
    }

    public Integer messageId() {
        return messageId;
    }

    public String text() {
        return text;
    }

    public String replay() {
        return replay;
    }

    public boolean isCanceled() {
        return isCanceled;
    }

    public void cancel() {
        this.isCanceled = true;
    }

    public boolean isReplayToMessage() {
        return isReplayToMessage;
    }

    public void setReplay(String replay) {
        this.replay = replay;
    }

    public void setReplayToMessage(boolean replayToMessage) {
        isReplayToMessage = replayToMessage;
    }

    public MessageData messageData() {
        return messageData;
    }
}
