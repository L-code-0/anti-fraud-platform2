package com.anti.fraud.common.exception;

import lombok.Getter;

/**
 * 业务逻辑异常（HTTP 400）
 * <p>
 * 当业务逻辑验证失败或业务规则被违反时抛出此异常。
 * 相比通用BusinessException，此异常更明确地表示业务层面的错误。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Getter
public class BusinessException extends RuntimeException {
    
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 创建带错误码的业务异常
     *
     * @param code    错误码
     * @param message 错误消息
     * @param cause   原始异常
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
