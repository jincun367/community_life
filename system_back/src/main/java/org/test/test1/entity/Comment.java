package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "评论实体")
public class Comment {
    @Schema(description = "评论编号", example = "1")
    private Integer id;

    @Schema(description = "所属帖子ID", example = "1")
    private Integer postId;

    @Schema(description = "评论者ID", example = "2")
    private Integer userId;

    @Schema(description = "评论内容", example = "写得真好！")
    private String content;

    @Schema(description = "评论时间")
    private LocalDateTime createdAt;

    @Schema(description = "评论者用户名（非数据库字段）")
    private String username;

    @Schema(description = "评论者头像（非数据库字段）")
    private String avatar;

    public Comment() {}
}