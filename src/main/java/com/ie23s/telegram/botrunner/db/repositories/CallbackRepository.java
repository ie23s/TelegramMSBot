package com.ie23s.telegram.botrunner.db.repositories;

import com.ie23s.telegram.botrunner.db.entities.Callback;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface CallbackRepository extends ReactiveCrudRepository<Callback, Integer> {

    @Modifying
    @Query("""
            INSERT INTO callbacks (chat_id, user_id, data, active)
            VALUES (:chatId, :userId, :dataJson, :active)
            """)
    Mono<Integer> insertNew(long chatId, long userId, String dataJson, boolean active);

    @Query("""
            SELECT *
            FROM callbacks
            WHERE chat_id = :chatId AND user_id = :userId AND active = 1
            ORDER BY created DESC, id DESC
            LIMIT 1
            """)
    Mono<Callback> findLatestActive(long chatId, long userId);

    /**
     * Updates only data and active, but only for rows that are currently active.
     * Updates all active rows for this chat/user.
     */
    @Modifying
    @Query("""
            UPDATE callbacks
            SET data = :dataJson,
                active = :active
            WHERE chat_id = :chatId AND user_id = :userId AND active = 1
            """)
    Mono<Integer> updateActiveData(long chatId, long userId, String dataJson, boolean active);

    /**
     * Deactivates all currently active rows for this chat/user.
     */
    @Modifying
    @Query("""
            UPDATE callbacks
            SET active = 0
            WHERE chat_id = :chatId AND user_id = :userId AND active = 1
            """)
    Mono<Integer> deactivateActive(long chatId, long userId);
}
