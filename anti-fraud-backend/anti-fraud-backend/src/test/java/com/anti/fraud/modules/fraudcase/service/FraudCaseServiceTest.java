package com.anti.fraud.modules.fraudcase.service;

import com.anti.fraud.modules.fraudcase.entity.FraudCase;
import com.anti.fraud.modules.fraudcase.mapper.FraudCaseMapper;
import com.anti.fraud.modules.fraudcase.service.impl.FraudCaseServiceImpl;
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
 * 诈骗案例服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("诈骗案例服务测试")
class FraudCaseServiceTest {

    @Mock
    private FraudCaseMapper fraudCaseMapper;

    @InjectMocks
    private FraudCaseServiceImpl fraudCaseService;

    private FraudCase testCase;

    @BeforeEach
    void setUp() {
        testCase = new FraudCase();
        testCase.setId(1L);
        testCase.setTitle("冒充客服诈骗案例");
        testCase.setCategory("telecom");
        testCase.setCaseType("fake_customer_service");
        testCase.setDifficulty(2);
        testCase.setDescription("骗子冒充客服骗取用户信息");
        testCase.setAmount(5000.0);
        testCase.setViewCount(100);
        testCase.setLikeCount(50);
        testCase.setStatus(1);
        testCase.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建诈骗案例成功")
    void createCase_Success() {
        // Given
        when(fraudCaseMapper.insert(any(FraudCase.class))).thenReturn(1);

        FraudCase newCase = new FraudCase();
        newCase.setTitle("新案例");
        newCase.setCategory("online");
        newCase.setDifficulty(1);

        // When
        boolean result = fraudCaseService.createCase(newCase);

        // Then
        assertTrue(result);
        assertNotNull(newCase.getCreateTime());
        verify(fraudCaseMapper, times(1)).insert(any(FraudCase.class));
    }

    @Test
    @DisplayName("创建诈骗案例失败")
    void createCase_Failure() {
        // Given
        when(fraudCaseMapper.insert(any(FraudCase.class))).thenReturn(0);

        FraudCase newCase = new FraudCase();
        newCase.setTitle("新案例");

        // When
        boolean result = fraudCaseService.createCase(newCase);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("更新诈骗案例成功")
    void updateCase_Success() {
        // Given
        when(fraudCaseMapper.updateById(any(FraudCase.class))).thenReturn(true);

        testCase.setTitle("更新后的标题");

        // When
        boolean result = fraudCaseService.updateCase(testCase);

        // Then
        assertTrue(result);
        verify(fraudCaseMapper, times(1)).updateById(any(FraudCase.class));
    }

    @Test
    @DisplayName("删除诈骗案例成功")
    void deleteCase_Success() {
        // Given
        when(fraudCaseMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = fraudCaseService.deleteCase(1L);

        // Then
        assertTrue(result);
        verify(fraudCaseMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("获取诈骗案例详情成功")
    void getCaseById_Success() {
        // Given
        when(fraudCaseMapper.selectById(1L)).thenReturn(testCase);

        // When
        FraudCase result = fraudCaseService.getCaseById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("冒充客服诈骗案例", result.getTitle());
    }

    @Test
    @DisplayName("获取诈骗案例详情 - 不存在")
    void getCaseById_NotFound() {
        // Given
        when(fraudCaseMapper.selectById(999L)).thenReturn(null);

        // When
        FraudCase result = fraudCaseService.getCaseById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("分页查询案例列表成功")
    void getCaseList_Success() {
        // Given
        List<FraudCase> cases = new ArrayList<>();
        cases.add(testCase);
        when(fraudCaseMapper.selectList(any(), any(), any(), anyInt(), anyInt())).thenReturn(cases);

        // When
        List<FraudCase> result = fraudCaseService.getCaseList("telecom", "fake_customer_service", "2", 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("搜索诈骗案例成功")
    void searchCases_Success() {
        // Given
        List<FraudCase> cases = new ArrayList<>();
        cases.add(testCase);
        when(fraudCaseMapper.searchByKeyword(anyString(), anyInt(), anyInt())).thenReturn(cases);

        // When
        List<FraudCase> result = fraudCaseService.searchCases("客服", 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("搜索诈骗案例 - 空结果")
    void searchCases_Empty() {
        // Given
        when(fraudCaseMapper.searchByKeyword(anyString(), anyInt(), anyInt())).thenReturn(new ArrayList<>());

        // When
        List<FraudCase> result = fraudCaseService.searchCases("不存在的关键词", 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("增加浏览量成功")
    void increaseViewCount_Success() {
        // Given
        when(fraudCaseMapper.updateById(any(FraudCase.class))).thenReturn(true);
        when(fraudCaseMapper.selectById(1L)).thenReturn(testCase);

        // When
        boolean result = fraudCaseService.increaseViewCount(1L);

        // Then
        assertTrue(result);
        assertEquals(101, testCase.getViewCount());
    }

    @Test
    @DisplayName("增加点赞数成功")
    void increaseLikeCount_Success() {
        // Given
        when(fraudCaseMapper.updateById(any(FraudCase.class))).thenReturn(true);
        when(fraudCaseMapper.selectById(1L)).thenReturn(testCase);

        // When
        boolean result = fraudCaseService.increaseLikeCount(1L);

        // Then
        assertTrue(result);
        assertEquals(51, testCase.getLikeCount());
    }

    @Test
    @DisplayName("获取热门案例成功")
    void getHotCases_Success() {
        // Given
        List<FraudCase> hotCases = new ArrayList<>();
        hotCases.add(testCase);
        when(fraudCaseMapper.selectHotCases(10)).thenReturn(hotCases);

        // When
        List<FraudCase> result = fraudCaseService.getHotCases(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取推荐案例成功")
    void getRecommendedCases_Success() {
        // Given
        List<FraudCase> recommendedCases = new ArrayList<>();
        recommendedCases.add(testCase);
        when(fraudCaseMapper.selectRecommendedCases(100L, 5)).thenReturn(recommendedCases);

        // When
        List<FraudCase> result = fraudCaseService.getRecommendedCases(100L, 5);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取案例统计信息成功")
    void getCaseStats_Success() {
        // Given
        when(fraudCaseMapper.countByCategory()).thenReturn(new HashMap<>());
        when(fraudCaseMapper.countByDifficulty()).thenReturn(new HashMap<>());
        when(fraudCaseMapper.countTotal()).thenReturn(100);

        // When
        Map<String, Object> result = fraudCaseService.getCaseStats();

        // Then
        assertNotNull(result);
        assertNotNull(result.get("total"));
    }

    @Test
    @DisplayName("导入案例成功")
    void importCases_Success() {
        // Given
        List<FraudCase> cases = new ArrayList<>();
        FraudCase newCase = new FraudCase();
        newCase.setTitle("导入案例1");
        cases.add(newCase);
        when(fraudCaseMapper.insert(any(FraudCase.class))).thenReturn(1);

        // When
        Map<String, Object> result = fraudCaseService.importCases(cases);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("successCount"));
    }

    @Test
    @DisplayName("导出案例成功")
    void exportCases_Success() {
        // Given
        List<Long> ids = new ArrayList<>();
        ids.add(1L);
        ids.add(2L);
        when(fraudCaseMapper.selectBatchIds(ids)).thenReturn(new ArrayList<>());

        // When
        Map<String, Object> result = fraudCaseService.exportCases(ids);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("案例难度等级测试")
    void caseDifficulty_Test() {
        // Given
        FraudCase easyCase = new FraudCase();
        easyCase.setId(2L);
        easyCase.setDifficulty(1);
        
        FraudCase hardCase = new FraudCase();
        hardCase.setId(3L);
        hardCase.setDifficulty(3);

        when(fraudCaseMapper.selectById(2L)).thenReturn(easyCase);
        when(fraudCaseMapper.selectById(3L)).thenReturn(hardCase);

        // When
        FraudCase easyResult = fraudCaseService.getCaseById(2L);
        FraudCase hardResult = fraudCaseService.getCaseById(3L);

        // Then
        assertEquals(1, easyResult.getDifficulty());
        assertEquals(3, hardResult.getDifficulty());
    }

    @Test
    @DisplayName("案例金额统计测试")
    void caseAmount_Test() {
        // Given
        FraudCase case1 = new FraudCase();
        case1.setId(4L);
        case1.setAmount(1000.0);

        FraudCase case2 = new FraudCase();
        case2.setId(5L);
        case2.setAmount(5000.0);

        when(fraudCaseMapper.selectById(4L)).thenReturn(case1);
        when(fraudCaseMapper.selectById(5L)).thenReturn(case2);

        // When
        FraudCase result1 = fraudCaseService.getCaseById(4L);
        FraudCase result2 = fraudCaseService.getCaseById(5L);

        // Then
        assertEquals(1000.0, result1.getAmount());
        assertEquals(5000.0, result2.getAmount());
    }
}
