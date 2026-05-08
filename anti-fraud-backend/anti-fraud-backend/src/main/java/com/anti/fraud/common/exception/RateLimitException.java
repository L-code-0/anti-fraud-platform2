package com.anti.fraud.common.exception;

import lombok.Getter;

/**
 * 限流异常（HTTP 429）
 * <p>
 * 当用户在一定时间内的请求次数超过限制时抛出此异常。
 * 提示客户端需要降低请求频率或等待一段时间后再重试。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Getter
public class RateLimitException extends RuntimeException {

    /**
     * 错误码
     */
    private final Integer code = 429;

    /**
     * 限制类型
     */
    private final String limitType;

    /**
     * 请求限制数
     */
    private final long limit;

    /**
     * 剩余可用请求数
     */
    private final long remaining;

    /**
     * 限流窗口重置时间（秒）
     */
    private final long resetInSeconds;

    public RateLimitException() {
        super("Rate limit exceeded. Please try again later.");
        this.limitType = "api";
        this.limit = 0;
        this.remaining = 0;
        this.resetInSeconds = 0;
    }

    public RateLimitException(String message) {
        super(message);
        this.limitType = "api";
        this.limit = 0;
        this.remaining = 0;
        this.resetInSeconds = 0;
    }

    public RateLimitException(String limitType, long limit, long remaining, long resetInSeconds) {
        super(String.format("Rate limit exceeded for %s. Limit: %d, Remaining: %d, Reset in: %d seconds",
                limitType, limit, remaining, resetInSeconds));
        this.limitType = limitType;
        this.limit = limit;
        this.remaining = remaining;
        this.resetInSeconds = resetInSeconds;
    }
}
