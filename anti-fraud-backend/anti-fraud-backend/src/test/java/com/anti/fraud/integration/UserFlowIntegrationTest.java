package com.anti.fraud.integration;

import com.anti.fraud.modules.activity.service.ActivityService;
import com.anti.fraud.modules.auth.service.AuthService;
import com.anti.fraud.modules.knowledge.service.KnowledgeService;
import com.anti.fraud.modules.report.service.ReportService;
import com.anti.fraud.modules.test.service.TestService;
import com.anti.fraud.modules.user.entity.User;
import com.anti.fraud.modules.user.service.UserService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户完整流程集成测试
 * <p>
 * 测试：注册 → 登录 → 学习知识 → 完成测试 → 提交举报 完整流程
 * </p>
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserFlowIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private KnowledgeService knowledgeService;

    @Autowired
    private TestService testService;

    @Autowired
    private ReportService reportService;

    private static Long testUserId;
    private static String testToken;
    private static Long learnedKnowledgeId;
    private static Long completedTestId;
    private static Long submittedReportId;

    @Test
    @Order(1)
    @DisplayName("1. 用户注册")
    void testUserRegistration() {
        // 准备注册数据
        String username = "test_user_" + System.currentTimeMillis();
        String email = username + "@test.com";
        String password = "Test@123456";

        // 执行注册
        User user = authService.register(username, email, password, "STUDENT", null);

        // 验证注册结果
        assertNotNull(user, "用户注册应该成功");
        assertNotNull(user.getId(), "用户ID不应为空");
        assertEquals(username, user.getUsername(), "用户名应该一致");
        assertEquals(email, user.getEmail(), "邮箱应该一致");

        testUserId = user.getId();
        System.out.println("✓ 用户注册成功: userId=" + testUserId);
    }

    @Test
    @Order(2)
    @DisplayName("2. 用户登录")
    void testUserLogin() {
        assertNotNull(testUserId, "需要先完成用户注册");

        // 准备登录数据
        String username = "test_user";
        String password = "Test@123456";

        // 执行登录
        String token = authService.login(username, password);

        // 验证登录结果
        assertNotNull(token, "登录应该返回token");
        assertFalse(token.isEmpty(), "token不应为空");

        testToken = token;
        System.out.println("✓ 用户登录成功: token=" + testToken.substring(0, 20) + "...");
    }

    @Test
    @Order(3)
    @DisplayName("3. 学习知识")
    void testLearnKnowledge() {
        assertNotNull(testUserId, "需要先完成用户登录");

        // 获取知识列表
        var knowledgeList = knowledgeService.getKnowledgeList(1, 10, null, null);
        assertNotNull(knowledgeList, "知识列表不应为空");

        if (!knowledgeList.getRecords().isEmpty()) {
            var knowledge = knowledgeList.getRecords().get(0);
            learnedKnowledgeId = Long.parseLong(knowledge.getId().toString());

            // 记录学习
            boolean learned = knowledgeService.recordLearning(testUserId, learnedKnowledgeId);
            assertTrue(learned, "学习记录应该成功");

            System.out.println("✓ 学习知识成功: knowledgeId=" + learnedKnowledgeId);
        } else {
            System.out.println("⚠ 无可学习的知识内容，跳过此步骤");
        }
    }

    @Test
    @Order(4)
    @DisplayName("4. 完成测试")
    void testCompleteTest() {
        assertNotNull(testUserId, "需要先完成用户登录");

        // 获取测试试卷列表
        var paperList = testService.getPaperList(1, 10, null);
        assertNotNull(paperList, "试卷列表不应为空");

        if (!paperList.getRecords().isEmpty()) {
            var paper = paperList.getRecords().get(0);
            Long paperId = Long.parseLong(paper.getId().toString());

            // 获取试卷详情
            var paperDetail = testService.getPaperDetail(paperId);
            assertNotNull(paperDetail, "试卷详情不应为空");

            // 提交答案
            Map<Long, String> answers = new java.util.HashMap<>();
            // 模拟答案（实际使用时需要根据题目生成）
            if (paperDetail.getQuestions() != null) {
                for (var question : paperDetail.getQuestions()) {
                    answers.put(question.getId(), "A"); // 默认选择A
                }
            }

            // 提交测试
            var result = testService.submitTest(paperId, testUserId, answers);
            assertNotNull(result, "测试提交应该成功");

            completedTestId = result.getId();
            System.out.println("✓ 完成测试成功: testId=" + completedTestId);
        } else {
            System.out.println("⚠ 无可用试卷，跳过此步骤");
        }
    }

    @Test
    @Order(5)
    @DisplayName("5. 提交举报")
    void testSubmitReport() {
        assertNotNull(testUserId, "需要先完成用户登录");

        // 准备举报数据
        String fraudType = "刷单诈骗";
        String description = "测试举报：有人在群里发布刷单兼职信息，声称日赚百元";
        String contactInfo = "13800138000";

        // 提交举报
        Long reportId = reportService.submitReport(
                testUserId,
                fraudType,
                description,
                contactInfo,
                null, // 证据文件
                null  // 发生时间
        );

        // 验证举报结果
        assertNotNull(reportId, "举报提交应该成功");
        assertTrue(reportId > 0, "举报ID应该大于0");

        submittedReportId = reportId;
        System.out.println("✓ 提交举报成功: reportId=" + submittedReportId);
    }

    @Test
    @Order(6)
    @DisplayName("6. 验证完整流程")
    void testCompleteFlow() {
        assertNotNull(testUserId, "用户ID不应为空");
        assertNotNull(testToken, "Token不应为空");
        assertNotNull(submittedReportId, "举报ID不应为空");

        // 验证用户信息
        User user = userService.getUserById(testUserId);
        assertNotNull(user, "用户应该存在");
        assertEquals("STUDENT", user.getRole(), "用户角色应该正确");

        // 验证举报状态
        var report = reportService.getReportById(submittedReportId);
        assertNotNull(report, "举报应该存在");
        assertEquals(testUserId, Long.parseLong(report.getReporterId().toString()), "举报人应该一致");

        System.out.println("✓ 完整流程验证通过！");
        System.out.println("  - 用户ID: " + testUserId);
        System.out.println("  - 学习知识ID: " + learnedKnowledgeId);
        System.out.println("  - 测试ID: " + completedTestId);
        System.out.println("  - 举报ID: " + submittedReportId);
    }

    @Test
    @Order(99)
    @DisplayName("99. 清理测试数据")
    void testCleanup() {
        if (testUserId != null) {
            // 删除测试用户
            userService.deleteUser(testUserId);
            System.out.println("✓ 测试数据清理完成");
        }
    }
}
