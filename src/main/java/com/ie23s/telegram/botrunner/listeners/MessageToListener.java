package com.ie23s.telegram.botrunner.listeners;

import com.ie23s.telegram.botrunner.events.TelegramMessageReceivedEvent;
import com.ie23s.telegram.botrunner.events.TelegramTextMessageReceivedEvent;
import com.ie23s.telegram.botrunner.events.TelegramVideonoteReceivedEvent;
import com.ie23s.telegram.botrunner.events.TelegramVoiceReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUser;
import com.ie23s.telegram.botrunner.plugins.db.entities.MessageData;
import com.ie23s.telegram.botrunner.plugins.db.services.ChatService;
import com.ie23s.telegram.botrunner.plugins.db.services.ChatUserService;
import com.ie23s.telegram.botrunner.utils.AsyncEventPublisher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message.Message;

@Component
public class MessageToListener {

    private final AsyncEventPublisher publisher;
    private final ChatService chatService;
    private final ChatUserService chatUserService;

    private final Logger log = LogManager.getLogger();

    public MessageToListener(
            AsyncEventPublisher publisher,
            ChatService chatService, ChatUserService chatUserService) {
        this.publisher = publisher;
        this.chatService = chatService;
        this.chatUserService = chatUserService;
    }

    @Order(2)
    @EventListener
    public void onMessage(TelegramMessageReceivedEvent event) {

        Message msg = event.message();
        if (!isValid(msg)) return;

        ChatUser chatUser = loadChatUser(msg);
        MessageData data = buildMessageData(msg, chatUser);

        publish(msg, data);
    }

    private boolean isValid(Message msg) {
        return msg != null
                && msg.getChatId() != null
                && msg.getFrom() != null
                && msg.getFrom().getId() != null;
    }

    private ChatUser loadChatUser(Message msg) {
        ChatUser cu = chatUserService
                .get(msg.getChatId(), msg.getFrom().getId())
                .block();
        if (cu == null) throw new IllegalStateException("chatUser not found");

        return cu;
    }

    private MessageData buildMessageData(Message msg, ChatUser chatUser) {
        return new MessageData()
                .setChat(chatService.get(msg.getChatId()).block())
                .setChatUser(chatUser)
                .setMessage(msg);
    }

    private void publish(Message msg, MessageData data) {
        if (msg.hasText()) {
            publisher.publishAsync(new TelegramTextMessageReceivedEvent(
                    msg.getChat(), msg.getMessageId(), msg.getText(), data
            ));
        }

        if (msg.hasVoice()) {
            var v = msg.getVoice();
            publisher.publishAsync(new TelegramVoiceReceivedEvent(
                    msg.getChat(), msg.getFrom(), msg.getMessageId(),
                    v.getFileId(), v.getDuration(), v.getMimeType(),
                    data
            ));
        }

        if (msg.hasVideoNote()) {
            var vn = msg.getVideoNote();
            publisher.publishAsync(new TelegramVideonoteReceivedEvent(
                    msg.getChat(), msg.getFrom(), msg.getMessageId(),
                    vn.getFileId(), vn.getDuration(),
                    data
            ));
        }
    }
}
