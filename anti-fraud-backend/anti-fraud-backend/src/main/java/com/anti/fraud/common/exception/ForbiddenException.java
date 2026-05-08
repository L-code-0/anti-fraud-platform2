package com.anti.fraud.common.exception;

import lombok.Getter;

/**
 * 禁止访问异常（HTTP 403）
 * <p>
 * 当用户已认证但没有访问特定资源的权限时抛出此异常。
 * 表示请求被服务器理解但拒绝处理。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Getter
public class ForbiddenException extends RuntimeException {

    /**
     * 错误码
     */
    private final Integer code = 403;

    /**
     * 权限不足的具体原因
     */
    private final String reason;

    /**
     * 缺少的权限
     */
    private final String missingPermission;

    public ForbiddenException() {
        super("Access denied");
        this.reason = null;
        this.missingPermission = null;
    }

    public ForbiddenException(String message) {
        super(message);
        this.reason = message;
        this.missingPermission = null;
    }

    public ForbiddenException(String message, String missingPermission) {
        super(message);
        this.reason = message;
        this.missingPermission = missingPermission;
    }
}
