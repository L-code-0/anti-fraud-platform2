package com.anti.fraud.modules.alert.service;

import com.anti.fraud.modules.alert.entity.RiskAlert;
import com.anti.fraud.modules.alert.mapper.RiskAlertMapper;
import com.anti.fraud.modules.alert.service.impl.RiskAlertServiceImpl;
import com.anti.fraud.modules.websocket.handler.ProtobufMessageHandler;
import com.anti.fraud.modules.websocket.service.WebSocketMessageStoreService;
import com.anti.fraud.proto.WebSocketMessage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 风险预警服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("风险预警服务测试")
class RiskAlertServiceTest {

    @Mock
    private RiskAlertMapper riskAlertMapper;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private ProtobufMessageHandler protobufMessageHandler;

    @Mock
    private WebSocketMessageStoreService webSocketMessageStoreService;

    @InjectMocks
    private RiskAlertServiceImpl riskAlertService;

    private RiskAlert testAlert;

    @BeforeEach
    void setUp() {
        testAlert = new RiskAlert();
        testAlert.setId(1L);
        testAlert.setAlertId("test-alert-uuid");
        testAlert.setUserId(100L);
        testAlert.setUsername("testUser");
        testAlert.setAlertType(1);
        testAlert.setRiskLevel(2);
        testAlert.setAlertTitle("测试风险预警");
        testAlert.setAlertContent("检测到异常登录行为");
        testAlert.setAlertDetails("{\"ip\":\"192.168.1.1\",\"device\":\"mobile\"}");
        testAlert.setNotificationMethod(1);
        testAlert.setStatus(2);
        testAlert.setCreateTime(LocalDateTime.now());
        testAlert.setUpdateTime(LocalDateTime.now());
        testAlert.setDeleted(0);
    }

    @Test
    @DisplayName("创建风险预警成功")
    void createRiskAlert_Success() {
        // Given
        when(riskAlertMapper.insert(any(RiskAlert.class))).thenReturn(1);

        // When
        String alertId = riskAlertService.createRiskAlert(testAlert);

        // Then
        assertNotNull(alertId);
        assertEquals(2, testAlert.getStatus()); // 处理中
        assertEquals(0, testAlert.getDeleted());
        assertNotNull(testAlert.getCreateTime());
        assertNotNull(testAlert.getUpdateTime());
        verify(riskAlertMapper, times(1)).insert(any(RiskAlert.class));
    }

    @Test
    @DisplayName("创建风险预警失败时抛出异常")
    void createRiskAlert_ThrowsException() {
        // Given
        when(riskAlertMapper.insert(any(RiskAlert.class))).thenReturn(0);

        // When & Then
        assertThrows(RuntimeException.class, () -> riskAlertService.createRiskAlert(testAlert));
    }

    @Test
    @DisplayName("更新风险预警成功")
    void updateRiskAlert_Success() {
        // Given
        testAlert.setAlertTitle("更新后的预警标题");
        when(riskAlertMapper.updateById(any(RiskAlert.class))).thenReturn(1);

        // When
        boolean result = riskAlertService.updateRiskAlert(testAlert);

        // Then
        assertTrue(result);
        assertNotNull(testAlert.getUpdateTime());
        verify(riskAlertMapper, times(1)).updateById(any(RiskAlert.class));
    }

