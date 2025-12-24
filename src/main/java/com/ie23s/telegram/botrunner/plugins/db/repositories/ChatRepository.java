package com.ie23s.telegram.botrunner.plugins.db.repositories;

import com.ie23s.telegram.botrunner.plugins.db.entities.Chat;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface ChatRepository extends ReactiveCrudRepository<com.ie23s.telegram.botrunner.plugins.db.entities.Chat, Long> {

    Mono<com.ie23s.telegram.botrunner.plugins.db.entities.Chat> findByChatId(Long chatId);

    @Modifying
    @Query("""
            INSERT INTO chats (chat_id, name, type, last_message, `count`)
            VALUES (:chatId, :name, :type, :lastMessage, 1)
            ON DUPLICATE KEY UPDATE
              name = VALUES(name),
              type = VALUES(type),
              last_message = VALUES(last_message),
              `count` = `count` + 1
            """)
    Mono<Integer> upsert(long chatId, String name, String type, LocalDateTime lastMessage);

    @Modifying
    @Query("UPDATE chats SET moderation = :mode WHERE chat_id = :chatId")
    Mono<Integer> updateModeration(long chatId, Chat.ModerationTypes mode);


    @Modifying
    @Query("""
            INSERT INTO chats (chat_id, name, type, last_message, `count`, moderation)
            VALUES (:chatId, :name, :type, :lastMessage, 1, :moderation)
            ON DUPLICATE KEY UPDATE
              name = VALUES(name),
              type = VALUES(type),
              last_message = VALUES(last_message),
              moderation = VALUES(moderation),
              `count` = `count` + 1
            """)
    Mono<Integer> upsert(long chatId, String name, String type, LocalDateTime lastMessage, Chat.ModerationTypes moderation);

    @Modifying
    @Query("""
            UPDATE chats
            SET name = COALESCE(:name, name),
                type = COALESCE(:type, type),
                last_message = COALESCE(:lastMessage, last_message),
                moderation = COALESCE(:moderation, moderation),
                lang = COALESCE(:lang, lang)
            WHERE chat_id = :chatId
            """)
    Mono<Integer> updateAll(long chatId, String name, String type, LocalDateTime lastMessage, Chat.ModerationTypes moderation, String lang);

    @Modifying
    @Query("""
            UPDATE chats
            SET moderation = COALESCE(:mode, moderation),
                lang = COALESCE(:lang, lang)
            WHERE chat_id = :chatId
            """)
    Mono<Integer> updateParams(long chatId, Chat.ModerationTypes mode, String lang);

}
