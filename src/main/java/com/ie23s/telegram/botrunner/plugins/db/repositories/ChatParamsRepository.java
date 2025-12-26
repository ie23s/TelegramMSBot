package com.ie23s.telegram.botrunner.plugins.db.repositories;

import com.ie23s.telegram.botrunner.plugins.db.entities.ChatParam;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChatParamsRepository extends ReactiveCrudRepository<ChatParam, Integer> {

    Flux<ChatParam> findAllByChatId(Long chatId);

    @Modifying
    @Query("""
            INSERT INTO chats_params (chat_id, param, value)
            VALUES (:chatId, :param, :value)
            ON DUPLICATE KEY UPDATE value = VALUES(value)
            """)
    Mono<Integer> upsert(Long chatId, String param, String value);

    @Query("""
            SELECT *
            FROM chats_params
            WHERE chat_id = :chatId AND param = :param
            LIMIT 1
            """)
    Mono<ChatParam> findOne(Long chatId, String param);
}