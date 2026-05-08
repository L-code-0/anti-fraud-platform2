<template>
  <div class="task-publish-page">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑任务' : '发布新任务' }}</span>
          <el-button text @click="$router.back()">
            <el-icon><Back /></el-icon> 返回
          </el-button>
        </div>
      </template>

      <el-form :model="taskForm" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="班级" prop="classId">
          <el-select v-model="taskForm.classId" placeholder="请选择班级" :disabled="isEdit">
            <el-option
              v-for="cls in myClasses"
              :key="cls.id"
              :label="cls.className"
              :value="cls.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="任务标题" prop="taskTitle">
          <el-input v-model="taskForm.taskTitle" placeholder="请输入任务标题" maxlength="100" />
        </el-form-item>

        <el-form-item label="任务描述" prop="taskDesc">
          <el-input
            v-model="taskForm.taskDesc"
            type="textarea"
            :rows="3"
            placeholder="请输入任务描述"
            maxlength="500"
          />
        </el-form-item>

        <el-form-item label="任务类型" prop="taskType">
          <el-radio-group v-model="taskForm.taskType" @change="handleTaskTypeChange">
            <el-radio :label="1">知识学习</el-radio>
            <el-radio :label="2">测试</el-radio>
            <el-radio :label="3">演练</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="关联内容" prop="contentId">
          <el-select
            v-model="taskForm.contentId"
            placeholder="请选择关联内容"
            filterable
            @change="handleContentChange"
          >
            <el-option
              v-for="item in contentList"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
          <div class="form-tip" v-if="taskForm.contentId">
            已选择：{{ taskForm.contentTitle }}
          </div>
        </el-form-item>

        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="taskForm.deadline"
            type="datetime"
            placeholder="请选择截止时间"
            :disabled-date="disabledDate"
          />
        </el-form-item>

        <el-form-item label="是否必做">
          <el-switch v-model="taskForm.required" />
          <span class="form-tip">{{ taskForm.required ? '必做' : '选做' }}</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saving">
            保存
          </el-button>
          <el-button @click="handleSaveAndPublish" :loading="publishing" v-if="!isEdit">
            保存并发布
          </el-button>
          <el-button @click="handlePublish" :loading="publishing" v-if="isEdit && taskForm.status === 0">
            发布任务
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getClassTasks, getMyTasks, saveTask, publishTask } from '@/api/classTask'
import { getKnowledgeList } from '@/api/knowledge'
import { getPaperList } from '@/api/test'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const saving = ref(false)
const publishing = ref(false)
const isEdit = computed(() => !!route.params.taskId)

const taskForm = reactive({
  id: null,
  classId: null,
  taskTitle: '',
  taskDesc: '',
  taskType: 1,
  contentId: null,
  contentTitle: '',
  deadline: null,
  required: true,
  status: 0
})

const rules = {
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  taskTitle: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  contentId: [{ required: true, message: '请选择关联内容', trigger: 'change' }]
}

const myClasses = ref([])
const contentList = ref([])

// 加载班级列表
const loadClasses = async () => {
  try {
    const res = await getMyTasks()
    if (res.code === 200) {
      myClasses.value = res.data || []
    }
  } catch (error) {
    console.error('加载班级失败', error)
  }
}

// 加载内容列表
const loadContentList = async () => {
  try {
    if (taskForm.taskType === 1) {
      // 知识学习
      const res = await getKnowledgeList({ page: 1, size: 100, status: 1 })
      if (res.code === 200) {
        contentList.value = res.data.records || []
      }
    } else if (taskForm.taskType === 2) {
      // 测试
      const res = await getPaperList()
      if (res.code === 200) {
        contentList.value = res.data || []
      }
    } else {
      // 演练
      contentList.value = [
        { id: 1, title: '电话诈骗场景演练' },
        { id: 2, title: '网络诈骗场景演练' },
        { id: 3, title: '短信诈骗场景演练' }
      ]
    }
  } catch (error) {
    console.error('加载内容列表失败', error)
  }
}

// 任务类型变化
const handleTaskTypeChange = () => {
  taskForm.contentId = null
  taskForm.contentTitle = ''
  loadContentList()
}

// 内容变化
const handleContentChange = (contentId) => {
  const content = contentList.value.find(c => c.id === contentId)
  if (content) {
    taskForm.contentTitle = content.title
  }
}

// 禁用过去时间
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

// 保存
const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const res = await saveTask(taskForm)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      router.push('/class/task-list')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 保存并发布
const handleSaveAndPublish = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  publishing.value = true
  try {
    // 先保存
    const saveRes = await saveTask({ ...taskForm, status: 1 })
    if (saveRes.code === 200) {
      // 获取保存后的任务ID
      const taskId = saveRes.data?.id || route.params.taskId
      // 发布任务
      const pubRes = await publishTask(taskId)
      if (pubRes.code === 200) {
        ElMessage.success('发布成功')
        router.push('/class/task-list')
      } else {
        ElMessage.error(pubRes.message || '发布失败')
      }
    } else {
      ElMessage.error(saveRes.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
    publishing.value = false
  }
}

// 发布
const handlePublish = async () => {
  if (!taskForm.id) {
    ElMessage.warning('请先保存任务')
    return
  }

  publishing.value = true
  try {
    const res = await publishTask(taskForm.id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      router.push('/class/task-list')
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    publishing.value = false
  }
}

// 加载任务详情
const loadTaskDetail = async () => {
  if (!route.params.taskId) return

  try {
    // 模拟加载
    taskForm.id = route.params.taskId
  } catch (error) {
    console.error('加载任务详情失败', error)
  }
}

onMounted(() => {
  loadClasses()
  loadContentList()
  if (isEdit.value) {
    loadTaskDetail()
  }
})
</script>

<style scoped>
.task-publish-page {
  padding: 20px;
}

.form-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>
