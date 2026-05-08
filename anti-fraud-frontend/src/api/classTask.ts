// 班级任务API
import request from './request'

// 获取班级任务列表
export function getClassTasks(classId) {
  return request({
    url: `/api/class/task/list/${classId}`,
    method: 'get'
  })
}

// 获取任务详情
export function getTaskDetail(taskId) {
  return request({
    url: `/api/class/task/detail/${taskId}`,
    method: 'get'
  })
}

// 获取我的班级任务
export function getMyTasks(classId) {
  return request({
    url: `/api/class/task/my/${classId}`,
    method: 'get'
  })
}

// 保存任务（创建/更新）
export function saveTask(data) {
  return request({
    url: '/api/class/task/save',
    method: 'post',
    data
  })
}

// 发布任务
export function publishTask(taskId) {
  return request({
    url: `/api/class/task/publish/${taskId}`,
    method: 'post'
  })
}

// 删除任务
export function deleteTask(taskId) {
  return request({
    url: `/api/class/task/${taskId}`,
    method: 'delete'
  })
}

// 更新任务进度
export function updateTaskProgress(data) {
  return request({
    url: '/api/class/task/progress/update',
    method: 'post',
    data
  })
}

// 获取任务统计
export function getTaskStats(taskId) {
  return request({
    url: `/api/class/task/stats/${taskId}`,
    method: 'get'
  })
}
