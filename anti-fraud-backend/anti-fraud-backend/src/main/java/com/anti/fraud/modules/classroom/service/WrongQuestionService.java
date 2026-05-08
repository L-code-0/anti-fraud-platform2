package com.anti.fraud.modules.classroom.service;

import com.anti.fraud.modules.classroom.entity.WrongQuestion;

import java.util.List;
import java.util.Map;

/**
 * 错题本服务接口
 */
public interface WrongQuestionService {

    /**
     * 添加错题
     */
    void addWrongQuestion(WrongQuestion wrongQuestion);

    /**
     * 获取错题列表
     */
    List<WrongQuestion> getWrongQuestions(Long userId, boolean onlyNotMastered);

    /**
     * 获取错题统计
     */
    Map<String, Object> getStats(Long userId);

    /**
     * 标记为已掌握
     */
    void markAsMastered(Long id, Long userId);

    /**
     * 增加复习次数
     */
    void incrementReviewCount(Long id, Long userId);

    /**
     * 删除错题
     */
    void deleteWrongQuestion(Long id, Long userId);

    /**
     * 清空已掌握错题
     */
    void clearMastered(Long userId);

    /**
     * 批量添加错题
     */
    void batchAddWrongQuestions(Long userId, List<WrongQuestion> wrongQuestions);
}
