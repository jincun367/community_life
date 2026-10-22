package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "商品实体")
public class Product {
    @Schema(description = "商品编号", example = "1")
    private Integer id;

    @Schema(description = "商品标题", example = "二手笔记本电脑")
    private String title;

    @Schema(description = "商品描述", example = "九成新，使用一年，配置i7+16G+512G")
    private String description;

    @Schema(description = "商品价格", example = "2999.00")
    private BigDecimal price;

    @Schema(description = "商品分类", example = "电子产品")
    private String category;

    @Schema(description = "商品图片路径", example = "/uploads/products/20260705_abc123.jpg")
    private String imageUrl;

    @Schema(description = "卖家ID", example = "1")
    private Integer sellerId;

    @Schema(description = "商品状态", example = "在售")
    private String status;

    @Schema(description = "联系方式类型", example = "微信")
    private String contactType;

    @Schema(description = "联系方式值", example = "zhangsan123")
    private String contactValue;

    @Schema(description = "发布时间")
    private LocalDateTime createdAt;

    public Product() {}
}