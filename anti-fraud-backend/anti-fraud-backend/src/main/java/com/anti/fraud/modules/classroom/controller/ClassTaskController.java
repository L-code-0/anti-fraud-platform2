package com.anti.fraud.modules.classroom.controller;

import com.anti.fraud.common.result.Result;
import com.anti.fraud.modules.classroom.dto.ClassTaskDTO;
import com.anti.fraud.modules.classroom.dto.TaskProgressDTO;
import com.anti.fraud.modules.classroom.service.ClassTaskService;
import com.anti.fraud.modules.classroom.vo.ClassTaskProgressVO;
import com.anti.fraud.modules.classroom.vo.ClassTaskStatsVO;
import com.anti.fraud.modules.classroom.vo.ClassTaskVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 班级任务控制器
 */
@Tag(name = "班级任务管理", description = "班级任务发布、进度跟踪、统计")
@RestController
@RequestMapping("/api/class/task")
@RequiredArgsConstructor
public class ClassTaskController {

    private final ClassTaskService classTaskService;

    @Operation(summary = "创建/更新任务", description = "教师创建或更新班级任务")
    @PostMapping("/save")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<ClassTaskDTO> saveTask(
            @Valid @RequestBody ClassTaskDTO dto,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
            @Parameter(hidden = true) @RequestAttribute("userName") String userName) {
        ClassTaskDTO result = classTaskService.saveTask(dto, userId, userName);
        return Result.success(result);
    }

    @Operation(summary = "发布任务", description = "教师发布任务给班级所有学生")
    @PostMapping("/publish/{taskId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<String> publishTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        classTaskService.publishTask(taskId);
        return Result.success("发布成功");
    }

    @Operation(summary = "删除任务", description = "教师删除班级任务")
    @DeleteMapping("/{taskId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<String> deleteTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        classTaskService.deleteTask(taskId);
        return Result.success("删除成功");
    }

    @Operation(summary = "获取班级任务列表", description = "获取班级的所有任务")
    @GetMapping("/list/{classId}")
    public Result<List<ClassTaskVO>> getClassTasks(
            @Parameter(description = "班级ID") @PathVariable Long classId) {
        List<ClassTaskVO> tasks = classTaskService.getClassTasks(classId);
        return Result.success(tasks);
    }

    @Operation(summary = "获取任务详情", description = "根据ID获取任务详情")
    @GetMapping("/detail/{taskId}")
    public Result<ClassTaskVO> getTaskDetail(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        ClassTaskVO task = classTaskService.getTaskDetail(taskId);
        return Result.success(task);
    }

    @Operation(summary = "获取我的班级任务", description = "学生查看自己在班级的任务")
    @GetMapping("/my/{classId}")
    public Result<List<ClassTaskProgressVO>> getMyTasks(
            @Parameter(description = "班级ID") @PathVariable Long classId,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        List<ClassTaskProgressVO> tasks = classTaskService.getMyTasks(classId, userId);
        return Result.success(tasks);
    }

    @Operation(summary = "更新任务进度", description = "学生完成任务时调用，更新进度")
    @PostMapping("/progress/update")
    public Result<String> updateProgress(
            @Valid @RequestBody TaskProgressDTO dto,
            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        classTaskService.updateProgress(dto, userId);
        return Result.success("进度更新成功");
    }

    @Operation(summary = "获取任务统计", description = "获取任务的完成统计和排名")
    @GetMapping("/stats/{taskId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Result<ClassTaskStatsVO> getTaskStats(
            @Parameter(description = "任务ID") @PathVariable Long taskId) {
        ClassTaskStatsVO stats = classTaskService.getTaskStats(taskId);
        return Result.success(stats);
    }
}
