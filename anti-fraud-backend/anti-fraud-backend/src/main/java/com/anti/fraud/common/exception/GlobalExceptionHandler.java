package com.anti.fraud.common.exception;

import com.anti.fraud.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 统一处理应用程序中的各类异常，提供一致的错误响应格式。
 * 对敏感信息进行脱敏处理后再记录日志，防止敏感数据泄露。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     * <p>
     * 业务异常通常由业务逻辑验证失败抛出，如参数校验、业务规则违反等。
     * 日志中记录异常消息用于排查问题。
     * </p>
     *
     * @param e 业务异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理资源未找到异常（404）
     * <p>
     * 当请求的资源不存在时抛出此异常。
     * </p>
     *
     * @param e 资源未找到异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public Result<?> handleResourceNotFoundException(ResourceNotFoundException e) {
        log.warn("资源未找到: type={}, id={}, message={}", 
                e.getResourceType(), e.getResourceId(), e.getMessage());
        return Result.fail(404, e.getMessage());
    }

    /**
     * 处理未授权异常（401）
     * <p>
     * 当用户未认证或认证信息无效时抛出此异常。
     * </p>
     *
     * @param e 未授权异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(UnauthorizedException.class)
    public Result<?> handleUnauthorizedException(UnauthorizedException e) {
        log.warn("未授权访问: message={}", e.getMessage());
        return Result.fail(401, "未授权，请先登录");
    }

    /**
     * 处理禁止访问异常（403）
     * <p>
     * 当用户已认证但没有访问权限时抛出此异常。
     * </p>
     *
     * @param e 禁止访问异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(ForbiddenException.class)
    public Result<?> handleForbiddenException(ForbiddenException e) {
        log.warn("禁止访问: message={}, missingPermission={}", 
                e.getMessage(), e.getMissingPermission());
        return Result.fail(403, "无权限访问该资源");
    }

    /**
     * 处理限流异常（429）
     * <p>
     * 当请求频率超过限制时抛出此异常。
     * </p>
     *
     * @param e 限流异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(RateLimitException.class)
    public Result<?> handleRateLimitException(RateLimitException e) {
        log.warn("请求过于频繁: message={}", e.getMessage());
        return Result.fail(429, "请求过于频繁，请稍后再试");
    }

    /**
     * 处理参数校验异常（@RequestBody）
     * <p>
     * 处理使用@Valid或@Validated注解验证请求体参数时抛出的异常。
     * 将所有字段错误信息拼接后返回给客户端。
     * </p>
     *
     * @param e 参数校验异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验异常: {}", message);
        return Result.fail(400, message);
    }

    /**
     * 处理参数绑定异常
     * <p>
     * 处理请求参数绑定失败时抛出的异常，如参数类型不匹配等。
     * </p>
     *
     * @param e 参数绑定异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(BindException.class)
    public Result<?> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数绑定异常: {}", message);
        return Result.fail(400, message);
    }

    /**
     * 处理认证失败异常
     * <p>
     * 处理登录认证失败的情况，如用户名或密码错误。
     * 为防止暴力破解攻击，不在日志中记录具体的认证失败原因。
     * </p>
     *
     * @param e 认证失败异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(BadCredentialsException.class)
    public Result<?> handleBadCredentialsException(BadCredentialsException e) {
        // 注意：不在日志中记录认证失败的详细信息，防止安全问题
        log.warn("用户认证失败");
        return Result.fail(401, "用户名或密码错误");
    }

    /**
     * 处理访问被拒绝异常
     * <p>
     * 处理Spring Security权限校验失败的情况。
     * </p>
     *
     * @param e 访问被拒绝异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result<?> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("访问被拒绝: {}", e.getMessage());
        return Result.fail(403, "无权限访问该资源");
    }

    /**
     * 处理IllegalArgumentException异常
     * <p>
     * 处理非法参数异常。
     * </p>
     *
     * @param e IllegalArgumentException异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return Result.fail(400, e.getMessage());
    }

    /**
     * 处理所有未捕获的异常
     * <p>
     * 作为最后的异常处理手段，处理所有未被特定异常处理器捕获的异常。
     * 为防止敏感信息泄露，不返回详细的异常堆栈信息。
     * </p>
     *
     * @param e 异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        // 不记录完整堆栈信息，防止敏感信息泄露
        log.error("系统异常: {}", e.getClass().getName());
        return Result.fail(500, "系统繁忙，请稍后再试");
    }
}
