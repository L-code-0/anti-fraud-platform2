package com.anti.fraud.modules.classroom.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级任务VO
 */
@Data
@Schema(description = "班级任务VO")
public class ClassTaskVO {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "教师ID")
    private Long teacherId;

    @Schema(description = "教师姓名")
    private String teacherName;

    @Schema(description = "任务标题")
    private String taskTitle;

    @Schema(description = "任务描述")
    private String taskDesc;

    @Schema(description = "任务类型：1-知识学习 2-测试 3-演练")
    private Integer taskType;

    @Schema(description = "任务类型名称")
    private String taskTypeName;

    @Schema(description = "关联内容ID")
    private Long contentId;

    @Schema(description = "关联内容标题")
    private String contentTitle;

    @Schema(description = "截止时间")
    private LocalDateTime deadline;

    @Schema(description = "是否必做")
    private Boolean required;

    @Schema(description = "状态：0-草稿 1-已发布 2-已结束")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成人数")
    private Integer completedCount;

    @Schema(description = "总人数")
    private Integer totalCount;

    @Schema(description = "完成率")
    private Double completionRate;
}
