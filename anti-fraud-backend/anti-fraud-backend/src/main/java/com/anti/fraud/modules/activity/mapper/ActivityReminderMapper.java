package com.anti.fraud.modules.activity.mapper;

import com.anti.fraud.modules.activity.entity.ActivityReminder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 活动提醒Mapper
 */
@Mapper
public interface ActivityReminderMapper extends BaseMapper<ActivityReminder> {

    /**
     * 查询特定活动和用户的提醒
     */
    @Select("SELECT * FROM activity_reminder WHERE activity_id = #{activityId} AND user_id = #{userId} AND remind_type = #{remindType}")
    ActivityReminder selectByActivityAndUserAndType(@Param("activityId") Long activityId,
                                                     @Param("userId") Long userId,
                                                     @Param("remindType") Integer remindType);
}
