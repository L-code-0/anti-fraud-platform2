package com.anti.fraud.modules.classroom.service.impl;

import com.anti.fraud.modules.classroom.entity.WrongQuestion;
import com.anti.fraud.modules.classroom.mapper.WrongQuestionMapper;
import com.anti.fraud.modules.classroom.service.WrongQuestionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 错题本服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WrongQuestionServiceImpl implements WrongQuestionService {

    private final WrongQuestionMapper wrongQuestionMapper;

    @Override
    @Transactional
    public void addWrongQuestion(WrongQuestion wrongQuestion) {
        // 检查是否已存在
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, wrongQuestion.getUserId())
               .eq(WrongQuestion::getQuestionId, wrongQuestion.getQuestionId())
               .eq(WrongQuestion::getTestRecordId, wrongQuestion.getTestRecordId());
        
        WrongQuestion existing = wrongQuestionMapper.selectOne(wrapper);
        
        if (existing != null) {
            // 更新现有记录
            existing.setUserAnswer(wrongQuestion.getUserAnswer());
            existing.setIsRight(wrongQuestion.getIsRight());
            existing.setUpdateTime(LocalDateTime.now());
            wrongQuestionMapper.updateById(existing);
        } else {
            // 新增记录
            wrongQuestion.setReviewCount(0);
            wrongQuestion.setMastered(false);
            wrongQuestion.setCreateTime(LocalDateTime.now());
            wrongQuestion.setUpdateTime(LocalDateTime.now());
            wrongQuestionMapper.insert(wrongQuestion);
        }
        
        log.info("错题已添加: userId={}, questionId={}", 
                wrongQuestion.getUserId(), wrongQuestion.getQuestionId());
    }

    @Override
    public List<WrongQuestion> getWrongQuestions(Long userId, boolean onlyNotMastered) {
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, userId);
        
        if (onlyNotMastered) {
            wrapper.eq(WrongQuestion::getMastered, false);
        }
        
        wrapper.orderByDesc(WrongQuestion::getCreateTime);
        
        return wrongQuestionMapper.selectList(wrapper);
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        int total = wrongQuestionMapper.countByUserId(userId);
        int notMastered = wrongQuestionMapper.countNotMastered(userId);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", total);
        stats.put("notMasteredCount", notMastered);
        stats.put("masteredCount", total - notMastered);
        stats.put("masteredRate", total > 0 ? (double) (total - notMastered) / total * 100 : 0);
        
        return stats;
    }

    @Override
    @Transactional
    public void markAsMastered(Long id, Long userId) {
        WrongQuestion wrongQuestion = wrongQuestionMapper.selectById(id);
        
        if (wrongQuestion == null) {
            throw new RuntimeException("错题记录不存在");
        }
        
        if (!wrongQuestion.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此错题");
        }
        
        wrongQuestion.setMastered(true);
        wrongQuestion.setUpdateTime(LocalDateTime.now());
        wrongQuestionMapper.updateById(wrongQuestion);
        
        log.info("错题已标记为掌握: id={}, userId={}", id, userId);
    }

    @Override
    @Transactional
    public void incrementReviewCount(Long id, Long userId) {
        WrongQuestion wrongQuestion = wrongQuestionMapper.selectById(id);
        
        if (wrongQuestion == null) {
            throw new RuntimeException("错题记录不存在");
        }
        
        if (!wrongQuestion.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此错题");
        }
        
        wrongQuestionMapper.incrementReviewCount(id);
        
        log.debug("复习次数已更新: id={}, userId={}", id, userId);
    }

    @Override
    @Transactional
    public void deleteWrongQuestion(Long id, Long userId) {
        WrongQuestion wrongQuestion = wrongQuestionMapper.selectById(id);
        
        if (wrongQuestion == null) {
            throw new RuntimeException("错题记录不存在");
        }
        
        if (!wrongQuestion.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此错题");
        }
        
        wrongQuestionMapper.deleteById(id);
        
        log.info("错题已删除: id={}, userId={}", id, userId);
    }

    @Override
    @Transactional
    public void clearMastered(Long userId) {
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getUserId, userId)
               .eq(WrongQuestion::getMastered, true);
        
        wrongQuestionMapper.delete(wrapper);
        
        log.info("已掌握的错题已清空: userId={}", userId);
    }

    @Override
    @Transactional
    public void batchAddWrongQuestions(Long userId, List<WrongQuestion> wrongQuestions) {
        for (WrongQuestion wrongQuestion : wrongQuestions) {
            wrongQuestion.setUserId(userId);
            addWrongQuestion(wrongQuestion);
        }
    }
}
