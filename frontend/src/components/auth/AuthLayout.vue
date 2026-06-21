<script setup>
import { Collection, EditPen, Share } from '@element-plus/icons-vue'

defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
})

const features = [
  { icon: Collection, text: '海量精选提示词库' },
  { icon: EditPen, text: '可视化提示词编辑器' },
  { icon: Share, text: '社区分享与协作' },
]
</script>

<template>
  <div class="auth-layout">
    <!-- 动态 Aurora 背景 -->
    <div class="aurora-bg" aria-hidden="true">
      <div class="aurora aurora--1"></div>
      <div class="aurora aurora--2"></div>
      <div class="aurora aurora--3"></div>
      <div class="aurora-grid"></div>
    </div>

    <!-- 浮动几何图形 -->
    <div class="floating-shapes" aria-hidden="true">
      <div class="shape shape--circle shape--pos-1"></div>
      <div class="shape shape--circle shape--pos-2"></div>
      <div class="shape shape--square shape--pos-3"></div>
      <div class="shape shape--triangle shape--pos-4"></div>
    </div>

    <!-- 左侧品牌面板 -->
    <aside class="brand-panel">
      <div class="brand-panel__inner">
        <!-- Logo -->
        <div class="brand-logo">
          <div class="brand-logo__mark">
            <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect width="48" height="48" rx="14" fill="currentColor" fill-opacity="0.18" />
              <path
                d="M14 18a4 4 0 1 1 8 0 4 4 0 0 1-8 0zm12 0a4 4 0 1 1 8 0 4 4 0 0 1-8 0zM16 28l4-4 4 4 4-6 6 10H12l4-4z"
                fill="currentColor"
              />
            </svg>
          </div>
          <div class="brand-logo__text">
            <span class="brand-logo__name">AI PromptHub</span>
            <span class="brand-logo__tagline">Prompt 共享与生成平台</span>
          </div>
        </div>

        <p class="brand-desc">
          发现、创作、分享高质量的 AI 提示词<br />让每一次对话都精准高效
        </p>

        <!-- 玻璃拟态特性卡片 -->
        <div class="brand-features">
          <div
            v-for="(feat, idx) in features"
            :key="idx"
            class="feature-card"
            :style="{ animationDelay: `${idx * 0.1}s` }"
          >
            <div class="feature-card__icon">
              <el-icon :size="18"><component :is="feat.icon" /></el-icon>
            </div>
            <span>{{ feat.text }}</span>
            <div class="feature-card__glow"></div>
          </div>
        </div>
      </div>
    </aside>

    <!-- 右侧表单面板 -->
    <main class="form-panel">
      <div class="form-panel__container">
        <div class="form-header">
          <h1 class="form-title">{{ title }}</h1>
          <p class="form-subtitle">{{ subtitle }}</p>
        </div>
        <div class="form-card">
          <slot />
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
/* ============================================
   Layout
   ============================================ */
.auth-layout {
  display: flex;
  min-height: 100vh;
  width: 100%;
  position: relative;
  overflow: hidden;
  background: var(--neutral-950);
}

/* ============================================
   Aurora 动态背景
   ============================================ */
.aurora-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.aurora {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.5;
  animation: aurora-drift 20s ease-in-out infinite;
}

.aurora--1 {
  width: 600px;
  height: 600px;
  top: -200px;
  left: -100px;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.5) 0%, transparent 70%);
  animation-delay: 0s;
}

.aurora--2 {
  width: 500px;
  height: 500px;
  bottom: -150px;
  left: 30%;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.4) 0%, transparent 70%);
  animation-delay: -7s;
  animation-duration: 24s;
}

.aurora--3 {
  width: 450px;
  height: 450px;
  top: 40%;
  right: -100px;
  background: radial-gradient(circle, rgba(14, 165, 233, 0.35) 0%, transparent 70%);
  animation-delay: -14s;
  animation-duration: 18s;
}

.aurora-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
  mask-image: radial-gradient(ellipse at 35% 50%, black 30%, transparent 70%);
}

@keyframes aurora-drift {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(60px, -40px) scale(1.1); }
  50% { transform: translate(-30px, 50px) scale(0.95); }
  75% { transform: translate(-50px, -30px) scale(1.05); }
}

/* ============================================
   浮动几何图形
   ============================================ */
