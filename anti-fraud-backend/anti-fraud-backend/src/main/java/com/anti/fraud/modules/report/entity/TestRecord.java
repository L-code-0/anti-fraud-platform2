package com.anti.fraud.modules.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 测试记录实体
 */
@Data
@TableName("test_record")
public class TestRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 试卷ID
     */
    private Long paperId;

    /**
     * 试卷名称
     */
    private String paperName;

    /**
     * 得分
     */
    private Integer score;

    /**
     * 用时（秒）
     */
    private Integer timeSpent;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 状态：0-进行中 1-已完成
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
