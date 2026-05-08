package com.anti.fraud.modules.classroom.service.impl;

import com.anti.fraud.modules.classroom.dto.ClassTaskDTO;
import com.anti.fraud.modules.classroom.dto.TaskProgressDTO;
import com.anti.fraud.modules.classroom.entity.ClassInfo;
import com.anti.fraud.modules.classroom.entity.ClassStudent;
import com.anti.fraud.modules.classroom.entity.ClassTask;
import com.anti.fraud.modules.classroom.entity.ClassTaskProgress;
import com.anti.fraud.modules.classroom.mapper.ClassInfoMapper;
import com.anti.fraud.modules.classroom.mapper.ClassStudentMapper;
import com.anti.fraud.modules.classroom.mapper.ClassTaskMapper;
import com.anti.fraud.modules.classroom.mapper.ClassTaskProgressMapper;
import com.anti.fraud.modules.classroom.service.ClassService;
import com.anti.fraud.modules.classroom.service.ClassTaskService;
import com.anti.fraud.modules.classroom.vo.ClassTaskProgressVO;
import com.anti.fraud.modules.classroom.vo.ClassTaskStatsVO;
import com.anti.fraud.modules.classroom.vo.ClassTaskVO;
import com.anti.fraud.modules.classroom.vo.StudentRankVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 班级任务服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClassTaskServiceImpl extends ServiceImpl<ClassTaskMapper, ClassTask> implements ClassTaskService {

    private final ClassTaskMapper classTaskMapper;
    private final ClassTaskProgressMapper progressMapper;
    private final ClassStudentMapper classStudentMapper;
    private final ClassInfoMapper classInfoMapper;
    private final ClassService classService;

    private static final Map<Integer, String> TASK_TYPE_MAP = Map.of(
            1, "知识学习",
            2, "测试",
            3, "演练"
    );

    private static final Map<Integer, String> STATUS_MAP = Map.of(
            0, "草稿",
            1, "已发布",
            2, "已结束"
    );

    private static final Map<Integer, String> PROGRESS_STATUS_MAP = Map.of(
            0, "未开始",
            1, "进行中",
            2, "已完成"
    );

    @Override
    @Transactional
    public ClassTaskDTO saveTask(ClassTaskDTO dto, Long teacherId, String teacherName) {
        ClassTask task = new ClassTask();
        
        if (dto.getId() != null) {
            // 更新
            task = classTaskMapper.selectById(dto.getId());
            if (task == null) {
                throw new RuntimeException("任务不存在");
            }
            if (!task.getTeacherId().equals(teacherId)) {
                throw new RuntimeException("无权修改此任务");
            }
        } else {
            // 新建
            task.setTeacherId(teacherId);
            task.setTeacherName(teacherName);
            task.setCreateTime(LocalDateTime.now());
            task.setStatus(0); // 草稿
        }

        task.setClassId(dto.getClassId());
        task.setTaskTitle(dto.getTaskTitle());
        task.setTaskDesc(dto.getTaskDesc());
        task.setTaskType(dto.getTaskType());
        task.setContentId(dto.getContentId());
        task.setContentTitle(dto.getContentTitle());
        task.setDeadline(dto.getDeadline());
        task.setRequired(dto.getRequired() != null ? dto.getRequired() : true);
        task.setUpdateTime(LocalDateTime.now());

        if (dto.getId() != null) {
            classTaskMapper.updateById(task);
        } else {
            classTaskMapper.insert(task);
        }

        return dto;
    }

    @Override
    @Transactional
    public void publishTask(Long taskId) {
        ClassTask task = classTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 验证教师权限
        ClassInfo classInfo = classInfoMapper.selectById(task.getClassId());
        if (classInfo == null || !classInfo.getTeacherId().equals(task.getTeacherId())) {
            throw new RuntimeException("只有班主任才能发布任务");
        }

        task.setStatus(1); // 已发布
        task.setUpdateTime(LocalDateTime.now());
        classTaskMapper.updateById(task);

        // 为班级所有学生创建进度记录
        List<ClassStudent> students = classStudentMapper.selectByClassId(task.getClassId());
        for (ClassStudent student : students) {
            ClassTaskProgress progress = new ClassTaskProgress();
            progress.setTaskId(taskId);
            progress.setStudentId(student.getStudentId());
            progress.setStudentName(student.getStudentName());
            progress.setProgress(0);
            progress.setStatus(0);
            progress.setCreateTime(LocalDateTime.now());
            progress.setUpdateTime(LocalDateTime.now());
            
            // 检查是否已存在
            ClassTaskProgress existing = progressMapper.selectByTaskAndStudent(taskId, student.getStudentId());
            if (existing == null) {
                progressMapper.insert(progress);
            }
        }

        log.info("任务已发布: taskId={}, classId={}, studentCount={}", taskId, task.getClassId(), students.size());
    }

    @Override
    @Transactional
    public void deleteTask(Long taskId) {
        ClassTask task = classTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        
        // 删除任务
        classTaskMapper.deleteById(taskId);
        
        // 删除相关进度记录
        LambdaQueryWrapper<ClassTaskProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassTaskProgress::getTaskId, taskId);
        progressMapper.delete(wrapper);
        
        log.info("任务已删除: taskId={}", taskId);
    }

    @Override
    public List<ClassTaskVO> getClassTasks(Long classId) {
        List<ClassTask> tasks = classTaskMapper.selectByClassId(classId);
        return tasks.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public ClassTaskVO getTaskDetail(Long taskId) {
        ClassTask task = classTaskMapper.selectById(taskId);
        if (task == null) {
            return null;
        }
        return convertToVO(task);
    }

    @Override
    public List<ClassTaskProgressVO> getMyTasks(Long classId, Long studentId) {
        List<ClassTask> tasks = classTaskMapper.selectPublishedByClassId(classId);
        List<ClassTaskProgressVO> result = new ArrayList<>();

        for (ClassTask task : tasks) {
            ClassTaskProgress progress = progressMapper.selectByTaskAndStudent(task.getId(), studentId);
            
            ClassTaskProgressVO vo = new ClassTaskProgressVO();
            vo.setId(progress != null ? progress.getId() : null);
            vo.setTaskId(task.getId());
            vo.setTaskTitle(task.getTaskTitle());
            vo.setTaskType(task.getTaskType());
            vo.setTaskTypeName(TASK_TYPE_MAP.getOrDefault(task.getTaskType(), "未知"));
            vo.setContentId(task.getContentId());
            vo.setContentTitle(task.getContentTitle());
            vo.setDeadline(task.getDeadline());
            vo.setRequired(task.getRequired());
            
            if (progress != null) {
                vo.setProgress(progress.getProgress());
                vo.setStatus(progress.getStatus());
                vo.setStatusName(PROGRESS_STATUS_MAP.getOrDefault(progress.getStatus(), "未知"));
                vo.setStartTime(progress.getStartTime());
                vo.setCompleteTime(progress.getCompleteTime());
                vo.setScore(progress.getScore());
            } else {
                vo.setProgress(0);
                vo.setStatus(0);
                vo.setStatusName("未开始");
            }
            
            // 检查是否超时
            if (task.getDeadline() != null && LocalDateTime.now().isAfter(task.getDeadline())) {
                vo.setOverdue(vo.getStatus() != 2);
            } else {
                vo.setOverdue(false);
            }
            
            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional
    public void updateProgress(TaskProgressDTO dto, Long studentId) {
        ClassTask task = classTaskMapper.selectById(dto.getTaskId());
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        ClassTaskProgress progress = progressMapper.selectByTaskAndStudent(dto.getTaskId(), studentId);
        if (progress == null) {
            progress = new ClassTaskProgress();
            progress.setTaskId(dto.getTaskId());
            progress.setStudentId(studentId);
            progress.setStartTime(LocalDateTime.now());
            progress.setCreateTime(LocalDateTime.now());
        }

        progress.setProgress(dto.getProgress());
        progress.setUpdateTime(LocalDateTime.now());

        // 判断状态
        if (dto.getProgress() >= 100) {
            progress.setStatus(2); // 已完成
            progress.setCompleteTime(LocalDateTime.now());
        } else if (dto.getProgress() > 0) {
            progress.setStatus(1); // 进行中
        }

        if (dto.getScore() != null) {
            progress.setScore(dto.getScore());
        }

        if (progress.getId() == null) {
            progressMapper.insert(progress);
        } else {
            progressMapper.updateById(progress);
        }

        log.info("进度已更新: taskId={}, studentId={}, progress={}", dto.getTaskId(), studentId, dto.getProgress());
    }

    @Override
    public ClassTaskStatsVO getTaskStats(Long taskId) {
        ClassTask task = classTaskMapper.selectById(taskId);
        if (task == null) {
            return null;
        }

        List<ClassTaskProgress> progressList = progressMapper.selectByTaskId(taskId);
        int totalCount = progressList.size();
        int completedCount = 0;
        int inProgressCount = 0;
        int notStartedCount = 0;
        int totalScore = 0;
        int maxScore = 0;
        int minScore = Integer.MAX_VALUE;

        List<StudentRankVO> rankings = new ArrayList<>();

        for (ClassTaskProgress progress : progressList) {
            switch (progress.getStatus()) {
                case 2 -> completedCount++;
                case 1 -> inProgressCount++;
                default -> notStartedCount++;
            }

            if (progress.getScore() != null) {
                totalScore += progress.getScore();
                maxScore = Math.max(maxScore, progress.getScore());
                minScore = Math.min(minScore, progress.getScore());

                StudentRankVO rank = new StudentRankVO();
                rank.setStudentId(progress.getStudentId());
                rank.setStudentName(progress.getStudentName());
                rank.setProgress(progress.getProgress());
                rank.setScore(progress.getScore());
                if (progress.getCompleteTime() != null) {
                    rank.setCompleteTime(progress.getCompleteTime().toString());
                }
                rankings.add(rank);
            }
        }

        // 按分数排序
        rankings.sort((a, b) -> b.getScore().compareTo(a.getScore()));
        for (int i = 0; i < rankings.size(); i++) {
            rankings.get(i).setRank(i + 1);
        }

        ClassTaskStatsVO stats = new ClassTaskStatsVO();
        stats.setTaskId(taskId);
        stats.setTaskTitle(task.getTaskTitle());
        stats.setTaskType(task.getTaskType());
        stats.setTotalCount(totalCount);
        stats.setCompletedCount(completedCount);
        stats.setInProgressCount(inProgressCount);
        stats.setNotStartedCount(notStartedCount);
        stats.setCompletionRate(totalCount > 0 ? (double) completedCount / totalCount * 100 : 0);
        stats.setAverageScore(completedCount > 0 ? (double) totalScore / completedCount : 0);
        stats.setHighestScore(maxScore > 0 ? maxScore : 0);
        stats.setLowestScore(minScore < Integer.MAX_VALUE ? minScore : 0);
        stats.setRankings(rankings);

        return stats;
    }

    @Override
    public boolean verifyTeacherPermission(Long taskId, Long teacherId) {
        ClassTask task = classTaskMapper.selectById(taskId);
        if (task == null) {
            return false;
        }
        return task.getTeacherId().equals(teacherId);
    }

    private ClassTaskVO convertToVO(ClassTask task) {
        ClassTaskVO vo = new ClassTaskVO();
        vo.setId(task.getId());
        vo.setClassId(task.getClassId());
        vo.setTeacherId(task.getTeacherId());
        vo.setTeacherName(task.getTeacherName());
        vo.setTaskTitle(task.getTaskTitle());
        vo.setTaskDesc(task.getTaskDesc());
        vo.setTaskType(task.getTaskType());
        vo.setTaskTypeName(TASK_TYPE_MAP.getOrDefault(task.getTaskType(), "未知"));
        vo.setContentId(task.getContentId());
        vo.setContentTitle(task.getContentTitle());
        vo.setDeadline(task.getDeadline());
        vo.setRequired(task.getRequired());
        vo.setStatus(task.getStatus());
        vo.setStatusName(STATUS_MAP.getOrDefault(task.getStatus(), "未知"));
        vo.setCreateTime(task.getCreateTime());

        // 统计完成情况
        int total = progressMapper.countTotalByTaskId(task.getId());
        int completed = progressMapper.countCompletedByTaskId(task.getId());
        vo.setTotalCount(total);
        vo.setCompletedCount(completed);
        vo.setCompletionRate(total > 0 ? (double) completed / total * 100 : 0);

        return vo;
    }
}
