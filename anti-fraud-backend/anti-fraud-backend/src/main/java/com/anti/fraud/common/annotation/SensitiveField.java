package com.anti.fraud.common.annotation;

import java.lang.annotation.*;

/**
 * 敏感字段注解
 * <p>
 * 标记在实体类字段上，自动对该字段进行脱敏处理。
 * 支持的脱敏类型：phone, email, idCard, bankCard, realName, username, password
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 * @see com.anti.fraud.common.utils.DesensitizationUtil
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SensitiveField {
    
    /**
     * 脱敏类型
     * <p>
     * 可选值：
     * <ul>
     *   <li>phone - 手机号</li>
     *   <li>email - 邮箱</li>
     *   <li>idCard - 身份证号</li>
     *   <li>bankCard - 银行卡号</li>
     *   <li>realName - 真实姓名</li>
     *   <li>username - 用户名</li>
     *   <li>password - 密码</li>
     * </ul>
     * </p>
     *
     * @return 脱敏类型
     */
    String type() default "phone";
}
