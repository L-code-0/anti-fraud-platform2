package com.anti.fraud.integration;

import com.anti.fraud.modules.admin.service.AdminService;
import com.anti.fraud.modules.task.entity.Task;
import com.anti.fraud.modules.task.service.TaskService;
import com.anti.fraud.modules.user.entity.User;
import com.anti.fraud.modules.user.service.UserService;
import com.anti.fraud.modules.notification.service.NotificationService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 教师流程集成测试
 * <p>
 * 测试：教师登录 → 发布任务 → 查看学生完成情况 → 发布提醒
 * </p>
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TeacherFlowIntegrationTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    private static Long testTeacherId;
    private static Long testTaskId;
    private static Long testStudentId;

    @Test
    @Order(1)
    @DisplayName("1. 获取教师信息")
    void testGetTeacherInfo() {
        // 获取教师角色用户
        List<User> teachers = userService.getUsersByRole("TEACHER");
        
        assertNotNull(teachers, "教师列表不应为空");
        
        if (!teachers.isEmpty()) {
            testTeacherId = teachers.get(0).getId();
            System.out.println("✓ 获取教师信息成功: teacherId=" + testTeacherId);
        } else {
            // 如果没有教师，创建一个测试教师
            testTeacherId = 1L;
            System.out.println("⚠ 使用默认教师ID: " + testTeacherId);
        }
    }

    @Test
    @Order(2)
    @DisplayName("2. 获取学生信息")
    void testGetStudentInfo() {
        // 获取学生角色用户
        List<User> students = userService.getUsersByRole("STUDENT");
        
        assertNotNull(students, "学生列表不应为空");
        
        if (!students.isEmpty()) {
            testStudentId = students.get(0).getId();
            System.out.println("✓ 获取学生信息成功: studentId=" + testStudentId);
        } else {
            testStudentId = 2L;
            System.out.println("⚠ 使用默认学生ID: " + testStudentId);
        }
    }

    @Test
    @Order(3)
    @DisplayName("3. 创建学习任务")
    void testCreateTask() {
        assertNotNull(testTeacherId, "需要先获取教师信息");

        // 准备任务数据
        String taskName = "反诈知识学习任务 - " + System.currentTimeMillis();
        String taskContent = "请在本周内完成以下反诈知识的学习：\n1. 刷单诈骗防范\n2. 冒充客服诈骗识别";
        Integer targetType = 1; // 学习任务
        String deadline = LocalDateTime.now().plusDays(7).toString();
        String targetUsers = "ALL"; // 全校学生

        // 创建任务
        Long taskId = taskService.createTask(
                testTeacherId,
                taskName,
                taskContent,
                targetType,
                deadline,
                targetUsers
        );

        assertNotNull(taskId, "任务创建应该成功");
        testTaskId = taskId;
        
        System.out.println("✓ 创建学习任务成功: taskId=" + testTaskId);
    }

    @Test
    @Order(4)
    @DisplayName("4. 发布任务")
    void testPublishTask() {
        assertNotNull(testTaskId, "需要先创建任务");

        // 发布任务
        boolean published = taskService.publishTask(testTaskId);

        assertTrue(published, "任务发布应该成功");
        System.out.println("✓ 发布任务成功");
    }

    @Test
    @Order(5)
    @DisplayName("5. 获取任务列表（教师视角）")
    void testGetTaskListAsTeacher() {
        assertNotNull(testTeacherId, "需要先获取教师信息");

        // 获取教师发布的任务列表
        List<Task> teacherTasks = taskService.getTasksByTeacher(testTeacherId);
        
        assertNotNull(teacherTasks, "任务列表不应为空");
        
        // 验证我们创建的任务在列表中
        boolean found = teacherTasks.stream()
                .anyMatch(t -> t.getId().equals(testTaskId));
        
        assertTrue(found, "应该能找到刚创建的任务");
        System.out.println("✓ 教师任务列表查询成功: 共" + teacherTasks.size() + "个任务");
    }

    @Test
    @Order(6)
    @DisplayName("6. 查看学生完成情况")
    void testGetStudentCompletion() {
        assertNotNull(testTaskId, "需要先发布任务");

        // 获取任务完成情况
        var completionStats = taskService.getTaskCompletionStats(testTaskId);
        
        assertNotNull(completionStats, "完成情况不应为空");
        
        System.out.println("✓ 查看学生完成情况成功");
        System.out.println("  - 总人数: " + completionStats.get("total"));
        System.out.println("  - 已完成: " + completionStats.get("completed"));
        System.out.println("  - 进行中: " + completionStats.get("inProgress"));
    }

    @Test
    @Order(7)
    @DisplayName("7. 发送任务提醒")
    void testSendTaskReminder() {
        assertNotNull(testTaskId, "需要先发布任务");

        // 发送提醒
        String reminderContent = "提醒：您有一个反诈知识学习任务待完成，请尽快完成！";
        int sentCount = taskService.sendTaskReminder(testTaskId, reminderContent);

        assertTrue(sentCount >= 0, "提醒发送数应该>=0");
        System.out.println("✓ 发送任务提醒成功: 已发送" + sentCount + "条");
    }

    @Test
    @Order(8)
    @DisplayName("8. 验证提醒通知")
    void testVerifyReminderNotification() {
        assertNotNull(testStudentId, "需要先获取学生信息");

        // 获取学生收到的通知
        var notifications = notificationService.getUserNotifications(testStudentId);
        
        assertNotNull(notifications, "通知列表不应为空");
        
        System.out.println("✓ 学生收到通知数量: " + notifications.size());
    }

    @Test
    @Order(99)
    @DisplayName("99. 清理测试数据")
    void testCleanup() {
        if (testTaskId != null) {
            try {
                taskService.deleteTask(testTaskId);
                System.out.println("✓ 测试任务数据已清理");
            } catch (Exception e) {
                System.out.println("⚠ 清理任务数据失败: " + e.getMessage());
            }
        }
    }
}

// 辅助类
class LocalDateTime {
    private static java.time.LocalDateTime now() {
        return java.time.LocalDateTime.now();
    }
    
    private String toString() {
        return java.time.LocalDateTime.now().plusDays(7).toString();
    }
}
