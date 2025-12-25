package com.ie23s.telegram.botrunner.plugins.db.repositories;

import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import com.ie23s.telegram.botrunner.plugins.db.entities.ChatUser;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface ChatUserRepository extends ReactiveCrudRepository<ChatUser, Integer> {

    Mono<ChatUser> findByChatIdAndUserId(Long chatId, Long userId);

    @Query("""
            SELECT cu.*
            FROM chat_users cu
            JOIN users u ON u.user_id = cu.user_id
            WHERE cu.chat_id = :chatId AND u.username = :username
            LIMIT 1
            """)
    Mono<ChatUser> findByChatIdAndUsername(Long chatId, String username);

    @Modifying
    @Query("""
            INSERT INTO chat_users (chat_id, user_id, pseudonym, is_active, first_join, count, last_message)
            VALUES (:chatId, :userId, :pseudonym, :isActive, :firstJoin, 0, :lastMessage)
            """)
    Mono<Integer> insertNew(
            long chatId,
            long userId,
            String pseudonym,
            boolean isActive,
            LocalDateTime firstJoin,
            LocalDateTime lastMessage
    );

    @Modifying
    @Query("""
            UPDATE chat_users
            SET last_message = COALESCE(:lastMessage, last_message),
                pseudonym    = COALESCE(:pseudonym, pseudonym),
                is_active    = COALESCE(:active, is_active),
                first_join   = COALESCE(:firstJoin, first_join),
                `count`      = CASE WHEN :incCount THEN `count` + 1 ELSE `count` END
            WHERE chat_id = :chatId AND user_id = :userId
            """)
    Mono<Integer> updateOptional(
            long chatId,
            long userId,
            LocalDateTime lastMessage,
            String pseudonym,
            Boolean active,
            LocalDateTime firstJoin,
            boolean incCount
    );

    @Modifying
    @Query("""
            INSERT INTO chat_users
                (chat_id, user_id, is_active, first_join, `count`, last_message)
            VALUES
                (:chatId, :userId, :isActive, :firstJoin, 1, :lastMessage)
            ON DUPLICATE KEY UPDATE
                last_message = VALUES(last_message),
                is_active    = VALUES(is_active),
                first_join   = COALESCE(first_join, VALUES(first_join)),
                `count`      = `count` + 1
            """)
    Mono<Integer> upsertCommonMessage(
            long chatId,
            long userId,
            LocalDateTime lastMessage,
            boolean isActive,
            LocalDateTime firstJoin
    );

    @Modifying
    @Query("""
            UPDATE chats
            SET moderation = COALESCE(:mode, moderation),
                lang = COALESCE(:lang, lang)
            WHERE chat_id = :chatId
            """)
    Mono<Integer> updateParams(long chatId, Chat.ModerationTypes mode, String lang);
}