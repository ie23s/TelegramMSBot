package com.ie23s.telegram.botrunner.plugins.db.services;

import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class ChatService {

    private final ChatRepository repo;

    public ChatService(ChatRepository repo) {
        this.repo = repo;
    }

    public Mono<Chat> get(long chatId) {
        return repo.findByChatId(chatId);
    }

    // Update without count increment (updates only non-null fields).
    public Mono<Integer> update(Chat chat) {
        Objects.requireNonNull(chat, "chat is null");
        Objects.requireNonNull(chat.getChatId(), "chatId is null");

        return repo.updateAll(
                        chat.getChatId(),
                        chat.getName(),
                        chat.getType(),
                        chat.getLastMessage(),
                        chat.getModeration(),
                        chat.getLang()
                );
    }

    public Mono<Integer> updateParams(Chat chat) {
        return repo.updateParams(chat.getChatId(), chat.getModeration(), chat.getLang());
    }
}
