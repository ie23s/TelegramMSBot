package com.ie23s.telegram.botrunner.plugins.db.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.HashMap;

@SuppressWarnings("unused")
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

    @Transient
    private HashMap<String, ChatParam> params;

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

    public HashMap<String, ChatParam> getParams() {
        return params;
    }

    public void setParams(HashMap<String, ChatParam> params) {
        this.params = params;
    }

    public ChatParam getParam(String key, Object defaultValue) {
        if (params == null) {
            params = new HashMap<>();
        }

        String k = key == null ? null : key.toLowerCase();
        if (k == null || k.isEmpty()) {
            return new ChatParam(0, getChatId(), "", String.valueOf(defaultValue));
        }

        if (!params.containsKey(k)) {
            ChatParam p = new ChatParam(0, getChatId(), k, String.valueOf(defaultValue));
            params.put(k, p);
            return p;
        }
        return params.get(k);
    }

    public ChatParam getParam(String key) {
        return getParam(key, null);
    }

    public enum ModerationTypes {
        all,
        selected,
        none
    }
}
