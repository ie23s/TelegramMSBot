package com.ie23s.telegram.botrunner.plugins.db.services;

import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUser;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUserParam;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatUserParamsRepository;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatUserRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Objects;

@Service
public class ChatUserService {

    private final ChatUserRepository repo;
    private final ChatUserParamsRepository paramsRepo;

    public ChatUserService(ChatUserRepository repo, ChatUserParamsRepository paramsRepo) {
        this.repo = repo;
        this.paramsRepo = paramsRepo;
    }

    private static <T> T require(T v, String msg) {
        return Objects.requireNonNull(v, msg);
    }

    public Mono<ChatUser> get(long chatId, long userId) {
        return repo.findByChatIdAndUserId(chatId, userId)
                .flatMap(this::attachParams);
    }

    public Mono<ChatUser> getByNickname(long chatId, String nickname) {
        String u = normalizeNickname(nickname);
        if (u == null) return Mono.empty();
        return repo.findByChatIdAndUsername(chatId, u)
                .flatMap(this::attachParams);
    }

    public Mono<ChatUser> save(ChatUser u, boolean incCount) {
        Objects.requireNonNull(u, "chatUser is null");
        Objects.requireNonNull(u.getChatId(), "chatId is null");
        Objects.requireNonNull(u.getUserId(), "userId is null");

        Mono<Integer> update = repo.updateOptional(
                u.getChatId(),
                u.getUserId(),
                u.getLastMessage(),
                u.getFullName(),
                u.getUsername(),
                u.getPseudonym(),
                u.isActive(),
                u.getFirstJoin(),
                incCount
        );

        Mono<Integer> insert = repo.insertNew(
                u.getChatId(),
                u.getUserId(),
                u.getUsername(),
                u.getPseudonym(),
                require(u.getFullName(), "fullName is null for insert"),
                u.isActive() != null ? u.isActive() : true,
                require(u.getFirstJoin(), "firstJoin is null for insert"),
                require(u.getLastMessage(), "lastMessage is null for insert")
        );

        return update.flatMap(rows -> (rows != null && rows > 0) ? Mono.just(rows) : insert)
                .then(repo.findByChatIdAndUserId(u.getChatId(), u.getUserId()))
                .flatMap(this::attachParams);
    }

    private Mono<ChatUser> attachParams(ChatUser user) {
        if (user == null || user.getId() == null) return Mono.just(user);

        return paramsRepo.findAllByChatUserId(user.getId())
                .collectMap(ChatUserParam::getParam, p -> p, HashMap::new)
                .defaultIfEmpty(new HashMap<>())
                .map(map -> {
                    user.setParams((HashMap<String, ChatUserParam>) map);
                    return user;
                });
    }

    private String normalizeNickname(String nickname) {
        if (nickname == null) return null;
        String s = nickname.trim();
        if (s.isEmpty()) return null;
        return (s.charAt(0) == '@') ? s.substring(1) : s;
    }
}
