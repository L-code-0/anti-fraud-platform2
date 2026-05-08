package com.anti.fraud.modules.test.controller;

import com.anti.fraud.common.exception.BusinessException;
import com.anti.fraud.common.result.Result;
import com.anti.fraud.common.utils.SecurityUtils;
import com.anti.fraud.modules.test.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 测试控制器 - 安全修复版
 * 修复了所有横向越权漏洞
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private TestService testService;

    /**
     * 获取用户能力水平
     * 修复：只允许查看自己的数据，管理员除外
     */
    @GetMapping("/ability/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Result<?> getUserAbility(@PathVariable Long userId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 只能查看自己的数据，管理员除外
        if (!currentUserId.equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权查看他人数据");
        }
        return Result.success(testService.getUserAbility(userId));
    }

    /**
     * 自适应测试组卷
     * 修复：强制使用当前登录用户ID
     */
    @PostMapping("/adaptive")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> adaptiveTest(@RequestBody Map<String, Object> params) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Integer questionCount = Integer.valueOf(params.get("questionCount").toString());
        return Result.success(testService.adaptiveTest(currentUserId, questionCount));
    }

    /**
     * 提交测试答案
     * 修复：强制使用当前登录用户ID
     */
    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> submitTest(@RequestBody Map<String, Object> params) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Long paperId = Long.valueOf(params.get("paperId").toString());
        Object answersObj = params.get("answers");
        Map<String, Object> answers = answersObj instanceof Map ? (Map<String, Object>) answersObj : new java.util.HashMap<>();
        return Result.success(testService.submitTest(currentUserId, paperId, answers));
    }

    /**
     * 生成测试报告
     * 修复：只允许查看自己的报告，管理员除外
     */
    @GetMapping("/report/{userId}/{testId}")
    @PreAuthorize("isAuthenticated()")
    public Result<?> generateTestReport(@PathVariable Long userId, @PathVariable Long testId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 只能查看自己的数据，管理员除外
        if (!currentUserId.equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权查看他人数据");
        }
        return Result.success(testService.generateTestReport(userId, testId));
    }

    /**
     * 分析学习薄弱点
     * 修复：只允许查看自己的数据，管理员除外
     */
    @GetMapping("/weaknesses/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Result<?> analyzeWeaknesses(@PathVariable Long userId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 只能查看自己的数据，管理员除外
        if (!currentUserId.equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权查看他人数据");
        }
        return Result.success(testService.analyzeWeaknesses(userId));
    }

    /**
     * 推荐学习内容
     * 修复：只允许查看自己的数据，管理员除外
     */
    @GetMapping("/recommend/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Result<?> recommendLearningContent(@PathVariable Long userId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        // 只能查看自己的数据，管理员除外
        if (!currentUserId.equals(userId) && !SecurityUtils.isAdmin()) {
            throw new BusinessException("无权查看他人数据");
        }
        return Result.success(testService.recommendLearningContent(userId));
    }
}
