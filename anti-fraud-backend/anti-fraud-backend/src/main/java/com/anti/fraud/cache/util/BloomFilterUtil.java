package com.anti.fraud.cache.util;

import com.anti.fraud.cache.config.BloomFilterConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 布隆过滤器工具类
 * 提供便捷的缓存穿透防护方法
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BloomFilterUtil {

    private final BloomFilterConfig bloomFilterConfig;

    /**
     * 检查知识ID是否存在
     * 返回false时，可以直接返回null，无需查询数据库
     *
     * @param id 知识ID
     * @return 是否可能存在
     */
    public boolean mightContainKnowledge(Long id) {
        try {
            return bloomFilterConfig.mightContainKnowledge(id);
        } catch (Exception e) {
            log.warn("布隆过滤器检查失败，使用默认策略: {}", e.getMessage());
            // 发生异常时，返回true让请求继续查询数据库
            return true;
        }
    }

    /**
     * 检查题目ID是否存在
     *
     * @param id 题目ID
     * @return 是否可能存在
     */
    public boolean mightContainQuestion(Long id) {
        try {
            return bloomFilterConfig.mightContainQuestion(id);
        } catch (Exception e) {
            log.warn("布隆过滤器检查失败，使用默认策略: {}", e.getMessage());
            return true;
        }
    }

    /**
     * 检查用户ID是否存在
     *
     * @param id 用户ID
     * @return 是否可能存在
     */
    public boolean mightContainUser(Long id) {
        try {
            return bloomFilterConfig.mightContainUser(id);
        } catch (Exception e) {
            log.warn("布隆过滤器检查失败，使用默认策略: {}", e.getMessage());
            return true;
        }
    }

    /**
     * 添加知识ID
     *
     * @param id 知识ID
     */
    public void addKnowledgeId(Long id) {
        try {
            bloomFilterConfig.addKnowledgeId(id);
        } catch (Exception e) {
            log.warn("添加知识ID到布隆过滤器失败: {}", e.getMessage());
        }
    }

    /**
     * 添加题目ID
     *
     * @param id 题目ID
     */
    public void addQuestionId(Long id) {
        try {
            bloomFilterConfig.addQuestionId(id);
        } catch (Exception e) {
            log.warn("添加题目ID到布隆过滤器失败: {}", e.getMessage());
        }
    }

    /**
     * 添加用户ID
     *
     * @param id 用户ID
     */
    public void addUserId(Long id) {
        try {
            bloomFilterConfig.addUserId(id);
        } catch (Exception e) {
            log.warn("添加用户ID到布隆过滤器失败: {}", e.getMessage());
        }
    }

    /**
     * 重新初始化布隆过滤器
     */
    public void reinitialize() {
        try {
            bloomFilterConfig.reinitialize();
        } catch (Exception e) {
            log.error("重新初始化布隆过滤器失败: {}", e.getMessage());
        }
    }

    /**
     * 获取布隆过滤器统计信息
     *
     * @return 统计信息
     */
    public java.util.Map<String, Object> getStats() {
        try {
            return bloomFilterConfig.getStats();
        } catch (Exception e) {
            log.warn("获取布隆过滤器统计信息失败: {}", e.getMessage());
            return java.util.Map.of();
        }
    }
}
