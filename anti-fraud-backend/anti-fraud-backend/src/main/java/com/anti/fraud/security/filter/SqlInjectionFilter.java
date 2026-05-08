package com.anti.fraud.security.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL注入过滤器 - 安全增强
 * 对所有请求参数进行SQL注入检测
 */
@Component
@Order(1)
@Slf4j
public class SqlInjectionFilter implements Filter {
    
    /**
     * SQL注入特征模式
     * 匹配常见的SQL注入攻击特征
     */
    private static final Pattern[] SQL_INJECTION_PATTERNS = {
        // 注释和分号
        Pattern.compile(".*([';]+|(--)+|(\\/\\*)+).*", Pattern.CASE_INSENSITIVE),
        // UNION等SQL关键字组合
        Pattern.compile(".*(union.*select|select.*from|insert.*into|update.*set|delete.*from|drop.*table|create.*table|alter.*table|truncate.*table).*", Pattern.CASE_INSENSITIVE),
        // 存储过程和执行命令
        Pattern.compile(".*(exec\\s*\\(|execute\\s*\\(|sp_executesql|xp_cmdshell|openrowset|opendatasource).*", Pattern.CASE_INSENSITIVE),
        // 布尔盲注特征
        Pattern.compile(".*(and\\s+\\d+=\\d+|or\\s+\\d+=\\d+).*", Pattern.CASE_INSENSITIVE),
        // 注释闭合
        Pattern.compile(".*(\\*\\/.*\\/\\*).*", Pattern.CASE_INSENSITIVE),
        // 十六进制和ASCII码绕过
        Pattern.compile(".*(0x[0-9a-f]+|char\\s*\\(\\s*\\d+\\s*\\)).*", Pattern.CASE_INSENSITIVE),
        // 堆叠查询
        Pattern.compile(".*(;\\s*(select|insert|update|delete|drop|create|alter)).*", Pattern.CASE_INSENSITIVE)
    };
    
    /**
     * SQL关键词列表（用于简单匹配）
     */
    private static final String[] SQL_KEYWORDS = {
        "select", "insert", "update", "delete", "drop", "create", "alter",
        "union", "execute", "exec", "script", "javascript", "onerror", "onload"
    };
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("SQL注入过滤器初始化");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 检查是否为需要过滤的请求（排除静态资源）
        String uri = httpRequest.getRequestURI();
        if (isStaticResource(uri)) {
            chain.doFilter(request, response);
            return;
        }
        
        // 检查所有请求参数
        Map<String, String[]> parameterMap = httpRequest.getParameterMap();
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            String[] values = entry.getValue();
            for (String value : values) {
                if (containsSqlInjection(value)) {
                    log.warn("SQL注入攻击检测: IP={}, URI={}, Param={}, Value={}", 
                            getClientIp(httpRequest), uri, entry.getKey(), maskValue(value));
                    
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":400,\"message\":\"请求包含非法字符，已被系统拦截\",\"data\":null}");
                    return;
                }
            }
        }
        
        // 检查请求体（对于POST请求）
        // 注意：这里只做初步检测，完整检测应在Controller层或使用参数化查询
        CachedBodyHttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(httpRequest);
        String body = wrappedRequest.getBody();
        if (body != null && !body.isEmpty()) {
            if (containsSqlInjection(body)) {
                log.warn("POST请求SQL注入检测: IP={}, URI={}", getClientIp(httpRequest), uri);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"message\":\"请求包含非法字符，已被系统拦截\",\"data\":null}");
                return;
            }
        }
        
        chain.doFilter(wrappedRequest, response);
    }
    
    /**
     * 检测是否包含SQL注入特征
     */
    private boolean containsSqlInjection(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        
        String trimmedInput = input.trim();
        
        // 先进行模式匹配
        for (Pattern pattern : SQL_INJECTION_PATTERNS) {
            if (pattern.matcher(trimmedInput).matches()) {
                return true;
            }
        }
        
        // 关键词简单匹配（区分大小写，防止绕过）
        String lowerInput = trimmedInput.toLowerCase();
        for (String keyword : SQL_KEYWORDS) {
            // 确保是完整的单词匹配
            if (lowerInput.contains(keyword)) {
                // 检查是否在注释或其他可能安全的上下文中
                if (!isInSafeContext(trimmedInput, keyword)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * 检查关键词是否在安全上下文中
     */
    private boolean isInSafeContext(String input, String keyword) {
        String lowerInput = input.toLowerCase();
        int index = lowerInput.indexOf(keyword);
        
        // 检查前面是否有安全的引号包围
        if (index > 0) {
            char prevChar = input.charAt(index - 1);
            // 如果前面是单引号，可能是字符串字面量（但这仍然可能是注入，需要进一步检查）
            if (prevChar == '\'' || prevChar == '"') {
                return false; // 不在安全上下文
            }
        }
        
        return false;
    }
    
    /**
     * 判断是否为静态资源
     */
    private boolean isStaticResource(String uri) {
        return uri.contains("/static/") ||
               uri.contains("/public/") ||
               uri.contains("/assets/") ||
               uri.endsWith(".js") ||
               uri.endsWith(".css") ||
               uri.endsWith(".ico") ||
               uri.endsWith(".png") ||
               uri.endsWith(".jpg") ||
               uri.endsWith(".gif") ||
               uri.endsWith(".woff") ||
               uri.endsWith(".woff2") ||
               uri.endsWith(".ttf") ||
               uri.contains("/swagger") ||
               uri.contains("/doc.html") ||
               uri.contains("/v3/api-docs");
    }
    
    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    
    /**
     * 遮蔽敏感值（用于日志）
     */
    private String maskValue(String value) {
        if (value == null) return null;
        if (value.length() <= 8) {
            return "****";
        }
        return value.substring(0, 4) + "****" + value.substring(value.length() - 4);
    }
    
    @Override
    public void destroy() {
        log.info("SQL注入过滤器销毁");
    }
}
