package com.anti.fraud.modules.classroom.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 任务进度更新DTO
 */
@Data
@Schema(description = "任务进度更新DTO")
public class TaskProgressDTO {

    @NotNull(message = "任务ID不能为空")
    @Schema(description = "任务ID", required = true)
    private Long taskId;

    @NotNull(message = "进度不能为空")
    @Schema(description = "完成进度(0-100)", required = true)
    private Integer progress;

    @Schema(description = "得分（测试/演练）")
    private Integer score;
}
