package com.anti.fraud.integration;

import com.anti.fraud.modules.admin.service.AdminService;
import com.anti.fraud.modules.report.entity.Report;
import com.anti.fraud.modules.report.service.ReportService;
import com.anti.fraud.modules.warning.entity.Warning;
import com.anti.fraud.modules.warning.service.WarningService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 举报→审核→预警流程集成测试
 * <p>
 * 测试：学生提交举报 → 管理员审核通过 → 自动发布预警 → 检查预警是否出现在列表
 * </p>
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ReportToWarningIntegrationTest {

    @Autowired
    private ReportService reportService;

    @Autowired
    private WarningService warningService;

    @Autowired
    private AdminService adminService;

    private static Long testReportId;
    private static Long testAdminId;
    private static Long testWarningId;

    @Test
    @Order(1)
    @DisplayName("1. 提交举报")
    void testSubmitReport() {
        // 准备举报数据
        Long reporterId = 1L; // 假设存在一个测试用户
        String fraudType = "冒充公检法诈骗";
        String description = "测试举报：有人冒充公安机关说我的账户涉嫌洗钱，要求转账";
        String contactInfo = "13900139000";

        // 提交举报
        testReportId = reportService.submitReport(
                reporterId,
                fraudType,
                description,
                contactInfo,
                null,
                null
        );

        assertNotNull(testReportId, "举报提交应该成功");
        System.out.println("✓ 举报提交成功: reportId=" + testReportId);
    }

    @Test
    @Order(2)
    @DisplayName("2. 获取待审核举报")
    void testGetPendingReports() {
        // 获取待审核的举报列表
        List<Report> pendingReports = reportService.getPendingReports();
        
        assertNotNull(pendingReports, "举报列表不应为空");
        
        // 查找我们刚提交的举报
        Report targetReport = pendingReports.stream()
                .filter(r -> r.getId().equals(testReportId))
                .findFirst()
                .orElse(null);

        assertNotNull(targetReport, "应该能找到刚提交的举报");
        assertEquals("PENDING", targetReport.getStatus(), "举报状态应该是待审核");
        
        System.out.println("✓ 待审核举报查询成功: status=" + targetReport.getStatus());
    }

    @Test
    @Order(3)
    @DisplayName("3. 管理员审核举报")
    void testReviewReport() {
        assertNotNull(testReportId, "需要先提交举报");

        // 准备审核数据
        Long adminId = 1L; // 假设存在一个管理员
        String reviewComment = "经核实，情况属实，已向相关部门通报";
        String handlingResult = "已记录在案，建议受害者报警处理";

        // 审核举报
        boolean reviewed = reportService.reviewReport(
                testReportId,
                adminId,
                reviewComment,
                handlingResult
        );

        assertTrue(reviewed, "举报审核应该成功");
        System.out.println("✓ 举报审核成功");
    }

    @Test
    @Order(4)
    @DisplayName("4. 验证举报状态更新")
    void testReportStatusUpdate() {
        assertNotNull(testReportId, "需要先审核举报");

        // 获取举报详情
        Report report = reportService.getReportById(testReportId);
        
        assertNotNull(report, "举报应该存在");
        assertEquals("APPROVED", report.getStatus(), "举报状态应该已更新为已审核");
        assertNotNull(report.getReviewTime(), "审核时间应该已记录");
        
        System.out.println("✓ 举报状态更新验证成功: status=" + report.getStatus());
    }

    @Test
    @Order(5)
    @DisplayName("5. 发布预警")
    void testPublishWarning() {
        assertNotNull(testReportId, "需要先审核举报");

        // 获取举报信息用于创建预警
        Report report = reportService.getReportById(testReportId);
        
        // 准备预警数据
        String warningTitle = "【紧急预警】冒充公检法诈骗预警";
        String warningContent = "近期接到多起举报，不法分子冒充公安机关进行诈骗，请广大师生提高警惕...";
        String warningLevel = "HIGH";
        String warningType = "FRAUD_ALERT";

        // 发布预警
        Long warningId = warningService.publishWarning(
                warningTitle,
                warningContent,
                warningLevel,
                warningType,
                testReportId
        );

        assertNotNull(warningId, "预警发布应该成功");
        testWarningId = warningId;
        
        System.out.println("✓ 预警发布成功: warningId=" + testWarningId);
    }

    @Test
    @Order(6)
    @DisplayName("6. 检查预警是否出现在列表")
    void testWarningInList() {
        assertNotNull(testWarningId, "需要先发布预警");

        // 获取预警列表
        List<Warning> warnings = warningService.getActiveWarnings();
        
        assertNotNull(warnings, "预警列表不应为空");
        
        // 查找我们刚发布的预警
        Warning targetWarning = warnings.stream()
                .filter(w -> w.getId().equals(testWarningId))
                .findFirst()
                .orElse(null);

        assertNotNull(targetWarning, "应该能找到刚发布的预警");
        assertEquals("HIGH", targetWarning.getLevel(), "预警级别应该正确");
        
        System.out.println("✓ 预警列表验证成功: title=" + targetWarning.getTitle());
    }

    @Test
    @Order(7)
    @DisplayName("7. 验证举报与预警关联")
    void testReportWarningAssociation() {
        assertNotNull(testReportId, "举报ID不应为空");
        assertNotNull(testWarningId, "预警ID不应为空");

        // 验证预警中包含举报ID
        Warning warning = warningService.getWarningById(testWarningId);
        assertNotNull(warning, "预警应该存在");
        assertEquals(testReportId, warning.getRelatedId(), "预警应该关联到对应的举报");
        
        System.out.println("✓ 举报-预警关联验证成功");
    }

    @Test
    @Order(99)
    @DisplayName("99. 清理测试数据")
    void testCleanup() {
        // 清理预警
        if (testWarningId != null) {
            warningService.deleteWarning(testWarningId);
            System.out.println("✓ 预警数据已清理");
        }
        
        // 清理举报
        if (testReportId != null) {
            reportService.deleteReport(testReportId);
            System.out.println("✓ 举报数据已清理");
        }
    }
}
