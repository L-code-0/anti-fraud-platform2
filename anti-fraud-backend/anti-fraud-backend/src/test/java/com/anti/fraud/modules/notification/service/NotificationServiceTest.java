package com.anti.fraud.modules.notification.service;

import com.anti.fraud.modules.notification.entity.Notification;
import com.anti.fraud.modules.notification.mapper.NotificationMapper;
import com.anti.fraud.modules.notification.service.impl.NotificationServiceImpl;
import com.anti.fraud.modules.sms.service.SmsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 通知服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("通知服务测试")
class NotificationServiceTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private SmsService smsService;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testNotification = new Notification();
        testNotification.setId(1L);
        testNotification.setUserId(100L);
        testNotification.setUsername("testuser");
        testNotification.setType(1);
        testNotification.setTitle("系统通知");
        testNotification.setContent("这是一条测试通知");
        testNotification.setStatus(0); // 未读
        testNotification.setPriority(1);
        testNotification.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("发送通知成功")
    void sendNotification_Success() {
        // Given
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        Notification newNotification = new Notification();
        newNotification.setUserId(100L);
        newNotification.setUsername("testuser");
        newNotification.setType(1);
        newNotification.setTitle("新通知");
        newNotification.setContent("通知内容");

        // When
        boolean result = notificationService.sendNotification(newNotification);

        // Then
        assertTrue(result);
        assertNotNull(newNotification.getCreateTime());
        verify(notificationMapper, times(1)).insert(any(Notification.class));
    }

    @Test
    @DisplayName("发送通知失败")
    void sendNotification_Failure() {
        // Given
        when(notificationMapper.insert(any(Notification.class))).thenReturn(0);

        Notification newNotification = new Notification();
        newNotification.setUserId(100L);
        newNotification.setTitle("新通知");

        // When
        boolean result = notificationService.sendNotification(newNotification);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("批量发送通知成功")
    void batchSendNotifications_Success() {
        // Given
        List<Notification> notifications = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Notification notification = new Notification();
            notification.setUserId(100L + i);
            notification.setTitle("通知" + i);
            notification.setType(1);
            notifications.add(notification);
        }
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        // When
        List<Notification> result = notificationService.batchSendNotifications(notifications);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(notificationMapper, times(3)).insert(any(Notification.class));
    }

    @Test
    @DisplayName("发送短信通知成功")
    void sendSmsNotification_Success() {
        // Given
        when(smsService.send(anyString(), anyString())).thenReturn(true);

        // When
        boolean result = notificationService.sendSmsNotification(100L, "testuser", "测试短信内容");

        // Then
        assertTrue(result);
        verify(smsService, times(1)).send(anyString(), anyString());
    }

    @Test
    @DisplayName("发送短信通知失败")
    void sendSmsNotification_Failure() {
        // Given
        when(smsService.send(anyString(), anyString())).thenReturn(false);

        // When
        boolean result = notificationService.sendSmsNotification(100L, "testuser", "测试短信内容");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("发送邮件通知成功")
    void sendEmailNotification_Success() {
        // Given
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        // When
        boolean result = notificationService.sendEmailNotification(
                100L, "testuser", "test@example.com", "测试邮件", "邮件内容");

        // Then
        assertTrue(result);
        verify(notificationMapper, times(1)).insert(any(Notification.class));
    }

    @Test
    @DisplayName("更新通知状态成功")
    void updateNotificationStatus_Success() {
        // Given
        when(notificationMapper.updateById(any(Notification.class))).thenReturn(true);

        // When
        boolean result = notificationService.updateNotificationStatus(1L, 1);

        // Then
        assertTrue(result);
        verify(notificationMapper, times(1)).updateById(any(Notification.class));
    }

    @Test
    @DisplayName("标记通知为已读成功")
    void markAsRead_Success() {
        // Given
        when(notificationMapper.selectById(1L)).thenReturn(testNotification);
        when(notificationMapper.updateById(any(Notification.class))).thenReturn(true);

        // When
        boolean result = notificationService.markAsRead(1L);

        // Then
        assertTrue(result);
        assertEquals(1, testNotification.getStatus());
    }

    @Test
    @DisplayName("标记通知为已读 - 通知不存在")
    void markAsRead_NotFound() {
        // Given
        when(notificationMapper.selectById(999L)).thenReturn(null);

        // When
        boolean result = notificationService.markAsRead(999L);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("批量标记通知为已读成功")
    void batchMarkAsRead_Success() {
        // Given
        List<Long> ids = new ArrayList<>();
        ids.add(1L);
        ids.add(2L);
        ids.add(3L);

        Notification notification1 = new Notification();
        notification1.setId(1L);
        notification1.setStatus(0);

        when(notificationMapper.selectById(1L)).thenReturn(notification1);
        when(notificationMapper.selectById(2L)).thenReturn(new Notification());
        when(notificationMapper.selectById(3L)).thenReturn(new Notification());
        when(notificationMapper.updateById(any(Notification.class))).thenReturn(true);

        // When
        boolean result = notificationService.batchMarkAsRead(ids);

        // Then
        assertTrue(result);
        assertEquals(1, notification1.getStatus());
    }

    @Test
    @DisplayName("获取通知详情成功")
    void getNotificationById_Success() {
        // Given
        when(notificationMapper.selectById(1L)).thenReturn(testNotification);

        // When
        Notification result = notificationService.getNotificationById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("系统通知", result.getTitle());
    }

    @Test
    @DisplayName("获取通知详情 - 不存在")
    void getNotificationById_NotFound() {
        // Given
        when(notificationMapper.selectById(999L)).thenReturn(null);

        // When
        Notification result = notificationService.getNotificationById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("根据用户ID查询通知成功")
    void getNotificationsByUserId_Success() {
        // Given
        List<Notification> notifications = new ArrayList<>();
        notifications.add(testNotification);
        when(notificationMapper.selectByUserId(eq(100L), anyInt(), anyInt())).thenReturn(notifications);
        when(notificationMapper.countByUserId(100L)).thenReturn(1);

        // When
        Map<String, Object> result = notificationService.getNotificationsByUserId(100L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("total"));
        assertNotNull(result.get("list"));
    }

    @Test
    @DisplayName("根据用户ID查询通知 - 空结果")
    void getNotificationsByUserId_Empty() {
        // Given
        when(notificationMapper.selectByUserId(any(), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(notificationMapper.countByUserId(anyLong())).thenReturn(0);

        // When
        Map<String, Object> result = notificationService.getNotificationsByUserId(100L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(0, result.get("total"));
    }

    @Test
    @DisplayName("获取未读通知数量成功")
    void getUnreadCountByUserId_Success() {
        // Given
        when(notificationMapper.countUnreadByUserId(100L)).thenReturn(5);

        // When
        Integer result = notificationService.getUnreadCountByUserId(100L);

        // Then
        assertEquals(5, result);
    }

    @Test
    @DisplayName("根据类型查询通知成功")
    void getNotificationsByType_Success() {
        // Given
        List<Notification> notifications = new ArrayList<>();
        notifications.add(testNotification);
        when(notificationMapper.selectByType(eq(1), anyInt(), anyInt())).thenReturn(notifications);
        when(notificationMapper.countByType(1)).thenReturn(1);

        // When
        Map<String, Object> result = notificationService.getNotificationsByType(1, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("total"));
    }

    @Test
    @DisplayName("通知优先级测试")
    void notificationPriority_Test() {
        // Given
        Notification highPriority = new Notification();
        highPriority.setId(2L);
        highPriority.setPriority(3); // 高优先级

        Notification lowPriority = new Notification();
        lowPriority.setId(3L);
        lowPriority.setPriority(1); // 低优先级

        when(notificationMapper.selectById(2L)).thenReturn(highPriority);
        when(notificationMapper.selectById(3L)).thenReturn(lowPriority);
        when(notificationMapper.updateById(any(Notification.class))).thenReturn(true);

        // When
        notificationService.markAsRead(2L);
        notificationService.markAsRead(3L);

        // Then
        assertEquals(3, highPriority.getPriority());
        assertEquals(1, lowPriority.getPriority());
    }

    @Test
    @DisplayName("通知类型测试")
    void notificationType_Test() {
        // Given
        Notification systemNotification = new Notification();
        systemNotification.setId(4L);
        systemNotification.setType(1); // 系统通知

        Notification activityNotification = new Notification();
        activityNotification.setId(5L);
        activityNotification.setType(2); // 活动通知

        Notification alertNotification = new Notification();
        alertNotification.setId(6L);
        alertNotification.setType(3); // 预警通知

        when(notificationMapper.selectById(4L)).thenReturn(systemNotification);
        when(notificationMapper.selectById(5L)).thenReturn(activityNotification);
        when(notificationMapper.selectById(6L)).thenReturn(alertNotification);

        // When
        Notification result1 = notificationService.getNotificationById(4L);
        Notification result2 = notificationService.getNotificationById(5L);
        Notification result3 = notificationService.getNotificationById(6L);

        // Then
        assertEquals(1, result1.getType());
        assertEquals(2, result2.getType());
        assertEquals(3, result3.getType());
    }
}
