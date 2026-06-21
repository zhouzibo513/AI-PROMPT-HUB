<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { formatTime } from '@/utils/date'
import {
  listNotificationsApi,
  countUnreadNotificationsApi,
  markNotificationReadApi,
  markAllNotificationsReadApi,
} from '@/api/common'
import { ElMessage } from 'element-plus'
import { Bell, Check, CircleCheck, UserFilled, ChatDotSquare, StarFilled } from '@element-plus/icons-vue'

const router = useRouter()
const notifications = ref([])
const unreadCount = ref(0)
const loading = ref(false)
const page = ref(0)
const totalElements = ref(0)
const pageSize = 20

const hasMore = computed(() => notifications.value.length < totalElements.value)

async function fetchNotifications() {
  loading.value = true
  try {
    const res = await listNotificationsApi({ page: page.value, size: pageSize })
    if (page.value === 0) {
      notifications.value = res.content || []
    } else {
      notifications.value.push(...(res.content || []))
    }
    totalElements.value = res.totalElements || 0
  } catch {
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

async function fetchUnreadCount() {
  try {
    unreadCount.value = await countUnreadNotificationsApi()
  } catch { /* ignore */ }
}

async function handleMarkRead(id) {
  try {
    await markNotificationReadApi(id)
    const n = notifications.value.find(n => n.id === id)
    if (n) n.isRead = true
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  } catch {
    ElMessage.error('标记失败')
  }
}

async function handleMarkAllRead() {
  try {
    await markAllNotificationsReadApi()
    notifications.value.forEach(n => (n.isRead = true))
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch {
    ElMessage.error('操作失败')
  }
}

function loadMore() {
  page.value++
  fetchNotifications()
}

function iconForType(type) {
  switch (type) {
    case 'FOLLOW': return UserFilled
    case 'COMMENT': return ChatDotSquare
    case 'FAVORITE': return StarFilled
    default: return Bell
  }
}

function colorForType(type) {
  switch (type) {
    case 'FOLLOW': return '#6366f1'
    case 'COMMENT': return '#10b981'
    case 'FAVORITE': return '#f59e0b'
    default: return '#64748b'
  }
}

function typeLabel(type) {
  switch (type) {
    case 'FOLLOW': return '关注'
    case 'COMMENT': return '评论'
    case 'FAVORITE': return '收藏'
    case 'SYSTEM': return '系统'
    default: return type
  }
}

onMounted(() => {
  fetchNotifications()
  fetchUnreadCount()
})
</script>

<template>
  <div class="notifications-page">
    <div class="notifications-header">
      <div class="notifications-header__title">
        <el-icon :size="24"><Bell /></el-icon>
        <h2>消息通知</h2>
        <el-badge :value="unreadCount" :hidden="!unreadCount" class="notifications-badge">
          <span></span>
        </el-badge>
      </div>
      <el-button
        v-if="unreadCount > 0"
        type="primary"
        text
        @click="handleMarkAllRead"
      >
        <el-icon :size="16"><CircleCheck /></el-icon>
        全部已读
      </el-button>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="!loading && notifications.length === 0" description="暂无通知" />

    <!-- 通知列表 -->
    <div v-else class="notifications-list">
      <div
        v-for="n in notifications"
        :key="n.id"
        class="notification-item"
        :class="{ 'notification-item--unread': !n.isRead }"
        @click="!n.isRead && handleMarkRead(n.id)"
      >
        <div class="notification-item__icon" :style="{ background: colorForType(n.notificationType) + '18', color: colorForType(n.notificationType) }">
          <el-icon :size="20"><component :is="iconForType(n.notificationType)" /></el-icon>
        </div>
        <div class="notification-item__body">
          <div class="notification-item__meta">
            <el-tag size="small" :color="colorForType(n.notificationType) + '18'" :style="{ color: colorForType(n.notificationType), borderColor: 'transparent' }">
              {{ typeLabel(n.notificationType) }}
            </el-tag>
            <span class="notification-item__time">{{ formatTime(n.createTime) }}</span>
          </div>
          <div class="notification-item__title">{{ n.title }}</div>
          <div class="notification-item__content">{{ n.content }}</div>
        </div>
        <div class="notification-item__status">
          <el-icon v-if="n.isRead" :size="16" color="#94a3b8"><Check /></el-icon>
          <el-badge v-else is-dot />
        </div>
      </div>
    </div>

    <!-- 加载更多 -->
    <div v-if="hasMore" class="notifications-load-more">
      <el-button type="primary" text @click="loadMore" :loading="loading">加载更多</el-button>
    </div>
  </div>
</template>

<style scoped>
.notifications-page {
  max-width: 720px;
  margin: 0 auto;
  padding: 32px 24px;
}

.notifications-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.notifications-header__title {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--neutral-900);
}

.notifications-header__title h2 {
  font-size: 22px;
  font-weight: 700;
  margin: 0;
}

.notifications-badge :deep(.el-badge__content) {
  background: #ef4444;
}

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px 20px;
  background: white;
  border-radius: var(--radius-md);
  border: 1px solid var(--neutral-200);
  cursor: default;
  transition: all 0.2s;
}

.notification-item--unread {
  background: var(--brand-50);
  border-color: var(--brand-200);
  cursor: pointer;
}

.notification-item--unread:hover {
  border-color: var(--brand-400);
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.08);
}

.notification-item__icon {
  flex-shrink: 0;
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notification-item__body {
  flex: 1;
  min-width: 0;
}

.notification-item__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.notification-item__time {
  font-size: 12px;
  color: var(--neutral-400);
}

.notification-item__title {
  font-size: 15px;
  font-weight: 600;
  color: var(--neutral-800);
  margin-bottom: 2px;
}

.notification-item__content {
  font-size: 13px;
  color: var(--neutral-500);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-item__status {
  flex-shrink: 0;
  padding-top: 4px;
}

.notifications-load-more {
  text-align: center;
  padding: 20px 0;
}
</style>
