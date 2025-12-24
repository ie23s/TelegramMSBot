package com.ie23s.telegram.botrunner.plugins.db.listeners;

import com.ie23s.telegram.botrunner.events.TelegramMessageReceivedEvent;
import com.ie23s.telegram.botrunner.events.TelegramUpdateReceivedEvent;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatRepository;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatUserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class TextMessageListener {
    private final Logger log = LogManager.getLogger();
    private final ChatRepository chatRepository;
    private final ChatUserRepository chatUserRepository;

    public TextMessageListener(ChatRepository chatRepository, ChatUserRepository chatUserRepository) {
        this.chatRepository = chatRepository;
        this.chatUserRepository = chatUserRepository;
    }

    @Order(0)
    @EventListener
    public void onMessageChatUpdate(TelegramMessageReceivedEvent event) {
        var message = event.message();
        var chat = message.getChat();

        String title = chat.getTitle();

        if (title == null) {
            title = "";
            if (chat.getFirstName() != null) {
                title += chat.getFirstName() + " ";
            }
            if (chat.getLastName() != null) {
                title += chat.getLastName();
            }
            title = title.trim();

        }
        chatRepository
                .upsert(chat.getId(), title, chat.getType(), LocalDateTime.now())
                .block();


    }

    @Order(1)
    @EventListener
    public void onMessageChatUserUpdate(TelegramMessageReceivedEvent event) {

        var message = event.message();
        var chat = message.getChat();
        var from = message.getFrom();

        String fullName = "";
        if (from.getFirstName() != null) {
            fullName += from.getFirstName() + " ";
        }
        if (from.getLastName() != null) {
            fullName += from.getLastName();
        }
        String finalFullName = fullName.trim();

        chatUserRepository.upsertCommonMessage(
                chat.getId(),
                from.getId(),
                LocalDateTime.now(),
                finalFullName,
                from.getUserName(),
                true,
                LocalDateTime.now()
        ).then().block();

    }
}
