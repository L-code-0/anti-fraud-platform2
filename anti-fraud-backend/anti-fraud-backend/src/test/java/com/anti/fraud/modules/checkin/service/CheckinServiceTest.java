package com.anti.fraud.modules.checkin.service;

import com.anti.fraud.modules.checkin.entity.CheckinRecord;
import com.anti.fraud.modules.checkin.mapper.CheckinRecordMapper;
import com.anti.fraud.modules.checkin.service.impl.CheckinServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 打卡服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("打卡服务测试")
class CheckinServiceTest {

    @Mock
    private CheckinRecordMapper checkinRecordMapper;

    @InjectMocks
    private CheckinServiceImpl checkinService;

    private CheckinRecord testRecord;

    @BeforeEach
    void setUp() {
        testRecord = new CheckinRecord();
        testRecord.setId(1L);
        testRecord.setUserId(100L);
        testRecord.setUsername("testuser");
        testRecord.setCheckinType(1);
        testRecord.setCheckinDate(LocalDate.now().atStartOfDay());
        testRecord.setCheckinTime(LocalDateTime.now());
        testRecord.setStatus(1);
        testRecord.setLocation("公司");
        testRecord.setIpAddress("192.168.1.1");
        testRecord.setConsecutiveDays(5);
        testRecord.setPoints(15);
    }

    @Test
    @DisplayName("执行打卡成功")
    void doCheckin_Success() {
        // Given
        when(checkinRecordMapper.selectTodayCheckin(eq(100L), any(LocalDate.class), eq(1))).thenReturn(null);
        when(checkinRecordMapper.selectConsecutiveDays(100L, 1)).thenReturn(4);
        when(checkinRecordMapper.insert(any(CheckinRecord.class))).thenReturn(1);

        // When
        Map<String, Object> result = checkinService.doCheckin(100L, "testuser", 1, "公司", "192.168.1.1");

        // Then
        assertNotNull(result);
        assertEquals(true, result.get("success"));
        assertEquals("打卡成功", result.get("message"));
        assertEquals(5, result.get("consecutiveDays"));
        assertEquals(15, result.get("points"));
        verify(checkinRecordMapper, times(1)).insert(any(CheckinRecord.class));
    }

    @Test
    @DisplayName("执行打卡失败 - 今日已打卡")
    void doCheckin_AlreadyCheckedIn() {
        // Given
        when(checkinRecordMapper.selectTodayCheckin(eq(100L), any(LocalDate.class), eq(1))).thenReturn(testRecord);

        // When
        Map<String, Object> result = checkinService.doCheckin(100L, "testuser", 1, "公司", "192.168.1.1");

        // Then
        assertNotNull(result);
        assertEquals(false, result.get("success"));
        assertEquals("今日已经打卡，无需重复打卡", result.get("message"));
        assertNotNull(result.get("record"));
        verify(checkinRecordMapper, never()).insert(any(CheckinRecord.class));
    }

    @Test
    @DisplayName("执行打卡 - 首次打卡")
    void doCheckin_FirstTime() {
        // Given
        when(checkinRecordMapper.selectTodayCheckin(eq(100L), any(LocalDate.class), eq(1))).thenReturn(null);
        when(checkinRecordMapper.selectConsecutiveDays(100L, 1)).thenReturn(null);
        when(checkinRecordMapper.insert(any(CheckinRecord.class))).thenReturn(1);

        // When
        Map<String, Object> result = checkinService.doCheckin(100L, "testuser", 1, "公司", "192.168.1.1");

        // Then
        assertNotNull(result);
        assertEquals(true, result.get("success"));
        assertEquals(1, result.get("consecutiveDays")); // 首次打卡，连续天数为1
    }

