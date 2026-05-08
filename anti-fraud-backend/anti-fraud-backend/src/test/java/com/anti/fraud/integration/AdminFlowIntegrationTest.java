package com.anti.fraud.integration;

import com.anti.fraud.modules.admin.service.AdminService;
import com.anti.fraud.modules.report.service.ReportService;
import com.anti.fraud.modules.warning.entity.Warning;
import com.anti.fraud.modules.warning.service.WarningService;
import com.anti.fraud.modules.notification.service.NotificationService;
import com.anti.fraud.modules.statistics.service.StatisticsService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 管理员流程集成测试
 * <p>
 * 测试：管理员登录 → 审核举报 → 发布预警 → 查看统计数据
 * </p>
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AdminFlowIntegrationTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private WarningService warningService;

    @Autowired
    private StatisticsService statisticsService;

    private static Long testAdminId;

    @Test
    @Order(1)
    @DisplayName("1. 获取管理员信息")
    void testGetAdminInfo() {
        // 获取管理员角色用户
        var admins = adminService.getAdmins();
        
        assertNotNull(admins, "管理员列表不应为空");
        
        if (!admins.isEmpty()) {
            testAdminId = admins.get(0).getId();
            System.out.println("✓ 获取管理员信息成功: adminId=" + testAdminId);
        } else {
            testAdminId = 1L;
            System.out.println("⚠ 使用默认管理员ID: " + testAdminId);
        }
    }

    @Test
    @Order(2)
    @DisplayName("2. 获取待审核举报列表")
    void testGetPendingReports() {
        // 获取待审核举报
        List<?> pendingReports = reportService.getPendingReports();
        
        assertNotNull(pendingReports, "待审核举报列表不应为空");
        System.out.println("✓ 待审核举报数量: " + pendingReports.size());
    }

    @Test
    @Order(3)
    @DisplayName("3. 获取预警列表")
    void testGetWarningList() {
        // 获取活跃预警
        List<Warning> warnings = warningService.getActiveWarnings();
        
        assertNotNull(warnings, "预警列表不应为空");
        System.out.println("✓ 当前活跃预警数量: " + warnings.size());
    }

    @Test
    @Order(4)
    @DisplayName("4. 查看统计数据总览")
    void testGetStatisticsOverview() {
        // 获取统计数据总览
        Map<String, Object> overview = statisticsService.getOverviewStats();
        
        assertNotNull(overview, "统计数据不应为空");
        
        System.out.println("✓ 统计数据总览:");
        System.out.println("  - 用户总数: " + overview.get("totalUsers"));
        System.out.println("  - 举报总数: " + overview.get("totalReports"));
        System.out.println("  - 预警总数: " + overview.get("totalWarnings"));
        System.out.println("  - 知识文章数: " + overview.get("totalKnowledge"));
    }

    @Test
    @Order(5)
    @DisplayName("5. 查看诈骗类型统计")
    void testGetFraudTypeStats() {
        // 获取诈骗类型统计
        List<Map<String, Object>> fraudStats = statisticsService.getFraudTypeStats();
        
        assertNotNull(fraudStats, "诈骗类型统计不应为空");
        System.out.println("✓ 诈骗类型统计:");
        
        for (Map<String, Object> stat : fraudStats) {
            System.out.println("  - " + stat.get("type") + ": " + stat.get("count") + "起");
        }
    }

    @Test
    @Order(6)
    @DisplayName("6. 查看院系参与率统计")
    void testGetDepartmentParticipation() {
        // 获取院系参与率统计
        List<Map<String, Object>> participation = statisticsService.getDepartmentParticipation();
        
        assertNotNull(participation, "院系参与率统计不应为空");
        System.out.println("✓ 院系参与率统计:");
        
        for (Map<String, Object> dept : participation) {
            System.out.println("  - " + dept.get("department") + ": " + dept.get("rate") + "%");
        }
    }

    @Test
    @Order(7)
    @DisplayName("7. 查看每日趋势数据")
    void testGetDailyTrend() {
        // 获取每日趋势数据
        Map<String, Object> trend = statisticsService.getDailyTrend(7); // 最近7天
        
        assertNotNull(trend, "趋势数据不应为空");
        System.out.println("✓ 每日趋势数据已获取");
    }

    @Test
    @Order(8)
    @DisplayName("8. 生成宣传建议")
    void testGeneratePromotionSuggestions() {
        // 获取宣传建议
        Map<String, Object> suggestions = statisticsService.generatePromotionSuggestions(30);
        
        assertNotNull(suggestions, "宣传建议不应为空");
        System.out.println("✓ AI宣传建议已生成");
        System.out.println("  - 建议数量: " + ((List<?>) suggestions.get("suggestions")).size());
    }

    @Test
    @Order(9)
    @DisplayName("9. 查看操作日志")
    void testGetOperationLogs() {
        // 获取操作日志
        var logs = adminService.getOperationLogs(1, 20);
        
        assertNotNull(logs, "操作日志不应为空");
        System.out.println("✓ 操作日志查询成功: " + logs.getTotal() + "条");
    }

    @Test
    @Order(10)
    @DisplayName("10. 查看系统状态")
    void testGetSystemStatus() {
        // 获取系统状态
        Map<String, Object> status = adminService.getSystemStatus();
        
        assertNotNull(status, "系统状态不应为空");
        System.out.println("✓ 系统状态:");
        System.out.println("  - 服务状态: " + status.get("serviceStatus"));
        System.out.println("  - 数据库连接: " + status.get("databaseStatus"));
        System.out.println("  - 内存使用: " + status.get("memoryUsage"));
    }
}
