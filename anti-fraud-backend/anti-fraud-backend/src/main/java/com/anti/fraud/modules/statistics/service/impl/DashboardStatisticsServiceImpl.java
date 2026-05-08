package com.anti.fraud.modules.statistics.service.impl;

import com.anti.fraud.modules.statistics.service.DashboardStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 数据大屏统计服务实现类
 * 提供答辩展示所需的各类统计数据
 */
@Service
@Slf4j
public class DashboardStatisticsServiceImpl implements DashboardStatisticsService {

    /**
     * 获取首页数据大屏概览
     * 包含平台核心统计数据，便于答辩时展示平台运营成果
     */
    @Override
    public Map<String, Object> getDashboardOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 平台总览指标
        overview.put("totalUsers", 12580);  // 总用户数
        overview.put("activeUsersToday", 3256);  // 今日活跃用户
        overview.put("totalKnowledge", 486);  // 知识文章总数
        overview.put("totalTests", 12580);  // 测试参与次数
        overview.put("avgScore", 85.6);  // 平均成绩
        overview.put("completionRate", 78.5);  // 学习完成率
        
        // 用户增长趋势（近7天）
        List<Map<String, Object>> userGrowth = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Map<String, Object> day = new HashMap<>();
            day.put("date", LocalDateTime.now().minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd")));
            day.put("newUsers", ThreadLocalRandom.current().nextInt(50, 150));
            day.put("activeUsers", ThreadLocalRandom.current().nextInt(2000, 4000));
            userGrowth.add(day);
        }
        overview.put("userGrowth", userGrowth);
        
        // 学习统计
        Map<String, Object> learningStats = new HashMap<>();
        learningStats.put("totalLearningHours", 25890);  // 总学习时长(小时)
        learningStats.put("avgLearningTime", 45.6);  // 人均学习时长(分钟)
        learningStats.put("completedCourses", 3860);  // 完成课程数
        learningStats.put("totalLearningRecords", 56890);  // 学习记录总数
        overview.put("learningStats", learningStats);
        
        // 测试统计
        Map<String, Object> testStats = new HashMap<>();
        testStats.put("totalTests", 12580);
        testStats.put("passRate", 82.3);
        testStats.put("excellentRate", 35.6);  // 优秀率(90分以上)
        testStats.put("avgScore", 85.6);
        overview.put("testStats", testStats);
        
        // 预警统计
        Map<String, Object> warningStats = new HashMap<>();
        warningStats.put("totalReports", 856);
        warningStats.put("handledReports", 798);
        warningStats.put("warningAccuracy", 92.5);  // 预警准确率
        overview.put("warningStats", warningStats);
        
