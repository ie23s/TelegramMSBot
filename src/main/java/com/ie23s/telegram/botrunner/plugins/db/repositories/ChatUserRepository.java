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

    @Modifying
    @Query("""
            INSERT INTO chat_users (chat_id, user_id, username, pseudonym, full_name, is_active, first_join, count, last_message)
            VALUES (:chatId, :userId, :username, :pseudonym, :fullName, :isActive, :firstJoin, 0, :lastMessage)
            """)
    Mono<Integer> insertNew(
            long chatId,
            long userId,
            String username,
            String pseudonym,
            String fullName,
            boolean isActive,
            LocalDateTime firstJoin,
            LocalDateTime lastMessage
    );

    // Often, individually
    @Modifying
    @Query("UPDATE chat_users SET last_message = :lastMessage WHERE chat_id = :chatId AND user_id = :userId")
    Mono<Integer> updateLastMessage(long chatId, long userId, LocalDateTime lastMessage);

    @Modifying
    @Query("UPDATE chat_users SET full_name = :fullName WHERE chat_id = :chatId AND user_id = :userId")
    Mono<Integer> updateFullName(long chatId, long userId, String fullName);

    @Modifying
    @Query("UPDATE chat_users SET username = :username WHERE chat_id = :chatId AND user_id = :userId")
    Mono<Integer> updateUsername(long chatId, long userId, String username);

    // Often, together
    @Modifying
    @Query("""
            UPDATE chat_users
            SET last_message = :lastMessage,
                full_name = :fullName,
                username = :username
            WHERE chat_id = :chatId AND user_id = :userId
            """)
    Mono<Integer> updateCommon(long chatId, long userId, LocalDateTime lastMessage, String fullName, String username);

    // Often, together
    @Modifying
    @Query("""
            UPDATE chat_users
            SET last_message = :lastMessage,
                full_name = :fullName,
                username = :username,
                `count` = `count` + 1
            WHERE chat_id = :chatId AND user_id = :userId
            """)
    Mono<Integer> updateCommonMessage(long chatId, long userId, LocalDateTime lastMessage, String fullName, String username);

    @Modifying
    @Query("""
            INSERT INTO chat_users
                (chat_id, user_id, username, full_name, is_active, first_join, `count`, last_message)
            VALUES
                (:chatId, :userId, :username, :fullName, :isActive, :firstJoin, 0, :lastMessage)
            ON DUPLICATE KEY UPDATE
                last_message = VALUES(last_message),
                full_name    = VALUES(full_name),
                username     = VALUES(username),
                is_active    = VALUES(is_active),
                first_join   = COALESCE(first_join, VALUES(first_join)),
                `count`      = `count` + 1
            """)
    Mono<Integer> upsertCommonMessage(
            long chatId,
            long userId,
            LocalDateTime lastMessage,
            String fullName,
            String username,
            boolean isActive,
            LocalDateTime firstJoin
    );

    // Rare cases
    @Modifying
    @Query("UPDATE chat_users SET is_active = :active WHERE chat_id = :chatId AND user_id = :userId")
    Mono<Integer> updateIsActive(long chatId, long userId, boolean active);

    @Modifying
    @Query("UPDATE chat_users SET pseudonym = :pseudonym WHERE chat_id = :chatId AND user_id = :userId")
    Mono<Integer> updatePseudonym(long chatId, long userId, String pseudonym);

    @Query("""
            SELECT *
            FROM chat_users
            WHERE chat_id = :chatId AND username = :username
            LIMIT 1
            """)
    Mono<ChatUser> findByChatIdAndUsername(Long chatId, String username);

    @Modifying
    @Query("""
            UPDATE chats
            SET moderation = COALESCE(:mode, moderation),
                lang = COALESCE(:lang, lang)
            WHERE chat_id = :chatId
            """)
    Mono<Integer> updateParams(long chatId, Chat.ModerationTypes mode, String lang);


    @Modifying
    @Query("""
            UPDATE chat_users
            SET last_message = COALESCE(:lastMessage, last_message),
                full_name    = COALESCE(:fullName, full_name),
                username     = COALESCE(:username, username),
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
            String fullName,
            String username,
            String pseudonym,
            Boolean active,
            LocalDateTime firstJoin,
            boolean incCount
    );

}
