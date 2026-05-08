<template>
  <div class="skeleton" :class="{ animate }">
    <!-- 卡片骨架 -->
    <template v-if="type === 'card'">
      <div class="skeleton-card">
        <div class="skeleton-image"></div>
        <div class="skeleton-content">
          <div class="skeleton-title"></div>
          <div class="skeleton-text"></div>
          <div class="skeleton-text short"></div>
        </div>
      </div>
    </template>
    
    <!-- 列表骨架 -->
    <template v-else-if="type === 'list'">
      <div class="skeleton-list">
        <div class="skeleton-item" v-for="i in count" :key="i">
          <div class="skeleton-avatar"></div>
          <div class="skeleton-item-content">
            <div class="skeleton-title"></div>
            <div class="skeleton-text"></div>
          </div>
        </div>
      </div>
    </template>
    
    <!-- 表格骨架 -->
    <template v-else-if="type === 'table'">
      <div class="skeleton-table">
        <div class="skeleton-table-header">
          <div class="skeleton-th" v-for="i in 5" :key="i"></div>
        </div>
        <div class="skeleton-table-body">
          <div class="skeleton-tr" v-for="i in count" :key="i">
            <div class="skeleton-td" v-for="j in 5" :key="j"></div>
          </div>
        </div>
      </div>
    </template>
    
    <!-- 表单骨架 -->
    <template v-else-if="type === 'form'">
      <div class="skeleton-form">
        <div class="skeleton-form-item">
          <div class="skeleton-label"></div>
          <div class="skeleton-input"></div>
        </div>
        <div class="skeleton-form-item">
          <div class="skeleton-label"></div>
          <div class="skeleton-input"></div>
        </div>
        <div class="skeleton-form-item">
          <div class="skeleton-label"></div>
          <div class="skeleton-textarea"></div>
        </div>
      </div>
    </template>
    
    <!-- 详情骨架 -->
    <template v-else-if="type === 'detail'">
      <div class="skeleton-detail">
        <div class="skeleton-detail-header">
          <div class="skeleton-avatar large"></div>
          <div class="skeleton-detail-info">
            <div class="skeleton-title"></div>
            <div class="skeleton-text"></div>
          </div>
        </div>
        <div class="skeleton-detail-body">
          <div class="skeleton-text" v-for="i in 5" :key="i"></div>
        </div>
      </div>
    </template>
    
    <!-- 自定义骨架 -->
    <template v-else>
      <slot />
    </template>
  </div>
</template>

<script setup lang="ts">
interface Props {
  type?: 'card' | 'list' | 'table' | 'form' | 'detail' | 'custom'
  count?: number
  animate?: boolean
}

withDefaults(defineProps<Props>(), {
  type: 'card',
  count: 3,
  animate: true
})
</script>

<style scoped>
.skeleton {
  width: 100%;
}

.skeleton.animate .skeleton-image,
.skeleton.animate .skeleton-title,
.skeleton.animate .skeleton-text,
.skeleton.animate .skeleton-avatar,
.skeleton.animate .skeleton-input,
.skeleton.animate .skeleton-textarea,
.skeleton.animate .skeleton-th,
.skeleton.animate .skeleton-td,
.skeleton.animate .skeleton-label {
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 卡片骨架 */
.skeleton-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.skeleton-image {
  height: 180px;
  background: #f0f0f0;
}

.skeleton-content {
  padding: 16px;
}

.skeleton-title {
  height: 20px;
  background: #f0f0f0;
  border-radius: 4px;
  margin-bottom: 12px;
  width: 70%;
}

.skeleton-text {
  height: 14px;
  background: #f0f0f0;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-text.short {
  width: 40%;
}

/* 列表骨架 */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
}

.skeleton-avatar {
  width: 40px;
  height: 40px;
  background: #f0f0f0;
  border-radius: 50%;
  flex-shrink: 0;
}

.skeleton-avatar.large {
  width: 60px;
  height: 60px;
}

.skeleton-item-content {
  flex: 1;
}

/* 表格骨架 */
.skeleton-table {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.skeleton-table-header {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  padding: 16px;
  background: #fafafa;
}

.skeleton-th {
  height: 16px;
  background: #f0f0f0;
  border-radius: 4px;
}

.skeleton-table-body {
  padding: 16px;
}

.skeleton-tr {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.skeleton-td {
  height: 14px;
  background: #f0f0f0;
  border-radius: 4px;
}

/* 表单骨架 */
.skeleton-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.skeleton-form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skeleton-label {
  width: 80px;
  height: 14px;
  background: #f0f0f0;
  border-radius: 4px;
}

.skeleton-input {
  height: 36px;
  background: #f0f0f0;
  border-radius: 4px;
}

.skeleton-textarea {
  height: 100px;
  background: #f0f0f0;
  border-radius: 4px;
}

/* 详情骨架 */
.skeleton-detail {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.skeleton-detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.skeleton-detail-info {
  flex: 1;
}

.skeleton-detail-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
</style>
