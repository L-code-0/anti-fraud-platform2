<template>
  <div class="video-player-wrapper">
    <video
      ref="videoRef"
      :src="videoUrl"
      controls
      class="video-element"
      @timeupdate="handleTimeUpdate"
      @loadedmetadata="handleLoadedMetadata"
      @ended="handleEnded"
      @pause="handlePause"
      @play="handlePlay"
    >
      您的浏览器不支持视频播放
    </video>
    
    <!-- 进度条显示 -->
    <div class="watch-progress-bar" v-if="duration > 0">
      <el-progress
        :percentage="watchPercentage"
        :stroke-width="4"
        :show-text="false"
        :color="watchPercentage >= 90 ? '#67C23A' : '#409EFF'"
      />
      <span class="progress-text">{{ formatTime(currentPosition) }} / {{ formatTime(duration) }}</span>
      <span class="watch-status" v-if="isCompleted">
        <el-icon color="#67C23A"><CircleCheck /></el-icon> 已看完
      </span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { saveWatchProgress, getWatchProgress } from '@/api/watch'

const props = defineProps({
  videoUrl: {
    type: String,
    required: true
  },
  contentId: {
    type: [String, Number],
    required: true
  },
  taskId: {
    type: [String, Number],
    default: null
  }
})

const emit = defineEmits(['progress', 'completed'])

const videoRef = ref(null)
const currentPosition = ref(0)
const duration = ref(0)
const lastSaveTime = ref(0)
const isCompleted = ref(false)
const watchPercentage = computed(() => {
  return duration.value > 0 ? Math.round((currentPosition.value / duration.value) * 100) : 0
})

// 格式化时间
const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 加载元数据
const handleLoadedMetadata = async () => {
  if (videoRef.value) {
    duration.value = videoRef.value.duration
    // 加载之前的观看进度
    await loadWatchProgress()
  }
}

// 加载观看进度
const loadWatchProgress = async () => {
  try {
    const res = await getWatchProgress(props.contentId)
    if (res.code === 200 && res.data && videoRef.value) {
      // 恢复播放位置
      if (res.data.currentPosition > 0 && res.data.currentPosition < duration.value) {
        videoRef.value.currentTime = res.data.currentPosition
      }
      isCompleted.value = res.data.completed || false
    }
  } catch (error) {
    console.log('加载观看进度失败', error)
  }
}

// 时间更新
const handleTimeUpdate = () => {
  if (videoRef.value) {
    currentPosition.value = videoRef.value.currentTime
    
    // 每30秒保存一次进度
    if (currentPosition.value - lastSaveTime.value >= 30) {
      saveCurrentProgress()
      lastSaveTime.value = currentPosition.value
    }
    
    emit('progress', {
      currentPosition: currentPosition.value,
      duration: duration.value,
      percentage: watchPercentage.value
    })
  }
}

// 保存当前进度
const saveCurrentProgress = async () => {
  try {
    await saveWatchProgress({
      contentId: props.contentId,
      videoUrl: props.videoUrl,
      currentPosition: Math.floor(currentPosition.value),
      duration: Math.floor(duration.value),
      taskId: props.taskId
    })
  } catch (error) {
    console.log('保存观看进度失败', error)
  }
}

// 视频播放结束
const handleEnded = async () => {
  isCompleted.value = true
  emit('completed', true)
  
  // 保存最终进度
  await saveCurrentProgress()
  emit('progress', {
    currentPosition: duration.value,
    duration: duration.value,
    percentage: 100
  })
}

// 视频暂停
const handlePause = async () => {
  // 暂停时保存进度
  await saveCurrentProgress()
}

// 视频开始播放
const handlePlay = () => {
  // 开始播放时记录当前位置
  if (currentPosition.value > lastSaveTime.value) {
    lastSaveTime.value = currentPosition.value
  }
}

// 清理
onUnmounted(async () => {
  // 离开页面时保存进度
  await saveCurrentProgress()
})

// 暴露方法
defineExpose({
  getCurrentProgress: () => ({
    currentPosition: currentPosition.value,
    duration: duration.value,
    percentage: watchPercentage.value,
    isCompleted: isCompleted.value
  }),
  seekTo: (position) => {
    if (videoRef.value) {
      videoRef.value.currentTime = position
    }
  }
})
</script>

<style scoped>
.video-player-wrapper {
  position: relative;
}

.video-element {
  width: 100%;
  max-height: 500px;
  border-radius: 8px;
  background: #000;
}

.watch-progress-bar {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.watch-progress-bar .el-progress {
  flex: 1;
}

.progress-text {
  font-size: 12px;
  color: #909399;
  min-width: 80px;
}

.watch-status {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #67C23A;
}
</style>
