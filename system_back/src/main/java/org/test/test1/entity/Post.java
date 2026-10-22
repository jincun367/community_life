package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "社区帖子实体")
public class Post {
    @Schema(description = "帖子编号", example = "1")
    private Integer id;

    @Schema(description = "帖子标题", example = "校园好物分享")
    private String title;

    @Schema(description = "帖子正文", example = "今天淘到一本超新的考研资料！")
    private String content;

    @Schema(description = "帖子分类", example = "好物分享")
    private String category;

    @Schema(description = "发布者ID", example = "1")
    private Integer authorId;

    @Schema(description = "点赞数", example = "12")
    private Integer likeCount;

    @Schema(description = "评论数", example = "5")
    private Integer commentCount;

    @Schema(description = "帖子状态", example = "正常")
    private String status;

    @Schema(description = "发布时间")
    private LocalDateTime createdAt;

    @Schema(description = "发布者用户名（非数据库字段）")
    private String authorName;

    @Schema(description = "发布者头像（非数据库字段）")
    private String authorAvatar;

    @Schema(description = "当前用户是否已点赞（非数据库字段）")
    private Boolean liked;

    public Post() {}
}