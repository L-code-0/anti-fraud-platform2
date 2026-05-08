/**
 * 数据大屏API
 * 提供答辩展示所需的数据接口
 */

import request from '@/utils/request'

/**
 * 获取首页数据大屏概览
 */
export function getDashboardOverview() {
  return request({
    url: '/api/dashboard/overview',
    method: 'get'
  })
}

/**
 * 获取学习人数趋势
 * @param dimension 时间维度: day/week/month
 * @param limit 查询数量
 */
export function getLearningTrend(dimension: string, limit: number = 30) {
  return request({
    url: '/api/dashboard/learning-trend',
    method: 'get',
    params: { dimension, limit }
  })
}

/**
 * 获取任务完成率统计
 */
export function getTaskCompletion() {
  return request({
    url: '/api/dashboard/task-completion',
    method: 'get'
  })
}

/**
 * 获取知识分类学习占比
 */
export function getKnowledgeCategory() {
  return request({
    url: '/api/dashboard/knowledge-category-ratio',
    method: 'get'
  })
}

/**
 * 获取测试成绩分布统计
 * @param type 统计类型: all/recent
 */
export function getTestScoreDistribution(type: string = 'all') {
  return request({
    url: '/api/dashboard/test-score-distribution',
    method: 'get',
    params: { type }
  })
}

/**
 * 获取用户活跃度统计
 */
export function getUserActivity() {
  return request({
    url: '/api/dashboard/user-activity',
    method: 'get'
  })
}

/**
 * 获取诈骗类型分布统计
 */
export function getFraudTypeDistribution() {
  return request({
    url: '/api/dashboard/fraud-type-distribution',
    method: 'get'
  })
}

/**
 * 获取实时数据
 */
export function getRealtimeData() {
  return request({
    url: '/api/dashboard/realtime',
    method: 'get'
  })
}

/**
 * 获取时间段统计
 */
export function getTimePeriodStats() {
  return request({
    url: '/api/dashboard/time-period-stats',
    method: 'get'
  })
}

/**
 * 生成演示数据
 * @param userCount 用户数量
 * @param knowledgeCount 知识数量
 * @param testCount 测试记录数量
 * @param learningCount 学习记录数量
 */
export function generateDemoData(userCount: number = 100, knowledgeCount: number = 50, 
                                 testCount: number = 200, learningCount: number = 500) {
  return request({
    url: '/api/dashboard/generate-demo-data',
    method: 'post',
    params: { userCount, knowledgeCount, testCount, learningCount }
  })
}
