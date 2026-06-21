<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { Star, Grid, UserFilled, Promotion, ArrowRight } from '@element-plus/icons-vue'
import { getPublicStatsApi } from '@/api/common'
import LandingNavbar from '@/components/landing/LandingNavbar.vue'
import LandingHero from '@/components/landing/LandingHero.vue'
import LandingFeatures from '@/components/landing/LandingFeatures.vue'
import LandingWorkflow from '@/components/landing/LandingWorkflow.vue'
import LandingTopPrompts from '@/components/landing/LandingTopPrompts.vue'
import LandingFooter from '@/components/landing/LandingFooter.vue'

// === 首页统计数据（实时从后端获取） ===
const stats = reactive([
  { target: 0, current: 0, label: '精选提示词', suffix: '+', icon: Star, color: '#6366f1' },
  { target: 0, current: 0, label: '分类标签', suffix: '+', icon: Grid, color: '#3b82f6' },
  { target: 0, current: 0, label: '活跃创作者', suffix: '+', icon: UserFilled, color: '#10b981' },
  { target: 0, current: 0, label: '社区成员', suffix: '+', icon: Promotion, color: '#f59e0b' },
])

const statsLoaded = ref(false)

async function fetchStats() {
  try {
    const data = await getPublicStatsApi()
    // 后端返回 { publishedPrompts, totalCategories, activeCreators, totalUsers }
    stats[0].target = data.publishedPrompts || 0
    stats[1].target = data.totalCategories || 0
    stats[2].target = data.activeCreators || 0
    stats[3].target = data.totalUsers || 0
    statsLoaded.value = true
    // 如果统计区块已在视口内，立即启动动画
    tryAnimate()
  } catch {
    // 接口失败时显示 0，不阻塞页面
  }
}

// === 滚动数字动画 ===
function animateCounters() {
  stats.forEach((stat) => {
    if (stat.target <= 0) {
      stat.current = 0
      return
    }
    const duration = 1500
    const step = Math.max(1, Math.ceil(stat.target / (duration / 30)))
    const timer = setInterval(() => {
      stat.current = Math.min(stat.current + step, stat.target)
      if (stat.current >= stat.target) clearInterval(timer)
    }, 30)
  })
}

let countersStarted = false
function onScroll() {
  tryAnimate()
}

function tryAnimate() {
  if (countersStarted || !statsLoaded.value) return
  const section = document.getElementById('stats-section')
  if (!section) return
  if (section.getBoundingClientRect().top < window.innerHeight * 0.7) {
    countersStarted = true
    animateCounters()
  }
}

