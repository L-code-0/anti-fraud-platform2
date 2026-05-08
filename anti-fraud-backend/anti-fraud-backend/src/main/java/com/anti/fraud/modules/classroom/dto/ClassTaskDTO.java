package com.anti.fraud.modules.classroom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 班级任务DTO
 */
@Data
@Schema(description = "班级任务创建/更新DTO")
public class ClassTaskDTO {

    @Schema(description = "任务ID（更新时传入）")
    private Long id;

    @NotNull(message = "班级ID不能为空")
    @Schema(description = "班级ID", required = true)
    private Long classId;

    @NotBlank(message = "任务标题不能为空")
    @Schema(description = "任务标题", required = true)
    private String taskTitle;

    @Schema(description = "任务描述")
    private String taskDesc;

    @NotNull(message = "任务类型不能为空")
    @Schema(description = "任务类型：1-知识学习 2-测试 3-演练", required = true)
    private Integer taskType;

    @Schema(description = "关联内容ID（知识/试卷/场景ID）")
    private Long contentId;

    @Schema(description = "关联内容标题")
    private String contentTitle;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "是否必做：0-选做 1-必做")
    private Boolean required = true;

    @Schema(description = "状态：0-草稿 1-已发布")
    private Integer status = 0;
}
