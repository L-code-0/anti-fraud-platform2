<template>
  <div class="defense-dashboard">
    <!-- 顶部导航 -->
    <header class="dashboard-header">
      <div class="header-content">
        <div class="logo-section">
          <div class="logo-icon">
            <el-icon><Monitor /></el-icon>
          </div>
          <div class="logo-text">
            <h1>高校反诈安全平台</h1>
            <span class="subtitle">数据驾驶舱 - 实时监控大屏</span>
          </div>
        </div>
        <div class="header-actions">
          <el-radio-group v-model="refreshInterval" size="default">
            <el-radio-button :value="0">关闭自动刷新</el-radio-button>
            <el-radio-button :value="5">5秒</el-radio-button>
            <el-radio-button :value="10">10秒</el-radio-button>
            <el-radio-button :value="30">30秒</el-radio-button>
          </el-radio-group>
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
          <el-button @click="handleFullScreen">
            <el-icon><FullScreen /></el-icon>
            全屏
          </el-button>
        </div>
      </div>
      <div class="current-time">{{ currentTime }}</div>
    </header>

    <!-- 核心指标卡片 -->
    <section class="metrics-section">
      <div class="metrics-grid">
        <div class="metric-card primary" @click="showDetail('users')">
          <div class="metric-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="metric-info">
            <span class="metric-value">{{ formatNumber(overview.totalUsers) }}</span>
            <span class="metric-label">平台总用户数</span>
            <span class="metric-trend up">
              <el-icon><Top /></el-icon>
              12.5%
            </span>
          </div>
        </div>

        <div class="metric-card success" @click="showDetail('active')">
          <div class="metric-icon">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="metric-info">
            <span class="metric-value">{{ formatNumber(overview.activeUsersToday) }}</span>
            <span class="metric-label">今日活跃用户</span>
            <span class="metric-trend up">
              <el-icon><Top /></el-icon>
              8.3%
            </span>
          </div>
        </div>

        <div class="metric-card warning" @click="showDetail('knowledge')">
          <div class="metric-icon">
            <el-icon><Reading /></el-icon>
          </div>
          <div class="metric-info">
            <span class="metric-value">{{ formatNumber(overview.totalKnowledge) }}</span>
            <span class="metric-label">知识文章总数</span>
            <span class="metric-trend neutral">
              <el-icon><Minus /></el-icon>
              持平
            </span>
          </div>
        </div>

        <div class="metric-card danger" @click="showDetail('tests')">
          <div class="metric-icon">
            <el-icon><EditPen /></el-icon>
          </div>
          <div class="metric-info">
            <span class="metric-value">{{ formatNumber(overview.totalTests) }}</span>
            <span class="metric-label">测试参与次数</span>
            <span class="metric-trend up">
              <el-icon><Top /></el-icon>
              15.2%
            </span>
          </div>
        </div>

        <div class="metric-card info" @click="showDetail('score')">
          <div class="metric-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="metric-info">
            <span class="metric-value">{{ overview.avgScore }}分</span>
            <span class="metric-label">平均测试成绩</span>
            <span class="metric-trend up">
              <el-icon><Top /></el-icon>
              3.5%
            </span>
          </div>
        </div>

        <div class="metric-card purple" @click="showDetail('completion')">
          <div class="metric-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="metric-info">
            <span class="metric-value">{{ overview.completionRate }}%</span>
            <span class="metric-label">学习完成率</span>
            <span class="metric-trend up">
              <el-icon><Top /></el-icon>
              5.8%
            </span>
          </div>
        </div>
      </div>
    </section>

    <!-- 图表区域 -->
    <section class="charts-section">
      <!-- 第一行 -->
      <div class="charts-row">
        <!-- 学习人数趋势 -->
        <div class="chart-card wide">
          <div class="chart-header">
            <h3>📈 学习人数趋势</h3>
            <div class="chart-actions">
              <el-radio-group v-model="trendDimension" size="small" @change="loadTrendData">
                <el-radio-button value="day">日</el-radio-button>
                <el-radio-button value="week">周</el-radio-button>
                <el-radio-button value="month">月</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>

        <!-- 任务完成率 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3>📊 任务完成率</h3>
          </div>
          <div ref="completionChartRef" class="chart-container"></div>
        </div>
      </div>

      <!-- 第二行 -->
      <div class="charts-row">
        <!-- 知识分类占比 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3>📚 知识分类学习占比</h3>
          </div>
          <div ref="categoryChartRef" class="chart-container"></div>
        </div>

        <!-- 测试成绩分布 -->
        <div class="chart-card wide">
          <div class="chart-header">
            <h3>🎯 测试成绩分布</h3>
          </div>
          <div ref="scoreChartRef" class="chart-container"></div>
        </div>
      </div>

      <!-- 第三行 -->
      <div class="charts-row">
        <!-- 诈骗类型分布 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3>⚠️ 诈骗类型分布</h3>
          </div>
          <div ref="fraudChartRef" class="chart-container"></div>
        </div>

        <!-- 用户活跃度 -->
        <div class="chart-card">
          <div class="chart-header">
            <h3>👥 用户活跃度</h3>
          </div>
          <div ref="activityChartRef" class="chart-container"></div>
        </div>

        <!-- 实时数据 -->
        <div class="chart-card realtime">
          <div class="chart-header">
            <h3>⚡ 实时数据</h3>
          </div>
          <div class="realtime-content">
            <div class="realtime-item">
              <span class="realtime-label">当前在线</span>
              <span class="realtime-value">{{ realtimeData.currentOnline }}</span>
            </div>
            <div class="realtime-item">
              <span class="realtime-label">今日新增</span>
              <span class="realtime-value success">{{ realtimeData.todayNewUsers }}</span>
            </div>
            <div class="realtime-item">
              <span class="realtime-label">今日活跃</span>
              <span class="realtime-value">{{ realtimeData.todayActiveUsers }}</span>
            </div>
            <div class="realtime-item">
              <span class="realtime-label">今日学习时长</span>
              <span class="realtime-value">{{ realtimeData.todayLearningHours }}h</span>
            </div>
            <div class="realtime-item">
              <span class="realtime-label">今日测试</span>
              <span class="realtime-value">{{ realtimeData.todayTestCount }}次</span>
            </div>
            <div class="realtime-item">
              <span class="realtime-label">今日举报</span>
              <span class="realtime-value danger">{{ realtimeData.todayReports }}</span>
            </div>
            <div class="update-time">
              更新时间: {{ realtimeData.updateTime }}
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 底部状态栏 -->
    <footer class="dashboard-footer">
      <div class="footer-content">
        <span>© 2026 高校反诈安全知识普及平台 - 数据驾驶舱</span>
        <span>数据统计周期: 最近30天</span>
        <span>版本: v2.0.0</span>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Monitor, Refresh, FullScreen, User, UserFilled,
  Reading, EditPen, TrendCharts, CircleCheck, Top, Minus
} from '@element-plus/icons-vue'

