package com.anti.fraud.cache.service;

import com.anti.fraud.cache.config.BloomFilterConfig;
import com.anti.fraud.cache.util.RedisLockUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.anti.fraud.modules.knowledge.entity.KnowledgeContent;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeContentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 知识缓存服务
 * 实现多级缓存：本地缓存(Caffeine) -> Redis缓存 -> 数据库
 */
@Slf4j
@Service
public class KnowledgeCacheService {

    @Autowired
    private KnowledgeContentMapper knowledgeContentMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private BloomFilterConfig bloomFilterConfig;

    @Autowired
    private RedisLockUtil redisLockUtil;

    @Qualifier("knowledgeCacheBuilder")
    @Autowired
    private Caffeine<Object, Object> knowledgeCacheBuilder;

    /**
     * 本地缓存
     */
    private Cache<Long, KnowledgeContent> localCache;

    /**
     * 缓存键前缀
     */
    private static final String CACHE_KEY_PREFIX = "knowledge:";
    
    /**
     * 缓存键后缀（详情）
     */
    private static final String CACHE_KEY_DETAIL = ":detail";
    
    /**
     * 缓存过期时间
     */
    private static final Duration CACHE_EXPIRE = Duration.ofHours(1);

    /**
     * 热点数据过期时间（随机化，防止雪崩）
     */
    private static final Duration HOT_DATA_EXPIRE = Duration.ofMinutes(30);

    /**
     * 初始化本地缓存
     */
    private Cache<Long, KnowledgeContent> getLocalCache() {
        if (localCache == null) {
            localCache = knowledgeCacheBuilder.build();
        }
        return localCache;
    }

    /**
     * 获取知识详情（多级缓存实现）
     * 1. 先查本地缓存
     * 2. 再查Redis缓存
     * 3. 最后查数据库
     * 
     * @param id 知识ID
     * @return 知识详情
     */
    public KnowledgeContent getKnowledgeById(Long id) {
        if (id == null) {
            return null;
        }

        String cacheKey = CACHE_KEY_PREFIX + id + CACHE_KEY_DETAIL;

        // 1. 检查本地缓存
        KnowledgeContent localCacheResult = getLocalCache().getIfPresent(id);
        if (localCacheResult != null) {
            log.debug("知识详情命中本地缓存: id={}", id);
            return localCacheResult;
        }

        // 2. 检查Redis缓存
        try {
            KnowledgeContent redisCacheResult = (KnowledgeContent) redisTemplate.opsForValue().get(cacheKey);
            if (redisCacheResult != null) {
                log.debug("知识详情命中Redis缓存: id={}", id);
                // 回填本地缓存
                getLocalCache().put(id, redisCacheResult);
                return redisCacheResult;
            }
        } catch (Exception e) {
            log.warn("读取Redis缓存失败: id={}, error={}", id, e.getMessage());
        }

        // 3. 布隆过滤器检查（防止缓存穿透）
        if (!bloomFilterConfig.mightContainKnowledge(id)) {
            log.debug("布隆过滤器判断知识不存在: id={}", id);
            return null;
        }

        // 4. 使用分布式锁（防止缓存击穿）
        return redisLockUtil.tryLockAndExecute("knowledge:" + id, () -> {
            // 双重检查Redis缓存
            try {
                KnowledgeContent doubleCheckResult = (KnowledgeContent) redisTemplate.opsForValue().get(cacheKey);
                if (doubleCheckResult != null) {
                    log.debug("双重检查命中Redis缓存: id={}", id);
                    getLocalCache().put(id, doubleCheckResult);
                    return doubleCheckResult;
                }
            } catch (Exception e) {
                log.warn("双重检查Redis缓存失败: id={}, error={}", id, e.getMessage());
            }

            // 5. 查询数据库
            KnowledgeContent knowledge = knowledgeContentMapper.selectById(id);
            if (knowledge != null) {
                log.debug("知识详情从数据库加载: id={}", id);
                
                // 随机化过期时间，防止缓存雪崩
                Duration expireWithJitter = addJitter(
                        knowledge.getViewCount() != null && knowledge.getViewCount() > 1000 
                            ? HOT_DATA_EXPIRE 
                            : CACHE_EXPIRE
                );
                
                // 写入Redis缓存
                try {
                    redisTemplate.opsForValue().set(cacheKey, knowledge, expireWithJitter);
                    log.debug("知识详情写入Redis缓存: id={}, expire={}", id, expireWithJitter);
                } catch (Exception e) {
                    log.warn("写入Redis缓存失败: id={}, error={}", id, e.getMessage());
                }
                
                // 写入本地缓存
                getLocalCache().put(id, knowledge);
            } else {
                // 数据库也不存在，写入空值防止缓存穿透（设置较短过期时间）
                try {
                    redisTemplate.opsForValue().set(cacheKey, null, Duration.ofMinutes(5));
                } catch (Exception e) {
                    log.warn("写入空值缓存失败: id={}, error={}", id, e.getMessage());
                }
            }

            return knowledge;
        });
    }

