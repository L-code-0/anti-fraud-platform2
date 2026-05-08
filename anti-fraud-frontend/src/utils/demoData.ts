/**
 * 演示数据生成器
 * 用于答辩展示时快速生成模拟数据
 */

import { generateDemoData as generateBackendDemoData } from '@/api/dashboard'

/**
 * 生成指定范围内的随机数
 */
export function randomInt(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

/**
 * 生成随机日期
 */
export function randomDate(startDate: Date, endDate: Date): Date {
  const start = startDate.getTime()
  const end = endDate.getTime()
  return new Date(start + Math.random() * (end - start))
}

/**
 * 生成随机用户数据
 */
export function generateUsers(count: number) {
  const users = []
  const roles = ['学生', '教师', '管理员']
  const departments = ['计算机学院', '信息学院', '软件学院', '数学学院']
  
  for (let i = 0; i < count; i++) {
    users.push({
      id: `user_${Date.now()}_${i}`,
      username: `demo_user_${randomInt(1000, 9999)}`,
      realName: `用户${i + 1}`,
      role: roles[randomInt(0, roles.length - 1)],
      department: departments[randomInt(0, departments.length - 1)],
      email: `user${i + 1}@demo.com`,
      phone: `138${randomInt(10000000, 99999999)}`,
      status: randomInt(0, 10) > 2 ? 'active' : 'inactive',
      createTime: randomDate(new Date('2025-01-01'), new Date()),
      lastLoginTime: randomDate(new Date('2025-06-01'), new Date())
    })
  }
  
  return users
}

/**
 * 生成随机知识数据
 */
export function generateKnowledge(count: number) {
  const knowledge = []
  const categories = ['电信诈骗', '网络诈骗', '金融诈骗', '情感诈骗', '求职诈骗', '冒充诈骗']
  const difficulties = ['入门', '基础', '进阶', '高级']
  
  for (let i = 0; i < count; i++) {
    knowledge.push({
      id: `knowledge_${Date.now()}_${i}`,
      title: `反诈知识文章_${i + 1}`,
      category: categories[randomInt(0, categories.length - 1)],
      difficulty: difficulties[randomInt(0, difficulties.length - 1)],
      views: randomInt(100, 5000),
      likes: randomInt(10, 500),
      favorites: randomInt(5, 200),
      createTime: randomDate(new Date('2025-01-01'), new Date()),
      author: `管理员${randomInt(1, 5)}`
    })
  }
  
  return knowledge
}

/**
 * 生成随机测试数据
 */
export function generateTests(count: number) {
  const tests = []
  
  for (let i = 0; i < count; i++) {
    const score = randomInt(30, 100)
    tests.push({
      id: `test_${Date.now()}_${i}`,
      userId: `user_${randomInt(1, 100)}`,
      paperName: `反诈知识测试${randomInt(1, 10)}`,
      score: score,
      passStatus: score >= 60 ? 'pass' : 'fail',
      correctRate: randomInt(30, 100),
      timeSpent: randomInt(300, 3600), // 秒
      submitTime: randomDate(new Date('2025-06-01'), new Date())
    })
  }
  
  return tests
}

/**
 * 生成随机学习记录
 */
export function generateLearningRecords(count: number) {
  const records = []
  const actions = ['read', 'video', 'practice', 'test']
  const actionNames = { read: '阅读', video: '观看视频', practice: '练习', test: '测试' }
  
  for (let i = 0; i < count; i++) {
    const action = actions[randomInt(0, actions.length - 1)]
    records.push({
      id: `learning_${Date.now()}_${i}`,
      userId: `user_${randomInt(1, 100)}`,
      action: action,
      actionName: actionNames[action as keyof typeof actionNames],
      knowledgeId: `knowledge_${randomInt(1, 50)}`,
      knowledgeTitle: `反诈知识文章_${randomInt(1, 50)}`,
      duration: randomInt(60, 3600), // 秒
      progress: randomInt(0, 100),
      completed: randomInt(0, 10) > 3,
      createTime: randomDate(new Date('2025-06-01'), new Date())
    })
  }
  
  return records
}

/**
 * 生成举报数据
 */
export function generateReports(count: number) {
  const reports = []
  const types = ['刷单返利', '虚假投资', '冒充客服', '网络贷款', '杀猪盘', '游戏交易']
  const statuses = ['pending', 'processing', 'resolved', 'rejected']
  const statusNames = { pending: '待处理', processing: '处理中', resolved: '已解决', rejected: '已驳回' }
  
  for (let i = 0; i < count; i++) {
    const status = statuses[randomInt(0, statuses.length - 1)]
    reports.push({
      id: `report_${Date.now()}_${i}`,
      type: types[randomInt(0, types.length - 1)],
      title: `举报：${types[randomInt(0, types.length - 1)]}诈骗`,
      description: '详细描述...',
      reporterId: `user_${randomInt(1, 100)}`,
      status: status,
      statusName: statusNames[status as keyof typeof statusNames],
      reportTime: randomDate(new Date('2025-06-01'), new Date()),
      handleTime: status !== 'pending' ? randomDate(new Date('2025-06-01'), new Date()) : null
    })
  }
  
  return reports
}

/**
 * 生成图表数据
 */
export function generateChartData(type: 'line' | 'bar' | 'pie' | 'radar', days: number = 7) {
  const labels = []
  const data = []
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    labels.push(`${date.getMonth() + 1}/${date.getDate()}`)
    data.push(randomInt(100, 500))
  }
  
  if (type === 'pie') {
    return {
      labels: ['知识学习', '视频学习', '在线测试', '情景演练'],
      data: [35, 25, 20, 20]
    }
  }
  
  if (type === 'radar') {
    return {
      labels: ['学习效率', '测试成绩', '防骗意识', '参与度', '完成率'],
      data: [randomInt(60, 95), randomInt(60, 95), randomInt(60, 95), randomInt(60, 95), randomInt(60, 95)]
    }
  }
  
  return { labels, data }
}

/**
 * 调用后端API生成演示数据
 */
export async function generateDemoData(params: {
  userCount?: number
  knowledgeCount?: number
  testCount?: number
  learningCount?: number
}) {
  try {
    const res = await generateBackendDemoData(
      params.userCount || 100,
      params.knowledgeCount || 50,
      params.testCount || 200,
      params.learningCount || 500
    )
    
    if (res.code === 200) {
      return {
        success: true,
        data: res.data,
        message: '演示数据生成成功'
      }
    } else {
      return {
        success: false,
        message: res.message || '生成失败'
      }
    }
  } catch (error) {
    return {
      success: false,
      message: '网络错误，请重试'
    }
  }
}

export default {
  randomInt,
  randomDate,
  generateUsers,
  generateKnowledge,
  generateTests,
  generateLearningRecords,
  generateReports,
  generateChartData,
  generateDemoData
}
