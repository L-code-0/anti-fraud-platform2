package com.anti.fraud.modules.classroom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 班级任务统计VO
 */
@Data
@Schema(description = "班级任务统计VO")
public class ClassTaskStatsVO {

    @Schema(description = "任务ID")
    private Long taskId;

    @Schema(description = "任务标题")
    private String taskTitle;

    @Schema(description = "任务类型")
    private Integer taskType;

    @Schema(description = "总人数")
    private Integer totalCount;

    @Schema(description = "已完成人数")
    private Integer completedCount;

    @Schema(description = "进行中人数")
    private Integer inProgressCount;

    @Schema(description = "未开始人数")
    private Integer notStartedCount;

    @Schema(description = "完成率")
    private Double completionRate;

    @Schema(description = "平均得分")
    private Double averageScore;

    @Schema(description = "最高分")
    private Integer highestScore;

    @Schema(description = "最低分")
    private Integer lowestScore;

    @Schema(description = "学生排名列表")
    private List<StudentRankVO> rankings;
}