// API
import { getDashboardOverview, getLearningTrend, getTaskCompletion, 
         getKnowledgeCategory, getTestScoreDistribution, getFraudTypeDistribution,
         getUserActivity, getRealtimeData } from '@/api/dashboard'

// 数据
const overview = ref<any>({
  totalUsers: 0,
  activeUsersToday: 0,
  totalKnowledge: 0,
  totalTests: 0,
  avgScore: 0,
  completionRate: 0
})

const realtimeData = ref<any>({})
const trendDimension = ref('day')
const refreshInterval = ref(10)

// 图表引用
const trendChartRef = ref<HTMLElement>()
const completionChartRef = ref<HTMLElement>()
const categoryChartRef = ref<HTMLElement>()
const scoreChartRef = ref<HTMLElement>()
const fraudChartRef = ref<HTMLElement>()
const activityChartRef = ref<HTMLElement>()

// 图表实例
let trendChart: echarts.ECharts | null = null
let completionChart: echarts.ECharts | null = null
let categoryChart: echarts.ECharts | null = null
let scoreChart: echarts.ECharts | null = null
let fraudChart: echarts.ECharts | null = null
let activityChart: echarts.ECharts | null = null

// 定时器
let refreshTimer: number | null = null
let timeTimer: number | null = null

// 当前时间
const currentTime = ref('')

// 格式化数字
const formatNumber = (num: number) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  return num.toLocaleString()
}

// 加载概览数据
const loadOverview = async () => {
  try {
    const res = await getDashboardOverview()
    if (res.code === 200) {
      overview.value = res.data
    }
  } catch (error) {
    console.error('加载概览数据失败:', error)
  }
}

// 加载趋势数据
const loadTrendData = async () => {
  try {
    const res = await getLearningTrend(trendDimension.value, 30)
    if (res.code === 200) {
      updateTrendChart(res.data)
    }
  } catch (error) {
    console.error('加载趋势数据失败:', error)
  }
}

