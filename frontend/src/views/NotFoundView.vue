<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { HomeFilled, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
</script>

<template>
  <div class="not-found-page">
    <div class="not-found-bg" aria-hidden="true">
      <div class="not-found-orb not-found-orb--1"></div>
      <div class="not-found-orb not-found-orb--2"></div>
    </div>

    <div class="not-found-content">
      <div class="not-found-code">404</div>
      <h1 class="not-found-title">页面走丢了</h1>
      <p class="not-found-desc">
        你访问的页面不存在或已被移除。<br />
        别担心，点击下方按钮回到正轨。
      </p>

      <div class="not-found-actions">
        <el-button type="primary" size="large" round @click="router.push('/')">
          <el-icon :size="16"><HomeFilled /></el-icon>
          回到首页
        </el-button>
        <el-button size="large" round @click="router.push('/prompts')">
          浏览提示词
          <el-icon :size="16"><ArrowRight /></el-icon>
        </el-button>
      </div>

      <router-link to="/" class="not-found-logo">
        <svg viewBox="0 0 48 48" fill="none" width="28" height="28">
          <rect width="48" height="48" rx="14" fill="currentColor" fill-opacity="0.15"/>
          <path d="M14 18a4 4 0 1 1 8 0 4 4 0 0 1-8 0zm12 0a4 4 0 1 1 8 0 4 4 0 0 1-8 0zM16 28l4-4 4 4 4-6 6 10H12l4-4z" fill="currentColor"/>
        </svg>
        AI PromptHub
      </router-link>
    </div>
  </div>
</template>

<style scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0b0f1c;
  position: relative;
  overflow: hidden;
  padding: 24px;
}

.not-found-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.not-found-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.5;
  animation: orb 16s ease-in-out infinite;
}

.not-found-orb--1 {
  width: 500px;
  height: 500px;
  top: -100px;
  left: -80px;
  background: radial-gradient(circle, rgba(99,102,241,0.5), transparent 65%);
}

.not-found-orb--2 {
  width: 400px;
  height: 400px;
  bottom: -80px;
  right: -60px;
  background: radial-gradient(circle, rgba(59,130,246,0.4), transparent 65%);
  animation-delay: -8s;
}

@keyframes orb {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(40px, -30px) scale(1.1); }
}

.not-found-content {
  position: relative;
  z-index: 10;
  text-align: center;
  max-width: 480px;
}

.not-found-code {
  font-size: clamp(120px, 20vw, 180px);
  font-weight: 900;
  line-height: 1;
  letter-spacing: -0.06em;
  background: linear-gradient(135deg, #818cf8 0%, #6366f1 40%, #3b82f6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
  animation: code-glow 3s ease-in-out infinite alternate;
}

@keyframes code-glow {
  from { filter: drop-shadow(0 0 20px rgba(99, 102, 241, 0.3)); }
  to   { filter: drop-shadow(0 0 40px rgba(99, 102, 241, 0.6)); }
}

.not-found-title {
  font-size: 28px;
  font-weight: 800;
  color: #f8fafc;
  margin: 0 0 16px;
  letter-spacing: -0.02em;
}

.not-found-desc {
  font-size: 16px;
  color: #94a3b8;
  line-height: 1.8;
  margin: 0 0 36px;
}

.not-found-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
  margin-bottom: 48px;
}

.not-found-actions .el-button--primary {
  background: linear-gradient(135deg, #6366f1, #4f46e5) !important;
  border: none !important;
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.4) !important;
  font-weight: 700 !important;
}

.not-found-actions .el-button--default {
  color: #cbd5e1 !important;
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
  font-weight: 600 !important;
}

.not-found-logo {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #64748b;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: color 0.2s;
}

.not-found-logo:hover {
  color: #a5b4fc;
}
</style>
