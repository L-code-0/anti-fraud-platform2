package com.anti.fraud.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * XSS过滤器
 * <p>
 * 拦截所有HTTP请求，对请求参数进行XSS过滤，防止跨站脚本攻击（XSS）。
 * 使用白名单机制，只允许特定的路径通过过滤。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 * @see XssHttpServletRequestWrapper
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
@Slf4j
public class XssFilter extends OncePerRequestFilter {

    /**
     * 需要跳过XSS过滤的路径列表（白名单）
     */
    private static final List<String> SKIP_PATHS = Arrays.asList(
            "/doc.html",
            "/webjars/**",
            "/swagger-resources/**",
            "/v3/api-docs/**",
            "/favicon.ico",
            "/error"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String requestUri = request.getRequestURI();
        
        // 检查是否是白名单路径
        if (isSkipPath(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        log.debug("XSS过滤处理请求: {}", requestUri);

        // 使用XSS过滤包装器包装请求
        XssHttpServletRequestWrapper xssRequest = new XssHttpServletRequestWrapper(request);
        
        filterChain.doFilter(xssRequest, response);
    }

    /**
     * 检查请求路径是否在白名单中
     *
     * @param path 请求路径
     * @return 是否跳过过滤
     */
    private boolean isSkipPath(String path) {
        return SKIP_PATHS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }
}
