package com.anti.fraud.modules.exam.service;

import com.anti.fraud.modules.exam.entity.UserAbility;
import com.anti.fraud.modules.exam.mapper.UserAbilityMapper;
import com.anti.fraud.modules.exam.service.impl.AdaptiveTestServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 自适应测试服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("自适应测试服务测试")
class AdaptiveTestServiceTest {

    @Mock
    private UserAbilityMapper userAbilityMapper;

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private AdaptiveTestServiceImpl adaptiveTestService;

    private UserAbility testAbility;

    @BeforeEach
    void setUp() {
        testAbility = new UserAbility();
        testAbility.setId(1L);
        testAbility.setUserId(100L);
        testAbility.setOverallLevel(3);
        testAbility.setTotalScore(750);
        testAbility.setTestCount(10);
        testAbility.setAverageScore(75.0);
        testAbility.setTelecomLevel(4);
        testAbility.setOnlineLevel(3);
        testAbility.setFinancialLevel(2);
        testAbility.setGeneralLevel(3);
        testAbility.setLastTestTime(LocalDateTime.now().minusDays(1));
    }

    @Test
    @DisplayName("获取用户能力评估 - 用户已存在")
    void getUserAbility_Exists() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        UserAbility result = adaptiveTestService.getUserAbility(100L);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.getUserId());
        assertEquals(3, result.getOverallLevel());
    }

    @Test
    @DisplayName("获取用户能力评估 - 用户不存在，自动初始化")
    void getUserAbility_NotExists_AutoInit() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(null);
        when(userAbilityMapper.insert(any(UserAbility.class))).thenReturn(1);

        // When
        UserAbility result = adaptiveTestService.getUserAbility(200L);

        // Then
        assertNotNull(result);
        assertEquals(200L, result.getUserId());
        assertEquals(1, result.getOverallLevel()); // 初始级别
        verify(userAbilityMapper, times(1)).insert(any(UserAbility.class));
    }

    @Test
    @DisplayName("获取用户能力评估 - 数据库异常时返回初始值")
    void getUserAbility_Exception() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenThrow(new RuntimeException("DB error"));
        when(userAbilityMapper.insert(any(UserAbility.class))).thenReturn(1);

        // When
        UserAbility result = adaptiveTestService.getUserAbility(300L);

        // Then
        assertNotNull(result);
        assertEquals(300L, result.getUserId());
    }

    @Test
    @DisplayName("更新用户能力评估成功")
    void updateUserAbility_Success() {
        // Given
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        testAbility.setOverallLevel(4);

        // When
        boolean result = adaptiveTestService.updateUserAbility(testAbility);

        // Then
        assertTrue(result);
        verify(userAbilityMapper, times(1)).updateById(any(UserAbility.class));
    }

    @Test
    @DisplayName("更新用户能力评估失败")
    void updateUserAbility_Failure() {
        // Given
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(false);

        // When
        boolean result = adaptiveTestService.updateUserAbility(testAbility);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("评估用户能力 - 电信诈骗类别")
    void evaluateUserAbility_TelecomFraud() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 90);
        testResult.put("category", "电信诈骗");
        testResult.put("correctCount", 9);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertNotNull(result);
        assertEquals(4, result.getTelecomLevel());
    }

    @Test
    @DisplayName("评估用户能力 - 网络诈骗类别")
    void evaluateUserAbility_OnlineFraud() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 80);
        testResult.put("category", "网络诈骗");
        testResult.put("correctCount", 8);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertNotNull(result);
        assertEquals(4, result.getOnlineLevel());
    }

    @Test
    @DisplayName("评估用户能力 - 金融诈骗类别")
    void evaluateUserAbility_FinancialFraud() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 60);
        testResult.put("category", "金融诈骗");
        testResult.put("correctCount", 6);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertNotNull(result);
        assertEquals(3, result.getFinancialLevel());
    }

    @Test
    @DisplayName("评估用户能力 - 通用类别")
    void evaluateUserAbility_General() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 95);
        testResult.put("category", "其他诈骗");
        testResult.put("correctCount", 10);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertNotNull(result);
        assertEquals(5, result.getGeneralLevel());
    }

    @Test
    @DisplayName("评估用户能力 - 异常处理")
    void evaluateUserAbility_Exception() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenThrow(new RuntimeException("DB error"));
        when(userAbilityMapper.insert(any(UserAbility.class))).thenReturn(1);

        Map<String, Object> testResult = new HashMap<>();

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("能力等级计算 - 优秀")
    void abilityLevelCalculation_Excellent() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 100);
        testResult.put("category", "电信诈骗");
        testResult.put("correctCount", 10);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertEquals(5, result.getOverallLevel());
    }

    @Test
    @DisplayName("能力等级计算 - 良好")
    void abilityLevelCalculation_Good() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 85);
        testResult.put("category", "电信诈骗");
        testResult.put("correctCount", 9);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertEquals(4, result.getOverallLevel());
    }

    @Test
    @DisplayName("能力等级计算 - 中等")
    void abilityLevelCalculation_Average() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 70);
        testResult.put("category", "电信诈骗");
        testResult.put("correctCount", 7);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertEquals(3, result.getOverallLevel());
    }

    @Test
    @DisplayName("能力等级计算 - 及格")
    void abilityLevelCalculation_Pass() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 60);
        testResult.put("category", "电信诈骗");
        testResult.put("correctCount", 6);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertEquals(2, result.getOverallLevel());
    }

    @Test
    @DisplayName("能力等级计算 - 不及格")
    void abilityLevelCalculation_Fail() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(true);

        Map<String, Object> testResult = new HashMap<>();
        testResult.put("score", 50);
        testResult.put("category", "电信诈骗");
        testResult.put("correctCount", 5);
        testResult.put("totalCount", 10);

        // When
        UserAbility result = adaptiveTestService.evaluateUserAbility(100L, testResult);

        // Then
        assertEquals(2, result.getOverallLevel());
    }
}
