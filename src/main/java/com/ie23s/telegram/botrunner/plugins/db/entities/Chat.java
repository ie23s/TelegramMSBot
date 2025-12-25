package com.ie23s.telegram.botrunner.plugins.db.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("chats")
public class Chat {

    @Id
    @Column("chat_id")
    private Long chatId;

    private String name;

    private String type;

    @Column("last_message")
    private LocalDateTime lastMessage;

    @Column("count")
    private Integer count;

    private ModerationTypes moderation;
    private String lang;

    public Chat() {
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDateTime getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(LocalDateTime lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public ModerationTypes getModeration() {
        return moderation;
    }

    public void setModeration(ModerationTypes moderation) {
        this.moderation = moderation;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public enum ModerationTypes {
        all,
        selected,
        none
    }
}
