package com.anti.fraud.modules.classroom.mapper;

import com.anti.fraud.modules.classroom.entity.ClassTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 班级任务Mapper
 */
@Mapper
public interface ClassTaskMapper extends BaseMapper<ClassTask> {

    /**
     * 查询班级任务列表
     */
    @Select("SELECT * FROM class_task WHERE class_id = #{classId} ORDER BY create_time DESC")
    List<ClassTask> selectByClassId(@Param("classId") Long classId);

    /**
     * 查询班级已发布任务
     */
    @Select("SELECT * FROM class_task WHERE class_id = #{classId} AND status = 1 ORDER BY deadline ASC")
    List<ClassTask> selectPublishedByClassId(@Param("classId") Long classId);

    /**
     * 统计班级任务总数
     */
    @Select("SELECT COUNT(*) FROM class_task WHERE class_id = #{classId}")
    int countByClassId(@Param("classId") Long classId);
}
