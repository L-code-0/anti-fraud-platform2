package com.anti.fraud.modules.classroom.mapper;

import com.anti.fraud.modules.classroom.entity.ClassTaskProgress;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 班级任务进度Mapper
 */
@Mapper
public interface ClassTaskProgressMapper extends BaseMapper<ClassTaskProgress> {

    /**
     * 查询学生任务进度
     */
    @Select("SELECT * FROM class_task_progress WHERE task_id = #{taskId} AND student_id = #{studentId}")
    ClassTaskProgress selectByTaskAndStudent(@Param("taskId") Long taskId, @Param("studentId") Long studentId);

    /**
     * 查询班级任务所有学生进度
     */
    @Select("SELECT * FROM class_task_progress WHERE task_id = #{taskId}")
    List<ClassTaskProgress> selectByTaskId(@Param("taskId") Long taskId);

    /**
     * 查询学生所有班级任务进度
     */
    @Select("SELECT * FROM class_task_progress WHERE student_id = #{studentId}")
    List<ClassTaskProgress> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 统计任务完成人数
     */
    @Select("SELECT COUNT(*) FROM class_task_progress WHERE task_id = #{taskId} AND status = 2")
    int countCompletedByTaskId(@Param("taskId") Long taskId);

    /**
     * 统计任务总人数
     */
    @Select("SELECT COUNT(*) FROM class_task_progress WHERE task_id = #{taskId}")
    int countTotalByTaskId(@Param("taskId") Long taskId);

    /**
     * 更新进度
     */
    @Update("UPDATE class_task_progress SET progress = #{progress}, status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateProgress(@Param("id") Long id, @Param("progress") Integer progress, @Param("status") Integer status);
}
