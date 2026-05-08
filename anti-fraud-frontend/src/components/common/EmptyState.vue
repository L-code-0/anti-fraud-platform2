<template>
  <div class="empty-state">
    <div class="empty-icon" :class="size">
      <el-icon><component :is="iconName" /></el-icon>
    </div>
    <h3 class="empty-title">{{ title }}</h3>
    <p class="empty-desc">{{ description }}</p>
    <div class="empty-action" v-if="$slots.action">
      <slot name="action" />
    </div>
    <div class="empty-action" v-else-if="showButton">
      <el-button type="primary" @click="handleAction">
        {{ actionText }}
      </el-button>
      <el-button v-if="showSecondary" @click="handleSecondary">
        {{ secondaryText }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  type?: 'empty' | 'search' | 'error' | 'network' | 'noData'
  title?: string
  description?: string
  actionText?: string
  secondaryText?: string
  showButton?: boolean
  showSecondary?: boolean
  size?: 'small' | 'medium' | 'large'
  onAction?: () => void
  onSecondary?: () => void
}

const props = withDefaults(defineProps<Props>(), {
  type: 'empty',
  title: '暂无数据',
  description: '当前没有可显示的内容',
  actionText: '刷新试试',
  secondaryText: '返回上一页',
  showButton: false,
  showSecondary: false,
  size: 'medium'
})

const emit = defineEmits<{
  action: []
  secondary: []
}>()

const iconMap = {
  empty: 'FolderOpened',
  search: 'Search',
  error: 'CircleCloseFilled',
  network: 'Connection',
  noData: 'Document'
}

const iconName = computed(() => iconMap[props.type] || 'FolderOpened')

const handleAction = () => {
  if (props.onAction) {
    props.onAction()
  } else {
    emit('action')
  }
}

const handleSecondary = () => {
  if (props.onSecondary) {
    props.onSecondary()
  } else {
    emit('secondary')
  }
}
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 50%;
  margin-bottom: 24px;
}

.empty-icon.small {
  width: 60px;
  height: 60px;
  font-size: 24px;
}

.empty-icon.medium {
  width: 100px;
  height: 100px;
  font-size: 40px;
}

.empty-icon.large {
  width: 140px;
  height: 140px;
  font-size: 56px;
}

.empty-icon .el-icon {
  color: #409EFF;
}

.empty-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.empty-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 24px;
  max-width: 300px;
}

.empty-action {
  display: flex;
  gap: 12px;
}
</style>
