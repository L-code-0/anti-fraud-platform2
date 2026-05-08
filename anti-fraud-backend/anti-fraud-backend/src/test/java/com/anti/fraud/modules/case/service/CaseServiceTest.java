package com.anti.fraud.modules.case.service;

import com.anti.fraud.modules.case.entity.Case;
import com.anti.fraud.modules.case.mapper.CaseMapper;
import com.anti.fraud.modules.case.service.impl.CaseServiceImpl;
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
 * 案例服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("案例服务测试")
class CaseServiceTest {

    @Mock
    private CaseMapper caseMapper;

    @InjectMocks
    private CaseServiceImpl caseService;

    private Case testCase;

    @BeforeEach
    void setUp() {
        testCase = new Case();
        testCase.setId(1L);
        testCase.setTitle("网络购物诈骗案例");
        testCase.setCaseType(1);
        testCase.setContent("某受害者在网上购物时被骗取钱财");
        testCase.setFraudAmount(5000.0);
        testCase.setViewCount(100);
        testCase.setLikeCount(50);
        testCase.setCommentCount(20);
        testCase.setShareCount(10);
        testCase.setStatus(1);
        testCase.setCreateTime(LocalDateTime.now());
        testCase.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("新增案例成功")
    void addCase_Success() {
        // Given
        when(caseMapper.insert(any(Case.class))).thenReturn(1);

        Case newCase = new Case();
        newCase.setTitle("新案例");
        newCase.setCaseType(1);
        newCase.setContent("新案例内容");

        // When
        boolean result = caseService.addCase(newCase);

        // Then
        assertTrue(result);
        assertNotNull(newCase.getCreateTime());
        assertEquals(1, newCase.getStatus());
        verify(caseMapper, times(1)).insert(any(Case.class));
    }

    @Test
    @DisplayName("新增案例失败")
    void addCase_Failure() {
        // Given
        when(caseMapper.insert(any(Case.class))).thenReturn(0);

        Case newCase = new Case();
        newCase.setTitle("新案例");
        newCase.setCaseType(1);

        // When
        boolean result = caseService.addCase(newCase);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("更新案例成功")
    void updateCase_Success() {
        // Given
        when(caseMapper.updateById(any(Case.class))).thenReturn(true);

        testCase.setTitle("更新后的标题");

        // When
        boolean result = caseService.updateCase(testCase);

        // Then
        assertTrue(result);
        assertNotNull(testCase.getUpdateTime());
        verify(caseMapper, times(1)).updateById(any(Case.class));
    }

    @Test
    @DisplayName("更新案例失败")
    void updateCase_Failure() {
        // Given
        when(caseMapper.updateById(any(Case.class))).thenReturn(false);

        // When
        boolean result = caseService.updateCase(testCase);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("删除案例成功")
    void deleteCase_Success() {
        // Given
        when(caseMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = caseService.deleteCase(1L);

        // Then
        assertTrue(result);
        verify(caseMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除案例失败")
    void deleteCase_Failure() {
        // Given
        when(caseMapper.deleteById(999L)).thenReturn(0);

        // When
        boolean result = caseService.deleteCase(999L);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("获取案例详情成功")
    void getCaseById_Success() {
        // Given
        when(caseMapper.selectById(1L)).thenReturn(testCase);

        // When
        Case result = caseService.getCaseById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("网络购物诈骗案例", result.getTitle());
    }

    @Test
    @DisplayName("获取案例详情 - 案例不存在")
    void getCaseById_NotFound() {
        // Given
        when(caseMapper.selectById(999L)).thenReturn(null);

        // When
        Case result = caseService.getCaseById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("分页查询案例列表成功")
    void getCaseList_Success() {
        // Given
        List<Case> cases = new ArrayList<>();
        cases.add(testCase);
        when(caseMapper.selectByPage(anyMap(), anyInt(), anyInt(), anyInt())).thenReturn(cases);
        when(caseMapper.countByPage(anyMap(), anyInt())).thenReturn(1);

        Map<String, Object> params = new HashMap<>();
        params.put("caseType", 1);

        // When
        Map<String, Object> result = caseService.getCaseList(params, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("total"));
        assertNotNull(result.get("list"));
    }

    @Test
    @DisplayName("分页查询案例列表 - 空结果")
    void getCaseList_Empty() {
        // Given
        when(caseMapper.selectByPage(anyMap(), anyInt(), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(caseMapper.countByPage(anyMap(), anyInt())).thenReturn(0);

        Map<String, Object> params = new HashMap<>();

        // When
        Map<String, Object> result = caseService.getCaseList(params, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(0, result.get("total"));
        assertTrue(((List<?>) result.get("list")).isEmpty());
    }

    @Test
    @DisplayName("根据类型查询案例成功")
    void getCasesByType_Success() {
        // Given
        List<Case> cases = new ArrayList<>();
        cases.add(testCase);
        when(caseMapper.selectByType(eq(1), anyInt(), anyInt())).thenReturn(cases);
        when(caseMapper.countByType(1)).thenReturn(1);

        // When
        Map<String, Object> result = caseService.getCasesByType(1, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("total"));
    }

    @Test
    @DisplayName("增加浏览量成功")
    void increaseViewCount_Success() {
        // Given
        when(caseMapper.updateById(any(Case.class))).thenReturn(true);
        when(caseMapper.selectById(1L)).thenReturn(testCase);

        // When
        boolean result = caseService.increaseViewCount(1L);

        // Then
        assertTrue(result);
        assertEquals(101, testCase.getViewCount());
    }

    @Test
    @DisplayName("增加点赞数成功")
    void increaseLikeCount_Success() {
        // Given
        when(caseMapper.updateById(any(Case.class))).thenReturn(true);
        when(caseMapper.selectById(1L)).thenReturn(testCase);

        // When
        boolean result = caseService.increaseLikeCount(1L);

        // Then
        assertTrue(result);
        assertEquals(51, testCase.getLikeCount());
    }

    @Test
    @DisplayName("增加评论数成功")
    void increaseCommentCount_Success() {
        // Given
        when(caseMapper.updateById(any(Case.class))).thenReturn(true);
        when(caseMapper.selectById(1L)).thenReturn(testCase);

        // When
        boolean result = caseService.increaseCommentCount(1L);

        // Then
        assertTrue(result);
        assertEquals(21, testCase.getCommentCount());
    }

    @Test
    @DisplayName("增加分享数成功")
    void increaseShareCount_Success() {
        // Given
        when(caseMapper.updateById(any(Case.class))).thenReturn(true);
        when(caseMapper.selectById(1L)).thenReturn(testCase);

        // When
        boolean result = caseService.increaseShareCount(1L);

        // Then
        assertTrue(result);
        assertEquals(11, testCase.getShareCount());
    }

    @Test
    @DisplayName("获取热门案例成功")
    void getHotCases_Success() {
        // Given
        List<Case> hotCases = new ArrayList<>();
        hotCases.add(testCase);
        when(caseMapper.selectHotCases(10)).thenReturn(hotCases);

        // When
        List<Case> result = caseService.getHotCases(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取热门案例 - 空结果")
    void getHotCases_Empty() {
        // Given
        when(caseMapper.selectHotCases(10)).thenReturn(new ArrayList<>());

        // When
        List<Case> result = caseService.getHotCases(10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取最新案例成功")
    void getLatestCases_Success() {
        // Given
        List<Case> latestCases = new ArrayList<>();
        latestCases.add(testCase);
        when(caseMapper.selectLatestCases(10)).thenReturn(latestCases);

        // When
        List<Case> result = caseService.getLatestCases(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取最新案例 - 空结果")
    void getLatestCases_Empty() {
        // Given
        when(caseMapper.selectLatestCases(10)).thenReturn(new ArrayList<>());

        // When
        List<Case> result = caseService.getLatestCases(10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("案例数据统计测试")
    void caseStatistics_Test() {
        // Given
        when(caseMapper.selectById(1L)).thenReturn(testCase);
        when(caseMapper.updateById(any(Case.class))).thenReturn(true);

        // When - 增加各项统计
        caseService.increaseViewCount(1L);
        caseService.increaseLikeCount(1L);
        caseService.increaseCommentCount(1L);
        caseService.increaseShareCount(1L);

        // Then - 验证各项数据
        assertEquals(101, testCase.getViewCount());
        assertEquals(51, testCase.getLikeCount());
        assertEquals(21, testCase.getCommentCount());
        assertEquals(11, testCase.getShareCount());
    }
}
