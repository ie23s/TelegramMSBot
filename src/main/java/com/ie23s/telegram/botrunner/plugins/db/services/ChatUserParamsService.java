package com.ie23s.telegram.botrunner.plugins.db.services;

import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUserParam;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatUserParamsRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class ChatUserParamsService {

    private final ChatUserParamsRepository repo;

    public ChatUserParamsService(ChatUserParamsRepository repo) {
        this.repo = repo;
    }

    /**
     * Upserts by (chat_user_id, param) using values from the given object.
     * Requires UNIQUE(chat_user_id, param) in DB.
     */
    public Mono<ChatUserParam> save(ChatUserParam p) {
        Objects.requireNonNull(p, "param is null");
        Objects.requireNonNull(p.getChatUserId(), "chatUserId is null");
        Objects.requireNonNull(p.getParam(), "param key is null");
        Objects.requireNonNull(p.getValue(), "value is null");

        return repo.upsert(p.getChatUserId(), p.getParam(), p.getValue())
                .then(repo.findOne(p.getChatUserId(), p.getParam()));
    }

    /**
     * Only writes to DB (returns affected rows).
     */
    public Mono<Integer> saveOnly(ChatUserParam p) {
        Objects.requireNonNull(p, "param is null");
        Objects.requireNonNull(p.getChatUserId(), "chatUserId is null");
        Objects.requireNonNull(p.getParam(), "param key is null");
        Objects.requireNonNull(p.getValue(), "value is null");

        return repo.upsert(p.getChatUserId(), p.getParam(), p.getValue());
    }
}
