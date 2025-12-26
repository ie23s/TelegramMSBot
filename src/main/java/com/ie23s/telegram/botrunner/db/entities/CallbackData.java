package com.ie23s.telegram.botrunner.db.entities;

public class CallbackData {
    private int callbackId;
    private String requested;
    private String callbackString;

    private ChatUser author;
    private ChatUser sender;
    private Chat chat;
    private Callback callback;

    public CallbackData(int callbackId, String requested, String callbackString) {
        this.callbackId = callbackId;
        this.requested = requested;
        this.callbackString = callbackString;
    }

    public int getCallbackId() {
        return callbackId;
    }

    public void setCallbackId(int callbackId) {
        this.callbackId = callbackId;
    }

    public String getRequested() {
        return requested;
    }

    public void setRequested(String requested) {
        this.requested = requested;
    }

    public String getCallbackString() {
        return callbackString;
    }

    public void setCallbackString(String callbackString) {
        this.callbackString = callbackString;
    }

    public ChatUser getAuthor() {
        return author;
    }

    public void setAuthor(ChatUser author) {
        this.author = author;
    }

    public ChatUser getSender() {
        return sender;
    }

    public void setSender(ChatUser sender) {
        this.sender = sender;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public Callback getCallback() {
        return callback;
    }

    public void setCallback(Callback callback) {
        this.callback = callback;
    }
}