    @Test
    @DisplayName("检查用户当天是否已打卡 - 已打卡")
    void hasCheckedInToday_True() {
        // Given
        when(checkinRecordMapper.selectTodayCheckin(eq(100L), any(LocalDate.class), eq(1))).thenReturn(testRecord);

        // When
        boolean result = checkinService.hasCheckedInToday(100L, 1);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("检查用户当天是否已打卡 - 未打卡")
    void hasCheckedInToday_False() {
        // Given
        when(checkinRecordMapper.selectTodayCheckin(eq(100L), any(LocalDate.class), eq(1))).thenReturn(null);

        // When
        boolean result = checkinService.hasCheckedInToday(100L, 1);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("获取用户连续打卡天数成功")
    void getConsecutiveDays_Success() {
        // Given
        when(checkinRecordMapper.selectConsecutiveDays(100L, 1)).thenReturn(10);

        // When
        int result = checkinService.getConsecutiveDays(100L, 1);

        // Then
        assertEquals(10, result);
    }

    @Test
    @DisplayName("获取用户连续打卡天数 - 无记录")
    void getConsecutiveDays_NoRecord() {
        // Given
        when(checkinRecordMapper.selectConsecutiveDays(100L, 1)).thenReturn(null);

        // When
        int result = checkinService.getConsecutiveDays(100L, 1);

        // Then
        assertEquals(0, result);
    }

    @Test
    @DisplayName("获取用户连续打卡天数 - 数据库异常")
    void getConsecutiveDays_Exception() {
        // Given
        when(checkinRecordMapper.selectConsecutiveDays(100L, 1)).thenThrow(new RuntimeException("DB error"));

        // When
        int result = checkinService.getConsecutiveDays(100L, 1);

        // Then
        assertEquals(0, result);
    }

    @Test
    @DisplayName("获取打卡记录列表成功")
    void getCheckinRecords_Success() {
        // Given
        List<CheckinRecord> records = new ArrayList<>();
        records.add(testRecord);
        when(checkinRecordMapper.selectCheckinRecords(eq(100L), eq(1), any(), any(), eq(1), eq(10))).thenReturn(records);

        // When
        List<CheckinRecord> result = checkinService.getCheckinRecords(100L, 1, LocalDate.now().minusDays(7), LocalDate.now(), 1, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取打卡记录列表 - 空结果")
    void getCheckinRecords_Empty() {
        // Given
        when(checkinRecordMapper.selectCheckinRecords(any(), any(), any(), any(), anyInt(), anyInt())).thenReturn(new ArrayList<>());

        // When
        List<CheckinRecord> result = checkinService.getCheckinRecords(100L, 1, LocalDate.now().minusDays(7), LocalDate.now(), 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取打卡记录列表 - 异常处理")
    void getCheckinRecords_Exception() {
        // Given
        when(checkinRecordMapper.selectCheckinRecords(any(), any(), any(), any(), anyInt(), anyInt()))
                .thenThrow(new RuntimeException("DB error"));

        // When
        List<CheckinRecord> result = checkinService.getCheckinRecords(100L, 1, LocalDate.now().minusDays(7), LocalDate.now(), 1, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取打卡统计成功")
    void getCheckinStats_Success() {
        // Given
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCheckins", 30);
        stats.put("consecutiveDays", 15);
        stats.put("totalPoints", 200);
        when(checkinRecordMapper.selectCheckinStats(eq(100L), eq(1), any(), any())).thenReturn(stats);

        // When
        Map<String, Object> result = checkinService.getCheckinStats(100L, 1, LocalDate.now().minusMonths(1), LocalDate.now());

        // Then
        assertNotNull(result);
        assertEquals(30, result.get("totalCheckins"));
        assertEquals(15, result.get("consecutiveDays"));
        assertEquals(200, result.get("totalPoints"));
    }

    @Test
    @DisplayName("获取打卡统计 - 无数据返回默认值")
    void getCheckinStats_NoData() {
        // Given
        when(checkinRecordMapper.selectCheckinStats(any(), any(), any(), any())).thenReturn(null);

        // When
        Map<String, Object> result = checkinService.getCheckinStats(100L, 1, LocalDate.now().minusMonths(1), LocalDate.now());

        // Then
        assertNotNull(result);
        assertEquals(0, result.get("totalCheckins"));
        assertEquals(0, result.get("consecutiveDays"));
        assertEquals(0, result.get("totalPoints"));
    }

    @Test
    @DisplayName("获取当月打卡记录成功")
    void getMonthCheckinRecords_Success() {
        // Given
        List<CheckinRecord> records = new ArrayList<>();
        records.add(testRecord);
        when(checkinRecordMapper.selectMonthCheckinRecords(eq(100L), eq(1), anyInt(), anyInt())).thenReturn(records);

        // When
        List<CheckinRecord> result = checkinService.getMonthCheckinRecords(100L, 1, 2024, 5);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("获取当月打卡记录 - 空结果")
    void getMonthCheckinRecords_Empty() {
        // Given
        when(checkinRecordMapper.selectMonthCheckinRecords(any(), any(), anyInt(), anyInt())).thenReturn(new ArrayList<>());

        // When
        List<CheckinRecord> result = checkinService.getMonthCheckinRecords(100L, 1, 2024, 5);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取当日打卡用户数成功")
    void getTodayCheckinCount_Success() {
        // Given
        when(checkinRecordMapper.countTodayCheckin(1)).thenReturn(50);

        // When
        int result = checkinService.getTodayCheckinCount(1);

        // Then
        assertEquals(50, result);
    }

    @Test
    @DisplayName("获取打卡排行榜成功")
    void getCheckinRank_Success() {
        // Given
        List<Map<String, Object>> rankList = new ArrayList<>();
        Map<String, Object> rankItem = new HashMap<>();
        rankItem.put("userId", 100L);
        rankItem.put("username", "testuser");
        rankItem.put("totalCheckins", 30);
        rankItem.put("consecutiveDays", 15);
        rankList.add(rankItem);
        when(checkinRecordMapper.selectCheckinRank(eq(1), any(), any(), eq(10))).thenReturn(rankList);

        // When
        List<Map<String, Object>> result = checkinService.getCheckinRank(1, LocalDate.now().minusMonths(1), LocalDate.now(), 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).get("userId"));
    }

    @Test
    @DisplayName("计算打卡积分 - 连续打卡1天")
    void calculatePoints_OneDay() {
        // When
        int points = checkinService.calculatePoints(1, 1);

        // Then
        assertEquals(5, points);
    }

    @Test
    @DisplayName("计算打卡积分 - 连续打卡7天")
    void calculatePoints_SevenDays() {
        // When
        int points = checkinService.calculatePoints(7, 1);

        // Then
        assertEquals(15, points);
    }

    @Test
    @DisplayName("计算打卡积分 - 连续打卡30天")
    void calculatePoints_ThirtyDays() {
        // When
        int points = checkinService.calculatePoints(30, 1);

        // Then
        assertEquals(50, points);
    }

    @Test
    @DisplayName("计算打卡积分 - 连续打卡100天")
    void calculatePoints_HundredDays() {
        // When
        int points = checkinService.calculatePoints(100, 1);

        // Then
        assertEquals(100, points);
    }

    @Test
    @DisplayName("计算打卡积分 - 不同打卡类型")
    void calculatePoints_DifferentTypes() {
        // 学习打卡30天
        int studyPoints = checkinService.calculatePoints(30, 1);
        assertEquals(50, studyPoints);

        // 运动打卡30天
        int exercisePoints = checkinService.calculatePoints(30, 2);
        assertEquals(50, exercisePoints);
    }
}
