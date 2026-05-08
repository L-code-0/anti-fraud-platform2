package com.anti.fraud.cache.service;

import com.anti.fraud.cache.config.BloomFilterConfig;
import com.anti.fraud.cache.util.RedisLockUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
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
 * 用户积分缓存服务
 * 实现多级缓存：本地缓存(Caffeine) -> Redis缓存 -> 数据库
 */
@Slf4j
@Service
public class UserScoreCacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private BloomFilterConfig bloomFilterConfig;

    @Autowired
    private RedisLockUtil redisLockUtil;

    @Qualifier("userScoreCacheBuilder")
    @Autowired
    private Caffeine<Object, Object> userScoreCacheBuilder;

    /**
     * 本地缓存
     */
    private Cache<Long, Map<String, Object>> localCache;

    /**
     * 缓存键前缀
     */
    private static final String CACHE_KEY_PREFIX = "user:score:";
    
    /**
     * 排名缓存键
     */
    private static final String RANKING_CACHE_KEY = "user:ranking:";
    
    /**
     * 缓存过期时间（秒）
     */
    private static final Duration CACHE_EXPIRE = Duration.ofMinutes(5);

    /**
     * 初始化本地缓存
     */
    private Cache<Long, Map<String, Object>> getLocalCache() {
        if (localCache == null) {
            localCache = userScoreCacheBuilder.build();
        }
        return localCache;
    }

    /**
     * 获取用户积分信息（多级缓存实现）
     *
     * @param userId 用户ID
     * @return 积分信息Map，包含：totalPoints(总积分), level(等级), learningDuration(学习时长)
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getUserScore(Long userId) {
        if (userId == null) {
            return null;
        }

        String cacheKey = CACHE_KEY_PREFIX + userId;

        // 1. 检查本地缓存
        Map<String, Object> localCacheResult = getLocalCache().getIfPresent(userId);
        if (localCacheResult != null) {
            log.debug("用户积分命中本地缓存: userId={}", userId);
            return localCacheResult;
        }

        // 2. 检查Redis缓存
        try {
            Map<String, Object> redisCacheResult = (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
            if (redisCacheResult != null) {
                log.debug("用户积分命中Redis缓存: userId={}", userId);
                // 回填本地缓存
                getLocalCache().put(userId, redisCacheResult);
                return redisCacheResult;
            }
        } catch (Exception e) {
            log.warn("读取用户积分Redis缓存失败: userId={}, error={}", userId, e.getMessage());
        }

        // 3. 使用分布式锁
        return redisLockUtil.tryLockAndExecute("userScore:" + userId, () -> {
            // 双重检查Redis缓存
            try {
                Map<String, Object> doubleCheckResult = (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
                if (doubleCheckResult != null) {
                    log.debug("双重检查命中用户积分Redis缓存: userId={}", userId);
                    getLocalCache().put(userId, doubleCheckResult);
                    return doubleCheckResult;
                }
            } catch (Exception e) {
                log.warn("双重检查用户积分Redis缓存失败: userId={}, error={}", userId, e.getMessage());
            }

            // 4. 查询数据库（这里需要注入UserPointsService或UserMapper）
            // 暂时返回null，实际使用时需要注入服务
            log.debug("用户积分需要从数据库加载: userId={}", userId);
            return null;
        });
    }

    /**
     * 更新用户积分缓存
     *
     * @param userId 用户ID
     * @param scoreInfo 积分信息
     */
    public void updateUserScore(Long userId, Map<String, Object> scoreInfo) {
        if (userId == null || scoreInfo == null) {
            return;
        }

        String cacheKey = CACHE_KEY_PREFIX + userId;

        // 更新本地缓存
        getLocalCache().put(userId, scoreInfo);

        // 更新Redis缓存
        try {
            redisTemplate.opsForValue().set(cacheKey, scoreInfo, CACHE_EXPIRE);
            log.debug("用户积分缓存已更新: userId={}", userId);
        } catch (Exception e) {
            log.warn("更新用户积分Redis缓存失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    /**
     * 删除用户积分缓存
     *
     * @param userId 用户ID
     */
    public void evictUserScore(Long userId) {
        if (userId == null) {
            return;
        }

        String cacheKey = CACHE_KEY_PREFIX + userId;

        // 删除本地缓存
        getLocalCache().invalidate(userId);

        // 删除Redis缓存
        try {
            redisTemplate.delete(cacheKey);
            // 删除排名缓存（积分变化影响排名）
            redisTemplate.delete(RANKING_CACHE_KEY + "top");
            redisTemplate.delete(RANKING_CACHE_KEY + "week");
            redisTemplate.delete(RANKING_CACHE_KEY + "month");
            log.debug("用户积分缓存已删除: userId={}", userId);
        } catch (Exception e) {
            log.warn("删除用户积分Redis缓存失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    /**
     * 获取用户排名
     *
     * @param userId 用户ID
     * @return 排名
     */
    public Long getUserRanking(Long userId) {
        if (userId == null) {
            return null;
        }

        String rankingKey = RANKING_CACHE_KEY + "all";

        try {
            // 从Redis有序集合获取排名（ZSET）
            Long rank = redisTemplate.opsForZSet().reverseRank(rankingKey, userId.toString());
            return rank != null ? rank + 1 : null; // ZSET排名从0开始
        } catch (Exception e) {
            log.warn("获取用户排名失败: userId={}, error={}", userId, e.getMessage());
            return null;
        }
    }

    /**
     * 获取积分排行榜
     *
     * @param type 类型：top-总排行 week-周排行 month-月排行
     * @param limit 数量
     * @return 排行榜列表
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getRankingList(String type, int limit) {
        String cacheKey = RANKING_CACHE_KEY + type + ":" + limit;

        try {
            // 先查Redis缓存
            List<Map<String, Object>> cachedList = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedList != null) {
                log.debug("排行榜命中Redis缓存: type={}, limit={}", type, limit);
                return cachedList;
            }
        } catch (Exception e) {
            log.warn("读取排行榜缓存失败: error={}", e.getMessage());
        }

        // 查询数据库（需要注入UserMapper）
        // 这里返回null，实际使用时需要实现
        return null;
    }

    /**
     * 更新用户积分（增加）
     *
     * @param userId 用户ID
     * @param points 增加的积分
     */
    public void incrementUserPoints(Long userId, int points) {
        if (userId == null) {
            return;
        }

        String cacheKey = CACHE_KEY_PREFIX + userId;

        // 先删除缓存，让下次查询时重新加载
        evictUserScore(userId);

        // 更新Redis中的积分（原子操作）
        try {
            redisTemplate.opsForHash().increment("user:points:hash", userId.toString(), points);
            log.debug("用户积分已更新: userId={}, addPoints={}", userId, points);
        } catch (Exception e) {
            log.warn("更新用户积分失败: userId={}, error={}", userId, e.getMessage());
        }
    }

    /**
     * 添加用户到布隆过滤器
     *
     * @param userId 用户ID
     */
    public void addUserToBloomFilter(Long userId) {
        if (userId != null) {
            bloomFilterConfig.addUserId(userId);
        }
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
            stats.put("localCacheHitRate", String.format("%.2f%%", localStats.hitRate() * 100));
        }
        
        return stats;
    }
}
