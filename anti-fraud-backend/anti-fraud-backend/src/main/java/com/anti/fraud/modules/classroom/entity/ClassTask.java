package com.anti.fraud.modules.classroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级任务实体
 * 用于绑定班级与学习内容（知识/测试/演练）
 */
@Data
@TableName("class_task")
public class ClassTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 发布教师ID
     */
    private Long teacherId;

    /**
     * 教师姓名
     */
    private String teacherName;

    /**
     * 任务标题
     */
    private String taskTitle;

    /**
     * 任务描述
     */
    private String taskDesc;

    /**
     * 任务类型：1-知识学习 2-测试 3-演练
     */
    private Integer taskType;

    /**
     * 关联内容ID（知识/试卷/场景ID）
     */
    private Long contentId;

    /**
     * 关联内容标题
     */
    private String contentTitle;

    /**
     * 截止时间
     */
    private LocalDateTime deadline;

    /**
     * 是否必做：0-选做 1-必做
     */
    private Boolean required;

    /**
     * 状态：0-草稿 1-已发布 2-已结束
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
