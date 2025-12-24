package com.ie23s.telegram.botrunner.plugins.voicetotext.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("transcriptions")
public class RTranscription {

    @Id
    private Integer id;

    @Column("message_id")
    private Integer messageId;

    @Column("chat_id")
    private Long chatId;

    @Column("sender_id")
    private Long senderId;

    @Column("type")
    private TranscriptionType type;

    @Column("transcription")
    private String transcription;

    @Column("duration")
    private Integer duration;

    @Column("taken_time")
    private Long takenTime;

    public RTranscription(Integer messageId, Long chatId, Long senderId, TranscriptionType type, String transcription, Integer duration, Long takenTime) {
        this.messageId = messageId;
        this.chatId = chatId;
        this.senderId = senderId;
        this.type = type;
        this.transcription = transcription;
        this.duration = duration;
        this.takenTime = takenTime;
    }

    public RTranscription() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public TranscriptionType getType() {
        return type;
    }

    public void setType(TranscriptionType type) {
        this.type = type;
    }

    public String getTranscription() {
        return transcription;
    }

    public void setTranscription(String transcription) {
        this.transcription = transcription;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Long getTakenTime() {
        return takenTime;
    }

    public void setTakenTime(Long takenTime) {
        this.takenTime = takenTime;
    }
}
