package com.anti.fraud.common.utils.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 密码强度校验工具类
 * <p>
 * 提供全面的密码强度评估、弱密码检测和详细校验功能。
 * 支持实时校验和详细检查结果返回。
 * </p>
 *
 * @author Anti-Fraud Platform Team
 * @version 1.0
 * @since 2024-01-01
 */
@Component
@Slf4j
public class PasswordStrengthUtil {

    // ==================== 弱密码黑名单 ====================
    
    /**
     * 弱密码黑名单（常见密码）
     */
    private static final Set<String> WEAK_PASSWORD_BLACKLIST = new HashSet<>(Arrays.asList(
            // 常见弱密码
            "password", "123456", "12345678", "qwerty", "abc123", "monkey", "1234567",
            "letmein", "trustno1", "dragon", "baseball", "iloveyou", "master", "sunshine",
            "ashley", "bailey", "shadow", "123123", "654321", "superman", "qazwsx",
            "michael", "football", "password1", "password123", "welcome", "welcome1",
            "admin", "admin123", "admin888", "root", "root123", "pass", "pass123",
            "test", "test123", "guest", "guest123", "login", "login123",
            "123456789", "1234567890", "000000", "111111", "222222", "333333",
            "444444", "555555", "666666", "777777", "888888", "999999",
            "passw0rd", "p@ssword", "p@ssw0rd", "password!", "password@",
            "qwer1234", "asdf1234", "zxcv1234", "1qaz2wsx", "1q2w3e4r",
            "0000", "1111", "2222", "3333", "4444", "5555", "6666", "7777", "8888", "9999",
            "abcd1234", "abcd123", "abc1234", "1234abcd", "qwertyuiop", "asdfghjkl",
            "zxcvbnm", "computer", "internet", "samsung", "corvette", "mercedes",
            "jessica", "matthew", "jordan", "robert", "a1b2c3", "a1b2c3d4",
            // 键盘序列
            "1q2w3e", "1q2w3e4r5t", "qwe123", "qwe1234",
            "aaa111", "qqq111", "www111",
            // 重复字符
            "aaaaaa", "bbbbbb", "cccccc", "dddddd", "eeeeee", "ffffff",
            // 中国常用弱密码
            "woaini", "woaini1314", "iloveyou", "5201314", "1314520",
            "zhongguo", "beijing", "shanghai", "guangzhou", "shenzhen",
            "wangzhan", "hacker", "hacker123", "webmaster"
    ));

    /**
     * 弱密码模式正则（包含数字的简单组合）
     */
    private static final List<Pattern> WEAK_PASSWORD_PATTERNS = Arrays.asList(
            Pattern.compile("^[0-9]+$"),                      // 纯数字
            Pattern.compile("^[a-zA-Z]+$"),                    // 纯字母
            Pattern.compile("^[!@#$%^&*]+$"),                 // 纯特殊字符
            Pattern.compile("^(.)\\1+$"),                       // 重复字符（如aaaaaa）
            Pattern.compile("^123456[0-9]*$"),                  // 以123456开头
            Pattern.compile("^[0-9]{6,10}$")                   // 6-10位纯数字
    );

