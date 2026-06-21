<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { formatTime } from '@/utils/date'
import {
  listNotificationsApi,
  markNotificationReadApi,
  markAllNotificationsReadApi,
  countUnreadNotificationsApi,
} from '@/api/common'
import { Bell, Check, UserFilled, ChatDotSquare, StarFilled } from '@element-plus/icons-vue'

const router = useRouter()

const visible = ref(false)
const notifications = ref([])
const unreadCount = ref(0)
const loading = ref(false)
let pollTimer = null

const popoverStyle = {
  width: '360px',
  maxHeight: '420px',
  padding: '0',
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
    default: return type
  }
}

async function fetchUnread() {
  try {
    unreadCount.value = await countUnreadNotificationsApi()
  } catch { /* ignore */ }
}

async function fetchNotifications() {
  loading.value = true
  try {
    const res = await listNotificationsApi({ page: 0, size: 5 })
    // 后端返回 Spring Page 对象 { content: [...], totalElements: N, ... }
    notifications.value = res?.content || []
  } catch {
    // 接口错误已由响应拦截器统一提示，此处仅确保不阻塞
    notifications.value = []
  } finally {
    loading.value = false
  }
}

async function handleClick(notif) {
  if (!notif.isRead) {
    try {
      await markNotificationReadApi(notif.id)
      notif.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch { /* ignore */ }
  }
}

async function handleMarkAllRead() {
  try {
    await markAllNotificationsReadApi()
    notifications.value.forEach(n => (n.isRead = true))
    unreadCount.value = 0
  } catch { /* ignore */ }
}

function handleViewAll() {
  visible.value = false
  router.push('/notifications')
}

function onVisibleChange(val) {
  if (val) {
    fetchNotifications()
  }
}

onMounted(() => {
  fetchUnread()
  pollTimer = setInterval(fetchUnread, 30000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})

defineExpose({ unreadCount, fetchUnread })
</script>

<template>
  <el-popover
    :visible="visible"
    :width="360"
    placement="bottom-end"
    :popper-style="{ padding: '0' }"
    :show-arrow="false"
    @update:visible="onVisibleChange"
  >
    <template #reference>
      <button class="bell-btn" @click.stop="visible = !visible" aria-label="消息通知">
        <el-badge :value="unreadCount" :hidden="!unreadCount" :max="99">
          <el-icon :size="20"><Bell /></el-icon>
        </el-badge>
      </button>
    </template>

    <div class="notif-popover">
      <!-- 头部 -->
      <div class="notif-popover__header">
        <span class="notif-popover__title">消息通知</span>
        <div class="notif-popover__actions">
          <button
            v-if="unreadCount > 0"
            class="notif-popover__action-btn"
            @click="handleMarkAllRead"
          >
            <el-icon :size="14"><Check /></el-icon>
            全部已读
          </button>
        </div>
      </div>

      <!-- 列表 -->
      <div class="notif-popover__body" v-loading="loading">
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notif-item"
          :class="{ 'notif-item--unread': !n.isRead }"
          @click="handleClick(n)"
        >
          <div
            class="notif-item__icon"
            :style="{ background: colorForType(n.notificationType) + '18', color: colorForType(n.notificationType) }"
          >
            <el-icon :size="16"><component :is="iconForType(n.notificationType)" /></el-icon>
          </div>
          <div class="notif-item__body">
            <div class="notif-item__top">
              <span class="notif-item__type" :style="{ color: colorForType(n.notificationType) }">
                {{ typeLabel(n.notificationType) }}
              </span>
              <span class="notif-item__time">{{ formatTime(n.createTime) }}</span>
            </div>
            <div class="notif-item__title">{{ n.title }}</div>
            <div class="notif-item__content">{{ n.content }}</div>
          </div>
          <div class="notif-item__dot" v-if="!n.isRead"></div>
        </div>

        <el-empty
          v-if="!loading && notifications.length === 0"
          description="暂无通知"
          :image-size="60"
        />
      </div>

      <!-- 底部 -->
      <div class="notif-popover__footer">
        <button class="notif-popover__view-all" @click="handleViewAll">
          查看全部通知
        </button>
      </div>
    </div>
  </el-popover>
</template>

<style scoped>
.bell-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 6px;
  border: none;
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--neutral-500);
  cursor: pointer;
  transition: all 0.2s;
}
.bell-btn:hover {
  color: var(--brand-600);
  background: var(--brand-50);
}

.bell-btn :deep(.el-badge__content) {
  background: #ef4444;
}

/* ===== 弹出框 ===== */
.notif-popover {
  display: flex;
  flex-direction: column;
  max-height: 420px;
}

.notif-popover__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid var(--neutral-100);
  flex-shrink: 0;
}

.notif-popover__title {
  font-size: 15px;
  font-weight: 700;
  color: var(--neutral-900);
}

.notif-popover__actions {
  display: flex;
  gap: 8px;
}

.notif-popover__action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: none;
  border-radius: var(--radius-sm);
  background: var(--brand-50);
  color: var(--brand-600);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}
.notif-popover__action-btn:hover {
  background: var(--brand-100);
}

/* ===== 列表 ===== */
.notif-popover__body {
  flex: 1;
  overflow-y: auto;
  min-height: 80px;
  max-height: 300px;
}

.notif-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.15s;
  border-bottom: 1px solid var(--neutral-50);
  position: relative;
}
.notif-item:last-child {
  border-bottom: none;
}
.notif-item:hover {
  background: var(--neutral-50);
}
.notif-item--unread {
  background: var(--brand-50);
}

.notif-item__icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.notif-item__body {
  flex: 1;
  min-width: 0;
}

.notif-item__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 2px;
}

.notif-item__type {
  font-size: 11px;
  font-weight: 600;
}

.notif-item__time {
  font-size: 11px;
  color: var(--neutral-400);
  white-space: nowrap;
}

.notif-item__title {
  font-size: 13px;
  font-weight: 600;
  color: var(--neutral-800);
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notif-item__content {
  font-size: 12px;
  color: var(--neutral-500);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notif-item__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #ef4444;
  flex-shrink: 0;
  margin-top: 6px;
}

/* ===== 底部 ===== */
.notif-popover__footer {
  flex-shrink: 0;
  padding: 10px 16px;
  border-top: 1px solid var(--neutral-100);
  text-align: center;
}

.notif-popover__view-all {
  width: 100%;
  padding: 8px;
  border: none;
  border-radius: var(--radius-sm);
  background: var(--neutral-50);
  color: var(--neutral-600);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}
.notif-popover__view-all:hover {
  background: var(--neutral-100);
  color: var(--brand-600);
}
</style>
