package com.anti.fraud.modules.learning.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 视频观看进度VO
 */
@Data
@Schema(description = "视频观看进度VO")
public class WatchProgressVO {

    @Schema(description = "内容ID")
    private Long contentId;

    @Schema(description = "当前播放位置(秒)")
    private Integer currentPosition;

    @Schema(description = "视频总时长(秒)")
    private Integer duration;

    @Schema(description = "观看进度百分比")
    private Integer progressPercent;

    @Schema(description = "是否已完成")
    private Boolean completed;

    @Schema(description = "上次观看时间")
    private String lastWatchTime;
}
