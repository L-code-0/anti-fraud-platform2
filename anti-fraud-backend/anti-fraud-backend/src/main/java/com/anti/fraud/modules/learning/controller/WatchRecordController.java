package com.anti.fraud.modules.learning.controller;

import com.anti.fraud.common.result.Result;
import com.anti.fraud.modules.learning.dto.WatchProgressDTO;
import com.anti.fraud.modules.learning.service.WatchRecordService;
import com.anti.fraud.modules.learning.vo.WatchProgressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 视频观看记录控制器
 */
@Tag(name = "视频观看记录", description = "记录和管理用户视频观看进度")
@RestController
@RequestMapping("/api/watch")
@RequiredArgsConstructor
public class WatchRecordController {

    private final WatchRecordService watchRecordService;

    @Operation(summary = "保存观看进度", description = "前端每30秒调用一次，或暂停/退出时调用")
    @PostMapping("/progress")
    public Result<String> saveProgress(
            @Valid @RequestBody WatchProgressDTO dto,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        watchRecordService.saveProgress(dto, userId);
        return Result.success("保存成功");
    }

    @Operation(summary = "获取观看进度", description = "获取用户观看某视频的进度")
    @GetMapping("/progress/{contentId}")
    public Result<WatchProgressVO> getProgress(
            @Parameter(description = "知识内容ID") @PathVariable Long contentId,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        WatchProgressVO progress = watchRecordService.getProgress(contentId, userId);
        return Result.success(progress);
    }

    @Operation(summary = "标记为已完成", description = "强制将视频标记为已完成")
    @PostMapping("/complete/{contentId}")
    public Result<String> markCompleted(
            @Parameter(description = "知识内容ID") @PathVariable Long contentId,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        watchRecordService.markCompleted(contentId, userId);
        return Result.success("标记成功");
    }
}
