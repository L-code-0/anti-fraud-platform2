package com.anti.fraud.modules.knowledge.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审核历史VO
 */
@Data
@Schema(description = "审核历史VO")
public class AuditHistoryVO {

    @Schema(description = "审核ID")
    private Long id;

    @Schema(description = "审核人ID")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核动作")
    private String action;

    @Schema(description = "审核状态")
    private String status;

    @Schema(description = "审核意见")
    private String comment;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;
}
