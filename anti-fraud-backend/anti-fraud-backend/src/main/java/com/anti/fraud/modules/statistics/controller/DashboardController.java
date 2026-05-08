package com.anti.fraud.modules.statistics.controller;

import com.anti.fraud.common.result.Result;
import com.anti.fraud.modules.statistics.service.DashboardStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 数据大屏统计控制器
 * 提供答辩展示所需的数据可视化接口
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
@Api(tags = "数据大屏统计接口")
public class DashboardController {

    private final DashboardStatisticsService dashboardStatisticsService;

    /**
     * 获取首页数据大屏概览
     * 包含核心指标：用户数、知识数、测试数、活跃度等
     */
    @GetMapping("/overview")
    @ApiOperation(value = "获取首页数据大屏概览", notes = "返回平台核心统计数据，用于答辩展示大屏")
    public Result<Map<String, Object>> getDashboardOverview() {
        try {
            Map<String, Object> overview = dashboardStatisticsService.getDashboardOverview();
            return Result.success(overview);
        } catch (Exception e) {
            log.error("获取数据大屏概览失败: {}", e.getMessage(), e);
            return Result.fail("获取数据大屏概览失败");
        }
    }

    /**
     * 获取学习人数趋势数据
     * 支持按天/周/月维度统计
     */
    @GetMapping("/learning-trend")
    @ApiOperation(value = "获取学习人数趋势", notes = "返回学习人数随时间变化的趋势数据")
    public Result<Map<String, Object>> getLearningTrend(
            @ApiParam(value = "时间维度: day-日, week-周, month-月", required = true) 
            @RequestParam String dimension,
            @ApiParam(value = "查询天数/周数/月数", required = false) @RequestParam(defaultValue = "30") Integer limit) {
        try {
            Map<String, Object> trend = dashboardStatisticsService.getLearningTrend(dimension, limit);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取学习人数趋势失败: {}", e.getMessage(), e);
            return Result.fail("获取学习人数趋势失败");
        }
    }

    /**
     * 获取任务完成率统计
     * 返回各类型任务的完成情况
     */
    @GetMapping("/task-completion")
    @ApiOperation(value = "获取任务完成率统计", notes = "返回各类学习任务的完成率数据")
    public Result<Map<String, Object>> getTaskCompletionRate() {
        try {
            Map<String, Object> completion = dashboardStatisticsService.getTaskCompletionRate();
            return Result.success(completion);
        } catch (Exception e) {
            log.error("获取任务完成率失败: {}", e.getMessage(), e);
            return Result.fail("获取任务完成率失败");
        }
    }

    /**
     * 获取知识分类学习占比
     * 返回各知识类别的学习人数分布
     */
    @GetMapping("/knowledge-category-ratio")
    @ApiOperation(value = "获取知识分类学习占比", notes = "返回各知识分类的学习占比数据，用于饼图展示")
    public Result<Map<String, Object>> getKnowledgeCategoryRatio() {
        try {
            Map<String, Object> ratio = dashboardStatisticsService.getKnowledgeCategoryRatio();
            return Result.success(ratio);
        } catch (Exception e) {
            log.error("获取知识分类占比失败: {}", e.getMessage(), e);
            return Result.fail("获取知识分类占比失败");
        }
    }

    /**
     * 获取测试成绩分布统计
     * 返回各分数段的测试人数分布
     */
    @GetMapping("/test-score-distribution")
    @ApiOperation(value = "获取测试成绩分布统计", notes = "返回测试成绩的分布情况，用于柱状图展示")
    public Result<Map<String, Object>> getTestScoreDistribution(
            @ApiParam(value = "统计类型: all-全部, recent-最近一次", required = false) 
            @RequestParam(defaultValue = "all") String type) {
        try {
            Map<String, Object> distribution = dashboardStatisticsService.getTestScoreDistribution(type);
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取测试成绩分布失败: {}", e.getMessage(), e);
            return Result.fail("获取测试成绩分布失败");
        }
    }

    /**
     * 获取用户活跃度统计
     * 返回日活、月活、留存率等数据
     */
    @GetMapping("/user-activity")
    @ApiOperation(value = "获取用户活跃度统计", notes = "返回用户活跃度相关统计数据")
    public Result<Map<String, Object>> getUserActivityStats() {
        try {
            Map<String, Object> activity = dashboardStatisticsService.getUserActivityStats();
            return Result.success(activity);
        } catch (Exception e) {
            log.error("获取用户活跃度失败: {}", e.getMessage(), e);
            return Result.fail("获取用户活跃度失败");
        }
    }

    /**
     * 获取诈骗类型分布统计
     * 返回各类诈骗的举报/案例数量
     */
    @GetMapping("/fraud-type-distribution")
    @ApiOperation(value = "获取诈骗类型分布统计", notes = "返回各类诈骗的数量分布")
    public Result<Map<String, Object>> getFraudTypeDistribution() {
        try {
            Map<String, Object> distribution = dashboardStatisticsService.getFraudTypeDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取诈骗类型分布失败: {}", e.getMessage(), e);
            return Result.fail("获取诈骗类型分布失败");
        }
    }

    /**
     * 获取实时数据更新
     * 返回当前在线人数、今日新增等实时数据
     */
    @GetMapping("/realtime")
    @ApiOperation(value = "获取实时数据", notes = "返回实时更新的数据，包括在线人数、今日新增等")
    public Result<Map<String, Object>> getRealtimeData() {
        try {
            Map<String, Object> realtime = dashboardStatisticsService.getRealtimeData();
            return Result.success(realtime);
        } catch (Exception e) {
            log.error("获取实时数据失败: {}", e.getMessage(), e);
            return Result.fail("获取实时数据失败");
        }
    }

    /**
     * 获取时间段统计
     * 返回各时间段的活跃人数分布
     */
    @GetMapping("/time-period-stats")
    @ApiOperation(value = "获取时间段统计", notes = "返回各时间段的活跃人数，用于分析学习习惯")
    public Result<Map<String, Object>> getTimePeriodStats() {
        try {
            Map<String, Object> stats = dashboardStatisticsService.getTimePeriodStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取时间段统计失败: {}", e.getMessage(), e);
            return Result.fail("获取时间段统计失败");
        }
    }

    /**
     * 生成演示数据
     * 用于答辩展示时快速生成模拟数据
     */
    @PostMapping("/generate-demo-data")
    @ApiOperation(value = "生成演示数据", notes = "批量生成模拟数据，便于答辩展示")
    public Result<Map<String, Object>> generateDemoData(
            @ApiParam(value = "用户数量", required = false) @RequestParam(defaultValue = "100") Integer userCount,
            @ApiParam(value = "知识数量", required = false) @RequestParam(defaultValue = "50") Integer knowledgeCount,
            @ApiParam(value = "测试记录数量", required = false) @RequestParam(defaultValue = "200") Integer testCount,
            @ApiParam(value = "学习记录数量", required = false) @RequestParam(defaultValue = "500") Integer learningCount) {
        try {
            Map<String, Object> result = dashboardStatisticsService.generateDemoData(
                    userCount, knowledgeCount, testCount, learningCount);
            return Result.success(result);
        } catch (Exception e) {
            log.error("生成演示数据失败: {}", e.getMessage(), e);
            return Result.fail("生成演示数据失败: " + e.getMessage());
        }
    }
}