.floating-shapes {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.shape {
  position: absolute;
  opacity: 0.08;
  border: 1.5px solid rgba(255, 255, 255, 0.3);
  animation: float-shape 16s ease-in-out infinite;
}

.shape--circle {
  border-radius: 50%;
}

.shape--square {
  border-radius: 8px;
}

.shape--triangle {
  width: 0 !important;
  height: 0 !important;
  border: none !important;
  border-left: 30px solid transparent !important;
  border-right: 30px solid transparent !important;
  border-bottom: 52px solid rgba(255, 255, 255, 0.15) !important;
  background: transparent !important;
}

.shape--pos-1 {
  width: 180px;
  height: 180px;
  top: 10%;
  right: 55%;
  animation-delay: 0s;
}

.shape--pos-2 {
  width: 100px;
  height: 100px;
  top: 70%;
  right: 60%;
  animation-delay: -5s;
  animation-duration: 14s;
}

.shape--pos-3 {
  width: 70px;
  height: 70px;
  top: 20%;
  right: 52%;
  animation-delay: -10s;
  animation-duration: 18s;
  transform: rotate(45deg);
}

.shape--pos-4 {
  top: 75%;
  right: 58%;
  animation-delay: -3s;
  animation-duration: 20s;
}

@keyframes float-shape {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  33% { transform: translateY(-30px) rotate(5deg); }
  66% { transform: translateY(20px) rotate(-3deg); }
}

/* ============================================
   左侧品牌面板
   ============================================ */
.brand-panel {
  position: relative;
  z-index: 1;
  flex: 0 0 48%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
}

.brand-panel__inner {
  max-width: 440px;
}

/* Logo */
.brand-logo {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
}

.brand-logo__mark {
  width: 52px;
  height: 52px;
  flex-shrink: 0;
  color: var(--brand-400);
  filter: drop-shadow(0 8px 24px rgba(59, 130, 246, 0.4));
}

.brand-logo__mark svg {
  width: 100%;
  height: 100%;
}

.brand-logo__text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-logo__name {
  font-size: 30px;
  font-weight: 800;
  letter-spacing: -0.03em;
  background: linear-gradient(135deg, #e0f2fe 0%, #93c5fd 50%, #60a5fa 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-logo__tagline {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.45);
  letter-spacing: 0.02em;
}

/* 描述文字 */
.brand-desc {
  font-size: 17px;
  line-height: 1.85;
  color: rgba(255, 255, 255, 0.55);
  margin-bottom: 48px;
  letter-spacing: 0.01em;
}

/* 玻璃拟态特性卡片 */
.brand-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.04);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.8);
  font-size: 14.5px;
  letter-spacing: 0.02em;
  transition:
    background var(--duration-normal) var(--ease-out),
    border-color var(--duration-normal) var(--ease-out),
    transform var(--duration-normal) var(--ease-out);
  overflow: hidden;
  animation: card-fade-in 0.6s var(--ease-out) both;
}

@keyframes card-fade-in {
  from {
    opacity: 0;
    transform: translateX(-12px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.feature-card:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateX(6px);
}

.feature-card__icon {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: var(--radius-sm);
  background: rgba(59, 130, 246, 0.25);
  color: var(--brand-300);
  flex-shrink: 0;
  transition: background var(--duration-normal) var(--ease-out);
}

.feature-card:hover .feature-card__icon {
  background: rgba(59, 130, 246, 0.4);
}

.feature-card__glow {
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: radial-gradient(
    400px circle at var(--mouse-x, 50%) var(--mouse-y, 50%),
    rgba(59, 130, 246, 0.1),
    transparent 40%
  );
  opacity: 0;
  transition: opacity var(--duration-normal) var(--ease-out);
  pointer-events: none;
}

.feature-card:hover .feature-card__glow {
  opacity: 1;
}

/* ============================================
   右侧表单面板
   ============================================ */
.form-panel {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-panel__container {
  width: 100%;
  max-width: 440px;
}

.form-header {
  text-align: center;
  margin-bottom: 32px;
}

.form-title {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.03em;
  color: #fff;
  margin: 0 0 8px;
}

.form-subtitle {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.45);
  margin: 0;
}

/* 表单玻璃卡片 */
.form-card {
  padding: 36px 32px;
  border-radius: var(--radius-xl);
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

/* ============================================
   响应式
   ============================================ */
@media (max-width: 900px) {
  .brand-panel {
    display: none;
  }

  .form-panel {
    padding: 24px;
  }

  .form-panel__container {
    max-width: 100%;
  }

  .form-title {
    font-size: 26px;
  }

  .form-card {
    padding: 28px 20px;
    border-radius: var(--radius-lg);
  }
}
</style>
