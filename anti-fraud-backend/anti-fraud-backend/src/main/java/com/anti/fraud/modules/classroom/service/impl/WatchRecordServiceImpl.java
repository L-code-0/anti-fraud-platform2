package com.anti.fraud.modules.classroom.service.impl;

import com.anti.fraud.modules.classroom.entity.ClassTaskProgress;
import com.anti.fraud.modules.classroom.mapper.ClassTaskProgressMapper;
import com.anti.fraud.modules.learning.dto.WatchProgressDTO;
import com.anti.fraud.modules.learning.entity.WatchRecord;
import com.anti.fraud.modules.learning.mapper.WatchRecordMapper;
import com.anti.fraud.modules.learning.service.WatchRecordService;
import com.anti.fraud.modules.learning.vo.WatchProgressVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 视频观看记录服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WatchRecordServiceImpl extends ServiceImpl<WatchRecordMapper, WatchRecord> implements WatchRecordService {

    private final WatchRecordMapper watchRecordMapper;
    private final ClassTaskProgressMapper progressMapper;

    // 看完视频的标准：观看超过90%的时长
    private static final double COMPLETION_THRESHOLD = 0.9;

    @Override
    @Transactional
    public void saveProgress(WatchProgressDTO dto, Long userId) {
        // 查询是否存在记录
        WatchRecord record = watchRecordMapper.selectByUserAndContent(userId, dto.getContentId());

        if (record == null) {
            // 新建记录
            record = new WatchRecord();
            record.setUserId(userId);
            record.setContentId(dto.getContentId());
            record.setVideoUrl(dto.getVideoUrl());
            record.setCurrentPosition(dto.getCurrentPosition());
            record.setDuration(dto.getDuration());
            record.setLastWatchTime(LocalDateTime.now());
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());

            // 判断是否看完
            if (dto.getDuration() > 0 && (double) dto.getCurrentPosition() / dto.getDuration() >= COMPLETION_THRESHOLD) {
                record.setCompleted(true);
            } else {
                record.setCompleted(false);
            }

            watchRecordMapper.insert(record);
        } else {
            // 更新记录
            record.setCurrentPosition(dto.getCurrentPosition());
            record.setDuration(dto.getDuration());
            record.setLastWatchTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());

            // 判断是否看完
            if (dto.getDuration() > 0 && (double) dto.getCurrentPosition() / dto.getDuration() >= COMPLETION_THRESHOLD) {
                record.setCompleted(true);
            }

            watchRecordMapper.updateById(record);
        }

        // 如果有关联的班级任务，更新任务进度
        if (dto.getTaskId() != null && record.getCompleted()) {
            updateClassTaskProgress(dto.getTaskId(), userId, 100);
        }

        log.debug("保存观看进度: userId={}, contentId={}, position={}, completed={}",
                userId, dto.getContentId(), dto.getCurrentPosition(), record.getCompleted());
    }

    @Override
    public WatchProgressVO getProgress(Long contentId, Long userId) {
        WatchRecord record = watchRecordMapper.selectByUserAndContent(userId, contentId);

        WatchProgressVO vo = new WatchProgressVO();
        vo.setContentId(contentId);

        if (record != null) {
            vo.setCurrentPosition(record.getCurrentPosition());
            vo.setDuration(record.getDuration());
            vo.setCompleted(record.getCompleted());
            vo.setProgressPercent(record.getDuration() > 0 ?
                    (int) ((double) record.getCurrentPosition() / record.getDuration() * 100) : 0);
            vo.setLastWatchTime(record.getLastWatchTime() != null ?
                    record.getLastWatchTime().toString() : null);
        } else {
            vo.setCurrentPosition(0);
            vo.setDuration(0);
            vo.setCompleted(false);
            vo.setProgressPercent(0);
        }

        return vo;
    }

    @Override
    @Transactional
    public void markCompleted(Long contentId, Long userId) {
        watchRecordMapper.markCompleted(userId, contentId);
        log.info("视频已标记为完成: contentId={}, userId={}", contentId, userId);
    }

    /**
     * 更新班级任务进度
     */
    private void updateClassTaskProgress(Long taskId, Long studentId, int progress) {
        ClassTaskProgress taskProgress = progressMapper.selectByTaskAndStudent(taskId, studentId);
        if (taskProgress != null) {
            taskProgress.setProgress(progress);
            taskProgress.setStatus(progress >= 100 ? 2 : 1);
            taskProgress.setUpdateTime(LocalDateTime.now());
            if (progress >= 100) {
                taskProgress.setCompleteTime(LocalDateTime.now());
            }
            progressMapper.updateById(taskProgress);
        }
    }
}
