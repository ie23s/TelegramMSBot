package com.ie23s.telegram.botrunner.plugins.db.entities;

import org.telegram.telegrambots.meta.api.objects.message.Message;

public class MessageData {
    private Message message;
    private Chat chat;
    private ChatUser chatUser;

    private boolean isRemoved = false;

    public Chat getChat() {
        return chat;
    }

    public MessageData setChat(Chat chat) {
        this.chat = chat;
        return this;
    }

    public ChatUser getChatUser() {
        return chatUser;
    }

    public MessageData setChatUser(ChatUser chatUser) {
        this.chatUser = chatUser;
        return this;
    }

    public Message getMessage() {
        return message;
    }

    public MessageData setMessage(Message message) {
        this.message = message;
        return this;
    }

    public boolean isRemoved() {
        return isRemoved;
    }

    public void remove() {
        isRemoved = true;
    }
}
