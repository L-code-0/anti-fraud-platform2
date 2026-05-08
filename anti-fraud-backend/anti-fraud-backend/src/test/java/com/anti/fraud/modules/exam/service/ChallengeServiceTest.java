package com.anti.fraud.modules.exam.service;

import com.anti.fraud.modules.exam.entity.Challenge;
import com.anti.fraud.modules.exam.entity.ChallengeParticipant;
import com.anti.fraud.modules.exam.mapper.ChallengeMapper;
import com.anti.fraud.modules.exam.mapper.ChallengeParticipantMapper;
import com.anti.fraud.modules.exam.service.impl.ChallengeServiceImpl;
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
 * 挑战赛事服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("挑战赛事服务测试")
class ChallengeServiceTest {

    @Mock
    private ChallengeMapper challengeMapper;

    @Mock
    private ChallengeParticipantMapper participantMapper;

    @InjectMocks
    private ChallengeServiceImpl challengeService;

    private Challenge testChallenge;
    private ChallengeParticipant testParticipant;

    @BeforeEach
    void setUp() {
        testChallenge = new Challenge();
        testChallenge.setId(1L);
        testChallenge.setName("反诈知识挑战赛");
        testChallenge.setDescription("测试你的反诈知识");
        testChallenge.setCategory("knowledge");
        testChallenge.setDifficulty(2);
        testChallenge.setStartTime(LocalDateTime.now().plusDays(7));
        testChallenge.setEndTime(LocalDateTime.now().plusDays(8));
        testChallenge.setDuration(60); // 60分钟
        testChallenge.setTotalScore(100);
        testChallenge.setParticipantCount(50);
        testChallenge.setStatus(1);
        testChallenge.setCreateTime(LocalDateTime.now());

        testParticipant = new ChallengeParticipant();
        testParticipant.setId(1L);
        testParticipant.setChallengeId(1L);
        testParticipant.setUserId(100L);
        testParticipant.setUsername("testuser");
        testParticipant.setScore(85);
        testParticipant.setRank(10);
        testParticipant.setStatus(1);
        testParticipant.setStartTime(LocalDateTime.now());
        testParticipant.setEndTime(LocalDateTime.now().plusMinutes(45));
    }

    @Test
    @DisplayName("创建挑战赛事成功")
    void createChallenge_Success() {
        // Given
        when(challengeMapper.insert(any(Challenge.class))).thenReturn(1);

        Challenge newChallenge = new Challenge();
        newChallenge.setName("新挑战赛");
        newChallenge.setCategory("knowledge");
        newChallenge.setStartTime(LocalDateTime.now().plusDays(7));

        // When
        boolean result = challengeService.createChallenge(newChallenge);

        // Then
        assertTrue(result);
        assertNotNull(newChallenge.getCreateTime());
        verify(challengeMapper, times(1)).insert(any(Challenge.class));
    }

    @Test
    @DisplayName("更新挑战赛事成功")
    void updateChallenge_Success() {
        // Given
        when(challengeMapper.updateById(any(Challenge.class))).thenReturn(true);

        testChallenge.setName("更新后的挑战赛");

        // When
        boolean result = challengeService.updateChallenge(testChallenge);

        // Then
        assertTrue(result);
        verify(challengeMapper, times(1)).updateById(any(Challenge.class));
    }

