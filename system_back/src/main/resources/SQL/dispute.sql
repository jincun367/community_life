-- 创建纠纷案件表
CREATE TABLE IF NOT EXISTS `dispute` (
    `id`            INT NOT NULL AUTO_INCREMENT COMMENT '案件编号',
    `title`         VARCHAR(200) NOT NULL COMMENT '案件标题',
    `description`   TEXT COMMENT '案件详细描述',
    `option_a`      VARCHAR(200) NOT NULL COMMENT '选项A描述',
    `option_b`      VARCHAR(200) NOT NULL COMMENT '选项B描述',
    `creator_id`    INT NOT NULL COMMENT '创建者ID',
    `status`        VARCHAR(20) DEFAULT '投票中' COMMENT '状态：投票中/已裁决',
    `vote_deadline` DATETIME NOT NULL COMMENT '投票截止时间',
    `result`        VARCHAR(20) DEFAULT NULL COMMENT '裁决结果：A获胜/B获胜/平局',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    FOREIGN KEY (`creator_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='纠纷案件表';

-- 创建投票记录表
CREATE TABLE IF NOT EXISTS `vote` (
    `id`          INT NOT NULL AUTO_INCREMENT COMMENT '投票编号',
    `dispute_id`  INT NOT NULL COMMENT '案件ID',
    `user_id`     INT NOT NULL COMMENT '投票人ID',
    `choice`      VARCHAR(1) NOT NULL COMMENT '选择：A/B',
    `created_at`  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投票时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dispute_user` (`dispute_id`, `user_id`),
    FOREIGN KEY (`dispute_id`) REFERENCES `dispute`(`id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投票记录表';