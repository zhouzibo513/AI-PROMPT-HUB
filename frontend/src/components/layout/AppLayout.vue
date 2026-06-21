<script setup>
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { UserFilled, Document, Plus, Star, Setting, List, SwitchButton } from '@element-plus/icons-vue'
import NotificationPopover from './NotificationPopover.vue'
import AIChatFloating from '@/components/ai/AIChatFloating.vue'

const authStore = useAuthStore()
const router = useRouter()

function handleLogout() {
  authStore.logout()
  router.push('/')
}
</script>

<template>
  <div class="app-layout">
    <!-- 顶部导航栏 -->
    <header class="topbar">
      <div class="topbar__inner">
        <router-link to="/" class="topbar__brand">
          <svg viewBox="0 0 48 48" fill="none" class="topbar__logo">
            <rect width="48" height="48" rx="14" fill="currentColor" fill-opacity="0.15" />
            <path d="M14 18a4 4 0 1 1 8 0 4 4 0 0 1-8 0zm12 0a4 4 0 1 1 8 0 4 4 0 0 1-8 0zM16 28l4-4 4 4 4-6 6 10H12l4-4z" fill="currentColor" />
          </svg>
          <span class="topbar__name">AI PromptHub</span>
        </router-link>

        <nav class="topbar__nav">
          <router-link to="/prompts" class="topbar__link">
            <el-icon :size="16"><Document /></el-icon>
            Prompt 广场
          </router-link>
          <router-link to="/my/prompts" class="topbar__link" v-if="authStore.isLoggedIn">
            <el-icon :size="16"><List /></el-icon>
            我的 Prompt
          </router-link>
          <router-link to="/prompts/create" class="topbar__link" v-if="authStore.isLoggedIn">
            <el-icon :size="16"><Plus /></el-icon>
            创建
          </router-link>
        </nav>

        <div class="topbar__actions">
          <template v-if="authStore.isLoggedIn">
            <NotificationPopover />
            <el-dropdown trigger="click">
              <span class="topbar__user">
                <el-icon :size="16"><UserFilled /></el-icon>
                {{ authStore.username }}
                <el-icon :size="12"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">
                    <el-icon><Setting /></el-icon> 个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="router.push('/my/prompts')">
                    <el-icon><Document /></el-icon> 我的 Prompt
                  </el-dropdown-item>
                  <el-dropdown-item v-if="authStore.isAdmin" @click="router.push('/admin')" divided>
                    <el-icon><Star /></el-icon> 管理后台
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleLogout" divided>
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/auth?mode=login" class="topbar__link">登录</router-link>
            <router-link to="/auth?mode=register">
              <el-button type="primary" size="small" round>注册</el-button>
            </router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- 页面内容 -->
    <main class="app-layout__main">
      <slot />
    </main>

    <!-- AI 浮动助手（全局） -->
    <AIChatFloating />
  </div>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: var(--neutral-50);
}

.app-layout__main {
  padding-top: 64px;
}

/* 顶部导航 */
.topbar {
  position: fixed;
  top: 0; left: 0; right: 0;
  z-index: 200;
  height: 64px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px) saturate(180%);
  border-bottom: 1px solid var(--neutral-200);
}

.topbar__inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 24px;
}

.topbar__brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  font-weight: 700;
  font-size: 17px;
  color: var(--neutral-900);
}

.topbar__logo {
  width: 34px; height: 34px;
  color: var(--brand-600);
}

.topbar__name {
  background: linear-gradient(135deg, var(--brand-700), var(--brand-500));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.topbar__nav {
  display: flex;
  gap: 4px;
  margin-left: 24px;
}

.topbar__link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  color: var(--neutral-500);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  border-radius: var(--radius-sm);
  transition: all 0.2s;
}

.topbar__link:hover {
  color: var(--brand-600);
  background: var(--brand-50);
}

.topbar__link.router-link-exact-active {
  color: var(--brand-600);
  background: var(--brand-50);
  font-weight: 600;
}

.topbar__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.topbar__user {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--neutral-700);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  transition: background 0.2s;
}

.topbar__user:hover {
  background: var(--neutral-100);
}

</style>
