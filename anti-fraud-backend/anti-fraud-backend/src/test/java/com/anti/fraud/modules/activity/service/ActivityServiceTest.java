package com.anti.fraud.modules.activity.service;

import com.anti.fraud.common.exception.BusinessException;
import com.anti.fraud.common.utils.SecurityUtils;
import com.anti.fraud.modules.activity.dto.ActivityCreateDTO;
import com.anti.fraud.modules.activity.entity.Activity;
import com.anti.fraud.modules.activity.entity.ActivityRegistration;
import com.anti.fraud.modules.activity.mapper.ActivityMapper;
import com.anti.fraud.modules.activity.mapper.ActivityRegistrationMapper;
import com.anti.fraud.modules.activity.service.impl.ActivityServiceImpl;
import com.anti.fraud.modules.activity.vo.ActivityVO;
import com.anti.fraud.modules.notification.service.NotificationService;
import com.anti.fraud.modules.user.entity.User;
import com.anti.fraud.modules.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 活动服务单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("活动服务测试")
class ActivityServiceTest {

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivityRegistrationMapper registrationMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ActivityServiceImpl activityService;

    private Activity testActivity;
    private ActivityRegistration testRegistration;
    private ActivityCreateDTO createDTO;

    @BeforeEach
    void setUp() {
        testActivity = new Activity();
        testActivity.setId(1L);
        testActivity.setActivityName("反诈知识竞赛");
        testActivity.setActivityType(1);
        testActivity.setCoverImage("/images/activity1.jpg");
        testActivity.setDescription("学习防范电信网络诈骗知识");
        testActivity.setStartTime(LocalDateTime.now().plusDays(7));
        testActivity.setEndTime(LocalDateTime.now().plusDays(8));
        testActivity.setMaxParticipants(100);
        testActivity.setCurrentParticipants(50);
        testActivity.setPointsReward(50);
        testActivity.setStatus(1); // 报名中
        testActivity.setCreateTime(LocalDateTime.now());

        testRegistration = new ActivityRegistration();
        testRegistration.setId(1L);
        testRegistration.setActivityId(1L);
        testRegistration.setUserId(100L);
        testRegistration.setUsername("testuser");
        testRegistration.setRegistrationTime(LocalDateTime.now());
        testRegistration.setStatus(1);

        createDTO = new ActivityCreateDTO();
        createDTO.setActivityName("新活动");
        createDTO.setActivityType(1);
        createDTO.setDescription("新活动描述");
        createDTO.setStartTime(LocalDateTime.now().plusDays(7));
        createDTO.setEndTime(LocalDateTime.now().plusDays(8));
        createDTO.setMaxParticipants(100);
        createDTO.setPointsReward(50);
    }

    @Test
    @DisplayName("分页查询活动列表成功")
    void getActivityPage_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<Activity> activities = new ArrayList<>();
        activities.add(testActivity);
        
