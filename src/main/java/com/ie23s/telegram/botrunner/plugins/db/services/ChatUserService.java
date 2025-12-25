// File: services/ChatUserService.java
package com.ie23s.telegram.botrunner.plugins.db.services;

import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUser;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUserParam;
import com.ie23s.telegram.botrunner.plugins.db.entities.User;
import com.ie23s.telegram.botrunner.plugins.db.entities.UserParam;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatUserParamsRepository;
import com.ie23s.telegram.botrunner.plugins.db.repositories.ChatUserRepository;
import com.ie23s.telegram.botrunner.plugins.db.repositories.UserParamsRepository;
import com.ie23s.telegram.botrunner.plugins.db.repositories.UserRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Objects;

@Service
public class ChatUserService {

    private final ChatUserRepository repo;
    private final ChatUserParamsRepository paramsRepo;
    private final UserRepository userRepo;
    private final UserParamsRepository userParamsRepo;

    public ChatUserService(
            ChatUserRepository repo,
            ChatUserParamsRepository paramsRepo,
            UserRepository userRepo,
            UserParamsRepository userParamsRepo
    ) {
        this.repo = repo;
        this.paramsRepo = paramsRepo;
        this.userRepo = userRepo;
        this.userParamsRepo = userParamsRepo;
    }

    private static <T> T require(T v, String msg) {
        return Objects.requireNonNull(v, msg);
    }

    public Mono<ChatUser> get(long chatId, long userId) {
        return repo.findByChatIdAndUserId(chatId, userId)
                .flatMap(this::attachAll);
    }

    public Mono<ChatUser> getByNickname(long chatId, String nickname) {
        String u = normalizeNickname(nickname);
        if (u == null) return Mono.empty();
        return repo.findByChatIdAndUsername(chatId, u)
                .flatMap(this::attachAll);
    }

    public Mono<Void> upsertCommonMessage(
            long chatId,
            long userId,
            LocalDateTime lastMessage,
            String fullName,
            String username,
            boolean isActive,
            LocalDateTime firstJoin
    ) {
        Objects.requireNonNull(lastMessage, "lastMessage is null");
        Objects.requireNonNull(fullName, "fullName is null");
        Objects.requireNonNull(firstJoin, "firstJoin is null");

        return userRepo.upsert(userId, username, fullName, true)
                .then(repo.upsertCommonMessage(chatId, userId, lastMessage, isActive, firstJoin))
                .then();
    }

    public Mono<ChatUser> save(ChatUser u, boolean incCount) {
        Objects.requireNonNull(u, "chatUser is null");
        Objects.requireNonNull(u.getChatId(), "chatId is null");
        Objects.requireNonNull(u.getUserId(), "userId is null");

        Mono<Integer> upsertUser = userRepo.upsert(
                u.getUserId(),
                u.getUsername(),
                require(u.getFullName(), "fullName is null"),
                incCount
        );

        Mono<Integer> updateChat = repo.updateOptional(
                u.getChatId(),
                u.getUserId(),
                u.getLastMessage(),
                u.getPseudonym(),
                u.isActive(),
                u.getFirstJoin(),
                incCount
        );

        Mono<Integer> insertChat = repo.insertNew(
                u.getChatId(),
                u.getUserId(),
                u.getPseudonym(),
                u.isActive() != null ? u.isActive() : true,
                require(u.getFirstJoin(), "firstJoin is null for insert"),
                require(u.getLastMessage(), "lastMessage is null for insert")
        );

        Mono<Integer> chatWrite = updateChat.flatMap(rows -> (rows != null && rows > 0) ? Mono.just(rows) : insertChat);

        return upsertUser.then(chatWrite)
                .then(repo.findByChatIdAndUserId(u.getChatId(), u.getUserId()))
                .flatMap(this::attachAll);
    }

    private Mono<ChatUser> attachAll(ChatUser user) {
        if (user == null || user.getUserId() == null) return Mono.just(user);

        return attachGlobal(user)
                .flatMap(this::attachChatParams)
                .flatMap(this::attachUserParams);
    }

    private Mono<ChatUser> attachGlobal(ChatUser user) {
        return userRepo.findById(user.getUserId())
                .defaultIfEmpty(new User())
                .map(u -> {
                    user.setUsername(u.getUsername());
                    user.setFullName(u.getFullName());
                    user.setGlobalCount(u.getCount());
                    return user;
                });
    }

    private Mono<ChatUser> attachChatParams(ChatUser user) {
        if (user.getId() == null) return Mono.just(user);

        return paramsRepo.findAllByChatUserId(user.getId())
                .collectMap(ChatUserParam::getParam, p -> p, HashMap::new)
                .defaultIfEmpty(new HashMap<>())
                .map(map -> {
                    user.setParams((HashMap<String, ChatUserParam>) map);
                    return user;
                });
    }

    private Mono<ChatUser> attachUserParams(ChatUser user) {
        return userParamsRepo.findAllByUserId(user.getUserId())
                .collectMap(UserParam::getParam, p -> p, HashMap::new)
                .defaultIfEmpty(new HashMap<>())
                .map(map -> {
                    user.setUserParams((HashMap<String, com.ie23s.telegram.botrunner.plugins.db.entities.UserParam>) map);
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
