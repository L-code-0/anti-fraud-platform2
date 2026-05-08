package com.anti.fraud.modules.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 薄弱点分析VO
 */
@Data
@Schema(description = "薄弱点分析VO")
public class WeaknessVO {

    @Schema(description = "知识点")
    private String knowledgePoint;

    @Schema(description = "错误次数")
    private Integer errorCount;

    @Schema(description = "总次数")
    private Integer totalCount;

    @Schema(description = "错误率")
    private Double errorRate;

    @Schema(description = "建议")
    private String suggestion;
}
