package com.anti.fraud.cache.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁工具类
 * 用于解决缓存击穿问题
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisLockUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 默认锁过期时间（秒）
     */
    private static final long DEFAULT_LOCK_EXPIRE_TIME = 30;

    /**
     * 默认获取锁等待时间（秒）
     */
    private static final long DEFAULT_WAIT_TIME = 10;

    /**
     * 锁前缀
     */
    private static final String LOCK_PREFIX = "lock:";

    /**
     * 获取锁
     *
     * @param lockKey 锁的key
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey) {
        return tryLock(lockKey, DEFAULT_WAIT_TIME, DEFAULT_LOCK_EXPIRE_TIME);
    }

    /**
     * 获取锁
     *
     * @param lockKey 锁的key
     * @param waitTime 等待时间（秒）
     * @param expireTime 过期时间（秒）
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, long waitTime, long expireTime) {
        String fullKey = LOCK_PREFIX + lockKey;
        long startTime = System.currentTimeMillis();
        long endTime = startTime + waitTime * 1000;

        while (System.currentTimeMillis() < endTime) {
            // 尝试设置锁（NX:不存在才设置，PX:过期时间毫秒）
            Boolean result = redisTemplate.opsForValue()
                    .setIfAbsent(fullKey, Thread.currentThread().getId(), expireTime, TimeUnit.SECONDS);

            if (Boolean.TRUE.equals(result)) {
                log.debug("获取锁成功: key={}", fullKey);
                return true;
            }

            // 等待一段时间后重试
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("获取锁等待被中断: key={}", fullKey);
                return false;
            }
        }

        log.warn("获取锁失败（超时）: key={}", fullKey);
        return false;
    }

    /**
     * 释放锁
     *
     * @param lockKey 锁的key
     */
    public void unlock(String lockKey) {
        String fullKey = LOCK_PREFIX + lockKey;
        try {
            // 只有锁的持有者才能释放锁
            Object value = redisTemplate.opsForValue().get(fullKey);
            if (value != null && value.equals(Thread.currentThread().getId())) {
                redisTemplate.delete(fullKey);
                log.debug("释放锁成功: key={}", fullKey);
            }
        } catch (Exception e) {
            log.error("释放锁失败: key={}, error={}", fullKey, e.getMessage());
        }
    }

    /**
     * 释放锁（强制释放，不检查持有者）
     * 谨慎使用，可能导致并发问题
     *
     * @param lockKey 锁的key
     */
    public void forceUnlock(String lockKey) {
        String fullKey = LOCK_PREFIX + lockKey;
        try {
            redisTemplate.delete(fullKey);
            log.debug("强制释放锁: key={}", fullKey);
        } catch (Exception e) {
            log.error("强制释放锁失败: key={}, error={}", fullKey, e.getMessage());
        }
    }

    /**
     * 检查锁是否存在
     *
     * @param lockKey 锁的key
     * @return 是否存在
     */
    public boolean isLocked(String lockKey) {
        String fullKey = LOCK_PREFIX + lockKey;
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(fullKey));
        } catch (Exception e) {
            log.error("检查锁状态失败: key={}, error={}", fullKey, e.getMessage());
            return false;
        }
    }

    /**
     * 尝试获取锁，执行操作后自动释放
     *
     * @param lockKey 锁的key
     * @param action 要执行的操作
     * @param <T> 返回值类型
     * @return 操作结果
     */
    public <T> T tryLockAndExecute(String lockKey, java.util.function.Supplier<T> action) {
        return tryLockAndExecute(lockKey, DEFAULT_WAIT_TIME, DEFAULT_LOCK_EXPIRE_TIME, action);
    }

    /**
     * 尝试获取锁，执行操作后自动释放
     *
     * @param lockKey 锁的key
     * @param waitTime 等待时间（秒）
     * @param expireTime 过期时间（秒）
     * @param action 要执行的操作
     * @param <T> 返回值类型
     * @return 操作结果
     */
    public <T> T tryLockAndExecute(String lockKey, long waitTime, long expireTime, 
            java.util.function.Supplier<T> action) {
        if (tryLock(lockKey, waitTime, expireTime)) {
            try {
                return action.get();
            } finally {
                unlock(lockKey);
            }
        }
        // 获取锁失败，返回null或抛出异常
        log.warn("无法获取锁，执行默认操作: key={}", lockKey);
        return null;
    }

    /**
     * 尝试获取锁，执行操作后自动释放（无返回值）
     *
     * @param lockKey 锁的key
     * @param action 要执行的操作
     */
    public void tryLockAndExecute(String lockKey, Runnable action) {
        tryLockAndExecute(lockKey, DEFAULT_WAIT_TIME, DEFAULT_LOCK_EXPIRE_TIME, action);
    }

    /**
     * 尝试获取锁，执行操作后自动释放（无返回值）
     *
     * @param lockKey 锁的key
     * @param waitTime 等待时间（秒）
     * @param expireTime 过期时间（秒）
     * @param action 要执行的操作
     */
    public void tryLockAndExecute(String lockKey, long waitTime, long expireTime, Runnable action) {
        if (tryLock(lockKey, waitTime, expireTime)) {
            try {
                action.run();
            } finally {
                unlock(lockKey);
            }
        } else {
            log.warn("无法获取锁，跳过执行: key={}", lockKey);
        }
    }
}
