package com.anti.fraud.modules.simulation.service;

import com.anti.fraud.common.exception.BusinessException;
import com.anti.fraud.common.utils.SecurityUtils;
import com.anti.fraud.modules.simulation.dto.SimulationSubmitDTO;
import com.anti.fraud.modules.simulation.entity.SimulationRecord;
import com.anti.fraud.modules.simulation.entity.SimulationScene;
import com.anti.fraud.modules.simulation.mapper.SimulationRecordMapper;
import com.anti.fraud.modules.simulation.mapper.SimulationSceneMapper;
import com.anti.fraud.modules.simulation.service.impl.SimulationServiceImpl;
import com.anti.fraud.modules.simulation.vo.SceneDetailVO;
import com.anti.fraud.modules.simulation.vo.SceneVO;
import com.anti.fraud.modules.simulation.vo.SimulationRecordVO;
import com.anti.fraud.modules.simulation.vo.UserSimulationStatsVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 演练服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("演练服务测试")
class SimulationServiceTest {

    @Mock
    private SimulationSceneMapper sceneMapper;

    @Mock
    private SimulationRecordMapper recordMapper;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private Timer simulationTimer;

    @Mock
    private Counter simulationCounter;

    @InjectMocks
    private SimulationServiceImpl simulationService;

    private SimulationScene testScene;
    private SimulationRecord testRecord;

    @BeforeEach
    void setUp() {
        testScene = new SimulationScene();
        testScene.setId(1L);
        testScene.setSceneName("电信诈骗识别演练");
        testScene.setSceneType("telecom_fraud");
        testScene.setDifficulty(2);
        testScene.setBackground("模拟一个电信诈骗场景");
        testScene.setCoverImage("/images/scene1.jpg");
        testScene.setPlayCount(100);
        testScene.setAvgScore(85.5);
        testScene.setStatus(1);
        testScene.setIsRecommend(1);
        testScene.setScriptConfig("[]");

        testRecord = new SimulationRecord();
        testRecord.setId(1L);
        testRecord.setUserId(100L);
        testRecord.setSceneId(1L);
        testRecord.setIsCompleted(0);
        testRecord.setStartTime(LocalDateTime.now().minusMinutes(10));
        testRecord.setEndTime(null);
        testRecord.setScore(null);
    }

