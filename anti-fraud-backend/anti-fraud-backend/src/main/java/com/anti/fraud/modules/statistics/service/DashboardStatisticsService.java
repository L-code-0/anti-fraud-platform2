package com.anti.fraud.modules.statistics.service;

import java.util.Map;

/**
 * 数据大屏统计服务接口
 * 定义答辩展示所需的数据统计方法
 */
public interface DashboardStatisticsService {

    /**
     * 获取首页数据大屏概览
     * @return 包含核心指标的Map
     */
    Map<String, Object> getDashboardOverview();

    /**
     * 获取学习人数趋势数据
     * @param dimension 时间维度(day/week/month)
     * @param limit 查询数量
     * @return 趋势数据
     */
    Map<String, Object> getLearningTrend(String dimension, Integer limit);

    /**
     * 获取任务完成率统计
     * @return 任务完成率数据
     */
    Map<String, Object> getTaskCompletionRate();

    /**
     * 获取知识分类学习占比
     * @return 知识分类占比数据
     */
    Map<String, Object> getKnowledgeCategoryRatio();

    /**
     * 获取测试成绩分布统计
     * @param type 统计类型(all/recent)
     * @return 测试成绩分布数据
     */
    Map<String, Object> getTestScoreDistribution(String type);

    /**
     * 获取用户活跃度统计
     * @return 用户活跃度数据
     */
    Map<String, Object> getUserActivityStats();

    /**
     * 获取诈骗类型分布统计
     * @return 诈骗类型分布数据
     */
    Map<String, Object> getFraudTypeDistribution();

    /**
     * 获取实时数据
     * @return 实时数据
     */
    Map<String, Object> getRealtimeData();

    /**
     * 获取时间段统计
     * @return 时间段统计数据
     */
    Map<String, Object> getTimePeriodStats();

    /**
     * 生成演示数据
     * @param userCount 用户数量
     * @param knowledgeCount 知识数量
     * @param testCount 测试记录数量
     * @param learningCount 学习记录数量
     * @return 生成结果
     */
    Map<String, Object> generateDemoData(Integer userCount, Integer knowledgeCount, 
                                          Integer testCount, Integer learningCount);
}
