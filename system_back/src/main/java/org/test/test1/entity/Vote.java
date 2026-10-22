package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "投票记录实体")
public class Vote {
    @Schema(description = "投票编号", example = "1")
    private Integer id;

    @Schema(description = "案件ID", example = "1")
    private Integer disputeId;

    @Schema(description = "投票人ID", example = "2")
    private Integer userId;

    @Schema(description = "选择", example = "A")
    private String choice;

    @Schema(description = "投票时间")
    private LocalDateTime createdAt;

    public Vote() {}
}