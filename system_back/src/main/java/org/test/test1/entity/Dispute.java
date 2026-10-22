package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "纠纷案件实体")
public class Dispute {
    @Schema(description = "案件编号", example = "1")
    private Integer id;

    @Schema(description = "案件标题", example = "二手电脑交易纠纷")
    private String title;

    @Schema(description = "案件详细描述", example = "买家收到商品后发现屏幕有划痕，要求退货退款，卖家称发货时完好")
    private String description;

    @Schema(description = "选项A描述", example = "支持买家，退货退款")
    private String optionA;

    @Schema(description = "选项B描述", example = "支持卖家，驳回退款")
    private String optionB;

    @Schema(description = "创建者ID", example = "1")
    private Integer creatorId;

    @Schema(description = "案件状态", example = "投票中")
    private String status;

    @Schema(description = "投票截止时间")
    private LocalDateTime voteDeadline;

    @Schema(description = "裁决结果", example = "A获胜")
    private String result;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    public Dispute() {}
}