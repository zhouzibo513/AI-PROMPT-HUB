<script setup>
import { useAuthStore } from '@/stores/auth'
import { useRouter, useRoute } from 'vue-router'
import {
  Document, Clock, FolderOpened, ArrowLeft, UserFilled, DataBoard, Promotion, Warning, Setting, MagicStick,
} from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()

const menuItems = [
  { path: '/admin', icon: DataBoard, label: '数据总览', exact: true },
  { path: '/admin/prompts', icon: Document, label: '审核管理' },
  { path: '/admin/users', icon: UserFilled, label: '用户管理' },
  { path: '/admin/notifications', icon: Promotion, label: '广播通知' },
  { path: '/admin/sensitive-words', icon: Warning, label: '敏感词管理' },
  { path: '/admin/ai-configs', icon: MagicStick, label: 'AI 配置' },
  { path: '/admin/system-configs', icon: Setting, label: '系统配置' },
  { path: '/admin/logs', icon: Clock, label: '操作日志' },
  { path: '/admin/categories', icon: FolderOpened, label: '分类管理' },
]
</script>

<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar__header">
        <svg viewBox="0 0 48 48" fill="none" class="sidebar__logo">
          <rect width="48" height="48" rx="14" fill="currentColor" fill-opacity="0.15" />
          <path d="M14 18a4 4 0 1 1 8 0 4 4 0 0 1-8 0zm12 0a4 4 0 1 1 8 0 4 4 0 0 1-8 0zM16 28l4-4 4 4 4-6 6 10H12l4-4z" fill="currentColor" />
        </svg>
        <div>
          <div class="sidebar__title">管理后台</div>
          <div class="sidebar__subtitle">AI PromptHub</div>
        </div>
      </div>

      <nav class="sidebar__nav">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="sidebar__link"
          :class="{ 'sidebar__link--active': item.exact ? route.path === item.path : route.path.startsWith(item.path) }"
        >
          <el-icon :size="18"><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar__footer">
        <router-link to="/prompts" class="sidebar__link">
          <el-icon :size="18"><ArrowLeft /></el-icon>
          <span>返回前台</span>
        </router-link>
        <div class="sidebar__user">
          <el-icon :size="16"><UserFilled /></el-icon>
          <span>{{ authStore.username }}</span>
          <el-tag size="small" type="danger" effect="light" class="sidebar__role">管理员</el-tag>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="admin-main">
      <slot />
    </main>
  </div>
</template>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--neutral-100);
}

/* 侧边栏 */
.sidebar {
  width: 240px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid var(--neutral-200);
  display: flex;
  flex-direction: column;
  padding: 20px 0;
}

.sidebar__header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px 24px;
  border-bottom: 1px solid var(--neutral-100);
  margin-bottom: 16px;
}

.sidebar__logo {
  width: 40px; height: 40px;
  color: var(--brand-600);
  flex-shrink: 0;
}

.sidebar__title {
  font-size: 16px;
  font-weight: 800;
  color: var(--neutral-900);
  letter-spacing: -0.02em;
}

.sidebar__subtitle {
  font-size: 12px;
  color: var(--neutral-400);
  margin-top: 2px;
}

.sidebar__nav {
  flex: 1;
  padding: 0 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sidebar__link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: var(--radius-sm);
  color: var(--neutral-600);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.sidebar__link:hover {
  background: var(--neutral-50);
  color: var(--neutral-900);
}

.sidebar__link--active {
  background: var(--brand-50);
  color: var(--brand-700);
  font-weight: 600;
}

.sidebar__link--active:hover {
  background: var(--brand-50);
  color: var(--brand-700);
}

.sidebar__footer {
  padding: 16px 12px 0;
  border-top: 1px solid var(--neutral-100);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sidebar__user {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  color: var(--neutral-500);
  font-size: 13px;
}

.sidebar__role {
  margin-left: auto;
}

/* 主内容 */
.admin-main {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .sidebar {
    width: 64px;
  }
  .sidebar__title,
  .sidebar__subtitle,
  .sidebar__link span,
  .sidebar__user span,
  .sidebar__role {
    display: none;
  }
  .sidebar__header {
    justify-content: center;
    padding: 0 0 24px;
  }
  .sidebar__link {
    justify-content: center;
    padding: 10px;
  }
  .sidebar__user {
    justify-content: center;
  }
}
</style>
