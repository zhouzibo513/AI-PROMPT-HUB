<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getTopPromptsApi } from '@/api/common'
import { ArrowRight, Star } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()

// Hero 卡片展示的精选提示词（取浏览量 #1）
const topPrompt = ref(null)

onMounted(async () => {
  try {
    const list = await getTopPromptsApi()
    if (list && list.length > 0) topPrompt.value = list[0]
  } catch { /* 接口失败不影响 Hero 展示 */ }
})

const productTags = [
  '提示词模板', '社区精选', '分类管理',
  '一键收藏', '趋势发现', '版本管理',
]

const primaryActionText = computed(() =>
  authStore.isLoggedIn ? '进入工作台' : '免费开始使用',
)
const secondaryActionText = computed(() =>
  authStore.isLoggedIn ? '退出登录' : '浏览提示词库',
)

function handlePrimary() {
  if (authStore.isLoggedIn) { router.push('/prompts'); return }
  router.push({ path: '/auth', query: { mode: 'login' } })
}

function handleSecondary() {
  if (authStore.isLoggedIn) { authStore.logout(); return }
  router.push('/prompts')
}

function goTopPrompt() {
  if (topPrompt.value) router.push(`/prompts/${topPrompt.value.id}`)
}
</script>

<template>
  <section id="hero" class="hero">
    <div class="hero__bg" aria-hidden="true">
      <div class="hero__orb hero__orb--1"></div>
      <div class="hero__orb hero__orb--2"></div>
      <div class="hero__orb hero__orb--3"></div>
      <div class="hero__grid"></div>
    </div>

    <div class="hero__particles" aria-hidden="true">
      <span v-for="n in 20" :key="n" class="particle" :style="{
        left: `${Math.random() * 100}%`,
        top: `${Math.random() * 100}%`,
        animationDelay: `${Math.random() * 8}s`,
        animationDuration: `${6 + Math.random() * 8}s`,
        width: `${2 + Math.random() * 4}px`,
        height: `${2 + Math.random() * 4}px`,
      }"></span>
    </div>

    <div class="hero__body">
      <div class="hero__content">
        <div class="hero__badge">
          <span class="hero__badge-dot"></span>
          AI 提示词管理与共享平台
        </div>

        <h1 class="hero__title">
          让每一次
          <span class="hero__title-gradient">AI 对话</span>
          <br />都精准高效
        </h1>

        <p class="hero__subtitle">
          发现、创作、分享高质量的 AI 提示词。从零散的文本到体系化的知识库，
          让提示词成为可复用、可沉淀的数字资产。
        </p>

        <div class="hero__actions">
          <el-button type="primary" size="large" round class="hero__btn-primary" @click="handlePrimary">
            {{ primaryActionText }}
            <el-icon :size="18" class="hero__btn-arrow"><ArrowRight /></el-icon>
          </el-button>
          <el-button size="large" round class="hero__btn-secondary" @click="handleSecondary">
            {{ secondaryActionText }}
          </el-button>
        </div>

        <div class="hero__tags">
          <span v-for="tag in productTags" :key="tag" class="hero__tag">{{ tag }}</span>
        </div>
      </div>

      <!-- 预览卡片 -->
      <div class="hero__visual">
        <div
          class="hero-card"
          :class="{ 'hero-card--clickable': !!topPrompt }"
          @click="goTopPrompt"
        >
          <div class="hero-card__header">
            <span class="hero-card__dots"><i></i><i></i><i></i></span>
            <span class="hero-card__title">{{ topPrompt ? topPrompt.title : '精选提示词' }}</span>
          </div>
          <div class="hero-card__body">
            <p class="hero-card__summary">
              {{ topPrompt ? (topPrompt.summary || topPrompt.title) : '社区浏览量最高的提示词' }}
            </p>
            <div class="hero-card__badge">
              <el-icon :size="14"><Star /></el-icon>
              {{ topPrompt ? `浏览 ${topPrompt.viewCount || 0} 次` : '精选提示词' }}
            </div>
          </div>
        </div>
        <div class="hero-card hero-card--float">
          <div class="hero-card__body">
            <div class="hero-card__avatar"></div>
            <div class="hero-card__text">
              <div class="hero-card__line hero-card__line--s"></div>
              <div class="hero-card__line hero-card__line--xs"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  background: #0b0f1c;
  overflow: hidden;
  padding: 100px 0 80px;
}

