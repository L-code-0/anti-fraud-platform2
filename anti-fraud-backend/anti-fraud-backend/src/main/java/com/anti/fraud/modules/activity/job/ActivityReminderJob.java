package com.anti.fraud.modules.activity.job;

import com.anti.fraud.modules.activity.entity.Activity;
import com.anti.fraud.modules.activity.entity.ActivityRegistration;
import com.anti.fraud.modules.activity.entity.ActivityReminder;
import com.anti.fraud.modules.activity.mapper.ActivityMapper;
import com.anti.fraud.modules.activity.mapper.ActivityRegistrationMapper;
import com.anti.fraud.modules.activity.mapper.ActivityReminderMapper;
import com.anti.fraud.modules.activity.service.ActivityService;
import com.anti.fraud.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动提醒定时任务
 * 在活动开始前24小时和1小时发送提醒
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ActivityReminderJob {

    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper registrationMapper;
    private final ActivityReminderMapper reminderMapper;
    private final NotificationService notificationService;

    /**
     * 每分钟执行一次，检查需要发送的提醒
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkAndSendReminders() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("开始检查活动提醒任务: {}", now);

        // 查询待发送的24小时前提醒
        checkAndSend24HourReminders(now);

        // 查询待发送的1小时前提醒
        checkAndSend1HourReminders(now);

        // 自动结束已过期的活动
        autoEndExpiredActivities(now);
    }

    /**
     * 检查并发送24小时前提醒
     */
    private void checkAndSend24HourReminders(LocalDateTime now) {
        LocalDateTime reminderTime = now.plusHours(24);

        // 查找活动开始时间在23-24小时后的活动
        List<Activity> activities = activityMapper.selectActivitiesBetween(
                reminderTime.minusMinutes(30),
                reminderTime.plusMinutes(30)
        );

        for (Activity activity : activities) {
            if (!"LECTURE".equals(activity.getType())) {
                continue;
            }

            // 创建并发送24小时前提醒
            createAndSendReminder(activity, 1, now);
        }
    }

    /**
     * 检查并发送1小时前提醒
     */
    private void checkAndSend1HourReminders(LocalDateTime now) {
        LocalDateTime reminderTime = now.plusHours(1);

        // 查找活动开始时间在30-90分钟后的活动
        List<Activity> activities = activityMapper.selectActivitiesBetween(
                reminderTime.minusMinutes(30),
                reminderTime.plusMinutes(30)
        );

        for (Activity activity : activities) {
            if (!"LECTURE".equals(activity.getType())) {
                continue;
            }

            // 创建并发送1小时前提醒
            createAndSendReminder(activity, 2, now);
        }
    }

    /**
     * 创建并发送提醒
     */
    private void createAndSendReminder(Activity activity, Integer remindType, LocalDateTime now) {
        // 查询已报名用户
        List<ActivityRegistration> registrations = registrationMapper.selectByActivityId(activity.getId());

        for (ActivityRegistration registration : registrations) {
            // 检查是否已发送过该类型提醒
            ActivityReminder existingReminder = reminderMapper.selectByActivityAndUserAndType(
                    activity.getId(), registration.getUserId(), remindType
            );

            if (existingReminder != null && existingReminder.getStatus() == 1) {
                continue; // 已发送，跳过
            }

            // 构建提醒内容
            String title;
            String content;
            if (remindType == 1) {
                title = "活动明天开始";
                content = String.format("您报名的活动「%s」将于明天开始，请提前做好准备！\n活动时间：%s\n活动地点：%s",
                        activity.getTitle(),
                        activity.getStartTime(),
                        activity.getLocation()
                );
            } else {
                title = "活动即将开始";
                content = String.format("您报名的活动「%s」将于1小时后开始，请尽快到达活动地点！\n活动时间：%s\n活动地点：%s",
                        activity.getTitle(),
                        activity.getStartTime(),
                        activity.getLocation()
                );
            }

            // 发送站内信
            try {
                notificationService.sendNotification(
                        registration.getUserId(),
                        title,
                        content,
                        "ACTIVITY_REMINDER"
                );
            } catch (Exception e) {
                log.error("发送提醒失败: activityId={}, userId={}, error={}",
                        activity.getId(), registration.getUserId(), e.getMessage());
            }

            // 更新提醒状态
            if (existingReminder != null) {
                existingReminder.setStatus(1);
                existingReminder.setSendTime(now);
                reminderMapper.updateById(existingReminder);
            } else {
                ActivityReminder reminder = new ActivityReminder();
                reminder.setActivityId(activity.getId());
                reminder.setUserId(registration.getUserId());
                reminder.setRemindType(remindType);
                reminder.setRemindTime(activity.getStartTime().minusHours(remindType == 1 ? 24 : 1));
                reminder.setRemindChannel("站内信");
                reminder.setStatus(1);
                reminder.setSendTime(now);
                reminder.setCreateTime(now);
                reminderMapper.insert(reminder);
            }

            log.info("活动提醒已发送: activityId={}, userId={}, remindType={}",
                    activity.getId(), registration.getUserId(), remindType);
        }
    }

    /**
     * 自动结束已过期的活动
     */
    private void autoEndExpiredActivities(LocalDateTime now) {
        List<Activity> expiredActivities = activityMapper.selectExpiredActivities(now);

        for (Activity activity : expiredActivities) {
            if (activity.getStatus() == 3) { // 已结束
                continue;
            }

            activity.setStatus(3); // 3-已结束
            activity.setEndTime(now);
            activityMapper.updateById(activity);

            log.info("活动已自动结束: activityId={}, title={}", activity.getId(), activity.getTitle());
        }
    }
}
