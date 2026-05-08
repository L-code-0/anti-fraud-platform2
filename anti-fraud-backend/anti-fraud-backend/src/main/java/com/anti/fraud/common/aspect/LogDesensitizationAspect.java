package com.anti.fraud.common.aspect;

import com.anti.fraud.common.utils.DesensitizationUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 日志脱敏切面
 * <p>
 * 对Service层方法返回的敏感数据进行脱敏处理，防止日志中泄露用户隐私信息。
 * 支持对手机号、身份证号、银行卡号、邮箱等敏感字段进行自动识别和脱敏。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogDesensitizationAspect {

    private final ObjectMapper objectMapper;

    /**
     * 敏感字段名称列表
     */
    private static final List<String> SENSITIVE_FIELD_NAMES = Arrays.asList(
            "phone", "mobile", "telephone", "tel",
            "idCard", "id_number", "idNo", "identityCard", "identity",
            "bankCard", "bank_card", "bankAccount", "cardNumber", "card_no",
            "email", "mail",
            "address", "homeAddress", "workAddress",
            "password", "pwd", "passwd",
            "realName", "real_name", "name", "username",
            "idNumber", "certNo", "cert_no"
    );

    /**
     * 脱敏字段名称后缀列表
     */
    private static final List<String> SENSITIVE_FIELD_SUFFIXES = Arrays.asList(
            "Phone", "Mobile", "Telephone",
            "IdCard", "IdNumber", "CardNo", "CardNumber",
            "Email", "Mail",
            "Password", "Pwd",
            "Name", "RealName", "Address"
    );

    @Pointcut("execution(* com.anti.fraud.modules.*.service.impl..*(..))")
    public void servicePointcut() {
    }

    @Around("servicePointcut()")
    public Object desensitizeLog(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long costTime = System.currentTimeMillis() - startTime;

            // 对结果进行脱敏处理后记录日志
            if (result != null) {
                Object desensitizedResult = desensitizeObject(result);
                log.debug("方法执行完成: {}, 耗时: {}ms, 结果: {}", 
                        methodName, costTime, toJsonString(desensitizedResult));
            } else {
                log.debug("方法执行完成: {}, 耗时: {}ms, 结果: null", methodName, costTime);
            }

            return result;
        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.warn("方法执行异常: {}, 耗时: {}ms, 异常: {}", 
                    methodName, costTime, e.getMessage());
            throw e;
        }
    }

    /**
     * 递归脱敏对象中的敏感字段
     *
     * @param obj 原始对象
     * @return 脱敏后的对象
     */
    @SuppressWarnings("unchecked")
    private Object desensitizeObject(Object obj) {
        if (obj == null) {
            return null;
        }

        // 处理Map类型
        if (obj instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) obj;
            Map<String, Object> desensitizedMap = new java.util.HashMap<>();
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (isSensitiveField(key)) {
                    desensitizedMap.put(key, desensitizeValue(value));
                } else {
                    desensitizedMap.put(key, desensitizeObject(value));
                }
            }
            return desensitizedMap;
        }

        // 处理List类型
        if (obj instanceof List) {
            List<?> list = (List<?>) obj;
            return list.stream()
                    .map(this::desensitizeObject)
                    .toList();
        }

        // 处理数组类型
        if (obj.getClass().isArray()) {
            Object[] array = (Object[]) obj;
            return Arrays.stream(array)
                    .map(this::desensitizeObject)
                    .toArray();
        }

        // 处理普通对象，遍历其字段
        if (!isPrimitiveOrWrapper(obj.getClass())) {
            try {
                Object desensitizedObj = obj.getClass().getDeclaredConstructor().newInstance();
                Field[] fields = obj.getClass().getDeclaredFields();
                for (Field field : fields) {
                    field.setAccessible(true);
                    Object value = field.get(obj);
                    String fieldName = field.getName();
                    if (isSensitiveField(fieldName)) {
                        field.set(desensitizedObj, desensitizeValue(value));
                    } else {
                        field.set(desensitizedObj, desensitizeObject(value));
                    }
                }
                return desensitizedObj;
            } catch (Exception e) {
                // 如果无法创建新对象，则直接返回原对象
                return obj;
            }
        }

        return obj;
    }

    /**
     * 脱敏具体值
     *
     * @param value 原始值
     * @return 脱敏后的值
     */
    private Object desensitizeValue(Object value) {
        if (value == null) {
            return null;
        }

        String strValue = value.toString();

        // 根据字段类型选择脱敏方式
        if (isPhoneNumber(strValue)) {
            return DesensitizationUtil.desensitizePhone(strValue);
        } else if (isIdCard(strValue)) {
            return DesensitizationUtil.desensitizeIdCard(strValue);
        } else if (isBankCard(strValue)) {
            return DesensitizationUtil.desensitizeBankCard(strValue);
        } else if (isEmail(strValue)) {
            return DesensitizationUtil.desensitizeEmail(strValue);
        } else {
            // 通用脱敏：保留前后各2位，中间用*代替
            return generalDesensitize(strValue);
        }
    }

    /**
     * 判断是否为敏感字段
     *
     * @param fieldName 字段名
     * @return 是否敏感
     */
    private boolean isSensitiveField(String fieldName) {
        if (fieldName == null) {
            return false;
        }

        String lowerFieldName = fieldName.toLowerCase();

        // 检查是否在敏感字段名称列表中
        for (String sensitiveName : SENSITIVE_FIELD_NAMES) {
            if (lowerFieldName.contains(sensitiveName.toLowerCase())) {
                return true;
            }
        }

        // 检查字段名后缀
        for (String suffix : SENSITIVE_FIELD_SUFFIXES) {
            if (fieldName.endsWith(suffix)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 判断是否为手机号
     */
    private boolean isPhoneNumber(String value) {
        if (value == null || value.length() < 11) {
            return false;
        }
        return Pattern.matches("^1[3-9]\\d{10}$", value);
    }

    /**
     * 判断是否为身份证号
     */
    private boolean isIdCard(String value) {
        if (value == null || (value.length() != 15 && value.length() != 18)) {
            return false;
        }
        return Pattern.matches("^\\d{15}$|^\\d{17}[\\dXx]$", value);
    }

    /**
     * 判断是否为银行卡号
     */
    private boolean isBankCard(String value) {
        if (value == null || value.length() < 16 || value.length() > 19) {
            return false;
        }
        return Pattern.matches("^\\d{16,19}$", value);
    }

    /**
     * 判断是否为邮箱
     */
    private boolean isEmail(String value) {
        if (value == null) {
            return false;
        }
        return Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", value);
    }

    /**
     * 通用脱敏方法
     */
    private String generalDesensitize(String value) {
        if (value == null || value.length() <= 4) {
            return "***";
        }
        int length = value.length();
        if (length <= 8) {
            return value.substring(0, 2) + "****" + value.substring(length - 2);
        } else {
            return value.substring(0, 3) + "****" + value.substring(length - 3);
        }
    }

    /**
     * 将对象转换为JSON字符串
     */
    private String toJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

    /**
     * 判断是否为基本类型或包装类型
     */
    private boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() ||
                clazz == Boolean.class ||
                clazz == Integer.class ||
                clazz == Long.class ||
                clazz == Double.class ||
                clazz == Float.class ||
                clazz == Short.class ||
                clazz == Byte.class ||
                clazz == Character.class ||
                clazz == String.class;
    }
}
