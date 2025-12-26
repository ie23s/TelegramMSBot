package com.ie23s.telegram.botrunner.plugins.db.services;

import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatParam;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatParamsRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Objects;

@SuppressWarnings("WeakerAccess")
@Service
public class ChatParamsService {

    private final ChatParamsRepository repo;

    public ChatParamsService(ChatParamsRepository repo) {
        this.repo = repo;
    }

    /**
     * Upserts by (chat_id, param) using values from the given object.
     * Requires UNIQUE(chat_id, param) in DB.
     */
    public Mono<ChatParam> save(ChatParam p) {
        Objects.requireNonNull(p, "param is null");
        Objects.requireNonNull(p.getChatId(), "chatId is null");
        Objects.requireNonNull(p.getParam(), "param key is null");
        Objects.requireNonNull(p.getValue(), "value is null");

        return repo.upsert(p.getChatId(), p.getParam(), p.getValue())
                .then(repo.findOne(p.getChatId(), p.getParam()));
    }

    /**
     * Only writes to DB (returns affected rows).
     */
    public Mono<Integer> saveOnly(ChatParam p) {
        Objects.requireNonNull(p, "param is null");
        Objects.requireNonNull(p.getChatId(), "chatId is null");
        Objects.requireNonNull(p.getParam(), "param key is null");
        Objects.requireNonNull(p.getValue(), "value is null");

        return repo.upsert(p.getChatId(), p.getParam(), p.getValue());
    }

    public Mono<HashMap<String, ChatParam>> loadMap(long chatId) {
        return repo.findAllByChatId(chatId)
                .collectMap(
                        p -> p.getParam().toLowerCase(),
                        p -> p,
                        HashMap::new
                )
                .map(m -> (HashMap<String, ChatParam>) m)
                .switchIfEmpty(Mono.just(new HashMap<>()));
    }

    public Mono<Chat> attach(Chat chat) {
        if (chat == null || chat.getChatId() == null) return null;

        return loadMap(chat.getChatId())
                .map(map -> {
                    chat.setParams(map);
                    return chat;
                });
    }
}