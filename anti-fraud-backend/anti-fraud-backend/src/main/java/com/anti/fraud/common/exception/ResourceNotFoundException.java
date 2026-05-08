package com.anti.fraud.common.exception;

import lombok.Getter;

/**
 * 资源未找到异常（HTTP 404）
 * <p>
 * 当请求的资源（用户、订单、文件等）不存在时抛出此异常。
 * 通常用于数据库查询结果为空或资源已被删除的场景。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {

    /**
     * 错误码
     */
    private final Integer code = 404;

    /**
     * 资源类型
     */
    private final String resourceType;

    /**
     * 资源标识
     */
    private final String resourceId;

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceType = null;
        this.resourceId = null;
    }

    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(String.format("%s not found with id: %s", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public ResourceNotFoundException(String resourceType, String resourceId, String message) {
        super(message);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }
}
