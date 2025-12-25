package com.ie23s.telegram.botrunner.plugins.db.entities;

import com.ie23s.telegram.botrunner.utils.MarkdownUtils;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.HashMap;

@Table("chat_users")
public class ChatUser {

    @Id
    @Column("id")
    private Integer id;

    @Column("chat_id")
    private Long chatId;

    @Column("user_id")
    private Long userId;

    @Column("username")
    private String username;

    @Column("pseudonym")
    private String pseudonym;

    @Column("full_name")
    private String fullName;

    @Column("is_active")
    private Boolean isActive;

    @Column("first_join")
    private LocalDateTime firstJoin;

    @Column("count")
    private int count;

    @Column("last_message")
    private LocalDateTime lastMessage;

    @Transient
    private HashMap<String, ChatUserParam> params;

    // Required by Spring Data
    public ChatUser() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPseudonym() {
        return pseudonym;
    }

    public void setPseudonym(String pseudonym) {
        this.pseudonym = pseudonym;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Boolean isActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getFirstJoin() {
        return firstJoin;
    }

    public void setFirstJoin(LocalDateTime firstJoin) {
        this.firstJoin = firstJoin;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public LocalDateTime getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(LocalDateTime lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getDisplayName() {
        return getPseudonym() == null ? getFullName() : getPseudonym();
    }

    public String getMention() {
        return "[" + MarkdownUtils.sterilizeMarkdown(this.getDisplayName()) + "](tg://user?id=" + this.getUserId() + ")";
    }

    public HashMap<String, ChatUserParam> getParams() {
        return params;
    }

    public void setParams(HashMap<String, ChatUserParam> params) {
        this.params = params;
    }

    public ChatUserParam getParam(String key, Object defaultValue) {
        if (params == null) {
            params = new HashMap<>();
        }
        if (!params.containsKey(key)) {
            ChatUserParam chatUserParam = new ChatUserParam(0, getId(), key, String.valueOf(defaultValue));
            params.put(key.toLowerCase(), chatUserParam);
            return chatUserParam;
        }
        return params.get(key);
    }

    public ChatUserParam getParam(String key) {
        return getParam(key, null);
    }

}
