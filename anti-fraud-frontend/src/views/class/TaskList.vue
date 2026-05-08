<template>
  <div class="task-list-page">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="班级">
          <el-select v-model="queryForm.classId" placeholder="请选择班级" @change="handleSearch">
            <el-option
              v-for="cls in classList"
              :key="cls.id"
              :label="cls.className"
              :value="cls.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="queryForm.taskType" placeholder="全部" @change="handleSearch">
            <el-option label="全部" :value="0" />
            <el-option label="知识学习" :value="1" />
            <el-option label="测试" :value="2" />
            <el-option label="演练" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>班级任务列表</span>
          <el-button type="primary" @click="handleCreate" v-if="userRole === 'TEACHER' || userRole === 'ADMIN'">
            <el-icon><Plus /></el-icon> 发布任务
          </el-button>
        </div>
      </template>

      <el-table :data="taskList" v-loading="loading">
        <el-table-column prop="taskTitle" label="任务标题" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.taskTitle }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="taskTypeName" label="任务类型" width="100" />
        <el-table-column prop="contentTitle" label="关联内容" min-width="150" />
        <el-table-column prop="deadline" label="截止时间" width="160">
          <template #default="{ row }">
            <span :class="{ 'overdue': isOverdue(row.deadline) }">
              {{ row.deadline || '无限制' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="completionRate" label="完成率" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="row.completionRate || 0"
              :stroke-width="10"
              :color="getProgressColor(row.completionRate)"
            />
            <span class="progress-text">{{ row.completedCount || 0 }}/{{ row.totalCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)">查看</el-button>
            <el-button
              size="small"
              type="primary"
              @click="handleStats(row)"
              v-if="userRole === 'TEACHER' || userRole === 'ADMIN'"
            >
              统计
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(row)"
              v-if="row.status === 0 && row.teacherId === userId"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 统计对话框 -->
    <el-dialog v-model="statsDialogVisible" title="任务完成统计" width="600px">
      <div class="stats-container" v-if="taskStats">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务标题">{{ taskStats.taskTitle }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">
            {{ getTaskTypeName(taskStats.taskType) }}
          </el-descriptions-item>
          <el-descriptions-item label="总人数">{{ taskStats.totalCount }}</el-descriptions-item>
          <el-descriptions-item label="已完成人数">{{ taskStats.completedCount }}</el-descriptions-item>
          <el-descriptions-item label="进行中人数">{{ taskStats.inProgressCount }}</el-descriptions-item>
          <el-descriptions-item label="未开始人数">{{ taskStats.notStartedCount }}</el-descriptions-item>
          <el-descriptions-item label="完成率">
            <el-progress
              :percentage="taskStats.completionRate || 0"
              :color="getProgressColor(taskStats.completionRate)"
            />
          </el-descriptions-item>
          <el-descriptions-item label="平均得分">{{ taskStats.averageScore?.toFixed(1) || 0 }}</el-descriptions-item>
        </el-descriptions>

        <h4>学生排名</h4>
        <el-table :data="taskStats.rankings" max-height="300">
          <el-table-column prop="rank" label="排名" width="60" />
          <el-table-column prop="studentName" label="学生姓名" />
          <el-table-column prop="progress" label="进度" width="100">
            <template #default="{ row }">
              {{ row.progress }}%
            </template>
          </el-table-column>
          <el-table-column prop="score" label="得分" width="80" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getClassTasks, deleteTask, getTaskStats } from '@/api/classTask'

const router = useRouter()

const loading = ref(false)
const statsDialogVisible = ref(false)
const taskList = ref([])
const taskStats = ref(null)
const classList = ref([])

const userId = ref(parseInt(localStorage.getItem('userId') || '0'))
const userRole = ref(localStorage.getItem('userRole') || 'STUDENT')

const queryForm = reactive({
  classId: null,
  taskType: 0
})

// 加载班级列表
const loadClassList = () => {
  // 模拟班级列表
  classList.value = [
    { id: 1, className: '计算机1班' },
    { id: 2, className: '计算机2班' }
  ]
}

// 加载任务列表
const loadTaskList = async () => {
  if (!queryForm.classId) {
    ElMessage.warning('请先选择班级')
    return
  }

  loading.value = true
  try {
    const res = await getClassTasks(queryForm.classId)
    if (res.code === 200) {
      let list = res.data || []
      // 按任务类型筛选
      if (queryForm.taskType > 0) {
        list = list.filter(t => t.taskType === queryForm.taskType)
      }
      taskList.value = list
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  loadTaskList()
}

// 创建
const handleCreate = () => {
  router.push('/class/task-publish')
}

// 查看
const handleView = (row) => {
  if (row.taskType === 1) {
    // 知识学习 - 跳转到知识详情
    router.push(`/knowledge/detail/${row.contentId}`)
  } else if (row.taskType === 2) {
    // 测试 - 跳转到测试页面
    router.push(`/test/paper/${row.contentId}`)
  } else {
    // 演练 - 跳转到演练页面
    router.push(`/drill/${row.contentId}`)
  }
}

// 统计
const handleStats = async (row) => {
  try {
    const res = await getTaskStats(row.id)
    if (res.code === 200) {
      taskStats.value = res.data
      statsDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('加载统计失败')
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该任务吗？', '提示', {
      type: 'warning'
    })
    const res = await deleteTask(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadTaskList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 辅助方法
const isOverdue = (deadline) => {
  if (!deadline) return false
  return new Date(deadline) < new Date()
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'warning' }
  return types[status] || 'info'
}

const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#67C23A'
  if (percentage >= 50) return '#E6A23C'
  return '#F56C6C'
}

const getTaskTypeName = (type) => {
  const names = { 1: '知识学习', 2: '测试', 3: '演练' }
  return names[type] || '未知'
}

onMounted(() => {
  loadClassList()
})
</script>

<style scoped>
.task-list-page {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.list-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.overdue {
  color: #F56C6C;
}

.progress-text {
  font-size: 12px;
  color: #909399;
}

.stats-container {
  h4 {
    margin: 20px 0 10px;
    color: #303133;
  }
}
</style>
