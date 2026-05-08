package com.anti.fraud.modules.classroom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 学生排名VO
 */
@Data
@Schema(description = "学生排名VO")
public class StudentRankVO {

    @Schema(description = "排名")
    private Integer rank;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "完成进度")
    private Integer progress;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "完成时间")
    private String completeTime;
}
