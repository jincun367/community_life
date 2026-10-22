-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id`         INT NOT NULL AUTO_INCREMENT COMMENT '评论编号',
    `post_id`    INT NOT NULL COMMENT '所属帖子ID',
    `user_id`    INT NOT NULL COMMENT '评论者ID',
    `content`    VARCHAR(500) NOT NULL COMMENT '评论内容',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    PRIMARY KEY (`id`),
    KEY `idx_post_id` (`post_id`),
    FOREIGN KEY (`post_id`) REFERENCES `post`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';