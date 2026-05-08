package com.anti.fraud.modules.classroom.service;

import com.anti.fraud.modules.learning.dto.WatchProgressDTO;
import com.anti.fraud.modules.learning.vo.WatchProgressVO;

/**
 * 视频观看记录服务接口
 */
public interface WatchRecordService {

    /**
     * 保存观看进度
     */
    void saveProgress(WatchProgressDTO dto, Long userId);

    /**
     * 获取观看进度
     */
    WatchProgressVO getProgress(Long contentId, Long userId);

    /**
     * 标记视频为已完成
     */
    void markCompleted(Long contentId, Long userId);
}
