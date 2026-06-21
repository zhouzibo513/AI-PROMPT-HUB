<script setup>
import { Search, Upload, Finished } from '@element-plus/icons-vue'

const steps = [
  {
    num: '01', icon: Search, title: '发现',
    desc: '浏览分类或搜索关键词，找到最适合你使用场景的优质提示词。',
  },
  {
    num: '02', icon: Upload, title: '创作',
    desc: '使用可视化编辑器编写结构化提示词，一键发布到社区与大家分享。',
  },
  {
    num: '03', icon: Finished, title: '沉淀',
    desc: '收藏优质内容，构建个人知识体系，让每一次 AI 对话都更高效。',
  },
]
</script>

<template>
  <section id="how-it-works" class="workflow">
    <div class="section-header">
      <h2 class="section-header__title">
        三步开启你的
        <span class="text-gradient">提示词之旅</span>
      </h2>
      <p class="section-header__desc">
        从发现到创作再到沉淀，简单三步，效率翻倍
      </p>
    </div>

    <div class="workflow__steps">
      <article
        v-for="(step, idx) in steps"
        :key="step.num"
        class="step-card"
        :style="{ animationDelay: `${idx * 0.15}s` }"
      >
        <div class="step-card__num">{{ step.num }}</div>
        <div class="step-card__icon">
          <el-icon :size="24"><component :is="step.icon" /></el-icon>
        </div>
        <h3>{{ step.title }}</h3>
        <p>{{ step.desc }}</p>
        <div v-if="idx < steps.length - 1" class="step-card__connector" aria-hidden="true">
          <svg width="120" height="16" viewBox="0 0 120 16">
            <path d="M4 8 L96 8" stroke="currentColor" stroke-width="1.5" stroke-dasharray="6 4" opacity="0.3"/>
            <path d="M100 4 L112 8 L100 12" stroke="currentColor" stroke-width="1.5" fill="none" opacity="0.3"/>
          </svg>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
.workflow { padding: 80px 24px 100px; background: #f8fafc; }

.section-header {
  text-align: center; max-width: 600px; margin: 0 auto 60px;
}

.section-header__title {
  font-size: clamp(30px, 4.5vw, 44px);
  font-weight: 900; letter-spacing: -0.03em;
  color: #0f172a; margin: 0; line-height: 1.15;
}

.text-gradient {
  background: linear-gradient(135deg, #6366f1, #3b82f6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.section-header__desc {
  font-size: 17px; color: #64748b; margin: 12px 0 0;
}

.workflow__steps {
  max-width: 1000px; margin: 0 auto;
  display: flex; gap: 20px; align-items: flex-start;
}

.step-card {
  flex: 1; text-align: center;
  padding: 40px 24px 32px;
  position: relative;
  animation: feature-in 0.5s ease-out both;
}

@keyframes feature-in {
  from { opacity: 0; transform: translateY(16px); }
  to   { opacity: 1; transform: translateY(0); }
}

.step-card__num {
  font-size: 56px; font-weight: 900;
  color: rgba(99,102,241,0.1);
  line-height: 1; margin-bottom: -24px;
}

.step-card__icon {
  width: 64px; height: 64px;
  margin: 0 auto 20px;
  display: grid; place-items: center;
  border-radius: 20px;
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  color: #fff;
  box-shadow: 0 8px 28px rgba(99,102,241,0.35);
  position: relative; z-index: 1;
}

.step-card h3 {
  font-size: 19px; font-weight: 800;
  color: #1e293b; margin: 0 0 8px;
  letter-spacing: -0.02em;
}

.step-card p {
  margin: 0; font-size: 14px; color: #64748b; line-height: 1.7;
}

.step-card__connector {
  position: absolute; top: 80px; right: -60px;
  color: #cbd5e1; pointer-events: none;
}

@media (max-width: 1024px) {
  .workflow__steps { flex-direction: column; gap: 12px; }
  .step-card__connector { display: none; }
}

@media (max-width: 640px) {
  .step-card { padding: 24px 12px; }
}
</style>
