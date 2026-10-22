-- 帖子点赞记录表
CREATE TABLE IF NOT EXISTS `post_like` (
    `id`         INT NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    `post_id`    INT NOT NULL COMMENT '帖子ID',
    `user_id`    INT NOT NULL COMMENT '点赞用户ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
    FOREIGN KEY (`post_id`) REFERENCES `post`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞记录表';