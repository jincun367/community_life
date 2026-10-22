CREATE TABLE IF NOT EXISTS `post` (
    `id`            INT NOT NULL AUTO_INCREMENT COMMENT '帖子编号',
    `title`         VARCHAR(200) NOT NULL COMMENT '帖子标题',
    `content`       TEXT COMMENT '帖子正文',
    `category`      VARCHAR(50) COMMENT '帖子分类',
    `author_id`     INT NOT NULL COMMENT '发布者ID',
    `like_count`    INT DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT DEFAULT 0 COMMENT '评论数',
    `status`        VARCHAR(20) DEFAULT '正常' COMMENT '状态：正常/已删除',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`),
    FOREIGN KEY (`author_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区帖子表';