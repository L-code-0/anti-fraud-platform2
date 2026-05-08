package com.anti.fraud.cache.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 多级缓存配置
 * 
 * 缓存层级：本地缓存(Caffeine) -> Redis分布式缓存 -> 数据库
 * 
 * 策略：
 * - 一级缓存：本地Caffeine缓存，高频访问数据，毫秒级响应
 * - 二级缓存：Redis缓存，分布式共享，过期时间较长
 * - 数据库：最终数据源
 */
@Configuration
@EnableCaching
public class CacheConfig {

    // ====================== Caffeine本地缓存配置 ======================

    @Value("${cache.caffeine.knowledge.maximum-size:1000}")
    private int knowledgeCacheSize;

    @Value("${cache.caffeine.knowledge.expire-after-write:600}")
    private long knowledgeExpireSeconds;

    @Value("${cache.caffeine.question.maximum-size:500}")
    private int questionCacheSize;

    @Value("${cache.caffeine.question.expire-after-write:300}")
    private long questionExpireSeconds;

    @Value("${cache.caffeine.user-score.maximum-size:2000}")
    private int userScoreCacheSize;

    @Value("${cache.caffeine.user-score.expire-after-write:60}")
    private long userScoreExpireSeconds;

    @Value("${cache.caffeine.lecture.maximum-size:200}")
    private int lectureCacheSize;

    @Value("${cache.caffeine.lecture.expire-after-write:1800}")
    private long lectureExpireSeconds;

    @Value("${cache.caffeine.warning.maximum-size:100}")
    private int warningCacheSize;

    @Value("${cache.caffeine.warning.expire-after-write:120}")
    private long warningExpireSeconds;

    @Value("${cache.caffeine.dictionary.maximum-size:500}")
    private int dictionaryCacheSize;

    @Value("${cache.caffeine.dictionary.expire-after-write:3600}")
    private long dictionaryExpireSeconds;

    /**
     * Caffeine缓存管理器（本地一级缓存）
     */
    @Bean(name = "caffeineCacheManager")
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(knowledgeCacheSize)
                .expireAfterWrite(knowledgeExpireSeconds, TimeUnit.SECONDS)
                .recordStats()); // 开启统计

        // 设置多个缓存名称
        cacheManager.setCacheNames(java.util.Arrays.asList(
                "knowledge", "knowledgeDetail",
                "question", "questionDetail",
                "userScore", "userRanking",
                "lecture", "lectureDetail",
                "warning", "warningList",
                "dictionary", "category"
        ));

        return cacheManager;
    }

    /**
     * Redis缓存配置（分布式二级缓存）
     */
    @Bean(name = "redisCacheManager")
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        // 默认配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();

        // 各缓存的配置
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        // 反诈知识缓存配置
        cacheConfigurations.put("knowledge", defaultConfig.entryTtl(Duration.ofHours(1)));
        cacheConfigurations.put("knowledgeDetail", defaultConfig.entryTtl(Duration.ofHours(1)));

        // 题目缓存配置
        cacheConfigurations.put("question", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        cacheConfigurations.put("questionDetail", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 用户积分缓存配置
        cacheConfigurations.put("userScore", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        cacheConfigurations.put("userRanking", defaultConfig.entryTtl(Duration.ofMinutes(5)));

        // 讲座活动缓存配置
        cacheConfigurations.put("lecture", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        cacheConfigurations.put("lectureDetail", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 预警公告缓存配置
        cacheConfigurations.put("warning", defaultConfig.entryTtl(Duration.ofMinutes(10)));
        cacheConfigurations.put("warningList", defaultConfig.entryTtl(Duration.ofMinutes(10)));

        // 字典数据缓存配置
        cacheConfigurations.put("dictionary", defaultConfig.entryTtl(Duration.ofHours(2)));
        cacheConfigurations.put("category", defaultConfig.entryTtl(Duration.ofHours(2)));

        RedisCacheManager cacheManager = RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .transactionAware()
                .build();

        return cacheManager;
    }

    /**
     * 默认缓存管理器（使用Redis）
     */
    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        return redisCacheManager(connectionFactory);
    }

    // ====================== Caffeine缓存构建器Bean ======================

    /**
     * 反诈知识缓存构建器
     */
    @Bean
    public Caffeine<Object, Object> knowledgeCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(knowledgeCacheSize)
                .expireAfterWrite(knowledgeExpireSeconds, TimeUnit.SECONDS)
                .recordStats();
    }

    /**
     * 题目缓存构建器
     */
    @Bean
    public Caffeine<Object, Object> questionCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(questionCacheSize)
                .expireAfterWrite(questionExpireSeconds, TimeUnit.SECONDS)
                .recordStats();
    }

    /**
     * 用户积分缓存构建器
     */
    @Bean
    public Caffeine<Object, Object> userScoreCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(userScoreCacheSize)
                .expireAfterWrite(userScoreExpireSeconds, TimeUnit.SECONDS)
                .recordStats();
    }

    /**
     * 讲座活动缓存构建器
     */
    @Bean
    public Caffeine<Object, Object> lectureCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(lectureCacheSize)
                .expireAfterWrite(lectureExpireSeconds, TimeUnit.SECONDS)
                .recordStats();
    }

    /**
     * 预警公告缓存构建器
     */
    @Bean
    public Caffeine<Object, Object> warningCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(warningCacheSize)
                .expireAfterWrite(warningExpireSeconds, TimeUnit.SECONDS)
                .recordStats();
    }

    /**
     * 字典数据缓存构建器
     */
    @Bean
    public Caffeine<Object, Object> dictionaryCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(dictionaryCacheSize)
                .expireAfterWrite(dictionaryExpireSeconds, TimeUnit.SECONDS)
                .recordStats();
    }
}
