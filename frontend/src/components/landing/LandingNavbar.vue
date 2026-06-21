<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { UserFilled } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()
</script>

<template>
  <header class="navbar">
    <div class="navbar__inner">
      <router-link to="/" class="navbar__brand">
        <span class="navbar__logo">
          <svg viewBox="0 0 48 48" fill="none">
            <rect width="48" height="48" rx="14" fill="currentColor" fill-opacity="0.15"/>
            <path d="M14 18a4 4 0 1 1 8 0 4 4 0 0 1-8 0zm12 0a4 4 0 1 1 8 0 4 4 0 0 1-8 0zM16 28l4-4 4 4 4-6 6 10H12l4-4z" fill="currentColor"/>
          </svg>
        </span>
        <span class="navbar__name">AI PromptHub</span>
      </router-link>

      <nav class="navbar__links">
        <a href="#hero">首页</a>
        <a href="#features">功能</a>
        <a href="#how-it-works">流程</a>
        <router-link to="/prompts">提示词广场</router-link>
      </nav>

      <div class="navbar__actions">
        <template v-if="authStore.isLoggedIn">
          <span class="navbar__user">
            <el-icon :size="16"><UserFilled /></el-icon>
            {{ authStore.username }}
          </span>
          <el-button size="small" round @click="authStore.logout()">退出</el-button>
        </template>
        <template v-else>
          <router-link to="/auth?mode=login" class="navbar__login">登录</router-link>
          <router-link to="/auth?mode=register">
            <el-button type="primary" size="small" round>注册</el-button>
          </router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<style scoped>
.navbar {
  position: fixed;
  top: 0; left: 0; right: 0;
  z-index: 200;
  background: rgba(11, 15, 28, 0.72);
  backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.navbar__inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.navbar__brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  font-weight: 700;
  font-size: 17px;
  letter-spacing: -0.02em;
}

.navbar__logo {
  width: 34px; height: 34px;
  color: #6366f1;
}
.navbar__logo svg { width: 100%; height: 100%; }

.navbar__name {
  background: linear-gradient(135deg, #e0e7ff, #a5b4fc);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.navbar__links {
  display: flex; gap: 4px; margin-left: 32px;
}

.navbar__links a {
  padding: 6px 14px;
  color: #94a3b8;
  text-decoration: none;
  font-size: 14px;
  border-radius: 8px;
  transition: all 0.2s;
}

.navbar__links a:hover { color: #fff; background: rgba(255,255,255,0.06); }

.navbar__actions {
  display: flex; align-items: center; gap: 12px; margin-left: auto;
}

.navbar__user {
  display: flex; align-items: center; gap: 6px;
  color: #94a3b8; font-size: 14px;
}

.navbar__login {
  color: #94a3b8; text-decoration: none; font-size: 14px;
  transition: color 0.2s;
}
.navbar__login:hover { color: #fff; }

@media (max-width: 640px) {
  .navbar__links { display: none; }
}
</style>
