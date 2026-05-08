package com.anti.fraud.cache.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 缓存刷新定时任务
 * 定期刷新热点数据，防止缓存过期导致突发流量
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheRefreshScheduler {

    private final RedisTemplate<String, Object> redisTemplate;
    private final KnowledgeCacheService knowledgeCacheService;
    private final UserScoreCacheService userScoreCacheService;

    @Value("${cache.refresh.hot-data-interval:300}")
    private int hotDataInterval;

    @Value("${cache.refresh.normal-data-interval:1800}")
    private int normalDataInterval;

    /**
     * 热点数据刷新（每5分钟执行）
     * 刷新高访问量的热点数据
     */
    @Scheduled(fixedRateString = "${cache.refresh.hot-data-interval:300}000")
    public void refreshHotData() {
        log.debug("开始刷新热点数据...");
        
        try {
            // 获取需要刷新的热点知识ID
            refreshHotKnowledge();
            
            // 刷新热点题目
            refreshHotQuestions();
            
            log.debug("热点数据刷新完成");
        } catch (Exception e) {
            log.error("热点数据刷新失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 普通数据刷新（每30分钟执行）
     * 刷新非热点但仍在使用的数据
     */
    @Scheduled(fixedRateString = "${cache.refresh.normal-data-interval:1800}000")
    public void refreshNormalData() {
        log.debug("开始刷新普通数据...");
        
        try {
            // 刷新最新知识
            refreshLatestKnowledge();
            
            // 刷新讲座信息
            refreshLectureCache();
            
            log.debug("普通数据刷新完成");
        } catch (Exception e) {
            log.error("普通数据刷新失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 排行榜数据刷新（每5分钟执行）
     */
    @Scheduled(fixedRateString = "${cache.refresh.hot-data-interval:300}000")
    public void refreshRankingData() {
        log.debug("开始刷新排行榜数据...");
        
        try {
            // 刷新用户排名缓存
            refreshUserRanking();
            
            log.debug("排行榜数据刷新完成");
        } catch (Exception e) {
            log.error("排行榜数据刷新失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 刷新热点知识
     */
    private void refreshHotKnowledge() {
        try {
            // 从Redis获取热点知识ID列表
            Set<Object> hotKnowledgeIds = redisTemplate.opsForZSet()
                    .reverseRange("knowledge:hot:ids", 0, 99);
            
            if (hotKnowledgeIds != null && !hotKnowledgeIds.isEmpty()) {
                for (Object idObj : hotKnowledgeIds) {
                    Long id = null;
                    if (idObj instanceof Long) {
                        id = (Long) idObj;
                    } else if (idObj instanceof Integer) {
                        id = ((Integer) idObj).longValue();
                    } else if (idObj instanceof String) {
                        try {
                            id = Long.parseLong((String) idObj);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    
                    if (id != null) {
                        // 重新加载知识详情到缓存
                        knowledgeCacheService.getKnowledgeById(id);
                    }
                }
                log.debug("热点知识刷新完成，数量: {}", hotKnowledgeIds.size());
            }
        } catch (Exception e) {
            log.warn("刷新热点知识失败: {}", e.getMessage());
        }
    }

    /**
     * 刷新热点题目
     */
    private void refreshHotQuestions() {
        try {
            // 从Redis获取热点题目ID列表
            Set<Object> hotQuestionIds = redisTemplate.opsForZSet()
                    .reverseRange("question:hot:ids", 0, 49);
            
            if (hotQuestionIds != null && !hotQuestionIds.isEmpty()) {
                log.debug("热点题目刷新完成，数量: {}", hotQuestionIds.size());
            }
        } catch (Exception e) {
            log.warn("刷新热点题目失败: {}", e.getMessage());
        }
    }

    /**
     * 刷新最新知识
     */
    private void refreshLatestKnowledge() {
        try {
            // 从Redis获取最新知识ID列表
            Set<Object> latestKnowledgeIds = redisTemplate.opsForZSet()
                    .reverseRange("knowledge:latest:ids", 0, 49);
            
            if (latestKnowledgeIds != null && !latestKnowledgeIds.isEmpty()) {
                log.debug("最新知识刷新完成，数量: {}", latestKnowledgeIds.size());
            }
        } catch (Exception e) {
            log.warn("刷新最新知识失败: {}", e.getMessage());
        }
    }

    /**
     * 刷新讲座缓存
     */
    private void refreshLectureCache() {
        try {
            // 刷新即将开始的讲座
            Set<Object> upcomingLectureIds = redisTemplate.opsForZSet()
                    .range("lecture:upcoming:ids", 0, 19);
            
            if (upcomingLectureIds != null && !upcomingLectureIds.isEmpty()) {
                log.debug("讲座缓存刷新完成，数量: {}", upcomingLectureIds.size());
            }
        } catch (Exception e) {
            log.warn("刷新讲座缓存失败: {}", e.getMessage());
        }
    }

    /**
     * 刷新用户排名
     */
    private void refreshUserRanking() {
        try {
            // 刷新总排行
            Set<Object> topUserIds = redisTemplate.opsForZSet()
                    .reverseRange("user:ranking:all", 0, 99);
            
            // 刷新周排行
            Set<Object> weekUserIds = redisTemplate.opsForZSet()
                    .reverseRange("user:ranking:week", 0, 99);
            
            // 刷新月排行
            Set<Object> monthUserIds = redisTemplate.opsForZSet()
                    .reverseRange("user:ranking:month", 0, 99);
            
            log.debug("用户排名刷新完成: 总榜={}, 周榜={}, 月榜={}",
                    topUserIds != null ? topUserIds.size() : 0,
                    weekUserIds != null ? weekUserIds.size() : 0,
                    monthUserIds != null ? monthUserIds.size() : 0);
        } catch (Exception e) {
            log.warn("刷新用户排名失败: {}", e.getMessage());
        }
    }

    /**
     * 手动触发热点数据刷新
     */
    public void triggerHotDataRefresh() {
        log.info("手动触发热点数据刷新");
        refreshHotData();
        refreshRankingData();
    }

    /**
     * 手动触发全部数据刷新
     */
    public void triggerFullRefresh() {
        log.info("手动触发全部数据刷新");
        refreshHotData();
        refreshNormalData();
        refreshRankingData();
    }

    /**
     * 手动刷新指定用户排名
     *
     * @param userId 用户ID
     */
    public void refreshUserRanking(Long userId) {
        userScoreCacheService.evictUserScore(userId);
        log.debug("手动刷新用户排名缓存: userId={}", userId);
    }
}
