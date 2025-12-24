
CREATE TABLE `chats` (
  `chat_id` bigint(20) NOT NULL,
  `name` varchar(255) NOT NULL,
  `type` varchar(16) NOT NULL,
  `last_message` datetime NOT NULL,
  `count` int(11) NOT NULL DEFAULT 0,
  `moderation` enum('all','selected','none') NOT NULL DEFAULT 'none',
  `lang` varchar(3) NOT NULL DEFAULT 'en'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `chat_users` (
  `id` int(11) NOT NULL,
  `chat_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `username` varchar(50) DEFAULT NULL,
  `pseudonym` text DEFAULT NULL,
  `full_name` text NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `first_join` datetime NOT NULL,
  `count` int(11) NOT NULL DEFAULT 0,
  `last_message` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `chat_users_params` (
  `id` int(11) NOT NULL,
  `chat_user_id` int(11) NOT NULL,
  `param` varchar(50) NOT NULL,
  `value` text NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `transcriptions` (
  `id` int(11) NOT NULL,
  `message_id` int(11) NOT NULL,
  `chat_id` bigint(20) NOT NULL,
  `sender_id` bigint(20) NOT NULL,
  `type` enum('voice','video') NOT NULL,
  `transcription` text NOT NULL,
  `duration` int(11) NOT NULL,
  `taken_time` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


ALTER TABLE `chats`
  ADD PRIMARY KEY (`chat_id`);

ALTER TABLE `chat_users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE(`chat_id`, `user_id`);


ALTER TABLE `chat_users_params`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_chat_user_param` (`chat_user_id`,`param`);

ALTER TABLE `transcriptions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `chat_id` (`chat_id`);


ALTER TABLE `chat_users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `chat_users_params`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `transcriptions`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;


ALTER TABLE `chat_users`
  ADD CONSTRAINT `chat_users_ibfk_1` FOREIGN KEY (`chat_id`) REFERENCES `chats` (`chat_id`);

ALTER TABLE `chat_users_params`
  ADD CONSTRAINT `chat_users_params_ibfk_1` FOREIGN KEY (`chat_user_id`) REFERENCES `chat_users` (`id`);

ALTER TABLE `transcriptions`
  ADD CONSTRAINT `transcriptions_ibfk_1` FOREIGN KEY (`chat_id`) REFERENCES `chats` (`chat_id`);
COMMIT;
