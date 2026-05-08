package com.anti.fraud.modules.exam.service;

import com.anti.fraud.modules.exam.entity.Question;
import com.anti.fraud.modules.exam.mapper.QuestionMapper;
import com.anti.fraud.modules.exam.service.impl.QuestionServiceImpl;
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
 * 题目服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("题目服务测试")
class QuestionServiceTest {

    @Mock
    private QuestionMapper questionMapper;

    @InjectMocks
    private QuestionServiceImpl questionService;

    private Question testQuestion;

    @BeforeEach
    void setUp() {
        testQuestion = new Question();
        testQuestion.setId(1L);
        testQuestion.setTitle("以下哪种行为属于电信诈骗？");
        testQuestion.setContent("请选择正确的答案");
        testQuestion.setType("single_choice");
        testQuestion.setCategory("fraud_type");
        testQuestion.setDifficulty("medium");
        testQuestion.setOptions("[{\"A\":\"冒充公检法\"},{\"B\":\"正常购物\"},{\"C\":\"朋友借款\"}]");
        testQuestion.setAnswer("A");
        testQuestion.setExplanation("冒充公检法是常见的电信诈骗手段");
        testQuestion.setScore(10);
        testQuestion.setUseCount(0);
        testQuestion.setCorrectRate(0.0);
        testQuestion.setCreateTime(LocalDateTime.now());
        testQuestion.setStatus(1);
    }

    @Test
    @DisplayName("创建题目成功")
    void createQuestion_Success() {
        // Given
        Question newQuestion = new Question();
        newQuestion.setTitle("新题目");
        newQuestion.setType("single_choice");
        newQuestion.setCategory("test");

        when(questionMapper.insert(any(Question.class))).thenReturn(1);

        // When
        boolean result = questionService.createQuestion(newQuestion);

        // Then
        assertTrue(result);
        verify(questionMapper, times(1)).insert(any(Question.class));
    }

    @Test
    @DisplayName("创建题目-设置初始使用次数")
    void createQuestion_SetsInitialUseCount() {
        // Given
        Question question = new Question();
        question.setTitle("新题目");

        when(questionMapper.insert(any(Question.class))).thenAnswer(invocation -> {
            Question q = invocation.getArgument(0);
            assertEquals(0, q.getUseCount());
            assertEquals(0.0, q.getCorrectRate());
            return 1;
        });

        // When
        questionService.createQuestion(question);

        // Then
        verify(questionMapper).insert(any(Question.class));
    }

    @Test
    @DisplayName("更新题目成功")
    void updateQuestion_Success() {
        // Given
        testQuestion.setTitle("更新后的标题");
        when(questionMapper.updateById(any(Question.class))).thenReturn(1);

        // When
        boolean result = questionService.updateQuestion(testQuestion);

        // Then
        assertTrue(result);
        verify(questionMapper, times(1)).updateById(testQuestion);
    }

    @Test
    @DisplayName("更新题目失败")
    void updateQuestion_Failure() {
        // Given
        when(questionMapper.updateById(any(Question.class))).thenThrow(new RuntimeException("数据库错误"));

        // When
        boolean result = questionService.updateQuestion(testQuestion);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("删除题目成功")
    void deleteQuestion_Success() {
        // Given
        when(questionMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = questionService.deleteQuestion(1L);

        // Then
        assertTrue(result);
        verify(questionMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除题目失败")
    void deleteQuestion_Failure() {
        // Given
        when(questionMapper.deleteById(999L)).thenThrow(new RuntimeException("题目不存在"));

        // When
        boolean result = questionService.deleteQuestion(999L);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("根据ID获取题目成功")
    void getQuestionById_Success() {
        // Given
        when(questionMapper.selectById(1L)).thenReturn(testQuestion);

        // When
        Question result = questionService.getQuestionById(1L);

        // Then
        assertNotNull(result);
        assertEquals("以下哪种行为属于电信诈骗？", result.getTitle());
    }

    @Test
    @DisplayName("根据ID获取题目-题目不存在")
    void getQuestionById_NotFound() {
        // Given
        when(questionMapper.selectById(999L)).thenReturn(null);

        // When
        Question result = questionService.getQuestionById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("获取题目列表-按分类筛选")
    void getQuestionList_FilterByCategory() {
        // Given
        List<Question> questions = Arrays.asList(testQuestion);
        when(questionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Question> page = invocation.getArgument(0);
                    page.setRecords(questions);
                    return page;
                });

        // When
        List<Question> result = questionService.getQuestionList("fraud_type", null, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取题目列表-按难度筛选")
    void getQuestionList_FilterByDifficulty() {
        // Given
        List<Question> questions = Arrays.asList(testQuestion);
        when(questionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Question> page = invocation.getArgument(0);
                    page.setRecords(questions);
                    return page;
                });

        // When
        List<Question> result = questionService.getQuestionList(null, "medium", 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取题目列表-空列表")
    void getQuestionList_Empty() {
        // Given
        when(questionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Question> page = invocation.getArgument(0);
                    page.setRecords(Collections.emptyList());
                    return page;
                });

        // When
        List<Question> result = questionService.getQuestionList(null, null, 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("AI智能生成题目成功")
    void generateQuestions_Success() {
        // Given
        String category = "fraud_prevention";
        String difficulty = "easy";
        int count = 3;

        // Mock generateQuestion 方法返回题目
        doAnswer(invocation -> {
            Question q = invocation.getArgument(1);
            q.setId(System.currentTimeMillis());
            return 1;
        }).when(questionMapper).insert(any(Question.class));

        // When
        List<Question> result = questionService.generateQuestions(category, difficulty, count);

        // Then
        assertNotNull(result);
        assertEquals(count, result.size());
    }

    @Test
    @DisplayName("批量生成题目成功")
    void batchGenerateQuestions_Success() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("category", "test");
        params.put("difficulty", "easy");
        params.put("count", 5);

        // When
        Map<String, Object> result = questionService.batchGenerateQuestions(params);

        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertNotNull(result.get("count"));
    }

    @Test
    @DisplayName("批量生成题目-参数缺失")
    void batchGenerateQuestions_MissingParams() {
        // Given
        Map<String, Object> params = new HashMap<>();
        // 缺少必要参数

        // When
        Map<String, Object> result = questionService.batchGenerateQuestions(params);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("推荐题目成功")
    void recommendQuestions_Success() {
        // Given
        Long userId = 1L;
        int count = 5;
        List<Question> questions = Arrays.asList(testQuestion);

        when(questionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(questions);

        // When
        List<Question> result = questionService.recommendQuestions(userId, count);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("更新题目使用统计-正确")
    void updateQuestionUsage_Correct() {
        // Given
        when(questionMapper.updateById(any(Question.class))).thenReturn(1);

        // When
        boolean result = questionService.updateQuestionUsage(1L, true);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("更新题目使用统计-错误")
    void updateQuestionUsage_Incorrect() {
        // Given
        when(questionMapper.updateById(any(Question.class))).thenReturn(1);

        // When
        boolean result = questionService.updateQuestionUsage(1L, false);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("题目分类统计")
    void getCategoryStatistics() {
        // Given
        String category = "fraud_type";
        when(questionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testQuestion));

        // When
        List<Question> result = questionService.getQuestionList(category, null, 1, 100);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(category, result.get(0).getCategory());
    }
}
