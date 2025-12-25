package com.ie23s.telegram.botrunner.plugins.db.repositories;

import com.ie23s.telegram.botrunner.plugins.db.entities.User;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<User, Long> {

    Mono<User> findByUsername(String username);

    @Modifying
    @Query("""
            INSERT INTO users (user_id, username, full_name, `count`)
            VALUES (:userId, :username, :fullName, IF(:incCount, 1, 0))
            ON DUPLICATE KEY UPDATE
                username  = VALUES(username),
                full_name = VALUES(full_name),
                `count`   = `count` + IF(:incCount, 1, 0)
            """)
    Mono<Integer> upsert(long userId, String username, String fullName, boolean incCount);
}