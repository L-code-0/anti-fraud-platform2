package com.anti.fraud.cache.config;

import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 布隆过滤器配置
 * 用于解决缓存穿透问题
 */
@Slf4j
@Component
public class BloomFilterConfig {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 知识ID布隆过滤器
     */
    private BloomFilter<Long> knowledgeBloomFilter;

    /**
     * 题目ID布隆过滤器
     */
    private BloomFilter<Long> questionBloomFilter;

    /**
     * 用户ID布隆过滤器
     */
    private BloomFilter<Long> userBloomFilter;

    /**
     * 是否已初始化
     */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * 初始化布隆过滤器
     * 默认预期插入数量：100000，误判率：0.01（1%）
     */
    @PostConstruct
    public void init() {
        try {
            log.info("开始初始化布隆过滤器...");

            // 初始化知识布隆过滤器
            knowledgeBloomFilter = BloomFilter.create(
                    Funnels.forLong(),
                    100000,  // 预期插入数量
                    0.01     // 误判率
            );

            // 初始化题目布隆过滤器
            questionBloomFilter = BloomFilter.create(
                    Funnels.forLong(),
                    50000,   // 预期插入数量
                    0.01     // 误判率
            );

            // 初始化用户布隆过滤器
            userBloomFilter = BloomFilter.create(
                    Funnels.forLong(),
                    50000,   // 预期插入数量
                    0.01     // 误判率
            );

            // 尝试从Redis恢复已存在的ID
            restoreFromRedis();

            initialized.set(true);
            log.info("布隆过滤器初始化完成");
        } catch (Exception e) {
            log.error("布隆过滤器初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 从Redis恢复已存在的ID
     */
    private void restoreFromRedis() {
        try {
            // 恢复知识ID
            restoreKnowledgeIds();

            // 恢复题目ID
            restoreQuestionIds();

            // 恢复用户ID
            restoreUserIds();

            log.info("布隆过滤器数据恢复完成");
        } catch (Exception e) {
            log.warn("从Redis恢复布隆过滤器数据失败: {}", e.getMessage());
        }
    }

    /**
     * 恢复知识ID
     */
    private void restoreKnowledgeIds() {
        try {
            // 从Redis获取所有知识ID
            List<Object> knowledgeIds = redisTemplate.opsForZSet()
                    .range("knowledge:all", 0, -1);
            
            if (knowledgeIds != null) {
                for (Object id : knowledgeIds) {
                    if (id instanceof Long) {
                        knowledgeBloomFilter.put((Long) id);
                    } else if (id instanceof Integer) {
                        knowledgeBloomFilter.put(((Integer) id).longValue());
                    } else if (id instanceof String) {
                        try {
                            knowledgeBloomFilter.put(Long.parseLong((String) id));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
                log.info("已恢复 {} 个知识ID到布隆过滤器", knowledgeIds.size());
            }
        } catch (Exception e) {
            log.debug("恢复知识ID失败: {}", e.getMessage());
        }
    }

    /**
     * 恢复题目ID
     */
    private void restoreQuestionIds() {
        try {
            // 从Redis获取所有题目ID
            List<Object> questionIds = redisTemplate.opsForZSet()
                    .range("question:all", 0, -1);
            
            if (questionIds != null) {
                for (Object id : questionIds) {
                    if (id instanceof Long) {
                        questionBloomFilter.put((Long) id);
                    } else if (id instanceof Integer) {
                        questionBloomFilter.put(((Integer) id).longValue());
                    } else if (id instanceof String) {
                        try {
                            questionBloomFilter.put(Long.parseLong((String) id));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
                log.info("已恢复 {} 个题目ID到布隆过滤器", questionIds.size());
            }
        } catch (Exception e) {
            log.debug("恢复题目ID失败: {}", e.getMessage());
        }
    }

    /**
     * 恢复用户ID
     */
    private void restoreUserIds() {
        try {
            // 从Redis获取所有用户ID
            List<Object> userIds = redisTemplate.opsForSet()
                    .members("user:all");
            
            if (userIds != null) {
                for (Object id : userIds) {
                    if (id instanceof Long) {
                        userBloomFilter.put((Long) id);
                    } else if (id instanceof Integer) {
                        userBloomFilter.put(((Integer) id).longValue());
                    } else if (id instanceof String) {
                        try {
                            userBloomFilter.put(Long.parseLong((String) id));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
                log.info("已恢复 {} 个用户ID到布隆过滤器", userIds.size());
            }
        } catch (Exception e) {
            log.debug("恢复用户ID失败: {}", e.getMessage());
        }
    }

    /**
     * 添加知识ID到布隆过滤器
     */
    public void addKnowledgeId(Long id) {
        if (knowledgeBloomFilter != null && id != null) {
            knowledgeBloomFilter.put(id);
            // 同时添加到Redis集合，便于恢复
            redisTemplate.opsForZSet().add("knowledge:all", id, System.currentTimeMillis());
        }
    }

    /**
     * 添加题目ID到布隆过滤器
     */
    public void addQuestionId(Long id) {
        if (questionBloomFilter != null && id != null) {
            questionBloomFilter.put(id);
            // 同时添加到Redis集合，便于恢复
            redisTemplate.opsForZSet().add("question:all", id, System.currentTimeMillis());
        }
    }

    /**
     * 添加用户ID到布隆过滤器
     */
    public void addUserId(Long id) {
        if (userBloomFilter != null && id != null) {
            userBloomFilter.put(id);
            // 同时添加到Redis集合，便于恢复
            redisTemplate.opsForSet().add("user:all", id);
        }
    }

    /**
     * 检查知识ID是否存在
     * 可能误判（返回true实际不存在），不会漏判（返回false一定不存在）
     */
    public boolean mightContainKnowledge(Long id) {
        if (!initialized.get() || knowledgeBloomFilter == null) {
            // 未初始化时，默认返回true，让请求继续查询数据库
            return true;
        }
        return knowledgeBloomFilter.mightContain(id);
    }

    /**
     * 检查题目ID是否存在
     */
    public boolean mightContainQuestion(Long id) {
        if (!initialized.get() || questionBloomFilter == null) {
            return true;
        }
        return questionBloomFilter.mightContain(id);
    }

    /**
     * 检查用户ID是否存在
     */
    public boolean mightContainUser(Long id) {
        if (!initialized.get() || userBloomFilter == null) {
            return true;
        }
        return userBloomFilter.mightContain(id);
    }

    /**
     * 获取布隆过滤器统计信息
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        
        if (knowledgeBloomFilter != null) {
            stats.put("knowledgeExpectedInsertions", knowledgeBloomFilter.expectedInsertions());
            stats.put("knowledgeFalsePositiveProbability", knowledgeBloomFilter.expectedFpp());
        }
        
        if (questionBloomFilter != null) {
            stats.put("questionExpectedInsertions", questionBloomFilter.expectedInsertions());
            stats.put("questionFalsePositiveProbability", questionBloomFilter.expectedFpp());
        }
        
        if (userBloomFilter != null) {
            stats.put("userExpectedInsertions", userBloomFilter.expectedInsertions());
            stats.put("userFalsePositiveProbability", userBloomFilter.expectedFpp());
        }
        
        return stats;
    }

    /**
     * 重新初始化布隆过滤器
     */
    public void reinitialize() {
        initialized.set(false);
        init();
    }
}