// 更新趋势图表
const updateTrendChart = (data: any) => {
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value!)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['学习人数', '完成人数'],
      bottom: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.data.map((item: any) => item.date)
    },
    yAxis: {
      type: 'value',
      name: '人数'
    },
    series: [
      {
        name: '学习人数',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        },
        lineStyle: { color: '#409EFF', width: 2 },
        itemStyle: { color: '#409EFF' },
        data: data.data.map((item: any) => item.count)
      },
      {
        name: '完成人数',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.5)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
          ])
        },
        lineStyle: { color: '#67C23A', width: 2 },
        itemStyle: { color: '#67C23A' },
        data: data.data.map((item: any) => item.completion)
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 更新任务完成率图表
const updateCompletionChart = (data: any) => {
  if (!completionChart) {
    completionChart = echarts.init(completionChartRef.value!)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.taskTypes.map((item: any) => item.name),
      axisLabel: { rotate: 30, fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      name: '完成率(%)',
      max: 100
    },
    series: [
      {
        name: '完成率',
        type: 'bar',
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#5470C6' },
            { offset: 1, color: '#91CC75' }
          ]),
          borderRadius: [10, 10, 0, 0]
        },
        data: data.taskTypes.map((item: any) => item.rate)
      }
    ]
  }
  
  completionChart.setOption(option)
}

// 更新知识分类图表
const updateCategoryChart = (data: any) => {
  if (!categoryChart) {
    categoryChart = echarts.init(categoryChartRef.value!)
  }
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { fontSize: 10 }
    },
    series: [
      {
        name: '知识分类',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: { show: false },
        data: data.categories
      }
    ]
  }
  
  categoryChart.setOption(option)
}

// 更新成绩分布图表
const updateScoreChart = (data: any) => {
  if (!scoreChart) {
    scoreChart = echarts.init(scoreChartRef.value!)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.distribution.map((item: any) => item.range)
    },
    yAxis: {
      type: 'value',
      name: '人数'
    },
    series: [
      {
        name: '人数',
        type: 'bar',
        barWidth: '60%',
        itemStyle: {
          color: (params: any) => {
            const colors = ['#FE5F55', '#F9A825', '#7CB342', '#29B6F6', '#7E57C2']
            return colors[params.dataIndex]
          },
          borderRadius: [10, 10, 0, 0]
        },
        data: data.distribution.map((item: any) => item.count)
      }
    ]
  }
  
  scoreChart.setOption(option)
}

// 更新诈骗类型图表
const updateFraudChart = (data: any) => {
  if (!fraudChart) {
    fraudChart = echarts.init(fraudChartRef.value!)
  }
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '2%',
      top: 'center',
      textStyle: { fontSize: 9 }
    },
    series: [
      {
        name: '诈骗类型',
        type: 'pie',
        radius: ['35%', '65%'],
        center: ['40%', '50%'],
        roseType: 'area',
        itemStyle: {
          borderRadius: 5
        },
        label: {
          show: false
        },
        data: data.types
      }
    ]
  }
  
  fraudChart.setOption(option)
}

// 更新用户活跃度图表
const updateActivityChart = (data: any) => {
  if (!activityChart) {
    activityChart = echarts.init(activityChartRef.value!)
  }
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['DAU', 'WAU', 'MAU'],
      bottom: 10
    },
    radar: {
      indicator: [
        { name: 'DAU', max: 15000 },
        { name: 'WAU', max: 15000 },
        { name: 'MAU', max: 15000 },
        { name: '次日留存', max: 100 },
        { name: '7日留存', max: 100 }
      ],
      radius: '60%'
    },
    series: [
      {
        name: '用户活跃度',
        type: 'radar',
        data: [
          {
            value: [data.dau, data.wau, data.mau, data.retention['次日留存'], data.retention['7日留存']],
            name: '活跃度指标',
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            },
            lineStyle: {
              color: '#409EFF'
            },
            itemStyle: {
              color: '#409EFF'
            }
          }
        ]
      }
    ]
  }
  
  activityChart.setOption(option)
}

// 加载实时数据
const loadRealtimeData = async () => {
  try {
    const res = await getRealtimeData()
    if (res.code === 200) {
      realtimeData.value = res.data
    }
  } catch (error) {
    console.error('加载实时数据失败:', error)
  }
}

// 刷新所有数据
const refreshData = async () => {
  ElMessage.success('正在刷新数据...')
  await loadOverview()
  await loadTrendData()
  await loadRealtimeData()
  ElMessage.success('数据刷新完成')
}

