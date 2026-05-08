package com.anti.fraud.modules.learning.mapper;

import com.anti.fraud.modules.learning.entity.WatchRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 视频观看记录Mapper
 */
@Mapper
public interface WatchRecordMapper extends BaseMapper<WatchRecord> {

    /**
     * 查询用户对某内容的观看记录
     */
    @Select("SELECT * FROM watch_record WHERE user_id = #{userId} AND content_id = #{contentId}")
    WatchRecord selectByUserAndContent(@Param("userId") Long userId, @Param("contentId") Long contentId);

    /**
     * 更新观看进度
     */
    @Update("UPDATE watch_record SET current_position = #{position}, last_watch_time = NOW(), " +
            "completed = IF(#{position} / duration > 0.9, TRUE, FALSE), update_time = NOW() " +
            "WHERE user_id = #{userId} AND content_id = #{contentId}")
    int updateProgress(@Param("userId") Long userId, @Param("contentId") Long contentId, 
                       @Param("position") Integer position);

    /**
     * 标记为已完成
     */
    @Update("UPDATE watch_record SET completed = TRUE, progress = 100, update_time = NOW() " +
            "WHERE user_id = #{userId} AND content_id = #{contentId}")
    int markCompleted(@Param("userId") Long userId, @Param("contentId") Long contentId);
}
