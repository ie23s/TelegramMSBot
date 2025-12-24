package com.ie23s.telegram.botrunner.plugins.voicetotext.entities;

import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;

import java.util.concurrent.ScheduledFuture;

public class Transcription {
    private Chat chat;
    private int messageId;
    private long senderId;
    private int sentMessageId;
    private int duration;
    private TranscriptionType type;
    private final MessageData messageData;

    private long startTime;

    private String transcription;
    private boolean isEnded = false;
    private ScheduledFuture<?> scheduledFuture;

    public Transcription(Chat chat, int messageId, long senderId, int sentMessageId, int duration, TranscriptionType type, MessageData messageData) {
        this.chat = chat;
        this.messageId = messageId;
        this.senderId = senderId;
        this.sentMessageId = sentMessageId;
        this.duration = duration;
        this.type = type;
        this.messageData = messageData;

        startTime = System.currentTimeMillis();
    }

    public RTranscription end(String transcription) {
        this.transcription = transcription;
        long time = System.currentTimeMillis() - startTime;
        isEnded = true;
        scheduledFuture.cancel(false);
        return new RTranscription(
                messageId,
                chat.getId(),
                senderId,
                type,
                transcription,
                duration,
                time
        );
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public TranscriptionType getType() {
        return type;
    }

    public void setType(TranscriptionType type) {
        this.type = type;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public String getTranscription() {
        return transcription;
    }

    public void setTranscription(String transcription) {
        this.transcription = transcription;
    }

    public long getSenderId() {
        return senderId;
    }

    public void setSenderId(long senderId) {
        this.senderId = senderId;
    }

    public int getSentMessageId() {
        return sentMessageId;
    }

    public void setSentMessageId(int sentMessageId) {
        this.sentMessageId = sentMessageId;
    }

    public boolean isEnded() {
        return isEnded;
    }

    public void setEnded(boolean ended) {
        isEnded = ended;
    }

    public ScheduledFuture<?> getScheduledFuture() {
        return scheduledFuture;
    }

    public void setScheduledFuture(ScheduledFuture<?> scheduledFuture) {
        this.scheduledFuture = scheduledFuture;
    }

    public MessageData getMessageData() {
        return messageData;
    }
}