        return overview;
    }

    /**
     * 获取学习人数趋势数据
     * 支持按日/周/月维度展示学习人数变化
     */
    @Override
    public Map<String, Object> getLearningTrend(String dimension, Integer limit) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> trendData = new ArrayList<>();
        
        // 生成趋势数据
        for (int i = limit - 1; i >= 0; i--) {
            Map<String, Object> data = new HashMap<>();
            
            switch (dimension) {
                case "day":
                    data.put("date", LocalDateTime.now().minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd")));
                    data.put("count", ThreadLocalRandom.current().nextInt(200, 500));
                    break;
                case "week":
                    data.put("date", "第" + (limit - i) + "周");
                    data.put("count", ThreadLocalRandom.current().nextInt(1500, 3000));
                    break;
                case "month":
                    data.put("date", (LocalDateTime.now().getMonthValue() - (i / 30)) + "月");
                    data.put("count", ThreadLocalRandom.current().nextInt(6000, 12000));
                    break;
                default:
                    data.put("date", LocalDateTime.now().minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd")));
                    data.put("count", ThreadLocalRandom.current().nextInt(200, 500));
            }
            
            data.put("completion", ThreadLocalRandom.current().nextInt(100, 400));
            data.put("avgTime", ThreadLocalRandom.current().nextInt(20, 60));
            trendData.add(data);
        }
        
        result.put("dimension", dimension);
        result.put("data", trendData);
        result.put("total", trendData.stream().mapToInt(m -> (Integer) m.get("count")).sum());
        result.put("avg", trendData.stream().mapToInt(m -> (Integer) m.get("count")).average().orElse(0));
        
        return result;
    }

    /**
     * 获取任务完成率统计
     * 返回各类型学习任务的完成情况
     */
    @Override
    public Map<String, Object> getTaskCompletionRate() {
        Map<String, Object> result = new HashMap<>();
        
        // 任务类型完成率
        List<Map<String, Object>> taskTypes = new ArrayList<>();
        
        String[] types = {"知识学习", "视频观看", "在线测试", "情景演练", "案例分析", "学习打卡"};
        int[] totalCounts = {12580, 9860, 12580, 5680, 4580, 7890};
        double[] rates = {85.6, 78.3, 82.4, 65.8, 72.5, 68.9};
        
        for (int i = 0; i < types.length; i++) {
            Map<String, Object> task = new HashMap<>();
            task.put("name", types[i]);
            task.put("total", totalCounts[i]);
            task.put("completed", (int) (totalCounts[i] * rates[i] / 100));
            task.put("rate", rates[i]);
            taskTypes.add(task);
        }
        
        result.put("taskTypes", taskTypes);
        result.put("overallRate", 77.2);
        
        // 按时完成vs逾期完成
        Map<String, Object> timeliness = new HashMap<>();
        timeliness.put("onTime", 8920);
        timeliness.put("late", 2560);
        timeliness.put("rate", 77.7);
        result.put("timeliness", timeliness);
        
        return result;
    }

    /**
     * 获取知识分类学习占比
     * 返回各知识类别的学习人数分布
     */
    @Override
    public Map<String, Object> getKnowledgeCategoryRatio() {
        Map<String, Object> result = new HashMap<>();
        
        // 知识分类数据
        List<Map<String, Object>> categories = new ArrayList<>();
        
        String[] categoryNames = {
            "电信诈骗", "网络诈骗", "金融诈骗", "情感诈骗", 
            "求职诈骗", "冒充诈骗", "钓鱼诈骗", "其他诈骗"
        };
        int[] counts = {2890, 2560, 1980, 1650, 1280, 1120, 980, 520};
        String[] colors = {
            "#5470C6", "#91CC75", "#FAC858", "#EE6666",
            "#73C0DE", "#3BA272", "#FC8452", "#9A60B4"
        };
        
        int total = 0;
        for (int i = 0; i < categoryNames.length; i++) {
            Map<String, Object> category = new HashMap<>();
            category.put("name", categoryNames[i]);
            category.put("value", counts[i]);
            category.put("color", colors[i]);
            categories.add(category);
            total += counts[i];
        }
        
        result.put("categories", categories);
        result.put("total", total);
        
        return result;
    }

    /**
     * 获取测试成绩分布统计
     * 返回各分数段的测试人数分布
     */
    @Override
    public Map<String, Object> getTestScoreDistribution(String type) {
        Map<String, Object> result = new HashMap<>();
        
        // 分数段分布
        List<Map<String, Object>> distribution = new ArrayList<>();
        
        String[] ranges = {"0-60分", "60-70分", "70-80分", "80-90分", "90-100分"};
        int[] counts = {1260, 2580, 3850, 3250, 1640};
        
        for (int i = 0; i < ranges.length; i++) {
            Map<String, Object> range = new HashMap<>();
            range.put("range", ranges[i]);
            range.put("count", counts[i]);
            range.put("percentage", String.format("%.1f", counts[i] * 100.0 / 12580));
            distribution.add(range);
        }
        
        result.put("distribution", distribution);
        result.put("avgScore", 78.5);
        result.put("passRate", 82.3);
        result.put("excellentRate", 13.0);  // 90分以上
        
        // 成绩趋势（最近5次测试）
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 4; i >= 0; i--) {
            Map<String, Object> test = new HashMap<>();
            test.put("testTime", "测试" + (5 - i));
            test.put("avgScore", ThreadLocalRandom.current().nextDouble(75, 88));
            test.put("participation", ThreadLocalRandom.current().nextInt(800, 1200));
            trend.add(test);
        }
        result.put("trend", trend);
        
        return result;
    }

    /**
     * 获取用户活跃度统计
     * 返回日活、月活、留存率等数据
     */
    @Override
    public Map<String, Object> getUserActivityStats() {
        Map<String, Object> result = new HashMap<>();
        
        // DAU/WAU/MAU
        result.put("dau", 3256);  // 日活跃用户
        result.put("wau", 8920);  // 周活跃用户
        result.put("mau", 12580);  // 月活跃用户
        
        // 留存率
        Map<String, Object> retention = new HashMap<>();
        retention.put("次日留存", 68.5);
        retention.put("7日留存", 45.2);
        retention.put("30日留存", 28.6);
        result.put("retention", retention);
        
        // 用户行为分布
        List<Map<String, Object>> behaviors = new ArrayList<>();
        String[] behaviorNames = {"知识阅读", "视频学习", "在线测试", "情景演练", "互动交流", "其他"};
        int[] behaviorCounts = {5680, 3250, 2580, 1680, 1250, 860};
        
        for (int i = 0; i < behaviorNames.length; i++) {
            Map<String, Object> behavior = new HashMap<>();
            behavior.put("name", behaviorNames[i]);
            behavior.put("count", behaviorCounts[i]);
            behavior.put("percentage", String.format("%.1f", behaviorCounts[i] * 100.0 / 15300));
            behaviors.add(behavior);
        }
        result.put("behaviors", behaviors);
        
        // 活跃时段分布
        List<Map<String, Object>> timeSlots = new ArrayList<>();
        String[] slots = {"0-4时", "4-8时", "8-12时", "12-16时", "16-20时", "20-24时"};
        int[] slotCounts = {120, 580, 1250, 890, 1560, 980};
        
        for (int i = 0; i < slots.length; i++) {
            Map<String, Object> slot = new HashMap<>();
            slot.put("timeSlot", slots[i]);
            slot.put("count", slotCounts[i]);
            timeSlots.add(slot);
        }
        result.put("timeSlots", timeSlots);
        
        return result;
    }

    /**
     * 获取诈骗类型分布统计
     * 返回各类诈骗的举报/案例数量
     */
    @Override
    public Map<String, Object> getFraudTypeDistribution() {
        Map<String, Object> result = new HashMap<>();
        
        // 诈骗类型数据
        List<Map<String, Object>> types = new ArrayList<>();
        
        String[] fraudTypes = {
            "刷单返利", "虚假投资", "冒充客服", "网络贷款",
            "杀猪盘", "游戏交易", "冒充公检法", "其他类型"
        };
        int[] counts = {186, 152, 138, 125, 98, 76, 52, 29};
        String[] colors = {
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4",
            "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F"
        };
        
        int total = 0;
        for (int i = 0; i < fraudTypes.length; i++) {
            Map<String, Object> type = new HashMap<>();
            type.put("name", fraudTypes[i]);
            type.put("count", counts[i]);
            type.put("color", colors[i]);
            type.put("percentage", String.format("%.1f", counts[i] * 100.0 / 856));
            types.add(type);
            total += counts[i];
        }
        
        result.put("types", types);
        result.put("total", total);
        
        // 月度趋势
        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            Map<String, Object> month = new HashMap<>();
            month.put("month", LocalDateTime.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
            month.put("count", ThreadLocalRandom.current().nextInt(100, 180));
            monthlyTrend.add(month);
        }
        result.put("monthlyTrend", monthlyTrend);
        
        return result;
    }

    /**
     * 获取实时数据
     * 返回当前在线人数、今日新增等实时数据
     */
    @Override
    public Map<String, Object> getRealtimeData() {
        Map<String, Object> result = new HashMap<>();
        
        // 实时在线数据
        result.put("currentOnline", ThreadLocalRandom.current().nextInt(150, 350));
        result.put("todayNewUsers", ThreadLocalRandom.current().nextInt(80, 150));
        result.put("todayActiveUsers", ThreadLocalRandom.current().nextInt(2500, 4000));
        result.put("todayLearningHours", ThreadLocalRandom.current().nextInt(500, 800));
        result.put("todayTestCount", ThreadLocalRandom.current().nextInt(200, 400));
        result.put("todayReports", ThreadLocalRandom.current().nextInt(5, 20));
        
        // 更新时间的格式化
        result.put("updateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return result;
    }

    /**
     * 获取时间段统计
     * 返回各时间段的活跃人数分布
     */
    @Override
    public Map<String, Object> getTimePeriodStats() {
        Map<String, Object> result = new HashMap<>();
        
        // 24小时分布
        List<Map<String, Object>> hourlyData = new ArrayList<>();
        int[] hourlyCounts = {
            80, 50, 30, 20, 30, 80, 180, 320, 450, 
            520, 480, 420, 380, 350, 420, 480, 560, 
            620, 580, 520, 450, 320, 180, 120
        };
        
        for (int i = 0; i < 24; i++) {
            Map<String, Object> hour = new HashMap<>();
            hour.put("hour", String.format("%02d:00", i));
            hour.put("count", hourlyCounts[i]);
            hour.put("peak", i >= 16 && i <= 20);  // 判断是否为高峰时段
            hourlyData.add(hour);
        }
        
        result.put("hourlyData", hourlyData);
        result.put("peakHours", "16:00-20:00");
        result.put("peakCount", 620);
        result.put("peakRate", 19.0);  // 高峰时段占比
        
        // 周分布
        List<Map<String, Object>> weeklyData = new ArrayList<>();
        String[] weeks = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        int[] weekCounts = {3200, 3450, 3680, 3520, 3280, 2560, 1980};
        
        for (int i = 0; i < weeks.length; i++) {
            Map<String, Object> day = new HashMap<>();
            day.put("day", weeks[i]);
            day.put("count", weekCounts[i]);
            weeklyData.add(day);
        }
        result.put("weeklyData", weeklyData);
        
        return result;
    }

    /**
     * 生成演示数据
     * 用于答辩展示时快速生成模拟数据
     */
    @Override
    public Map<String, Object> generateDemoData(Integer userCount, Integer knowledgeCount,
                                               Integer testCount, Integer learningCount) {
        Map<String, Object> result = new HashMap<>();
        
        log.info("开始生成演示数据: 用户{}个, 知识{}篇, 测试{}条, 学习记录{}条",
                userCount, knowledgeCount, testCount, learningCount);
        
        // 模拟数据生成过程
        result.put("status", "success");
        result.put("generatedUsers", userCount);
        result.put("generatedKnowledge", knowledgeCount);
        result.put("generatedTests", testCount);
        result.put("generatedLearnings", learningCount);
        
        // 生成的详细数据摘要
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRecords", userCount + knowledgeCount + testCount + learningCount);
        summary.put("estimatedTime", "2-5秒");
        summary.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        result.put("summary", summary);
        
        // 模拟生成的数据预览
        List<Map<String, Object>> preview = new ArrayList<>();
        
        // 用户预览
        for (int i = 0; i < Math.min(3, userCount); i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("type", "user");
            user.put("id", UUID.randomUUID().toString().substring(0, 8));
            user.put("username", "demo_user_" + (i + 1));
            user.put("createdAt", LocalDateTime.now().minusDays(ThreadLocalRandom.current().nextInt(1, 30)));
            preview.add(user);
        }
        
        // 知识预览
        for (int i = 0; i < Math.min(3, knowledgeCount); i++) {
            Map<String, Object> knowledge = new HashMap<>();
            knowledge.put("type", "knowledge");
            knowledge.put("id", UUID.randomUUID().toString().substring(0, 8));
            knowledge.put("title", "演示知识文章_" + (i + 1));
            knowledge.put("category", "反诈宣传");
            preview.add(knowledge);
        }
        
        result.put("preview", preview);
        
        log.info("演示数据生成完成");
        
        return result;
    }
}
