package com.anti.fraud.modules.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 学习推荐VO
 */
@Data
@Schema(description = "学习推荐VO")
public class RecommendationVO {

    @Schema(description = "内容ID")
    private Long contentId;

    @Schema(description = "内容标题")
    private String contentTitle;

    @Schema(description = "推荐理由")
    private String reason;

    @Schema(description = "内容类型")
    private String contentType;
}
