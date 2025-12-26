package com.ie23s.telegram.botrunner.db.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ie23s.telegram.botrunner.db.entities.Callback;
import com.ie23s.telegram.botrunner.db.repositories.CallbackRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Service
public class CallbackService {

    private final CallbackRepository repo;
    private final ObjectMapper mapper;

    public CallbackService(CallbackRepository repo, ObjectMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    public Mono<Integer> insert(long chatId, long userId, Object data) {
        Objects.requireNonNull(data, "data is null");
        return toJson(data)
                .flatMap(json -> repo.insertNew(chatId, userId, json, true));
    }

    /**
     * Updates only data and active, but only for rows that are currently active.
     */
    public Mono<Integer> updateActive(long chatId, long userId, Object data, boolean active) {
        Objects.requireNonNull(data, "data is null");
        return toJson(data)
                .flatMap(json -> repo.updateActiveData(chatId, userId, json, active));
    }

    public Mono<Integer> deactivateActive(long chatId, long userId) {
        return repo.deactivateActive(chatId, userId);
    }

    public Mono<Callback> getLatestActive(long chatId, long userId) {
        return repo.findLatestActive(chatId, userId);
    }

    public <T> Mono<T> getLatestActiveData(long chatId, long userId, Class<T> clazz) {
        Objects.requireNonNull(clazz, "clazz is null");
        return getLatestActive(chatId, userId)
                .map(e -> e.dataAs(mapper, clazz));
    }

    public <T> Mono<T> getLatestActiveData(long chatId, long userId, TypeReference<T> type) {
        Objects.requireNonNull(type, "type is null");
        return getLatestActive(chatId, userId)
                .map(e -> e.dataAs(mapper, type));
    }

    private Mono<String> toJson(Object data) {
        try {
            return Mono.just(mapper.writeValueAsString(data));
        } catch (Exception e) {
            return Mono.error(new IllegalArgumentException("Cannot serialize data to JSON", e));
        }
    }
}
