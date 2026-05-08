package com.anti.fraud.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视频观看记录实体
 * 记录用户的视频学习进度
 */
@Data
@TableName("watch_record")
public class WatchRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 知识内容ID
     */
    private Long contentId;

    /**
     * 视频URL
     */
    private String videoUrl;

    /**
     * 当前播放位置(秒)
     */
    private Integer currentPosition;

    /**
     * 视频总时长(秒)
     */
    private Integer duration;

    /**
     * 是否看完(>90%时长)
     */
    private Boolean completed;

    /**
     * 最后观看时间
     */
    private LocalDateTime lastWatchTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
