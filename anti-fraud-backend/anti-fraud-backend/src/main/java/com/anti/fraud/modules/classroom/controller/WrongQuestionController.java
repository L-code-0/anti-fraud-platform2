package com.anti.fraud.modules.classroom.controller;

import com.anti.fraud.common.result.Result;
import com.anti.fraud.modules.classroom.entity.WrongQuestion;
import com.anti.fraud.modules.classroom.service.WrongQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 错题本控制器
 */
@Tag(name = "错题本管理", description = "错题记录、复习、掌握状态管理")
@RestController
@RequestMapping("/api/wrong-question")
@RequiredArgsConstructor
public class WrongQuestionController {

    private final WrongQuestionService wrongQuestionService;

    @Operation(summary = "获取错题列表", description = "获取用户的错题列表")
    @GetMapping("/list")
    public Result<List<WrongQuestion>> getWrongQuestions(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "false") Boolean onlyNotMastered) {
        List<WrongQuestion> list = wrongQuestionService.getWrongQuestions(userId, onlyNotMastered);
        return Result.success(list);
    }

    @Operation(summary = "获取错题统计", description = "获取错题统计数据")
    @GetMapping("/stats")
    public Result<Object> getWrongQuestionStats(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        Object stats = wrongQuestionService.getStats(userId);
        return Result.success(stats);
    }

    @Operation(summary = "标记为已掌握", description = "将错题标记为已掌握")
    @PostMapping("/mastered/{id}")
    public Result<String> markAsMastered(
            @Parameter(description = "错题ID") @PathVariable Long id,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        wrongQuestionService.markAsMastered(id, userId);
        return Result.success("标记成功");
    }

    @Operation(summary = "增加复习次数", description = "增加错题的复习次数")
    @PostMapping("/review/{id}")
    public Result<String> incrementReviewCount(
            @Parameter(description = "错题ID") @PathVariable Long id,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        wrongQuestionService.incrementReviewCount(id, userId);
        return Result.success("复习次数已更新");
    }

    @Operation(summary = "删除错题记录", description = "删除用户的错题记录")
    @DeleteMapping("/{id}")
    public Result<String> deleteWrongQuestion(
            @Parameter(description = "错题ID") @PathVariable Long id,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        wrongQuestionService.deleteWrongQuestion(id, userId);
        return Result.success("删除成功");
    }

    @Operation(summary = "清空已掌握错题", description = "清空用户所有已掌握的错题")
    @DeleteMapping("/clear/mastered")
    public Result<String> clearMastered(
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        wrongQuestionService.clearMastered(userId);
        return Result.success("清空成功");
    }
}
