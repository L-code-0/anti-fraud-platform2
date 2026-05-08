package com.anti.fraud.common.exception;

import lombok.Getter;

/**
 * 未授权异常（HTTP 401）
 * <p>
 * 当用户未认证（未登录）或认证信息无效时抛出此异常。
 * 表示请求需要有效的身份凭证。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Getter
public class UnauthorizedException extends RuntimeException {

    /**
     * 错误码
     */
    private final Integer code = 401;

    /**
     * 认证失败原因
     */
    private final String reason;

    public UnauthorizedException() {
        super("Authentication required");
        this.reason = null;
    }

    public UnauthorizedException(String message) {
        super(message);
        this.reason = message;
    }

    public UnauthorizedException(String message, String reason) {
        super(message);
        this.reason = reason;
    }
}