    @Test
    @DisplayName("删除挑战赛事成功")
    void deleteChallenge_Success() {
        // Given
        when(challengeMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = challengeService.deleteChallenge(1L);

        // Then
        assertTrue(result);
        verify(challengeMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("获取挑战赛事详情成功")
    void getChallengeById_Success() {
        // Given
        when(challengeMapper.selectById(1L)).thenReturn(testChallenge);

        // When
        Challenge result = challengeService.getChallengeById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("反诈知识挑战赛", result.getName());
    }

    @Test
    @DisplayName("获取挑战赛事详情 - 不存在")
    void getChallengeById_NotFound() {
        // Given
        when(challengeMapper.selectById(999L)).thenReturn(null);

        // When
        Challenge result = challengeService.getChallengeById(999L);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("获取挑战赛事列表成功")
    void getChallengeList_Success() {
        // Given
        List<Challenge> challenges = new ArrayList<>();
        challenges.add(testChallenge);
        when(challengeMapper.selectList(any(), anyInt(), anyInt())).thenReturn(challenges);

        // When
        List<Challenge> result = challengeService.getChallengeList(1, "knowledge", 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取挑战赛事列表 - 空结果")
    void getChallengeList_Empty() {
        // Given
        when(challengeMapper.selectList(any(), anyInt(), anyInt())).thenReturn(new ArrayList<>());

        // When
        List<Challenge> result = challengeService.getChallengeList(1, "knowledge", 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("参与挑战赛事成功")
    void participateChallenge_Success() {
        // Given
        when(challengeMapper.selectById(1L)).thenReturn(testChallenge);
        when(participantMapper.selectByChallengeAndUser(eq(1L), eq(100L))).thenReturn(null);
        when(participantMapper.insert(any(ChallengeParticipant.class))).thenReturn(1);
        when(challengeMapper.updateById(any(Challenge.class))).thenReturn(true);

        // When
        Map<String, Object> result = challengeService.participateChallenge(1L, 100L);

        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        verify(participantMapper, times(1)).insert(any(ChallengeParticipant.class));
    }

    @Test
    @DisplayName("参与挑战赛事 - 挑战不存在")
    void participateChallenge_ChallengeNotFound() {
        // Given
        when(challengeMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(Exception.class, () -> challengeService.participateChallenge(999L, 100L));
    }

    @Test
    @DisplayName("参与挑战赛事 - 已参与")
    void participateChallenge_AlreadyParticipated() {
        // Given
        when(challengeMapper.selectById(1L)).thenReturn(testChallenge);
        when(participantMapper.selectByChallengeAndUser(1L, 100L)).thenReturn(testParticipant);

        // When & Then
        assertThrows(Exception.class, () -> challengeService.participateChallenge(1L, 100L));
    }

    @Test
    @DisplayName("提交挑战答案成功")
    void submitChallengeAnswer_Success() {
        // Given
        when(participantMapper.selectById(1L)).thenReturn(testParticipant);
        when(participantMapper.updateById(any(ChallengeParticipant.class))).thenReturn(true);

        Map<String, Object> answers = new HashMap<>();
        answers.put("q1", "A");
        answers.put("q2", "B");

        // When
        Map<String, Object> result = challengeService.submitChallengeAnswer(1L, answers);

        // Then
        assertNotNull(result);
        assertNotNull(result.get("score"));
        assertNotNull(result.get("completed"));
    }

    @Test
    @DisplayName("提交挑战答案 - 参与者不存在")
    void submitChallengeAnswer_ParticipantNotFound() {
        // Given
        when(participantMapper.selectById(999L)).thenReturn(null);

        Map<String, Object> answers = new HashMap<>();

        // When & Then
        assertThrows(Exception.class, () -> challengeService.submitChallengeAnswer(999L, answers));
    }

    @Test
    @DisplayName("获取挑战排行榜成功")
    void getChallengeRanking_Success() {
        // Given
        List<ChallengeParticipant> rankings = new ArrayList<>();
        rankings.add(testParticipant);
        when(participantMapper.selectByChallenge(eq(1L), anyInt(), anyInt())).thenReturn(rankings);

        // When
        List<ChallengeParticipant> result = challengeService.getChallengeRanking(1L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取用户挑战记录成功")
    void getUserChallengeRecords_Success() {
        // Given
        List<ChallengeParticipant> records = new ArrayList<>();
        records.add(testParticipant);
        when(participantMapper.selectByUser(eq(100L), anyInt(), anyInt())).thenReturn(records);

        // When
        List<ChallengeParticipant> result = challengeService.getUserChallengeRecords(100L, 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("计算挑战排名成功")
    void calculateChallengeRanking_Success() {
        // Given
        List<ChallengeParticipant> participants = new ArrayList<>();
        participants.add(testParticipant);
        when(participantMapper.selectByChallenge(1L, 0, Integer.MAX_VALUE)).thenReturn(participants);
        when(participantMapper.updateById(any(ChallengeParticipant.class))).thenReturn(true);

        // When
        boolean result = challengeService.calculateChallengeRanking(1L);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("生成挑战题目成功")
    void generateChallengeQuestions_Success() {
        // Given
        when(challengeMapper.selectById(1L)).thenReturn(testChallenge);

        // When
        List<Map<String, Object>> result = challengeService.generateChallengeQuestions(1L);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取挑战统计信息成功")
    void getChallengeStats_Success() {
        // Given
        when(challengeMapper.selectActiveChallenges()).thenReturn(5);
        when(participantMapper.selectTotalParticipants()).thenReturn(100);
        when(participantMapper.selectAverageScore()).thenReturn(75.5);

        // When
        Map<String, Object> result = challengeService.getChallengeStats();

        // Then
        assertNotNull(result);
        assertNotNull(result.get("activeChallenges"));
        assertNotNull(result.get("totalParticipants"));
        assertNotNull(result.get("averageScore"));
    }

    @Test
    @DisplayName("挑战赛事难度等级测试")
    void challengeDifficulty_Test() {
        // Given
        Challenge easyChallenge = new Challenge();
        easyChallenge.setId(2L);
        easyChallenge.setDifficulty(1);
        
        Challenge hardChallenge = new Challenge();
        hardChallenge.setId(3L);
        hardChallenge.setDifficulty(3);

        when(challengeMapper.selectById(2L)).thenReturn(easyChallenge);
        when(challengeMapper.selectById(3L)).thenReturn(hardChallenge);

        // When
        Challenge easyResult = challengeService.getChallengeById(2L);
        Challenge hardResult = challengeService.getChallengeById(3L);

        // Then
        assertEquals(1, easyResult.getDifficulty());
        assertEquals(3, hardResult.getDifficulty());
    }

    @Test
    @DisplayName("挑战赛事时间范围测试")
    void challengeTimeRange_Test() {
        // Given
        Challenge ongoingChallenge = new Challenge();
        ongoingChallenge.setId(4L);
        ongoingChallenge.setName("进行中的挑战");
        ongoingChallenge.setStartTime(LocalDateTime.now().minusDays(1));
        ongoingChallenge.setEndTime(LocalDateTime.now().plusDays(1));
        ongoingChallenge.setStatus(2); // 进行中

        when(challengeMapper.selectById(4L)).thenReturn(ongoingChallenge);

        // When
        Challenge result = challengeService.getChallengeById(4L);

        // Then
        assertNotNull(result);
        assertTrue(result.getStartTime().isBefore(LocalDateTime.now().plusDays(2)));
        assertTrue(result.getEndTime().isAfter(LocalDateTime.now()));
    }
}