    // ==================== 密码强度正则表达式 ====================
    
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?`~@]");

    // ==================== 常量定义 ====================
    
    /**
     * 最小密码长度
     */
    private static final int MIN_PASSWORD_LENGTH = 8;
    
    /**
     * 最大密码长度
     */
    private static final int MAX_PASSWORD_LENGTH = 32;

    /**
     * 密码强度枚举
     */
    public enum PasswordStrength {
        VERY_WEAK(0, "极弱", "#c53030"),
        WEAK(1, "弱", "#dd6b20"),
        FAIR(2, "一般", "#d69e2e"),
        STRONG(3, "较强", "#38a169"),
        VERY_STRONG(4, "强", "#2f855a");

        private final int score;
        private final String description;
        private final String color;

        PasswordStrength(int score, String description, String color) {
            this.score = score;
            this.description = description;
            this.color = color;
        }

        public int getScore() {
            return score;
        }

        public String getDescription() {
            return description;
        }

        public String getColor() {
            return color;
        }
    }

    /**
     * 校验结果
     */
    public static class ValidationResult {
        private final boolean valid;
        private final PasswordStrength strength;
        private final String message;
        private final boolean isWeakPassword;
        private final List<CheckResult> detailedChecks;

        public ValidationResult(boolean valid, PasswordStrength strength, String message, 
                               boolean isWeakPassword, List<CheckResult> detailedChecks) {
            this.valid = valid;
            this.strength = strength;
            this.message = message;
            this.isWeakPassword = isWeakPassword;
            this.detailedChecks = detailedChecks != null ? detailedChecks : new ArrayList<>();
        }

        public boolean isValid() {
            return valid;
        }

        public PasswordStrength getStrength() {
            return strength;
        }

        public String getMessage() {
            return message;
        }

        public boolean isWeakPassword() {
            return isWeakPassword;
        }

        public List<CheckResult> getDetailedChecks() {
            return detailedChecks;
        }

        public static ValidationResult success(PasswordStrength strength) {
            return new ValidationResult(true, strength, "密码强度良好", false, null);
        }

        public static ValidationResult success(PasswordStrength strength, List<CheckResult> detailedChecks) {
            return new ValidationResult(true, strength, "密码强度良好", false, detailedChecks);
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, PasswordStrength.VERY_WEAK, message, false, null);
        }

        public static ValidationResult error(String message, List<CheckResult> detailedChecks) {
            return new ValidationResult(false, PasswordStrength.VERY_WEAK, message, false, detailedChecks);
        }

        public static ValidationResult weakPassword(String message) {
            return new ValidationResult(true, PasswordStrength.VERY_WEAK, message, true, null);
        }
    }

    /**
     * 检查项结果
     */
    public static class CheckResult {
        private final boolean passed;
        private final String message;
        private final String checkType;

        public CheckResult(boolean passed, String message) {
            this.passed = passed;
            this.message = message;
            this.checkType = null;
        }

        public CheckResult(boolean passed, String message, String checkType) {
            this.passed = passed;
            this.message = message;
            this.checkType = checkType;
        }

        public boolean isPassed() {
            return passed;
        }

        public String getMessage() {
            return message;
        }

        public String getCheckType() {
            return checkType;
        }
    }

    // ==================== 核心校验方法 ====================

    /**
     * 全面校验密码强度（增强版）
     * <p>
     * 检查项：
     * 1. 长度检查（8-32位）
     * 2. 必须包含大小写字母
     * 3. 必须包含数字
     * 4. 必须包含特殊字符
     * 5. 不能包含用户名
     * 6. 不能是常见弱密码
     * 7. 不能包含键盘序列
     * 8. 不能包含重复模式
     * </p>
     *
     * @param password 密码
     * @param username 用户名（可选，用于检查是否包含用户名）
     * @return 校验结果
     */
    public ValidationResult validate(String password, String username) {
        List<CheckResult> checks = new ArrayList<>();
        
        if (password == null || password.isEmpty()) {
            return ValidationResult.error("密码不能为空");
        }

        // 1. 长度检查
        CheckResult lengthCheck = checkLength(password);
        checks.add(lengthCheck);
        if (!lengthCheck.isPassed()) {
            return ValidationResult.error(lengthCheck.getMessage(), checks);
        }

        // 2. 黑名单检查
        if (isInBlacklist(password)) {
            checks.add(new CheckResult(false, "密码太常见，请使用更复杂的密码", "blacklist"));
            return ValidationResult.error("密码太常见，请使用更复杂的密码", checks);
        }

        // 3. 弱密码模式检查
        if (matchesWeakPattern(password)) {
            checks.add(new CheckResult(false, "密码包含弱密码模式", "weak_pattern"));
            return ValidationResult.error("密码包含弱密码模式，请使用更复杂的密码", checks);
        }

        // 4. 大小写字母检查
        CheckResult uppercaseCheck = checkUppercase(password);
        checks.add(uppercaseCheck);

        CheckResult lowercaseCheck = checkLowercase(password);
        checks.add(lowercaseCheck);

        // 5. 数字检查
        CheckResult digitCheck = checkDigit(password);
        checks.add(digitCheck);

        // 6. 特殊字符检查
        CheckResult specialCharCheck = checkSpecialChar(password);
        checks.add(specialCharCheck);

        // 7. 用户名检查
        if (username != null && !username.isEmpty()) {
            CheckResult usernameCheck = checkContainsUsername(password, username);
            checks.add(usernameCheck);
            if (!usernameCheck.isPassed()) {
                return ValidationResult.error(usernameCheck.getMessage(), checks);
            }
        }

        // 8. 键盘序列检查
        CheckResult keyboardCheck = checkKeyboardPattern(password);
        checks.add(keyboardCheck);

        // 9. 重复字符检查
        CheckResult repeatCheck = checkRepeatedChars(password);
        checks.add(repeatCheck);

        // 10. 计算密码强度
        PasswordStrength strength = calculateStrength(password);

        // 11. 基础要求检查（必须包含大小写字母和数字）
        boolean hasUppercase = UPPERCASE_PATTERN.matcher(password).find();
        boolean hasLowercase = LOWERCASE_PATTERN.matcher(password).find();
        boolean hasDigit = DIGIT_PATTERN.matcher(password).find();

        if (!hasUppercase || !hasLowercase || !hasDigit) {
            checks.add(new CheckResult(false, "密码必须包含大小写字母和数字", "basic_requirement"));
            return ValidationResult.error("密码必须包含大小写字母和数字", checks);
        }

        // 12. 强度不足警告（但不阻止）
        if (strength.getScore() <= 2) {
            checks.add(new CheckResult(true, "密码强度" + strength.getDescription() + "，建议使用更复杂的密码", "strength_warning"));
            return ValidationResult.weakPassword("密码强度" + strength.getDescription() + "，建议使用更复杂的密码");
        }

        return ValidationResult.success(strength, checks);
    }

    /**
     * 校验密码强度（简化版）
     *
     * @param password 密码
     * @return 校验结果
     */
    public ValidationResult validate(String password) {
        return validate(password, null);
    }

    /**
     * 计算密码强度
     *
     * @param password 密码
     * @return 密码强度
     */
    public PasswordStrength calculateStrength(String password) {
        int score = 0;

        // 长度检查
        if (password.length() >= MIN_PASSWORD_LENGTH) score++;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;

        // 字符类型检查
        if (UPPERCASE_PATTERN.matcher(password).find()) score++;
        if (LOWERCASE_PATTERN.matcher(password).find()) score++;
        if (DIGIT_PATTERN.matcher(password).find()) score++;
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) score++;

        // 混合检查
        int typeCount = 0;
        if (UPPERCASE_PATTERN.matcher(password).find()) typeCount++;
        if (LOWERCASE_PATTERN.matcher(password).find()) typeCount++;
        if (DIGIT_PATTERN.matcher(password).find()) typeCount++;
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) typeCount++;

        if (typeCount >= 3) score++;
        if (typeCount >= 4) score++;

        // 特殊模式加分
        if (password.length() >= 12 && typeCount >= 3) score++;  // 长密码混合
        if (containsMixedCase(password)) score++;  // 混合大小写
        if (containsSequentialChars(password)) score--;  // 连续字符扣分
        if (containsRepeatedChars(password)) score--;  // 重复字符扣分

        // 限制分数范围
        score = Math.max(0, Math.min(10, score));

        // 转换为强度等级
        if (score <= 2) return PasswordStrength.VERY_WEAK;
        if (score <= 4) return PasswordStrength.WEAK;
        if (score <= 6) return PasswordStrength.FAIR;
        if (score <= 8) return PasswordStrength.STRONG;
        return PasswordStrength.VERY_STRONG;
    }

    // ==================== 基础检查方法 ====================

    /**
     * 检查密码是否在黑名单中
     */
    public boolean isInBlacklist(String password) {
        if (password == null) return false;
        String lowerPassword = password.toLowerCase();
        return WEAK_PASSWORD_BLACKLIST.contains(lowerPassword);
    }

    /**
     * 检查是否匹配弱密码模式
     */
    public boolean matchesWeakPattern(String password) {
        if (password == null) return false;
        return WEAK_PASSWORD_PATTERNS.stream()
                .anyMatch(pattern -> pattern.matcher(password).find());
    }

    /**
     * 检查密码长度
     */
    public CheckResult checkLength(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return new CheckResult(false, "密码长度至少" + MIN_PASSWORD_LENGTH + "位");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return new CheckResult(false, "密码长度不能超过" + MAX_PASSWORD_LENGTH + "位");
        }
        return new CheckResult(true, "长度符合要求");
    }

    /**
     * 检查是否包含大写字母
     */
    public CheckResult checkUppercase(String password) {
        if (UPPERCASE_PATTERN.matcher(password).find()) {
            return new CheckResult(true, "包含大写字母");
        }
        return new CheckResult(false, "请包含大写字母");
    }

    /**
     * 检查是否包含小写字母
     */
    public CheckResult checkLowercase(String password) {
        if (LOWERCASE_PATTERN.matcher(password).find()) {
            return new CheckResult(true, "包含小写字母");
        }
        return new CheckResult(false, "请包含小写字母");
    }

    /**
     * 检查是否包含数字
     */
    public CheckResult checkDigit(String password) {
        if (DIGIT_PATTERN.matcher(password).find()) {
            return new CheckResult(true, "包含数字");
        }
        return new CheckResult(false, "请包含数字");
    }

    /**
     * 检查是否包含特殊字符
     */
    public CheckResult checkSpecialChar(String password) {
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            return new CheckResult(true, "包含特殊字符");
        }
        return new CheckResult(false, "请包含特殊字符(!@#$%^&*等)");
    }

    /**
     * 检查密码是否包含用户名
     */
    public CheckResult checkContainsUsername(String password, String username) {
        if (password == null || username == null) {
            return new CheckResult(true, "用户名检查通过");
        }
        String lowerPassword = password.toLowerCase();
        String lowerUsername = username.toLowerCase();
        
        if (lowerPassword.contains(lowerUsername)) {
            return new CheckResult(false, "密码不能包含用户名");
        }
        // 检查用户名反转
        String reversedUsername = new StringBuilder(username).reverse().toString().toLowerCase();
        if (lowerPassword.contains(reversedUsername)) {
            return new CheckResult(false, "密码不能包含用户名");
        }
        // 检查用户名重复（如user123user）
        if (lowerPassword.contains(lowerUsername + lowerUsername)) {
            return new CheckResult(false, "密码不能包含重复的用户名");
        }
        return new CheckResult(true, "未包含用户名");
    }

    /**
     * 检查密码是否包含键盘序列
     */
    public CheckResult checkKeyboardPattern(String password) {
        if (password == null) {
            return new CheckResult(true, "键盘序列检查通过");
        }

        String lowerPassword = password.toLowerCase();
        String[] patterns = {
                "123456", "654321", "qwerty", "asdfgh", "zxcvbn",
                "qazwsx", "1qaz", "2wsx", "3edc", "4rfv", "5tgb", "6yhn", "7ujm",
                "abcdef", "abcdefg", "bcdefg"
        };

        for (String pattern : patterns) {
            if (lowerPassword.contains(pattern)) {
                return new CheckResult(false, "密码不能包含键盘序列");
            }
        }

        // 检查键盘行序列
        String keyboardRows = "qwertyuiopasdfghjklzxcvbnm";
        for (int i = 0; i <= keyboardRows.length() - 5; i++) {
            String subSequence = keyboardRows.substring(i, i + 5);
            String reverseSequence = new StringBuilder(subSequence).reverse().toString();
            if (lowerPassword.contains(subSequence) || lowerPassword.contains(reverseSequence)) {
                return new CheckResult(false, "密码不能包含键盘序列");
            }
        }

        return new CheckResult(true, "未包含键盘序列");
    }

    /**
     * 检查密码是否包含重复字符
     */
    public CheckResult checkRepeatedChars(String password) {
        if (password == null || password.length() < 3) {
            return new CheckResult(true, "重复字符检查通过");
        }

        // 检查连续重复字符（如aaa）
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);
            if (c1 == c2 && c2 == c3) {
                return new CheckResult(false, "密码不能包含3个或以上连续重复字符");
            }
        }

        return new CheckResult(true, "未包含连续重复字符");
    }

    // ==================== 辅助方法 ====================

    /**
     * 检查是否包含混合大小写
     */
    private boolean containsMixedCase(String password) {
        boolean hasUpper = false;
        boolean hasLower = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (hasUpper && hasLower) return true;
        }
        return false;
    }

    /**
     * 检查是否包含连续字符
     */
    private boolean containsSequentialChars(String password) {
        if (password == null || password.length() < 3) return false;
        
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);
            
            // 检查正向连续
            if (c2 == c1 + 1 && c3 == c2 + 1) return true;
            // 检查反向连续
            if (c2 == c1 - 1 && c3 == c2 - 1) return true;
        }
        return false;
    }

    /**
     * 检查是否包含重复字符
     */
    private boolean containsRepeatedChars(String password) {
        if (password == null || password.length() < 3) return false;
        
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && 
                password.charAt(i + 1) == password.charAt(i + 2)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取详细的密码检查结果
     *
     * @param password 密码
     * @param username 用户名（可选）
     * @return 检查结果列表
     */
    public List<CheckResult> getDetailedChecks(String password, String username) {
        List<CheckResult> results = new ArrayList<>();

        results.add(checkLength(password));
        results.add(checkUppercase(password));
        results.add(checkLowercase(password));
        results.add(checkDigit(password));
        results.add(checkSpecialChar(password));

        if (isInBlacklist(password)) {
            results.add(new CheckResult(false, "不能在弱密码黑名单中"));
        }

        if (matchesWeakPattern(password)) {
            results.add(new CheckResult(false, "不能包含弱密码模式"));
        }

        if (username != null && !username.isEmpty()) {
            results.add(checkContainsUsername(password, username));
        }

        results.add(checkKeyboardPattern(password));
        results.add(checkRepeatedChars(password));

        return results;
    }

    /**
     * 获取详细的密码检查结果（不含用户名）
     *
     * @param password 密码
     * @return 检查结果列表
     */
    public List<CheckResult> getDetailedChecks(String password) {
        return getDetailedChecks(password, null);
    }

    /**
     * 注册时密码校验（简化版）
     *
     * @param password 密码
     * @return 校验结果
     */
    public ValidationResult validateForRegistration(String password) {
        return validate(password, null);
    }
}
