-- 创建商品表
CREATE TABLE IF NOT EXISTS `product` (
    `id`            INT NOT NULL AUTO_INCREMENT COMMENT '商品编号',
    `title`         VARCHAR(100) NOT NULL COMMENT '商品标题',
    `description`   TEXT COMMENT '商品描述',
    `price`         DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    `category`      VARCHAR(50) COMMENT '商品分类',
    `image_url`     VARCHAR(255) COMMENT '商品图片路径',
    `seller_id`     INT NOT NULL COMMENT '卖家ID',
    `status`        VARCHAR(20) DEFAULT '在售' COMMENT '商品状态：在售/已售',
    `contact_type`  VARCHAR(20) COMMENT '联系方式类型：微信/QQ/电话',
    `contact_value` VARCHAR(100) COMMENT '联系方式值',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`),
    FOREIGN KEY (`seller_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

ALTER TABLE product ADD COLUMN contact_type VARCHAR(20) COMMENT '联系方式类型';
ALTER TABLE product ADD COLUMN contact_value VARCHAR(100) COMMENT '联系方式值';