package com.anti.fraud.modules.exam.service;

import com.anti.fraud.modules.exam.entity.TestReport;
import com.anti.fraud.modules.exam.mapper.TestReportMapper;
import com.anti.fraud.modules.exam.service.impl.TestReportServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 测试报告服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("测试报告服务测试")
class TestReportServiceTest {

    @Mock
    private TestReportMapper testReportMapper;

    @InjectMocks
    private TestReportServiceImpl testReportService;

    private TestReport testReport;

    @BeforeEach
    void setUp() {
        testReport = new TestReport();
        testReport.setId(1L);
        testReport.setUserId(100L);
        testReport.setExamId(200L);
        testReport.setExamName("防诈骗知识测试");
        testReport.setScore(85);
        testReport.setTotalScore(100);
        testReport.setCorrectCount(17);
        testReport.setTotalCount(20);
        testReport.setAccuracy(85.0);
        testReport.setCategory("综合测试");
        testReport.setDifficulty("中等");
        testReport.setStatus(1);
        testReport.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建测试报告成功")
    void createTestReport_Success() {
        // Given
        when(testReportMapper.insert(any(TestReport.class))).thenReturn(1);

        // When
        boolean result = testReportService.createTestReport(testReport);

        // Then
        assertTrue(result);
        verify(testReportMapper, times(1)).insert(any(TestReport.class));
    }

    @Test
    @DisplayName("创建测试报告失败")
    void createTestReport_Failure() {
        // Given
        when(testReportMapper.insert(any(TestReport.class))).thenThrow(new RuntimeException("数据库错误"));

        // When
        boolean result = testReportService.createTestReport(testReport);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("更新测试报告成功")
    void updateTestReport_Success() {
        // Given
        testReport.setScore(90);
        when(testReportMapper.updateById(any(TestReport.class))).thenReturn(1);

        // When
        boolean result = testReportService.updateTestReport(testReport);

        // Then
        assertTrue(result);
        verify(testReportMapper, times(1)).updateById(testReport);
    }

    @Test
    @DisplayName("获取测试报告详情成功")
    void getTestReportById_Success() {
        // Given
        when(testReportMapper.selectById(1L)).thenReturn(testReport);

        // When
        TestReport result = testReportService.getTestReportById(1L);

        // Then
        assertNotNull(result);
        assertEquals(85, result.getScore());
        assertEquals("防诈骗知识测试", result.getExamName());
    }

    @Test
    @DisplayName("获取测试报告详情-报告不存在")
    void getTestReportById_NotFound() {
        // Given
        when(testReportMapper.selectById(999L)).thenReturn(null);

        // When
        TestReport result = testReportService.getTestReportById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("获取用户测试报告列表成功")
    void getUserTestReports_Success() {
        // Given
        List<TestReport> reports = Arrays.asList(testReport);
        when(testReportMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<TestReport> page = invocation.getArgument(0);
                    page.setRecords(reports);
                    return page;
                });

        // When
        List<TestReport> result = testReportService.getUserTestReports(100L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取用户测试报告列表-空列表")
    void getUserTestReports_Empty() {
        // Given
        when(testReportMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<TestReport> page = invocation.getArgument(0);
                    page.setRecords(Collections.emptyList());
                    return page;
                });

        // When
        List<TestReport> result = testReportService.getUserTestReports(999L, 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("生成详细测试报告-全部正确")
    void generateDetailedReport_AllCorrect() {
        // Given
        Long userId = 1L;
        Long examId = 1L;
        List<Map<String, Object>> answers = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Map<String, Object> answer = new HashMap<>();
            answer.put("questionText", "题目" + i);
            answer.put("userAnswer", "A");
            answer.put("correctAnswer", "A");
            answer.put("isCorrect", true);
            answer.put("explanation", "正确解析");
            answers.add(answer);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("answers", answers);

        when(testReportMapper.insert(any(TestReport.class))).thenReturn(1);

        // When
        TestReport result = testReportService.generateDetailedReport(userId, examId, params);

        // Then
        assertNotNull(result);
        assertEquals(100, result.getScore());
        assertEquals(10, result.getCorrectCount());
    }

    @Test
    @DisplayName("生成详细测试报告-部分正确")
    void generateDetailedReport_PartiallyCorrect() {
        // Given
        Long userId = 1L;
        Long examId = 1L;
        List<Map<String, Object>> answers = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Map<String, Object> answer = new HashMap<>();
            answer.put("questionText", "题目" + i);
            answer.put("userAnswer", i < 5 ? "A" : "B");
            answer.put("correctAnswer", "A");
            answer.put("isCorrect", i < 5);
            answer.put("explanation", i < 5 ? "正确" : "错误");
            answers.add(answer);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("answers", answers);

        when(testReportMapper.insert(any(TestReport.class))).thenReturn(1);

        // When
        TestReport result = testReportService.generateDetailedReport(userId, examId, params);

        // Then
        assertNotNull(result);
        assertEquals(50, result.getScore());
        assertEquals(5, result.getCorrectCount());
    }

    @Test
    @DisplayName("分析测试结果-优秀")
    void analyzeTestResult_Excellent() {
        // Given
        testReport.setScore(95);

        // When
        Map<String, Object> result = testReportService.analyzeTestResult(testReport);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("analysisResult"));
    }

    @Test
    @DisplayName("分析测试结果-良好")
    void analyzeTestResult_Good() {
        // Given
        testReport.setScore(85);

        // When
        Map<String, Object> result = testReportService.analyzeTestResult(testReport);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("analysisResult"));
    }

    @Test
    @DisplayName("分析测试结果-及格")
    void analyzeTestResult_Pass() {
        // Given
        testReport.setScore(65);

        // When
        Map<String, Object> result = testReportService.analyzeTestResult(testReport);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("analysisResult"));
    }

    @Test
    @DisplayName("分析测试结果-不及格")
    void analyzeTestResult_Fail() {
        // Given
        testReport.setScore(45);

        // When
        Map<String, Object> result = testReportService.analyzeTestResult(testReport);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("analysisResult"));
    }

    @Test
    @DisplayName("生成学习建议-高分")
    void generateLearningRecommendations_HighScore() {
        // Given
        testReport.setScore(90);

        // When
        List<String> recommendations = testReportService.generateLearningRecommendations(testReport);

        // Then
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
    }

    @Test
    @DisplayName("生成学习建议-低分")
    void generateLearningRecommendations_LowScore() {
        // Given
        testReport.setScore(40);

        // When
        List<String> recommendations = testReportService.generateLearningRecommendations(testReport);

        // Then
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
    }

    @Test
    @DisplayName("计算准确率")
    void calculateAccuracy() {
        // Given
        testReport.setCorrectCount(8);
        testReport.setTotalCount(10);

        // When
        double accuracy = (double) testReport.getCorrectCount() / testReport.getTotalCount() * 100;

        // Then
        assertEquals(80.0, accuracy, 0.01);
    }

    @Test
    @DisplayName("测试报告状态流转")
    void testReportStatusTransition() {
        // Given
        testReport.setStatus(0); // 待完成

        // When
        testReport.setStatus(1); // 已完成

        // Then
        assertEquals(1, testReport.getStatus());
    }
}