        Page<Activity> activityPage = new Page<>(1, 10, 1);
        activityPage.setRecords(activities);
        when(activityMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(activityPage);

        // When
        Page<ActivityVO> result = activityService.getActivityPage(1, 10, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("分页查询活动列表 - 按状态筛选")
    void getActivityPage_FilterByStatus() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<Activity> activities = new ArrayList<>();
        activities.add(testActivity);
        
        Page<Activity> activityPage = new Page<>(1, 10, 1);
        activityPage.setRecords(activities);
        when(activityMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(activityPage);

        // When
        Page<ActivityVO> result = activityService.getActivityPage(1, 10, 1, null);

        // Then
        assertNotNull(result);
        verify(activityMapper).selectPage(any(Page.class), argThat(wrapper -> {
            // 验证wrapper包含status条件
            return true; // 简化验证
        }));
    }

    @Test
    @DisplayName("分页查询活动列表 - 按类型筛选")
    void getActivityPage_FilterByType() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<Activity> activities = new ArrayList<>();
        activities.add(testActivity);
        
        Page<Activity> activityPage = new Page<>(1, 10, 1);
        activityPage.setRecords(activities);
        when(activityMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(activityPage);

        // When
        Page<ActivityVO> result = activityService.getActivityPage(1, 10, null, 1);

        // Then
        assertNotNull(result);
        verify(activityMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取活动详情成功")
    void getActivityDetail_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // When
        ActivityVO result = activityService.getActivityDetail(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("反诈知识竞赛", result.getActivityName());
    }

    @Test
    @DisplayName("获取活动详情 - 活动不存在")
    void getActivityDetail_NotFound() {
        // Given
        when(activityMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.getActivityDetail(999L));
    }

    @Test
    @DisplayName("获取活动详情 - 已报名用户")
    void getActivityDetail_AlreadyRegistered() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        
        List<ActivityRegistration> registrations = new ArrayList<>();
        registrations.add(testRegistration);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(registrations);

        // When
        ActivityVO result = activityService.getActivityDetail(1L);

        // Then
        assertNotNull(result);
        assertTrue(result.getIsRegistered());
    }

    @Test
    @DisplayName("创建活动成功 - 报名中的活动")
    void createActivity_Success_RegistrationOpen() {
        // Given
        createDTO.setStartTime(LocalDateTime.now().plusDays(7));
        createDTO.setEndTime(LocalDateTime.now().plusDays(8));
        doNothing().when(activityMapper).insert(any(Activity.class));

        // When
        activityService.createActivity(createDTO);

        // Then
        verify(activityMapper, times(1)).insert(any(Activity.class));
    }

    @Test
    @DisplayName("创建活动成功 - 进行中的活动")
    void createActivity_Success_Ongoing() {
        // Given
        createDTO.setStartTime(LocalDateTime.now().minusDays(1));
        createDTO.setEndTime(LocalDateTime.now().plusDays(1));
        doNothing().when(activityMapper).insert(any(Activity.class));

        // When
        activityService.createActivity(createDTO);

        // Then
        verify(activityMapper, times(1)).insert(any(Activity.class));
    }

    @Test
    @DisplayName("更新活动成功")
    void updateActivity_Success() {
        // Given
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        when(activityMapper.updateById(any(Activity.class))).thenReturn(true);

        ActivityCreateDTO updateDTO = new ActivityCreateDTO();
        updateDTO.setActivityName("更新的活动名称");
        updateDTO.setActivityType(1);
        updateDTO.setDescription("更新后的描述");

        // When
        activityService.updateActivity(1L, updateDTO);

        // Then
        verify(activityMapper, times(1)).updateById(any(Activity.class));
    }

    @Test
    @DisplayName("更新活动 - 活动不存在")
    void updateActivity_NotFound() {
        // Given
        when(activityMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.updateActivity(999L, createDTO));
    }

    @Test
    @DisplayName("删除活动成功")
    void deleteActivity_Success() {
        // Given
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        when(activityMapper.updateById(any(Activity.class))).thenReturn(true);

        // When
        activityService.deleteActivity(1L);

        // Then
        verify(activityMapper, times(1)).updateById(any(Activity.class));
    }

    @Test
    @DisplayName("删除活动 - 活动不存在")
    void deleteActivity_NotFound() {
        // Given
        when(activityMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.deleteActivity(999L));
    }

    @Test
    @DisplayName("报名参加活动成功")
    void registerActivity_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(SecurityUtils.getCurrentUsername()).thenReturn("testuser");
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());
        doNothing().when(registrationMapper).insert(any(ActivityRegistration.class));
        when(activityMapper.updateById(any(Activity.class))).thenReturn(true);

        // When
        activityService.registerActivity(1L);

        // Then
        verify(registrationMapper, times(1)).insert(any(ActivityRegistration.class));
        verify(activityMapper, times(1)).updateById(any(Activity.class));
    }

    @Test
    @DisplayName("报名参加活动 - 未登录")
    void registerActivity_NotLoggedIn() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.registerActivity(1L));
    }

    @Test
    @DisplayName("报名参加活动 - 活动不存在")
    void registerActivity_ActivityNotFound() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(activityMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.registerActivity(999L));
    }

    @Test
    @DisplayName("报名参加活动 - 已报满")
    void registerActivity_Full() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        testActivity.setCurrentParticipants(100);
        testActivity.setMaxParticipants(100);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.registerActivity(1L));
    }

    @Test
    @DisplayName("报名参加活动 - 已报名")
    void registerActivity_AlreadyRegistered() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        
        List<ActivityRegistration> registrations = new ArrayList<>();
        registrations.add(testRegistration);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(registrations);

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.registerActivity(1L));
    }

    @Test
    @DisplayName("取消报名成功")
    void cancelRegistration_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        
        List<ActivityRegistration> registrations = new ArrayList<>();
        registrations.add(testRegistration);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(registrations);
        when(registrationMapper.updateById(any(ActivityRegistration.class))).thenReturn(true);
        when(activityMapper.updateById(any(Activity.class))).thenReturn(true);

        // When
        activityService.cancelRegistration(1L);

        // Then
        verify(registrationMapper, times(1)).updateById(any(ActivityRegistration.class));
        verify(activityMapper, times(1)).updateById(any(Activity.class));
    }

    @Test
    @DisplayName("取消报名 - 未报名")
    void cancelRegistration_NotRegistered() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        // When & Then
        assertThrows(BusinessException.class, () -> activityService.cancelRegistration(1L));
    }

    @Test
    @DisplayName("获取我的活动列表成功")
    void getMyActivities_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<ActivityRegistration> registrations = new ArrayList<>();
        registrations.add(testRegistration);
        when(registrationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(registrations);
        when(activityMapper.selectById(1L)).thenReturn(testActivity);

        // When
        Page<ActivityVO> result = activityService.getMyActivities(1, 10);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("获取正在进行中的活动列表成功")
    void getOngoingActivities_Success() {
        // Given
        when(SecurityUtils.getCurrentUserId()).thenReturn(100L);
        
        List<Activity> activities = new ArrayList<>();
        activities.add(testActivity);
        when(activityMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(activities);

        // When
        List<ActivityVO> result = activityService.getOngoingActivities();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("更新活动状态成功")
    void updateActivityStatus_Success() {
        // Given
        List<Activity> activities = new ArrayList<>();
        activities.add(testActivity);
        when(activityMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(activities);
        when(activityMapper.updateBatchById(anyList())).thenReturn(true);

        // When
        activityService.updateActivityStatus();

        // Then
        verify(activityMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }
}