.hero__bg { position: absolute; inset: 0; pointer-events: none; }

.hero__orb {
  position: absolute; border-radius: 50%;
  filter: blur(120px); opacity: 0.45;
  animation: orb 18s ease-in-out infinite;
}
.hero__orb--1 {
  width: 600px; height: 600px;
  top: -150px; left: -100px;
  background: radial-gradient(circle, rgba(99,102,241,0.5), transparent 65%);
}
.hero__orb--2 {
  width: 500px; height: 500px;
  bottom: -150px; right: -80px;
  background: radial-gradient(circle, rgba(59,130,246,0.4), transparent 65%);
  animation-delay: -6s; animation-duration: 22s;
}
.hero__orb--3 {
  width: 400px; height: 400px;
  top: 50%; left: 50%;
  background: radial-gradient(circle, rgba(16,185,129,0.2), transparent 65%);
  animation-delay: -12s; animation-duration: 20s;
}

.hero__grid {
  position: absolute; inset: 0;
  background-image:
    linear-gradient(rgba(255,255,255,0.025) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.025) 1px, transparent 1px);
  background-size: 64px 64px;
  mask-image: radial-gradient(ellipse at 50% 50%, black 40%, transparent 70%);
}

@keyframes orb {
  0%, 100% { transform: translate(0,0) scale(1); }
  25%  { transform: translate(60px,-40px) scale(1.1); }
  50%  { transform: translate(-30px,30px) scale(0.92); }
  75%  { transform: translate(-40px,-20px) scale(1.04); }
}

.hero__particles { position: absolute; inset: 0; pointer-events: none; }

.particle {
  position: absolute; border-radius: 50%;
  background: rgba(255,255,255,0.25);
  animation: particle-float linear infinite;
}

@keyframes particle-float {
  0%   { transform: translateY(0) scale(1); opacity: 0; }
  20%  { opacity: 1; }
  80%  { opacity: 1; }
  100% { transform: translateY(-600px) scale(0); opacity: 0; }
}

.hero__body {
  position: relative; z-index: 10;
  max-width: 1200px; margin: 0 auto; padding: 0 24px;
  width: 100%;
  display: grid; grid-template-columns: 1fr 1fr;
  gap: 60px; align-items: center;
}

.hero__content { max-width: 580px; }

.hero__badge {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 6px 16px 6px 8px;
  border-radius: 999px;
  background: rgba(99,102,241,0.12);
  border: 1px solid rgba(99,102,241,0.25);
  color: #a5b4fc;
  font-size: 13px; font-weight: 500;
  margin-bottom: 28px;
}

.hero__badge-dot {
  width: 8px; height: 8px; border-radius: 50%;
  background: #818cf8;
  animation: pulse-dot 2s ease-in-out infinite;
}

@keyframes pulse-dot {
  0%, 100% { box-shadow: 0 0 0 0 rgba(129,140,248,0.4); }
  50% { box-shadow: 0 0 0 8px rgba(129,140,248,0); }
}

.hero__title {
  font-size: clamp(42px, 6.5vw, 68px);
  font-weight: 900;
  line-height: 1.06;
  letter-spacing: -0.04em;
  color: #f8fafc;
  margin: 0;
}

