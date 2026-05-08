package com.anti.fraud.modules.classroom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生任务进度VO
 */
@Data
@Schema(description = "学生任务进度VO")
public class ClassTaskProgressVO {

    @Schema(description = "进度ID")
    private Long id;

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务标题")
    private String taskTitle;

    @Schema(description = "任务类型")
    private Integer taskType;

    @Schema(description = "任务类型名称")
    private String taskTypeName;

    @Schema(description = "内容ID")
    private Long contentId;

    @Schema(description = "内容标题")
    private String contentTitle;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "是否必做")
    private Boolean required;

    @Schema(description = "完成进度(0-100)")
    private Integer progress;

    @Schema(description = "状态：0-未开始 1-进行中 2-已完成")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "完成时间")
    private LocalDateTime completeTime;

    @Schema(description = "得分")
    private Integer score;

    @Schema(description = "是否超时")
    private Boolean overdue;
}
