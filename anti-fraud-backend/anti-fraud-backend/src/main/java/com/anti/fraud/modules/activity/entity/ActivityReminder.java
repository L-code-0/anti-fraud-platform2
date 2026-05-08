package com.anti.fraud.modules.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动提醒实体
 */
@Data
@TableName("activity_reminder")
public class ActivityReminder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 提醒类型：1-24小时前 2-1小时前
     */
    private Integer remindType;

    /**
     * 计划提醒时间
     */
    private LocalDateTime remindTime;

    /**
     * 提醒渠道：站内信,短信,邮件
     */
    private String remindChannel;

    /**
     * 状态：0-待发送 1-已发送 2-已失效
     */
    private Integer status;

    /**
     * 实际发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