onMounted(() => {
  fetchStats()
  window.addEventListener('scroll', onScroll, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<template>
  <div class="landing">
    <LandingNavbar />
    <LandingHero />

    <!-- STATS -->
    <section id="stats-section" class="stats">
      <div class="stats__grid">
        <div
          v-for="(stat, idx) in stats"
          :key="stat.label"
          class="stat-item"
          :style="{ animationDelay: `${idx * 0.1}s` }"
        >
          <div class="stat-item__icon" :style="{ '--c': stat.color }">
            <el-icon :size="20"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-item__number" :style="{ color: stat.color }">
            {{ stat.current }}<small>{{ stat.suffix }}</small>
          </div>
          <div class="stat-item__label">{{ stat.label }}</div>
        </div>
      </div>
    </section>

    <LandingTopPrompts />
    <LandingFeatures />
    <LandingWorkflow />

    <!-- CTA -->
    <section class="cta">
      <div class="cta__card">
        <h2>准备好提升 AI 对话体验了吗？</h2>
        <p>
          加入 AI PromptHub，和上千位创作者一起
          <br />发现、创作、分享高质量的提示词。
        </p>
        <div class="cta__actions">
          <router-link to="/auth?mode=register">
            <el-button type="primary" size="large" round class="cta__btn">
              免费注册账号
              <el-icon :size="18"><ArrowRight /></el-icon>
            </el-button>
          </router-link>
          <router-link to="/prompts">
            <el-button size="large" round class="cta__btn-secondary">
              浏览提示词
            </el-button>
          </router-link>
        </div>
      </div>
    </section>

    <LandingFooter />
  </div>
</template>

<style scoped>
.landing {
  scroll-behavior: smooth;
}

/* STATS */
.stats {
  position: relative; z-index: 10;
  margin-top: -40px; padding: 0 24px;
}

.stats__grid {
  max-width: 1000px; margin: 0 auto;
  display: grid; grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-item {
  padding: 28px 20px;
  border-radius: 20px;
  background: rgba(255,255,255,0.7);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(0,0,0,0.05);
  box-shadow: 0 4px 20px rgba(0,0,0,0.04);
  text-align: center;
  animation: stat-pop 0.5s ease-out both;
  transition: transform 0.2s, box-shadow 0.2s;
}
.stat-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.08);
}

@keyframes stat-pop {
  from { opacity: 0; transform: translateY(20px) scale(0.95); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

.stat-item__icon {
  display: inline-grid;
  width: 42px; height: 42px;
  place-items: center;
  border-radius: 12px;
  margin-bottom: 14px;
  background: color-mix(in srgb, var(--c) 12%, transparent);
  color: var(--c);
}

.stat-item__number {
  font-size: 36px; font-weight: 900;
  letter-spacing: -0.03em; line-height: 1; margin-bottom: 6px;
}
.stat-item__number small { font-size: 20px; }

.stat-item__label {
  font-size: 13px; color: #64748b; font-weight: 500;
}

@media (max-width: 1024px) {
  .stats__grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 640px) {
  .stats__grid { grid-template-columns: 1fr; }
}

/* CTA */
.cta { padding: 60px 24px 80px; }

.cta__card {
  max-width: 800px; margin: 0 auto;
  text-align: center;
  padding: 64px 40px;
  border-radius: 28px;
  background: linear-gradient(135deg, #1e1b4b 0%, #0f172a 50%, #1a1a2e 100%);
  position: relative; overflow: hidden;
}

.cta__card::before {
  content: ''; position: absolute;
  top: -100px; right: -100px;
  width: 300px; height: 300px; border-radius: 50%;
  background: radial-gradient(circle, rgba(99,102,241,0.3), transparent 70%);
}

.cta__card::after {
  content: ''; position: absolute;
  bottom: -80px; left: -80px;
  width: 250px; height: 250px; border-radius: 50%;
  background: radial-gradient(circle, rgba(59,130,246,0.2), transparent 70%);
}

.cta__card h2 {
  position: relative; z-index: 1;
  margin: 0;
  font-size: clamp(28px, 4vw, 38px);
  font-weight: 900; color: #f8fafc;
  letter-spacing: -0.03em;
}

.cta__card p {
  position: relative; z-index: 1;
  margin: 16px 0 32px;
  font-size: 16px; color: #94a3b8; line-height: 1.8;
}

.cta__actions {
  position: relative; z-index: 1;
  display: flex; justify-content: center; gap: 14px; flex-wrap: wrap;
}

.cta__btn {
  padding: 14px 32px !important;
  font-size: 16px !important; font-weight: 700 !important;
  background: linear-gradient(135deg, #6366f1, #4f46e5) !important;
  border: none !important;
  box-shadow: 0 8px 32px rgba(99,102,241,0.4) !important;
  transition: transform 0.2s, box-shadow 0.2s !important;
}
.cta__btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 40px rgba(99,102,241,0.55) !important;
}

.cta__btn-secondary {
  padding: 14px 32px !important;
  font-size: 16px !important; font-weight: 600 !important;
  color: #cbd5e1 !important;
  background: rgba(255,255,255,0.05) !important;
  border: 1px solid rgba(255,255,255,0.12) !important;
  transition: all 0.2s !important;
}
.cta__btn-secondary:hover {
  background: rgba(255,255,255,0.1) !important;
  color: #fff !important;
  border-color: rgba(255,255,255,0.2) !important;
}
</style>
