-- File: V20251225_01__split_users.sql

CREATE TABLE `users` (
  `user_id` bigint(20) NOT NULL,
  `username` varchar(50) DEFAULT NULL,
  `full_name` text NOT NULL,
  `count` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uq_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `users_params` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `param` varchar(50) NOT NULL,
  `value` text NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_user_param` (`user_id`,`param`),
  KEY `idx_users_params_user_id` (`user_id`),
  CONSTRAINT `users_params_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `users` (`user_id`, `username`, `full_name`, `count`)
SELECT
    cu.user_id,
    (
      SELECT cu2.username
      FROM chat_users cu2
      WHERE cu2.user_id = cu.user_id AND cu2.username IS NOT NULL
      ORDER BY COALESCE(cu2.last_message, cu2.first_join) DESC, cu2.id DESC
      LIMIT 1
    ) AS username,
    (
      SELECT cu2.full_name
      FROM chat_users cu2
      WHERE cu2.user_id = cu.user_id
      ORDER BY COALESCE(cu2.last_message, cu2.first_join) DESC, cu2.id DESC
      LIMIT 1
    ) AS full_name,
    SUM(cu.`count`) AS `count`
FROM chat_users cu
GROUP BY cu.user_id;

ALTER TABLE `chat_users`
  DROP COLUMN `username`,
  DROP COLUMN `full_name`;

ALTER TABLE `chat_users`
  ADD KEY `idx_chat_users_user_id` (`user_id`),
  ADD CONSTRAINT `chat_users_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);
