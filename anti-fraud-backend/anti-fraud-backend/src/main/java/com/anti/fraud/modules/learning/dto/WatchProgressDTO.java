package com.anti.fraud.modules.learning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 视频观看进度DTO
 */
@Data
@Schema(description = "视频观看进度DTO")
public class WatchProgressDTO {

    @NotNull(message = "内容ID不能为空")
    @Schema(description = "知识内容ID", required = true)
    private Long contentId;

    @NotNull(message = "视频URL不能为空")
    @Schema(description = "视频URL", required = true)
    private String videoUrl;

    @NotNull(message = "当前播放位置不能为空")
    @Schema(description = "当前播放位置(秒)", required = true)
    private Integer currentPosition;

    @NotNull(message = "视频时长不能为空")
    @Schema(description = "视频总时长(秒)", required = true)
    private Integer duration;

    @Schema(description = "关联的班级任务ID（可选）")
    private Long taskId;
}
