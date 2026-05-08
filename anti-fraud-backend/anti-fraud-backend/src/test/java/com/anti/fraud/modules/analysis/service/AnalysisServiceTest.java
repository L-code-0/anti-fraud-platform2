package com.anti.fraud.modules.analysis.service;

import com.anti.fraud.modules.analysis.entity.LearningWeakness;
import com.anti.fraud.modules.analysis.mapper.LearningWeaknessMapper;
import com.anti.fraud.modules.analysis.service.impl.AnalysisServiceImpl;
import com.anti.fraud.modules.analysis.vo.*;
import com.anti.fraud.modules.test.entity.TestRecord;
import com.anti.fraud.modules.test.mapper.TestRecordMapper;
import com.anti.fraud.modules.simulation.entity.SimulationRecord;
import com.anti.fraud.modules.simulation.mapper.SimulationRecordMapper;
import com.anti.fraud.modules.knowledge.entity.KnowledgeContent;
import com.anti.fraud.modules.knowledge.mapper.KnowledgeContentMapper;
import com.anti.fraud.modules.user.entity.User;
import com.anti.fraud.modules.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
 * 分析服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("分析服务测试")
class AnalysisServiceTest {

    @Mock
    private LearningWeaknessMapper weaknessMapper;

    @Mock
    private TestRecordMapper testRecordMapper;

    @Mock
    private SimulationRecordMapper simulationRecordMapper;

    @Mock
    private KnowledgeContentMapper knowledgeMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AnalysisServiceImpl analysisService;

    private User testUser;
    private TestRecord testRecord;
    private LearningWeakness testWeakness;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setStudyDuration(3600);
        testUser.setPoints(100);
        testUser.setLevel(5);

        testRecord = new TestRecord();
        testRecord.setId(1L);
        testRecord.setUserId(1L);
        testRecord.setUserScore(85);
        testRecord.setTotalScore(100);
        testRecord.setCreateTime(LocalDateTime.now());

        testWeakness = new LearningWeakness();
        testWeakness.setId(1L);
        testWeakness.setUserId(1L);
        testWeakness.setCategoryName("电信诈骗");
        testWeakness.setCorrectRate(0.5);
        testWeakness.setWeaknessLevel(2);
    }

    @Test
    @DisplayName("获取学习报告成功")
    void getLearningReport_Success() {
        // Given
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(testRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testRecord));
        when(simulationRecordMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(5L);
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testWeakness));
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        LearningReportVO result = analysisService.getLearningReport(1L);

        // Then
        assertNotNull(result);
        assertEquals(3600, result.getTotalStudyDuration());
        assertEquals(1, result.getTotalTestCount());
        assertEquals(85.0, result.getAvgTestScore());
        assertEquals(5, result.getSimulationCount());
    }

    @Test
    @DisplayName("获取学习报告-用户不存在")
    void getLearningReport_UserNotFound() {
        // Given
        when(userMapper.selectById(999L)).thenReturn(null);
        when(testRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(simulationRecordMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L);
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        LearningReportVO result = analysisService.getLearningReport(999L);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalStudyDuration());
    }

    @Test
    @DisplayName("获取薄弱点列表")
    void getWeaknesses_Success() {
        // Given
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testWeakness));

        // When
        List<WeaknessVO> result = analysisService.getWeaknesses(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("电信诈骗", result.get(0).getCategoryName());
    }

    @Test
    @DisplayName("获取薄弱点列表-无薄弱点")
    void getWeaknesses_NoWeaknesses() {
        // Given
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<WeaknessVO> result = analysisService.getWeaknesses(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("更新薄弱点分析-正确答题")
    void updateWeaknessAnalysis_CorrectAnswer() {
        // Given
        when(weaknessMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(null);
        when(weaknessMapper.insert(any(LearningWeakness.class)))
                .thenReturn(1);

        // When
        analysisService.updateWeaknessAnalysis(1L, "电信诈骗", true);

        // Then
        verify(weaknessMapper, times(1)).insert(any(LearningWeakness.class));
    }

    @Test
    @DisplayName("更新薄弱点分析-错误答题")
    void updateWeaknessAnalysis_WrongAnswer() {
        // Given
        when(weaknessMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(testWeakness);
        when(weaknessMapper.update(any(), any(LambdaQueryWrapper.class)))
                .thenReturn(1);

        // When
        analysisService.updateWeaknessAnalysis(1L, "电信诈骗", false);

        // Then
        verify(weaknessMapper, times(1)).update(any(), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取分类掌握情况")
    void getCategoryMastery_Success() {
        // Given
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<CategoryMasteryVO> result = analysisService.getCategoryMastery(1L);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取学习建议")
    void getRecommendations_Success() {
        // Given
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testWeakness));
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<String> result = analysisService.getRecommendations(1L);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取知识点掌握情况")
    void getKnowledgeMastery_Success() {
        // Given
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<KnowledgeMasteryVO> result = analysisService.getKnowledgeMastery(1L);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取风险评估成功")
    void getRiskAssessment_Success() {
        // Given
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(testRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testRecord));

        // When
        RiskAssessmentVO result = analysisService.getRiskAssessment(1L);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("学习趋势分析")
    void getLearningTrend_Success() {
        // Given
        when(testRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testRecord));

        // When
        List<LearningTrendVO> result = analysisService.getLearningTrend(1L, 30);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("薄弱点等级计算")
    void weaknessLevel_Calculation() {
        // 薄弱点等级: 1-轻度, 2-中度, 3-重度
        testWeakness.setCorrectRate(0.6);
        assertEquals(0.6, testWeakness.getCorrectRate());
        
        testWeakness.setCorrectRate(0.3);
        assertEquals(0.3, testWeakness.getCorrectRate());
    }

    @Test
    @DisplayName("学习时长格式化")
    void studyDuration_Formatting() {
        // Given
        int minutes = 90;
        when(userMapper.selectById(1L)).thenReturn(testUser);
        testUser.setStudyDuration(minutes);

        // When
        LearningReportVO result = analysisService.getLearningReport(1L);

        // Then
        assertNotNull(result.getTotalStudyDurationStr());
    }

    @Test
    @DisplayName("平均分计算-无测试记录")
    void avgTestScore_NoRecords() {
        // Given
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(testRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(simulationRecordMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L);
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        LearningReportVO result = analysisService.getLearningReport(1L);

        // Then
        assertEquals(0.0, result.getAvgTestScore());
    }

    @Test
    @DisplayName("平均分计算-多测试记录")
    void avgTestScore_MultipleRecords() {
        // Given
        TestRecord record1 = new TestRecord();
        record1.setUserScore(80);
        TestRecord record2 = new TestRecord();
        record2.setUserScore(90);
        TestRecord record3 = new TestRecord();
        record3.setUserScore(70);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(testRecordMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(record1, record2, record3));
        when(simulationRecordMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L);
        when(weaknessMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(knowledgeMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        // When
        LearningReportVO result = analysisService.getLearningReport(1L);

        // Then
        assertEquals(80.0, result.getAvgTestScore());
    }
}