    @Test
    @DisplayName("更新风险预警失败")
    void updateRiskAlert_Failure() {
        // Given
        when(riskAlertMapper.updateById(any(RiskAlert.class))).thenThrow(new RuntimeException("更新失败"));

        // When
        boolean result = riskAlertService.updateRiskAlert(testAlert);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("删除风险预警成功")
    void deleteRiskAlert_Success() {
        // Given
        String alertId = "test-alert-uuid";
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(testAlert);
        when(riskAlertMapper.updateById(any(RiskAlert.class))).thenReturn(1);

        // When
        boolean result = riskAlertService.deleteRiskAlert(alertId);

        // Then
        assertTrue(result);
        assertEquals(1, testAlert.getDeleted()); // 逻辑删除
        verify(riskAlertMapper, times(1)).updateById(any(RiskAlert.class));
    }

    @Test
    @DisplayName("删除不存在的预警返回false")
    void deleteRiskAlert_NotFound() {
        // Given
        String alertId = "non-existent-id";
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(null);

        // When
        boolean result = riskAlertService.deleteRiskAlert(alertId);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("根据alertId获取预警详情")
    void getRiskAlertByAlertId_Success() {
        // Given
        String alertId = "test-alert-uuid";
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(testAlert);

        // When
        RiskAlert result = riskAlertService.getRiskAlertByAlertId(alertId);

        // Then
        assertNotNull(result);
        assertEquals(alertId, result.getAlertId());
        assertEquals("测试风险预警", result.getAlertTitle());
    }

    @Test
    @DisplayName("获取不存在的预警详情返回null")
    void getRiskAlertByAlertId_NotFound() {
        // Given
        String alertId = "non-existent-id";
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(null);

        // When
        RiskAlert result = riskAlertService.getRiskAlertByAlertId(alertId);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("分页查询预警列表成功")
    void getRiskAlertList_Success() {
        // Given
        List<RiskAlert> mockList = Arrays.asList(testAlert);
        when(riskAlertMapper.selectByUserId(anyLong(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(mockList);
        when(riskAlertMapper.countByAlertType(anyLong(), anyInt(), anyInt())).thenReturn(1);

        // When
        Map<String, Object> result = riskAlertService.getRiskAlertList(100L, 1, 2, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, ((List<?>) result.get("list")).size());
        assertEquals(1, result.get("total"));
    }

    @Test
    @DisplayName("分页查询预警列表为空")
    void getRiskAlertList_Empty() {
        // Given
        when(riskAlertMapper.selectByUserId(anyLong(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(new ArrayList<>());
        when(riskAlertMapper.countByAlertType(anyLong(), anyInt(), anyInt())).thenReturn(0);

        // When
        Map<String, Object> result = riskAlertService.getRiskAlertList(100L, 1, 2, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(0, ((List<?>) result.get("list")).size());
        assertEquals(0, result.get("total"));
    }

    @Test
    @DisplayName("根据时间范围查询预警列表")
    void getRiskAlertListByTimeRange_Success() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        LocalDateTime endTime = LocalDateTime.now();
        List<RiskAlert> mockList = Arrays.asList(testAlert);
        when(riskAlertMapper.selectByTimeRange(any(), any(), anyLong(), anyInt(), anyInt()))
                .thenReturn(mockList);

        // When
        List<RiskAlert> result = riskAlertService.getRiskAlertListByTimeRange(
                startTime, endTime, 100L, 1, 2);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("根据时间范围查询预警列表异常时返回空列表")
    void getRiskAlertListByTimeRange_Exception() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        LocalDateTime endTime = LocalDateTime.now();
        when(riskAlertMapper.selectByTimeRange(any(), any(), anyLong(), anyInt(), anyInt()))
                .thenThrow(new RuntimeException("查询失败"));

        // When
        List<RiskAlert> result = riskAlertService.getRiskAlertListByTimeRange(
                startTime, endTime, 100L, 1, 2);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("发送WebSocket预警成功")
    void sendWebSocketAlert_Success() {
        // Given
        String alertId = "test-alert-uuid";
        testAlert.setNotificationMethod(1);
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(testAlert);
        when(protobufMessageHandler.buildAlertMessage(
                anyString(), anyString(), anyInt(), anyInt(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(WebSocketMessage.newBuilder().build());
        when(webSocketMessageStoreService.saveMessage(any())).thenReturn(true);

        // When
        boolean result = riskAlertService.sendWebSocketAlert(alertId);

        // Then
        assertTrue(result);
        verify(protobufMessageHandler, times(1)).buildAlertMessage(
                anyString(), anyString(), anyInt(), anyInt(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("发送预警时预警不存在抛出异常")
    void sendAlert_AlertNotFound() {
        // Given
        String alertId = "non-existent-id";
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(null);

        // When & Then
        assertThrows(RuntimeException.class, () -> riskAlertService.sendAlert(alertId));
    }

    @Test
    @DisplayName("创建并发送预警成功")
    void createAndSendAlert_Success() {
        // Given
        when(riskAlertMapper.insert(any(RiskAlert.class))).thenReturn(1);

        // When
        String alertId = riskAlertService.createAndSendAlert(
                100L, "testUser", 1, 2, "测试标题", "测试内容",
                "{}", 1, "13800138000", "test@example.com");

        // Then
        assertNotNull(alertId);
        verify(riskAlertMapper, times(1)).insert(any(RiskAlert.class));
    }

    @Test
    @DisplayName("批量创建预警成功")
    void batchCreateAlerts_Success() {
        // Given
        List<RiskAlert> alerts = Arrays.asList(testAlert);
        when(riskAlertMapper.insert(any(RiskAlert.class))).thenReturn(1);

        // When
        int result = riskAlertService.batchCreateAlerts(alerts);

        // Then
        assertEquals(1, result);
        verify(riskAlertMapper, times(1)).insert(any(RiskAlert.class));
    }

    @Test
    @DisplayName("更新预警状态成功")
    void updateAlertStatus_Success() {
        // Given
        String alertId = "test-alert-uuid";
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(testAlert);
        when(riskAlertMapper.updateStatus(anyLong(), anyInt())).thenReturn(1);

        // When
        boolean result = riskAlertService.updateAlertStatus(alertId, 1);

        // Then
        assertTrue(result);
        verify(riskAlertMapper, times(1)).updateStatus(anyLong(), anyInt());
    }

    @Test
    @DisplayName("发送短信预警成功")
    void sendSmsAlert_Success() {
        // Given
        String alertId = "test-alert-uuid";
        testAlert.setNotificationMethod(2);
        testAlert.setPhoneNumber("13800138000");
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(testAlert);
        when(riskAlertMapper.updateSmsStatus(anyLong(), anyInt())).thenReturn(1);

        // When
        boolean result = riskAlertService.sendSmsAlert(alertId);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("发送邮件预警成功")
    void sendEmailAlert_Success() {
        // Given
        String alertId = "test-alert-uuid";
        testAlert.setNotificationMethod(3);
        testAlert.setEmail("test@example.com");
        when(riskAlertMapper.selectByAlertId(alertId)).thenReturn(testAlert);
        when(riskAlertMapper.updateEmailStatus(anyLong(), anyInt())).thenReturn(1);

        // When
        boolean result = riskAlertService.sendEmailAlert(alertId);

        // Then
        assertTrue(result);
    }
}