// 全屏切换
const handleFullScreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

// 显示详情弹窗
const showDetail = (type: string) => {
  ElMessage.info(`查看${type}详情功能`)
}

// 更新当前时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 初始化图表
const initCharts = async () => {
  await loadOverview()
  await loadTrendData()
  
  // 加载任务完成率
  const completionRes = await getTaskCompletion()
  if (completionRes.code === 200) {
    updateCompletionChart(completionRes.data)
  }
  
  // 加载知识分类
  const categoryRes = await getKnowledgeCategory()
  if (categoryRes.code === 200) {
    updateCategoryChart(categoryRes.data)
  }
  
  // 加载成绩分布
  const scoreRes = await getTestScoreDistribution('all')
  if (scoreRes.code === 200) {
    updateScoreChart(scoreRes.data)
  }
  
  // 加载诈骗类型
  const fraudRes = await getFraudTypeDistribution()
  if (fraudRes.code === 200) {
    updateFraudChart(fraudRes.data)
  }
  
  // 加载用户活跃度
  const activityRes = await getUserActivity()
  if (activityRes.code === 200) {
    updateActivityChart(activityRes.data)
  }
  
  await loadRealtimeData()
}

// 监听自动刷新
watch(refreshInterval, (newVal) => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
  
  if (newVal > 0) {
    refreshTimer = window.setInterval(() => {
      loadRealtimeData()
    }, newVal * 1000)
  }
})

// 监听窗口变化
const handleResize = () => {
  trendChart?.resize()
  completionChart?.resize()
  categoryChart?.resize()
  scoreChart?.resize()
  fraudChart?.resize()
  activityChart?.resize()
}

onMounted(() => {
  updateTime()
  timeTimer = window.setInterval(updateTime, 1000)
  
  initCharts()
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  if (timeTimer) clearInterval(timeTimer)
  
  window.removeEventListener('resize', handleResize)
  
  trendChart?.dispose()
  completionChart?.dispose()
  categoryChart?.dispose()
  scoreChart?.dispose()
  fraudChart?.dispose()
  activityChart?.dispose()
})
</script>

<style scoped>
.defense-dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  color: #fff;
  padding-bottom: 40px;
}

.dashboard-header {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  padding: 20px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 40px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo-icon {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.logo-text h1 {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.logo-text .subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.current-time {
  font-size: 18px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
}

.metrics-section {
  padding: 30px 40px;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.metric-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.metric-card:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.12);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.metric-card.primary .metric-icon { background: linear-gradient(135deg, #667eea, #764ba2); }
.metric-card.success .metric-icon { background: linear-gradient(135deg, #11998e, #38ef7d); }
.metric-card.warning .metric-icon { background: linear-gradient(135deg, #f093fb, #f5576c); }
.metric-card.danger .metric-icon { background: linear-gradient(135deg, #fa709a, #fee140); }
.metric-card.info .metric-icon { background: linear-gradient(135deg, #4facfe, #00f2fe); }
.metric-card.purple .metric-icon { background: linear-gradient(135deg, #a855f7, #6366f1); }

.metric-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.metric-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
}

.metric-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.metric-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 3px;
}

.metric-trend.up { color: #67C23A; }
.metric-trend.down { color: #F56C6C; }
.metric-trend.neutral { color: #909399; }

.charts-section {
  padding: 0 40px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.charts-row {
  display: flex;
  gap: 20px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.chart-card.wide {
  flex: 2;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
}

.chart-container {
  height: 280px;
  width: 100%;
}

.realtime-content {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  height: calc(100% - 50px);
}

.realtime-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 15px;
}

.realtime-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 8px;
}

.realtime-value {
  font-size: 28px;
  font-weight: 700;
}

.realtime-value.success { color: #67C23A; }
.realtime-value.danger { color: #F56C6C; }

.update-time {
  grid-column: span 2;
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.dashboard-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.05);
  padding: 15px 40px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-content {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

/* 响应式布局 */
@media (max-width: 1400px) {
  .metrics-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1024px) {
  .charts-row {
    flex-direction: column;
  }
  
  .chart-card.wide {
    flex: none;
  }
  
  .header-content {
    flex-direction: column;
    gap: 15px;
  }
}

@media (max-width: 768px) {
  .metrics-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .dashboard-header {
    padding: 15px 20px;
  }
  
  .metrics-section,
  .charts-section {
    padding: 15px 20px;
  }
}
</style>
