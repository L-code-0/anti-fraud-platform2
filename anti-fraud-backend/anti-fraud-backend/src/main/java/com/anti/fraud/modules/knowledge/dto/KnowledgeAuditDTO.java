package com.anti.fraud.modules.knowledge.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 知识审核DTO
 */
@Data
@Schema(description = "知识内容审核DTO")
public class KnowledgeAuditDTO {

    @NotNull(message = "知识ID不能为空")
    @Schema(description = "知识ID", required = true)
    private Long knowledgeId;

    @NotNull(message = "审核状态不能为空")
    @Schema(description = "审核状态：APPROVED-通过 REJECTED-驳回", required = true)
    private String status;

    @Schema(description = "审核意见/驳回原因")
    private String comment;
}
