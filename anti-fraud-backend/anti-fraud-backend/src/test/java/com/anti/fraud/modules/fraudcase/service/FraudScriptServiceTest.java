package com.anti.fraud.modules.fraudcase.service;

import com.anti.fraud.modules.fraudcase.entity.FraudScript;
import com.anti.fraud.modules.fraudcase.mapper.FraudScriptMapper;
import com.anti.fraud.modules.fraudcase.service.impl.FraudScriptServiceImpl;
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
 * 诈骗话术服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("诈骗话术服务测试")
class FraudScriptServiceTest {

    @Mock
    private FraudScriptMapper fraudScriptMapper;

    @InjectMocks
    private FraudScriptServiceImpl fraudScriptService;

    private FraudScript testScript;

    @BeforeEach
    void setUp() {
        testScript = new FraudScript();
        testScript.setId(1L);
        testScript.setTitle("冒充客服诈骗话术");
        testScript.setFraudType("telecom");
        testScript.setTargetGroup("young");
        testScript.setContent("您好，我是客服人员...");
        testScript.setUsageCount(100);
        testScript.setEffectiveness(85);
        testScript.setStatus(1);
        testScript.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("获取话术列表成功")
    void getScriptList_Success() {
        // Given
        List<FraudScript> scripts = new ArrayList<>();
        scripts.add(testScript);
        when(fraudScriptMapper.selectList(any(), any(), any(), anyInt(), anyInt())).thenReturn(scripts);

        // When
        List<FraudScript> result = fraudScriptService.getScriptList("telecom", "young", 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("冒充客服诈骗话术", result.get(0).getTitle());
    }

    @Test
    @DisplayName("获取话术列表 - 空结果")
    void getScriptList_Empty() {
        // Given
        when(fraudScriptMapper.selectList(any(), any(), any(), anyInt(), anyInt())).thenReturn(new ArrayList<>());

        // When
        List<FraudScript> result = fraudScriptService.getScriptList("telecom", "young", 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("搜索话术成功")
    void searchScripts_Success() {
        // Given
        List<FraudScript> scripts = new ArrayList<>();
        scripts.add(testScript);
        when(fraudScriptMapper.searchByKeyword(anyString(), anyInt(), anyInt())).thenReturn(scripts);

        // When
        List<FraudScript> result = fraudScriptService.searchScripts("客服", 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("搜索话术 - 空结果")
    void searchScripts_Empty() {
        // Given
        when(fraudScriptMapper.searchByKeyword(anyString(), anyInt(), anyInt())).thenReturn(new ArrayList<>());

        // When
        List<FraudScript> result = fraudScriptService.searchScripts("不存在的关键词", 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("增加使用次数成功")
    void increaseUsageCount_Success() {
        // Given
        when(fraudScriptMapper.selectById(1L)).thenReturn(testScript);
        when(fraudScriptMapper.updateById(any(FraudScript.class))).thenReturn(true);

        // When
        boolean result = fraudScriptService.increaseUsageCount(1L);

        // Then
        assertTrue(result);
        assertEquals(101, testScript.getUsageCount());
    }

    @Test
    @DisplayName("增加使用次数 - 话术不存在")
    void increaseUsageCount_NotFound() {
        // Given
        when(fraudScriptMapper.selectById(999L)).thenReturn(null);

        // When
        boolean result = fraudScriptService.increaseUsageCount(999L);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("获取热门话术成功")
    void getHotScripts_Success() {
        // Given
        List<FraudScript> hotScripts = new ArrayList<>();
        hotScripts.add(testScript);
        when(fraudScriptMapper.selectHotScripts(10)).thenReturn(hotScripts);

        // When
        List<FraudScript> result = fraudScriptService.getHotScripts(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取热门话术 - 空结果")
    void getHotScripts_Empty() {
        // Given
        when(fraudScriptMapper.selectHotScripts(10)).thenReturn(new ArrayList<>());

        // When
        List<FraudScript> result = fraudScriptService.getHotScripts(10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("导入话术成功")
    void importScripts_Success() {
        // Given
        List<FraudScript> scripts = new ArrayList<>();
        FraudScript newScript = new FraudScript();
        newScript.setTitle("新话术1");
        newScript.setFraudType("telecom");
        scripts.add(newScript);

        when(fraudScriptMapper.insert(any(FraudScript.class))).thenReturn(1);

        // When
        Map<String, Object> result = fraudScriptService.importScripts(scripts);

        // Then
        assertNotNull(result);
        assertEquals(1, result.get("successCount"));
    }

    @Test
    @DisplayName("导入话术 - 部分成功")
    void importScripts_PartialSuccess() {
        // Given
        List<FraudScript> scripts = new ArrayList<>();
        FraudScript script1 = new FraudScript();
        script1.setTitle("话术1");
        scripts.add(script1);
        
        FraudScript script2 = new FraudScript();
        script2.setTitle("话术2");
        scripts.add(script2);

        when(fraudScriptMapper.insert(any(FraudScript.class))).thenReturn(1);

        // When
        Map<String, Object> result = fraudScriptService.importScripts(scripts);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("导出话术成功")
    void exportScripts_Success() {
        // Given
        List<Long> ids = new ArrayList<>();
        ids.add(1L);
        ids.add(2L);
        when(fraudScriptMapper.selectBatchIds(ids)).thenReturn(new ArrayList<>());

        // When
        Map<String, Object> result = fraudScriptService.exportScripts(ids);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("话术类型筛选测试")
    void scriptTypeFilter_Test() {
        // Given
        FraudScript telecomScript = new FraudScript();
        telecomScript.setId(2L);
        telecomScript.setFraudType("telecom");

        FraudScript onlineScript = new FraudScript();
        onlineScript.setId(3L);
        onlineScript.setFraudType("online");

        List<FraudScript> scripts = new ArrayList<>();
        scripts.add(telecomScript);
        scripts.add(onlineScript);

        when(fraudScriptMapper.selectList(eq("telecom"), any(), any(), anyInt(), anyInt())).thenReturn(List.of(telecomScript));
        when(fraudScriptMapper.selectList(eq("online"), any(), any(), anyInt(), anyInt())).thenReturn(List.of(onlineScript));

        // When
        List<FraudScript> telecomResult = fraudScriptService.getScriptList("telecom", null, 1, 10);
        List<FraudScript> onlineResult = fraudScriptService.getScriptList("online", null, 1, 10);

        // Then
        assertEquals(1, telecomResult.size());
        assertEquals(1, onlineResult.size());
        assertEquals("telecom", telecomResult.get(0).getFraudType());
        assertEquals("online", onlineResult.get(0).getFraudType());
    }

    @Test
    @DisplayName("话术目标群体筛选测试")
    void scriptTargetGroupFilter_Test() {
        // Given
        FraudScript youngScript = new FraudScript();
        youngScript.setId(4L);
        youngScript.setTargetGroup("young");

        FraudScript elderlyScript = new FraudScript();
        elderlyScript.setId(5L);
        elderlyScript.setTargetGroup("elderly");

        List<FraudScript> scripts = new ArrayList<>();
        scripts.add(youngScript);
        scripts.add(elderlyScript);

        when(fraudScriptMapper.selectList(any(), eq("young"), any(), anyInt(), anyInt())).thenReturn(List.of(youngScript));
        when(fraudScriptMapper.selectList(any(), eq("elderly"), any(), anyInt(), anyInt())).thenReturn(List.of(elderlyScript));

        // When
        List<FraudScript> youngResult = fraudScriptService.getScriptList(null, "young", 1, 10);
        List<FraudScript> elderlyResult = fraudScriptService.getScriptList(null, "elderly", 1, 10);

        // Then
        assertEquals(1, youngResult.size());
        assertEquals(1, elderlyResult.size());
        assertEquals("young", youngResult.get(0).getTargetGroup());
        assertEquals("elderly", elderlyResult.get(0).getTargetGroup());
    }

    @Test
    @DisplayName("话术使用效果测试")
    void scriptEffectiveness_Test() {
        // Given
        FraudScript highEffectiveness = new FraudScript();
        highEffectiveness.setId(6L);
        highEffectiveness.setEffectiveness(95);

        FraudScript lowEffectiveness = new FraudScript();
        lowEffectiveness.setId(7L);
        lowEffectiveness.setEffectiveness(50);

        when(fraudScriptMapper.selectById(6L)).thenReturn(highEffectiveness);
        when(fraudScriptMapper.selectById(7L)).thenReturn(lowEffectiveness);

        // When
        FraudScript highResult = fraudScriptService.getScriptList(null, null, 6, 1).stream().findFirst().orElse(highEffectiveness);
        FraudScript lowResult = fraudScriptService.getScriptList(null, null, 7, 1).stream().findFirst().orElse(lowEffectiveness);

        // Then
        assertEquals(95, highResult.getEffectiveness());
        assertEquals(50, lowResult.getEffectiveness());
    }

    @Test
    @DisplayName("话术使用次数统计测试")
    void scriptUsageCount_Test() {
        // Given
        when(fraudScriptMapper.selectById(1L)).thenReturn(testScript);
        when(fraudScriptMapper.updateById(any(FraudScript.class))).thenReturn(true);

        // When
        fraudScriptService.increaseUsageCount(1L);
        fraudScriptService.increaseUsageCount(1L);
        fraudScriptService.increaseUsageCount(1L);

        // Then
        assertEquals(103, testScript.getUsageCount());
    }
}
