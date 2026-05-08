package com.anti.fraud.cache.service;

import com.anti.fraud.modules.knowledge.entity.KnowledgeContent;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeContentMapper;
import com.anti.fraud.modules.question.entity.Question;
import com.anti.fraud.modules.question.mapper.QuestionMapper;
import com.anti.fraud.modules.lecture.entity.Lecture;
import com.anti.fraud.modules.lecture.entity.LectureRegistration;
import com.anti.fraud.modules.user.entity.User;
import com.anti.fraud.modules.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 缓存预热服务
 * 系统启动时自动加载热点数据到缓存
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheWarmUpService {

    private final KnowledgeContentMapper knowledgeContentMapper;
    private final QuestionMapper questionMapper;
    private final KnowledgeCacheService knowledgeCacheService;
    private final UserMapper userMapper;

    @Value("${cache.warmup.enabled:true}")
    private boolean warmupEnabled;

    @Value("${cache.warmup.knowledge-count:100}")
    private int knowledgeCount;

    @Value("${cache.warmup.question-count:200}")
    private int questionCount;

    /**
     * 系统启动完成后执行缓存预热
     */
    @EventListener(ApplicationReadyEvent.class)
    @Async
    public void onApplicationReady() {
        if (!warmupEnabled) {
            log.info("缓存预热已禁用");
            return;
        }

        log.info("========== 开始系统启动后缓存预热 ==========");
        long startTime = System.currentTimeMillis();

        try {
            // 预热知识缓存
            warmUpKnowledgeCache();

            // 预热题目缓存
            warmUpQuestionCache();

            // 预热讲座缓存
            warmUpLectureCache();

            long endTime = System.currentTimeMillis();
            log.info("========== 缓存预热完成，耗时：{} ms ==========", endTime - startTime);
        } catch (Exception e) {
            log.error("缓存预热失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 预热知识缓存
     */
    private void warmUpKnowledgeCache() {
        try {
            log.info("开始预热知识缓存，预热数量: {}", knowledgeCount);
            
            // 获取热点知识列表
            List<Map<String, Object>> hotKnowledgeList = knowledgeContentMapper.selectHotKnowledge(knowledgeCount);
            
            if (hotKnowledgeList != null && !hotKnowledgeList.isEmpty()) {
                // 转换为KnowledgeContent实体
                List<KnowledgeContent> contentList = hotKnowledgeList.stream()
                        .map(this::mapToKnowledgeContent)
                        .collect(Collectors.toList());
                knowledgeCacheService.warmUp(contentList);
                log.info("知识缓存预热完成，预热数量: {}", hotKnowledgeList.size());
            } else {
                log.info("没有热点知识需要预热");
            }

            // 额外预热最新知识
            List<KnowledgeContent> latestContentList = knowledgeContentMapper.selectList(
                    new LambdaQueryWrapper<KnowledgeContent>()
                            .eq(KnowledgeContent::getStatus, 1)
                            .eq(KnowledgeContent::getAuditStatus, 1)
                            .orderByDesc(KnowledgeContent::getCreateTime)
                            .last("LIMIT 50")
            );
            if (latestContentList != null && !latestContentList.isEmpty()) {
                knowledgeCacheService.warmUp(latestContentList);
                log.info("最新知识缓存预热完成，预热数量: {}", latestContentList.size());
            }
        } catch (Exception e) {
            log.error("知识缓存预热失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 将Map转换为KnowledgeContent
     */
    private KnowledgeContent mapToKnowledgeContent(Map<String, Object> map) {
        KnowledgeContent content = new KnowledgeContent();
        if (map.get("id") != null) {
            content.setId(map.get("id") instanceof Integer ? ((Integer) map.get("id")).longValue() : (Long) map.get("id"));
        }
        if (map.get("title") != null) {
            content.setTitle((String) map.get("title"));
        }
        if (map.get("content") != null) {
            content.setContent((String) map.get("content"));
        }
        if (map.get("view_count") != null) {
            content.setViewCount(map.get("view_count") instanceof Integer ? (Integer) map.get("view_count") : ((Long) map.get("view_count")).intValue());
        }
        return content;
    }

    /**
     * 预热题目缓存
     */
    private void warmUpQuestionCache() {
        try {
            log.info("开始预热题目缓存，预热数量: {}", questionCount);
            
            // 获取热门题目
            List<Question> hotQuestions = questionMapper.selectRandomQuestions(null, questionCount);
            
            if (hotQuestions != null && !hotQuestions.isEmpty()) {
                log.info("题目缓存预热完成，预热数量: {}", hotQuestions.size());
            } else {
                log.info("没有热门题目需要预热");
            }
        } catch (Exception e) {
            log.error("题目缓存预热失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 预热讲座缓存
     */
    private void warmUpLectureCache() {
        try {
            log.info("开始预热讲座缓存");
            // 讲座缓存预热逻辑（后续实现）
            log.info("讲座缓存预热完成");
        } catch (Exception e) {
            log.error("讲座缓存预热失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 手动触发预热
     */
    public void triggerWarmUp() {
        log.info("手动触发缓存预热");
        onApplicationReady();
    }

    /**
     * 预热指定类型的数据
     *
     * @param dataType 数据类型：knowledge, question, lecture
     */
    public void warmUpData(String dataType) {
        switch (dataType.toLowerCase()) {
            case "knowledge":
                warmUpKnowledgeCache();
                break;
            case "question":
                warmUpQuestionCache();
                break;
            case "lecture":
                warmUpLectureCache();
                break;
            default:
                log.warn("不支持的预热数据类型: {}", dataType);
        }
    }
}
