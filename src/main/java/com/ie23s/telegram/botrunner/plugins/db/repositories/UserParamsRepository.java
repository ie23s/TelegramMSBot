package com.ie23s.telegram.botrunner.plugins.db.repositories;

import com.ie23s.telegram.botrunner.plugins.db.entities.UserParam;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserParamsRepository extends ReactiveCrudRepository<UserParam, Integer> {

    Flux<UserParam> findAllByUserId(Long userId);

    @Modifying
    @Query("""
            INSERT INTO users_params (user_id, param, value)
            VALUES (:userId, :param, :value)
            ON DUPLICATE KEY UPDATE value = VALUES(value)
            """)
    Mono<Integer> upsert(Long userId, String param, String value);

    @Query("""
            SELECT *
            FROM users_params
            WHERE user_id = :userId AND param = :param
            LIMIT 1
            """)
    Mono<UserParam> findOne(Long userId, String param);
}