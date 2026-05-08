package com.anti.fraud.modules.classroom.service;

import com.anti.fraud.modules.classroom.dto.ClassTaskDTO;
import com.anti.fraud.modules.classroom.dto.TaskProgressDTO;
import com.anti.fraud.modules.classroom.vo.ClassTaskProgressVO;
import com.anti.fraud.modules.classroom.vo.ClassTaskStatsVO;
import com.anti.fraud.modules.classroom.vo.ClassTaskVO;

import java.util.List;

/**
 * 班级任务服务接口
 */
public interface ClassTaskService {

    /**
     * 创建/更新任务
     */
    ClassTaskDTO saveTask(ClassTaskDTO dto, Long teacherId, String teacherName);

    /**
     * 发布任务
     */
    void publishTask(Long taskId);

    /**
     * 删除任务
     */
    void deleteTask(Long taskId);

    /**
     * 获取班级任务列表
     */
    List<ClassTaskVO> getClassTasks(Long classId);

    /**
     * 获取任务详情
     */
    ClassTaskVO getTaskDetail(Long taskId);

    /**
     * 获取学生的班级任务列表
     */
    List<ClassTaskProgressVO> getMyTasks(Long classId, Long studentId);

    /**
     * 更新任务进度
     */
    void updateProgress(TaskProgressDTO dto, Long studentId);

    /**
     * 获取任务统计
     */
    ClassTaskStatsVO getTaskStats(Long taskId);

    /**
     * 验证教师是否有权限管理该班级任务
     */
    boolean verifyTeacherPermission(Long taskId, Long teacherId);
}
