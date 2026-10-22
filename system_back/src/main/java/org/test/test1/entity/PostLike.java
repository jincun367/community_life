package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "帖子点赞记录实体")
public class PostLike {
    @Schema(description = "记录编号", example = "1")
    private Integer id;

    @Schema(description = "帖子ID", example = "1")
    private Integer postId;

    @Schema(description = "点赞用户ID", example = "2")
    private Integer userId;

    @Schema(description = "点赞时间")
    private LocalDateTime createdAt;

    public PostLike() {}
}