    @Test
    @DisplayName("获取推荐演练场景列表成功")
    void getRecommendScenes_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        
        List<SimulationRecord> completedRecords = new ArrayList<>();
        when(recordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(completedRecords);
        
        List<SimulationScene> scenes = new ArrayList<>();
        scenes.add(testScene);
        when(sceneMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(scenes);

        // When
        List<SceneVO> result = simulationService.getRecommendScenes();

        // Then
        assertNotNull(result);
        assertTrue(result.size() <= 10);
    }

    @Test
    @DisplayName("获取推荐演练场景列表 - 未登录用户")
    void getRecommendScenes_AnonymousUser() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(null);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        
        List<SimulationScene> scenes = new ArrayList<>();
        scenes.add(testScene);
        when(sceneMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(scenes);

        // When
        List<SceneVO> result = simulationService.getRecommendScenes();

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取推荐演练场景列表 - 从缓存获取")
    void getRecommendScenes_FromCache() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        List<SceneVO> cachedScenes = new ArrayList<>();
        SceneVO vo = new SceneVO();
        vo.setId(1L);
        vo.setSceneName("缓存的场景");
        cachedScenes.add(vo);
        when(valueOperations.get(anyString())).thenReturn(cachedScenes);

        // When
        List<SceneVO> result = simulationService.getRecommendScenes();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("缓存的场景", result.get(0).getSceneName());
    }

    @Test
    @DisplayName("分页查询演练场景列表成功")
    void getScenePage_Success() {
        // Given
        List<SimulationScene> scenes = new ArrayList<>();
        scenes.add(testScene);
        
        Page<SimulationScene> scenePage = new Page<>(1, 10, 1);
        scenePage.setRecords(scenes);
        when(sceneMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(scenePage);

        // When
        Page<SceneVO> result = simulationService.getScenePage(1, 10, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("分页查询演练场景列表 - 按类型筛选")
    void getScenePage_FilterByType() {
        // Given
        List<SimulationScene> scenes = new ArrayList<>();
        scenes.add(testScene);
        
        Page<SimulationScene> scenePage = new Page<>(1, 10, 1);
        scenePage.setRecords(scenes);
        when(sceneMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(scenePage);

        // When
        Page<SceneVO> result = simulationService.getScenePage(1, 10, "telecom_fraud");

        // Then
        assertNotNull(result);
        verify(sceneMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取演练场景详情成功")
    void getSceneDetail_Success() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(sceneMapper.selectById(1L)).thenReturn(testScene);
        when(sceneMapper.updateById(any(SimulationScene.class))).thenReturn(true);

        // When
        SceneDetailVO result = simulationService.getSceneDetail(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("电信诈骗识别演练", result.getSceneName());
        assertEquals(101, result.getPlayCount()); // 播放次数+1
    }

    @Test
    @DisplayName("获取演练场景详情 - 场景不存在")
    void getSceneDetail_NotFound() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        when(sceneMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> simulationService.getSceneDetail(999L));
    }

    @Test
    @DisplayName("获取演练场景详情 - 从缓存获取")
    void getSceneDetail_FromCache() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        SceneDetailVO cachedScene = new SceneDetailVO();
        cachedScene.setId(1L);
        cachedScene.setSceneName("缓存的场景");
        cachedScene.setPlayCount(50);
        when(valueOperations.get(anyString())).thenReturn(cachedScene);
        when(sceneMapper.selectById(1L)).thenReturn(testScene);
        when(sceneMapper.updateById(any(SimulationScene.class))).thenReturn(true);

        // When
        SceneDetailVO result = simulationService.getSceneDetail(1L);

        // Then
        assertNotNull(result);
        assertEquals("缓存的场景", result.getSceneName());
        assertEquals(51, result.getPlayCount()); // 缓存中50 + 1
    }

    @Test
    @DisplayName("开始演练成功")
    void startSimulation_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(sceneMapper.selectById(1L)).thenReturn(testScene);
        when(recordMapper.insert(any(SimulationRecord.class))).thenReturn(1);

        // When
        Long recordId = simulationService.startSimulation(1L);

        // Then
        assertNotNull(recordId);
        verify(recordMapper, times(1)).insert(any(SimulationRecord.class));
    }

    @Test
    @DisplayName("开始演练失败 - 未登录")
    void startSimulation_NotLoggedIn() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> simulationService.startSimulation(1L));
    }

    @Test
    @DisplayName("开始演练失败 - 场景不存在")
    void startSimulation_SceneNotFound() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(sceneMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> simulationService.startSimulation(999L));
    }

    @Test
    @DisplayName("提交演练成功")
    void submitSimulation_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(recordMapper.selectById(1L)).thenReturn(testRecord);
        when(sceneMapper.selectById(1L)).thenReturn(testScene);
        when(simulationTimer.record(any(java.util.function.Supplier.class))).thenAnswer(invocation -> {
            java.util.function.Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        SimulationSubmitDTO submitDTO = new SimulationSubmitDTO();
        submitDTO.setRecordId(1L);
        submitDTO.setChoices(Arrays.asList(0, 1, 2, 0, 1));
        submitDTO.setDuration(120);

        // When
        Integer result = simulationService.submitSimulation(submitDTO);

        // Then
        assertNotNull(result);
        assertTrue(result >= 0 && result <= 100);
    }

    @Test
    @DisplayName("提交演练失败 - 未登录")
    void submitSimulation_NotLoggedIn() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(null);
        when(simulationTimer.record(any(java.util.function.Supplier.class))).thenAnswer(invocation -> {
            java.util.function.Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        SimulationSubmitDTO submitDTO = new SimulationSubmitDTO();
        submitDTO.setRecordId(1L);

        // When & Then
        assertThrows(BusinessException.class, () -> simulationService.submitSimulation(submitDTO));
    }

    @Test
    @DisplayName("提交演练失败 - 记录不存在")
    void submitSimulation_RecordNotFound() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(recordMapper.selectById(999L)).thenReturn(null);
        when(simulationTimer.record(any(java.util.function.Supplier.class))).thenAnswer(invocation -> {
            java.util.function.Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        SimulationSubmitDTO submitDTO = new SimulationSubmitDTO();
        submitDTO.setRecordId(999L);

        // When & Then
        assertThrows(BusinessException.class, () -> simulationService.submitSimulation(submitDTO));
    }

    @Test
    @DisplayName("提交演练失败 - 演练已提交")
    void submitSimulation_AlreadyCompleted() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        testRecord.setIsCompleted(1);
        when(recordMapper.selectById(1L)).thenReturn(testRecord);
        when(simulationTimer.record(any(java.util.function.Supplier.class))).thenAnswer(invocation -> {
            java.util.function.Supplier<?> supplier = invocation.getArgument(0);
            return supplier.get();
        });

        SimulationSubmitDTO submitDTO = new SimulationSubmitDTO();
        submitDTO.setRecordId(1L);

        // When & Then
        assertThrows(BusinessException.class, () -> simulationService.submitSimulation(submitDTO));
    }

    @Test
    @DisplayName("获取我的演练记录列表成功")
    void getMySimulationRecords_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<SimulationRecord> records = new ArrayList<>();
        records.add(testRecord);
        when(recordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(records);
        when(sceneMapper.selectById(1L)).thenReturn(testScene);

        // When
        List<SceneVO> result = simulationService.getMySimulationRecords();

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取用户演练统计信息成功")
    void getUserSimulationStats_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<SimulationRecord> records = new ArrayList<>();
        SimulationRecord completedRecord = new SimulationRecord();
        completedRecord.setId(2L);
        completedRecord.setUserId(100L);
        completedRecord.setSceneId(1L);
        completedRecord.setIsCompleted(1);
        completedRecord.setScore(85);
        completedRecord.setStartTime(LocalDateTime.now().minusDays(1));
        completedRecord.setEndTime(LocalDateTime.now().minusDays(1).plusMinutes(15));
        records.add(completedRecord);
        
        when(recordMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(records);

        // When
        UserSimulationStatsVO result = simulationService.getUserSimulationStats();

        // Then
        assertNotNull(result);
    }
}
