<template>
  <div class="test-report-page">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>测试报告</h1>
        </div>
      </el-header>
      
      <el-main>
        <!-- 测试统计信息 -->
        <el-card class="stats-card">
          <template #header>
            <div class="card-header">
              <span>测试统计</span>
              <el-button type="primary" @click="loadTestStats">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>
          
          <div v-if="statsLoading" class="loading-container">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>加载中...</span>
          </div>
          
          <div v-else class="stats-content">
            <div class="stats-grid">
              <div class="stat-item">
                <div class="stat-value">{{ testStats.totalTests || 0 }}</div>
                <div class="stat-label">总测试次数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ testStats.passedTests || 0 }}</div>
                <div class="stat-label">通过次数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ testStats.passRate?.toFixed(1) || 0 }}%</div>
                <div class="stat-label">通过率</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ testStats.averageScore?.toFixed(1) || 0 }}</div>
                <div class="stat-label">平均分</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ testStats.highestScore || 0 }}</div>
                <div class="stat-label">最高分</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ testStats.lowestScore || 0 }}</div>
                <div class="stat-label">最低分</div>
              </div>
            </div>
          </div>
        </el-card>
        
        <!-- 测试报告列表 -->
        <el-card class="reports-card" style="margin-top: 20px">
          <template #header>
            <div class="card-header">
              <span>测试报告列表</span>
            </div>
          </template>
          
          <div v-if="loading" class="loading-container">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>加载中...</span>
          </div>
          
          <el-empty v-else-if="reports.length === 0" description="暂无测试报告" />
          
          <el-table v-else :data="reports" style="width: 100%">
            <el-table-column prop="examName" label="考试名称" width="200" />
            <el-table-column prop="score" label="得分" width="100">
              <template #default="scope">
                <el-tag :type="getScoreType(scope.row.score)">
                  {{ scope.row.score }}/{{ scope.row.totalScore }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="accuracy" label="正确率" width="120">
              <template #default="scope">
                <span>{{ scope.row.accuracy?.toFixed(1) }}%</span>
              </template>
            </el-table-column>
            <el-table-column prop="correctCount" label="正确题数" width="120">
              <template #default="scope">
                <span>{{ scope.row.correctCount }}/{{ scope.row.totalCount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" width="120" />
            <el-table-column prop="createTime" label="测试时间" width="180" />
            <el-table-column label="操作" width="280">
              <template #default="scope">
                <el-button size="small" @click="viewReport(scope.row)">
                  <el-icon><View /></el-icon>
                  查看
                </el-button>
                <el-button size="small" type="primary" @click="exportReport(scope.row)">
                  <el-icon><Download /></el-icon>
                  导出PDF
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination" v-if="reports.length > 0">
            <el-pagination
              v-model:current-page="pagination.current"
              v-model:page-size="pagination.size"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </el-main>
    </el-container>
    
    <!-- 测试报告详情对话框 -->
    <el-dialog
      v-model="reportDialogVisible"
      :title="currentReport?.examName || '测试报告详情'"
      width="800px"
      :before-close="handleDialogClose"
    >
      <div v-if="reportLoading" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
      
      <div v-else-if="currentReport" class="report-details">
        <!-- 基本信息 -->
        <div class="report-header">
          <div class="score-info">
            <div class="score-value">{{ currentReport.score }}/{{ currentReport.totalScore }}</div>
            <div class="score-label">得分</div>
          </div>
          <div class="basic-info">
            <div class="info-item">
              <span class="label">正确率:</span>
              <span class="value">{{ currentReport.accuracy?.toFixed(1) }}%</span>
            </div>
            <div class="info-item">
              <span class="label">正确题数:</span>
              <span class="value">{{ currentReport.correctCount }}/{{ currentReport.totalCount }}</span>
            </div>
            <div class="info-item">
              <span class="label">测试时间:</span>
              <span class="value">{{ currentReport.createTime }}</span>
            </div>
            <div class="info-item">
              <span class="label">测试分类:</span>
              <span class="value">{{ currentReport.category }}</span>
            </div>
          </div>
        </div>
        
        <!-- 分析结果 -->
        <div class="analysis-section">
          <h3>分析结果</h3>
          <div class="analysis-content">
            <p>{{ currentReport.analysisResult }}</p>
          </div>
        </div>
        
        <!-- 薄弱环节 -->
        <div class="weakness-section" v-if="currentReport.weakPoints">
          <h3>薄弱环节</h3>
          <div class="weakness-content">
            <el-tag v-for="(weakPoint, index) in currentReport.weakPoints.split(',')" :key="index" type="danger" size="small" style="margin-right: 8px; margin-bottom: 8px">
              {{ weakPoint }}
            </el-tag>
          </div>
        </div>
        
        <!-- 学习建议 -->
        <div class="recommendation-section" v-if="currentReport.recommendations">
          <h3>学习建议</h3>
          <ul class="recommendation-list">
            <li v-for="(recommendation, index) in currentReport.recommendations.split('\n')" :key="index">
              <el-icon><CircleCheck /></el-icon>
              <span>{{ recommendation }}</span>
            </li>
          </ul>
        </div>
        
        <!-- 导出按钮 -->
        <div class="export-actions">
          <el-button type="primary" @click="exportReport(currentReport)" :loading="exporting">
            <el-icon><Download /></el-icon>
            导出PDF报告
          </el-button>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reportDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Loading, View, Download, CircleCheck } from '@element-plus/icons-vue'
import { exportTestReport } from '@/api/reportExport'

// 状态
const loading = ref(false)
const statsLoading = ref(false)
const reportLoading = ref(false)
const exporting = ref(false)
const reports = ref<any[]>([])
const total = ref(0)
const reportDialogVisible = ref(false)
const currentReport = ref<any>(null)

// 测试统计
const testStats = ref({
  totalTests: 0,
  passedTests: 0,
  passRate: 0,
  averageScore: 0,
  highestScore: 0,
  lowestScore: 0
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10
})

// 加载测试报告列表
const loadReports = async () => {
  loading.value = true
  try {
    // 模拟数据
    reports.value = [
      {
        id: 1,
        examName: '电信诈骗测试',
        score: 85,
        totalScore: 100,
        correctCount: 17,
        totalCount: 20,
        accuracy: 85,
        category: '电信诈骗',
        createTime: '2026-04-10 10:00:00'
      },
      {
        id: 2,
        examName: '网络诈骗测试',
        score: 75,
        totalScore: 100,
        correctCount: 15,
        totalCount: 20,
        accuracy: 75,
        category: '网络诈骗',
        createTime: '2026-04-09 15:30:00'
      },
      {
        id: 3,
        examName: '反诈知识综合测试',
        score: 92,
        totalScore: 100,
        correctCount: 23,
        totalCount: 25,
        accuracy: 92,
        category: '综合',
        createTime: '2026-04-08 14:00:00'
      }
    ]
    total.value = 3
  } finally {
    loading.value = false
  }
}

// 加载测试统计信息
const loadTestStats = async () => {
  statsLoading.value = true
  try {
    // 模拟数据
    testStats.value = {
      totalTests: 10,
      passedTests: 8,
      passRate: 80,
      averageScore: 82.5,
      highestScore: 98,
      lowestScore: 65
    }
  } finally {
    statsLoading.value = false
  }
}

// 获取得分类型
const getScoreType = (score: number) => {
  if (score >= 90) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

// 查看报告详情
const viewReport = (report: any) => {
  currentReport.value = {
    ...report,
    analysisResult: '本次测试表现良好，对电信诈骗的识别能力较强。建议继续加强网络诈骗方面的学习。',
    weakPoints: '冒充客服诈骗,投资理财诈骗',
    recommendations: '1. 复习常见的网络购物诈骗类型\n2. 了解投资理财诈骗的识别方法\n3. 加强防范意识'
  }
  reportDialogVisible.value = true
}

// 导出PDF报告
const exportReport = async (report: any) => {
  if (!report || !report.id) {
    ElMessage.warning('请选择要导出的报告')
    return
  }
  
  exporting.value = true
  try {
    // 调用导出API
    const response = await fetch(`/api/report/export/test/${report.id}`, {
      method: 'GET',
      headers: {
        'Authorization': 'Bearer ' + localStorage.getItem('token') || ''
      }
    })
    
    if (!response.ok) {
      throw new Error('导出失败')
    }
    
    // 获取blob数据
    const blob = await response.blob()
    
    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `反诈知识测试报告_${report.id}.pdf`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('PDF报告导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    // 如果API不可用，提示用户
    ElMessage.info('PDF导出功能需要后端支持')
  } finally {
    exporting.value = false
  }
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadReports()
}

const handleCurrentChange = (page: number) => {
  pagination.current = page
  loadReports()
}

// 关闭对话框
const handleDialogClose = () => {
  reportDialogVisible.value = false
  currentReport.value = null
}

onMounted(() => {
  loadReports()
  loadTestStats()
})
</script>

<style scoped>
.test-report-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.el-header {
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-content h1 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.el-main {
  padding: 20px;
}

.stats-card,
.reports-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-content {
  padding: 10px 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
}

.stat-item {
  text-align: center;
  padding: 15px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 12px;
  margin-top: 5px;
  opacity: 0.9;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
  color: #909399;
}

.loading-container .el-icon {
  margin-right: 10px;
  font-size: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 报告详情样式 */
.report-details {
  padding: 10px;
}

.report-header {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
}

.score-info {
  text-align: center;
  min-width: 120px;
}

.score-value {
  font-size: 48px;
  font-weight: bold;
}

.score-label {
  font-size: 14px;
  opacity: 0.9;
}

.basic-info {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.info-item {
  padding: 10px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
}

.info-item .label {
  display: block;
  font-size: 12px;
  opacity: 0.8;
}

.info-item .value {
  font-size: 16px;
  font-weight: bold;
}

.analysis-section,
.weakness-section,
.recommendation-section {
  margin-bottom: 20px;
}

.analysis-section h3,
.weakness-section h3,
.recommendation-section h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
}

.analysis-content {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.recommendation-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.recommendation-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  color: #606266;
}

.recommendation-list .el-icon {
  color: #67c23a;
  margin-top: 3px;
}

.export-actions {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  text-align: center;
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .report-header {
    flex-direction: column;
  }
  
  .basic-info {
    grid-template-columns: 1fr;
  }
}
</style>
