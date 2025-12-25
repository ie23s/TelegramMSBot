package com.ie23s.telegram.botrunner.plugins.db.repositories;

import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUserParam;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ChatUserParamsRepository extends ReactiveCrudRepository<ChatUserParam, Integer> {

    Flux<ChatUserParam> findAllByChatUserId(Integer chatUserId);

    @Modifying
    @Query("""
            INSERT INTO chat_users_params (chat_user_id, param, value)
            VALUES (:chatUserId, :param, :value)
            ON DUPLICATE KEY UPDATE value = VALUES(value)
            """)
    Mono<Integer> upsert(Integer chatUserId, String param, String value);

    @Modifying
    @Query("""
            UPDATE chat_users_params
            SET value = :value
            WHERE chat_user_id = :chatUserId AND param = :param
            """)
    Mono<Integer> updateValue(Integer chatUserId, String param, String value);

    @Query("""
            SELECT *
            FROM chat_users_params
            WHERE chat_user_id = :chatUserId AND param = :param
            LIMIT 1
            """)
    Mono<ChatUserParam> findOne(Integer chatUserId, String param);
}
