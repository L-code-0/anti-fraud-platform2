package com.anti.fraud.common.annotation;

import java.lang.annotation.*;

/**
 * 审计日志注解
 * 用于标记需要记录审计日志的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {
    /**
     * 操作类型
     */
    OperationType action();
    
    /**
     * 模块名称
     */
    String module();
    
    /**
     * 操作描述（支持SpEL表达式）
     */
    String description() default "";
    
    /**
     * 是否记录请求参数
     */
    boolean logParams() default true;
    
    /**
     * 是否记录返回结果
     */
    boolean logResult() default false;
    
    /**
     * 操作类型枚举
     */
    enum OperationType {
        // 认证类
        LOGIN("登录"),
        LOGOUT("登出"),
        REGISTER("注册"),
        
        // 数据操作类
        CREATE("创建"),
        UPDATE("更新"),
        DELETE("删除"),
        QUERY("查询"),
        
        // 业务操作类
        SUBMIT("提交"),
        AUDIT("审核"),
        APPROVE("审批"),
        REJECT("驳回"),
        HANDLE("处理"),
        PUBLISH("发布"),
        
        // 安全操作类
        CHANGE_PASSWORD("修改密码"),
        RESET_PASSWORD("重置密码"),
        ENABLE_USER("启用用户"),
        DISABLE_USER("禁用用户"),
        
        // 文件操作类
        UPLOAD("上传"),
        DOWNLOAD("下载"),
        
        // 其他
        OTHER("其他");
        
        private final String description;
        
        OperationType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