.hero__title-gradient {
  background: linear-gradient(135deg, #818cf8 0%, #6366f1 30%, #3b82f6 60%, #06b6d4 100%);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: gradient-shift 4s ease infinite;
}

@keyframes gradient-shift {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.hero__subtitle {
  font-size: 17px; color: #94a3b8;
  line-height: 1.8; margin: 24px 0 0;
}

.hero__actions {
  display: flex; flex-wrap: wrap; gap: 14px; margin-top: 36px;
}

.hero__btn-primary {
  padding: 14px 28px !important;
  font-size: 16px !important; font-weight: 700 !important;
  background: linear-gradient(135deg, #6366f1, #4f46e5) !important;
  border: none !important;
  box-shadow: 0 8px 32px rgba(99,102,241,0.4) !important;
  transition: transform 0.2s, box-shadow 0.2s !important;
}
.hero__btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 40px rgba(99,102,241,0.55) !important;
}
.hero__btn-arrow {
  margin-left: 6px;
  transition: transform 0.2s;
}
.hero__btn-primary:hover .hero__btn-arrow { transform: translateX(3px); }

.hero__btn-secondary {
  padding: 14px 28px !important;
  font-size: 16px !important; font-weight: 600 !important;
  color: #cbd5e1 !important;
  background: rgba(255,255,255,0.05) !important;
  border: 1px solid rgba(255,255,255,0.12) !important;
  transition: all 0.2s !important;
}
.hero__btn-secondary:hover {
  background: rgba(255,255,255,0.1) !important;
  border-color: rgba(255,255,255,0.2) !important;
  color: #fff !important;
  transform: translateY(-2px);
}

.hero__tags {
  display: flex; flex-wrap: wrap; gap: 8px; margin-top: 28px;
}

.hero__tag {
  padding: 5px 12px;
  font-size: 12px; font-weight: 500;
  color: #94a3b8;
  background: rgba(255,255,255,0.04);
  border: 1px solid rgba(255,255,255,0.08);
  border-radius: 6px;
  transition: all 0.2s;
}
.hero__tag:hover {
  color: #e2e8f0;
  border-color: rgba(255,255,255,0.18);
  background: rgba(255,255,255,0.08);
}

.hero__visual { position: relative; display: flex; justify-content: center; }

.hero-card {
  background: rgba(255,255,255,0.04);
  border: 1px solid rgba(255,255,255,0.08);
  border-radius: 16px;
  padding: 20px;
  width: 320px;
  backdrop-filter: blur(10px);
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}

.hero-card__header {
  display: flex; align-items: center; gap: 10px; margin-bottom: 20px;
}

.hero-card__dots { display: flex; gap: 5px; }
.hero-card__dots i {
  width: 8px; height: 8px; border-radius: 50%;
  background: rgba(255,255,255,0.3);
}

.hero-card__title { font-size: 13px; color: #94a3b8; }

.hero-card--clickable { cursor: pointer; }
.hero-card--clickable:hover { border-color: rgba(129,140,248,0.3); }

.hero-card__summary {
  margin: 0 0 16px;
  font-size: 14px;
  color: #94a3b8;
  line-height: 1.6;
  display: -webkit-box;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.hero-card__line {
  height: 8px; border-radius: 4px; margin-bottom: 10px;
  background: rgba(255,255,255,0.06);
}
.hero-card__line--1 { width: 100%; }
.hero-card__line--2 { width: 75%; }
.hero-card__line--3 { width: 50%; margin-bottom: 16px; }

.hero-card__badge {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 6px 12px; border-radius: 8px;
  background: rgba(99,102,241,0.15);
  color: #a5b4fc;
  font-size: 13px; font-weight: 600;
}

.hero-card--float {
  position: absolute;
  width: 200px;
  bottom: -30px; right: -40px;
  padding: 14px;
  animation: float-card 6s ease-in-out infinite;
}

@keyframes float-card {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-12px) rotate(-2deg); }
}

.hero-card__avatar {
  width: 32px; height: 32px; border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  flex-shrink: 0;
}

.hero-card--float .hero-card__body {
  display: flex; gap: 12px; align-items: center;
}

.hero-card__text { flex: 1; }
.hero-card__line--s  { width: 80%; height: 6px; margin-bottom: 6px; }
.hero-card__line--xs { width: 50%; height: 6px; margin-bottom: 0; }

@media (max-width: 1024px) {
  .hero__body { grid-template-columns: 1fr; gap: 48px; }
  .hero__visual { display: none; }
}

@media (max-width: 640px) {
  .hero__title { font-size: 34px; }
  .hero__actions { flex-direction: column; }
}
</style>
