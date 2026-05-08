package com.anti.fraud.modules.activity.mapper;

import com.anti.fraud.modules.activity.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动Mapper扩展
 */
@Mapper
public interface ActivityMapperExtension {

    /**
     * 查询指定时间范围内的活动
     */
    @Select("SELECT * FROM activity WHERE start_time BETWEEN #{start} AND #{end} AND status IN (1, 2)")
    List<Activity> selectActivitiesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 查询已过期的活动
     */
    @Select("SELECT * FROM activity WHERE end_time < #{now} AND status != 3")
    List<Activity> selectExpiredActivities(@Param("now") LocalDateTime now);
}