    /**
     * 获取热点知识列表
     *
     * @param limit 数量限制
     * @return 知识列表
     */
    public List<Map<String, Object>> getHotKnowledgeList(int limit) {
        String cacheKey = "knowledge:hot:list:" + limit;

        try {
            // 先查Redis缓存
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> cachedList = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedList != null) {
                log.debug("热点知识列表命中Redis缓存: limit={}", limit);
                return cachedList;
            }
        } catch (Exception e) {
            log.warn("读取热点知识缓存失败: error={}", e.getMessage());
        }

        // 查询数据库
        List<Map<String, Object>> hotList = knowledgeContentMapper.selectHotKnowledge(limit);
        
        // 写入缓存
        try {
            redisTemplate.opsForValue().set(cacheKey, hotList, HOT_DATA_EXPIRE);
        } catch (Exception e) {
            log.warn("写入热点知识缓存失败: error={}", e.getMessage());
        }

        return hotList;
    }

    /**
     * 更新知识缓存
     *
     * @param knowledge 知识实体
     */
    public void updateCache(KnowledgeContent knowledge) {
        if (knowledge == null || knowledge.getId() == null) {
            return;
        }

        Long id = knowledge.getId();
        String cacheKey = CACHE_KEY_PREFIX + id + CACHE_KEY_DETAIL;

        // 更新本地缓存
        getLocalCache().put(id, knowledge);

        // 更新Redis缓存
        try {
            Duration expireWithJitter = addJitter(CACHE_EXPIRE);
            redisTemplate.opsForValue().set(cacheKey, knowledge, expireWithJitter);
            log.debug("知识缓存已更新: id={}", id);
        } catch (Exception e) {
            log.warn("更新Redis缓存失败: id={}, error={}", id, e.getMessage());
        }
    }

    /**
     * 删除知识缓存
     *
     * @param id 知识ID
     */
    public void evictCache(Long id) {
        if (id == null) {
            return;
        }

        String cacheKey = CACHE_KEY_PREFIX + id + CACHE_KEY_DETAIL;

        // 删除本地缓存
        getLocalCache().invalidate(id);

        // 删除Redis缓存
        try {
            redisTemplate.delete(cacheKey);
            // 删除热点列表缓存
            redisTemplate.delete("knowledge:hot:list:10");
            redisTemplate.delete("knowledge:hot:list:20");
            redisTemplate.delete("knowledge:hot:list:50");
            log.debug("知识缓存已删除: id={}", id);
        } catch (Exception e) {
            log.warn("删除Redis缓存失败: id={}, error={}", id, e.getMessage());
        }
    }

    /**
     * 预热知识缓存
     *
     * @param knowledgeList 知识列表
     */
    public void warmUp(List<KnowledgeContent> knowledgeList) {
        if (knowledgeList == null || knowledgeList.isEmpty()) {
            return;
        }

        log.info("开始预热知识缓存，数量: {}", knowledgeList.size());

        for (KnowledgeContent knowledge : knowledgeList) {
            if (knowledge != null && knowledge.getId() != null) {
                // 添加到布隆过滤器
                bloomFilterConfig.addKnowledgeId(knowledge.getId());
                
                // 写入本地缓存
                getLocalCache().put(knowledge.getId(), knowledge);
                
                // 写入Redis缓存
                String cacheKey = CACHE_KEY_PREFIX + knowledge.getId() + CACHE_KEY_DETAIL;
                try {
                    redisTemplate.opsForValue().set(cacheKey, knowledge, CACHE_EXPIRE);
                } catch (Exception e) {
                    log.warn("预热Redis缓存失败: id={}, error={}", knowledge.getId(), e.getMessage());
                }
            }
        }

        log.info("知识缓存预热完成");
    }

    /**
     * 添加随机抖动，防止缓存雪崩
     */
    private Duration addJitter(Duration baseDuration) {
        // 在基础时间的 ±10% 范围内随机
        long baseMillis = baseDuration.toMillis();
        long jitter = (long) (baseMillis * 0.1 * (Math.random() * 2 - 1));
        return Duration.ofMillis(baseMillis + jitter);
    }

    /**
     * 获取缓存统计信息
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        
        // 本地缓存统计
        if (localCache != null) {
            com.github.benmanes.caffeine.cache.stats.CacheStats localStats = localCache.stats();
            stats.put("localCacheSize", localCache.estimatedSize());
            stats.put("localCacheHitCount", localStats.hitCount());
            stats.put("localCacheMissCount", localStats.missCount());
            stats.put("localCacheHitRate", String.format("%.2f%%", localStats.hitRate() * 100));
        }
        
        return stats;
    }
}
