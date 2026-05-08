package com.anti.fraud.common.filter;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * XSS过滤请求包装器
 * <p>
 * 对HttpServletRequest的请求体进行XSS过滤，防止跨站脚本攻击。
 * 过滤常见的XSS攻击向量，包括HTML标签、JavaScript事件、特殊字符等。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Slf4j
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    /**
     * XSS攻击模式匹配规则
     */
    private static final String[] XSS_PATTERNS = {
            "<script",
            "</script>",
            "<iframe",
            "</iframe>",
            "javascript:",
            "onerror=",
            "onload=",
            "onclick=",
            "onmouseover=",
            "onfocus=",
            "onblur=",
            "alert(",
            "eval(",
            "expression(",
            "vbscript:",
            "src=",
            "href=",
            "<embed",
            "<object",
            "<applet"
    };

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        // 如果是GET请求或没有请求体，直接返回原始输入流
        if ("GET".equalsIgnoreCase(getMethod())) {
            return super.getInputStream();
        }

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(super.getInputStream(), StandardCharsets.UTF_8));
        
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        reader.close();

        // 对请求体进行XSS过滤
        String filteredBody = xssFilter(body.toString());
        
        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(
                filteredBody.getBytes(StandardCharsets.UTF_8));

        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return byteArrayInputStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener listener) {
                // 不需要实现
            }

            @Override
            public int read() throws IOException {
                return byteArrayInputStream.read();
            }
        };
    }

    @Override
    public String[] getParameterValues(String parameter) {
        String[] values = super.getParameterValues(parameter);
        if (values == null) {
            return null;
        }
        int count = values.length;
        String[] encodedValues = new String[count];
        for (int i = 0; i < count; i++) {
            encodedValues[i] = xssFilter(values[i]);
        }
        return encodedValues;
    }

    @Override
    public String getParameter(String parameter) {
        String value = super.getParameter(parameter);
        return xssFilter(value);
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        return xssFilter(value);
    }

    /**
     * XSS过滤核心方法
     *
     * @param value 原始输入
     * @return 过滤后的安全字符串
     */
    private String xssFilter(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        String filteredValue = value;

        // 过滤script标签和事件处理器
        for (String pattern : XSS_PATTERNS) {
            filteredValue = filteredValue.replaceAll("(?i)" + pattern, "");
        }

        // 过滤HTML实体编码
        filteredValue = filteredValue.replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("&quot;", "\"");

        // 过滤URL编码的XSS
        filteredValue = filteredValue.replaceAll("%3C", "<")
                .replaceAll("%3E", ">")
                .replaceAll("%22", "\"")
                .replaceAll("%27", "'");

        // 过滤Unicode编码的XSS
        filteredValue = filteredValue.replaceAll("\\\\u003C", "<")
                .replaceAll("\\\\u003E", ">");

        // 转义HTML特殊字符
        if (StringUtils.hasLength(filteredValue)) {
            filteredValue = filteredValue.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;")
                    .replace("/", "&#x2F;");
        }

        log.debug("XSS过滤完成，原值长度: {}, 过滤后长度: {}", value.length(), filteredValue.length());
        return filteredValue;
    }
}
