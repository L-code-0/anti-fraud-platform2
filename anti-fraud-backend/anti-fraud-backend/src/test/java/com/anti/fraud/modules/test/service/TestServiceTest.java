package com.anti.fraud.modules.test.service;

import com.anti.fraud.modules.test.entity.UserAbility;
import com.anti.fraud.modules.test.mapper.UserAbilityMapper;
import com.anti.fraud.modules.test.service.impl.TestServiceImpl;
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
 * 考试服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("考试服务测试")
class TestServiceTest {

    @Mock
    private UserAbilityMapper userAbilityMapper;

    @InjectMocks
    private TestServiceImpl testService;

    private UserAbility testAbility;

    @BeforeEach
    void setUp() {
        testAbility = new UserAbility();
        testAbility.setId(1L);
        testAbility.setUserId(100L);
        testAbility.setOverallAbility(70);
        testAbility.setKnowledgeMastery(65);
        testAbility.setTestPerformance(75);
        testAbility.setAdaptiveLevel(3);
        testAbility.setLastTestTime(LocalDateTime.now().minusDays(1));
    }

    @Test
    @DisplayName("初始化用户能力水平成功")
    void initUserAbility_Success() {
        // Given
        when(userAbilityMapper.insert(any(UserAbility.class))).thenReturn(1);

        // When
        UserAbility result = testService.initUserAbility(100L);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.getUserId());
        assertEquals(50, result.getOverallAbility());
        assertEquals(50, result.getKnowledgeMastery());
        assertEquals(50, result.getTestPerformance());
        assertEquals(1, result.getAdaptiveLevel());
        assertNotNull(result.getLastTestTime());
        verify(userAbilityMapper, times(1)).insert(any(UserAbility.class));
    }

    @Test
    @DisplayName("获取用户能力水平 - 用户已存在")
    void getUserAbility_Exists() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        UserAbility result = testService.getUserAbility(100L);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.getUserId());
        assertEquals(70, result.getOverallAbility());
        assertEquals(3, result.getAdaptiveLevel());
    }

    @Test
    @DisplayName("获取用户能力水平 - 用户不存在，自动初始化")
    void getUserAbility_NotExists_AutoInit() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(null);
        when(userAbilityMapper.insert(any(UserAbility.class))).thenReturn(1);

        // When
        UserAbility result = testService.getUserAbility(200L);

        // Then
        assertNotNull(result);
        assertEquals(200L, result.getUserId());
        assertEquals(50, result.getOverallAbility());
        verify(userAbilityMapper, times(1)).insert(any(UserAbility.class));
    }

    @Test
    @DisplayName("自适应测试组卷成功")
    void adaptiveTest_Success() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        Map<String, Object> result = testService.adaptiveTest(100L, 5);

        // Then
        assertNotNull(result);
        assertEquals(100L, result.get("userId"));
        assertEquals(3, result.get("abilityLevel"));
        assertEquals(5, result.get("questionCount"));
        assertNotNull(result.get("questions"));
        assertNotNull(result.get("paperId"));
        assertTrue(((List<?>) result.get("questions")).size() == 5);
    }

    @Test
    @DisplayName("自适应测试组卷 - 不同题目数量")
    void adaptiveTest_DifferentQuestionCount() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        Map<String, Object> result = testService.adaptiveTest(100L, 10);

        // Then
        assertNotNull(result);
        assertEquals(10, result.get("questionCount"));
        assertTrue(((List<?>) result.get("questions")).size() == 10);
    }

    @Test
    @DisplayName("提交测试答案成功")
    void submitTest_Success() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(1);

        Map<String, Object> answers = new HashMap<>();
        answers.put("q1", "A");
        answers.put("q2", "B");
        answers.put("q3", "C");

        // When
        Map<String, Object> result = testService.submitTest(100L, 1000L, answers);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("score"));
        assertNotNull(result.get("pass"));
        assertNotNull(result.get("newAbility"));
        assertNotNull(result.get("testId"));
        
        int score = (Integer) result.get("score");
        assertTrue(score >= 50 && score <= 100);
        
        boolean pass = (Boolean) result.get("pass");
        assertEquals(score >= 60, pass);
    }

    @Test
    @DisplayName("提交测试答案 - 能力值边界测试")
    void submitTest_BoundaryConditions() {
        // Given
        testAbility.setOverallAbility(100);
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);
        when(userAbilityMapper.updateById(any(UserAbility.class))).thenReturn(1);

        Map<String, Object> answers = new HashMap<>();
        answers.put("q1", "A");

        // When
        Map<String, Object> result = testService.submitTest(100L, 1000L, answers);

        // Then
        assertNotNull(result);
        int newAbility = (Integer) result.get("newAbility");
        assertTrue(newAbility <= 100);
    }

    @Test
    @DisplayName("生成测试报告成功")
    void generateTestReport_Success() {
        // Given
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        Map<String, Object> result = testService.generateTestReport(100L, 1000L);

        // Then
        assertNotNull(result);
        assertEquals(1000L, result.get("testId"));
        assertEquals(100L, result.get("userId"));
        assertNotNull(result.get("abilityLevel"));
        assertNotNull(result.get("overallAbility"));
        assertNotNull(result.get("analysis"));
        assertNotNull(result.get("suggestions"));
        
        @SuppressWarnings("unchecked")
        Map<String, Object> analysis = (Map<String, Object>) result.get("analysis");
        assertNotNull(analysis.get("correctRate"));
        assertNotNull(analysis.get("averageTime"));
        assertNotNull(analysis.get("ranking"));
        assertNotNull(analysis.get("knowledgeMastery"));
        
        @SuppressWarnings("unchecked")
        List<String> suggestions = (List<String>) result.get("suggestions");
        assertFalse(suggestions.isEmpty());
    }

    @Test
    @DisplayName("分析用户学习薄弱点成功")
    void analyzeWeaknesses_Success() {
        // When
        Map<String, Object> result = testService.analyzeWeaknesses(100L);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("weaknesses"));
        assertNotNull(result.get("totalWeaknessCount"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> weaknesses = (List<Map<String, Object>>) result.get("weaknesses");
        assertFalse(weaknesses.isEmpty());
        
        Map<String, Object> weakness = weaknesses.get(0);
        assertNotNull(weakness.get("category"));
        assertNotNull(weakness.get("weaknessLevel"));
        assertNotNull(weakness.get("description"));
    }

    @Test
    @DisplayName("推荐个性化学习内容成功")
    void recommendLearningContent_Success() {
        // When
        Map<String, Object> result = testService.recommendLearningContent(100L);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("recommendations"));
        assertNotNull(result.get("totalCount"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> recommendations = (List<Map<String, Object>>) result.get("recommendations");
        assertFalse(recommendations.isEmpty());
        
        Map<String, Object> rec = recommendations.get(0);
        assertNotNull(rec.get("id"));
        assertNotNull(rec.get("title"));
        assertNotNull(rec.get("type"));
        assertNotNull(rec.get("priority"));
    }

    @Test
    @DisplayName("生成测试报告 - 低能力用户")
    void generateTestReport_LowAbilityUser() {
        // Given
        testAbility.setAdaptiveLevel(1);
        testAbility.setOverallAbility(20);
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        Map<String, Object> result = testService.generateTestReport(100L, 1000L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("abilityLevel"));
    }

    @Test
    @DisplayName("生成测试报告 - 高能力用户")
    void generateTestReport_HighAbilityUser() {
        // Given
        testAbility.setAdaptiveLevel(5);
        testAbility.setOverallAbility(95);
        when(userAbilityMapper.selectOne(any())).thenReturn(testAbility);

        // When
        Map<String, Object> result = testService.generateTestReport(100L, 1000L);

        // Then
        assertNotNull(result);
        assertEquals(5, result.get("abilityLevel"));
    }
}
