<script setup>
import {
  MagicStick, Collection, TrendCharts, ChatLineSquare,
  FolderOpened, Monitor,
} from '@element-plus/icons-vue'

const features = [
  {
    icon: MagicStick,
    title: 'Prompt 创作',
    desc: '结构化编写提示词，支持变量替换、版本管理和一键复制，让每一次 AI 对话都可预期、可复现。',
    gradient: 'linear-gradient(135deg, #6366f1, #8b5cf6)',
  },
  {
    icon: Collection,
    title: '分类与收藏',
    desc: '多维度分类体系配合灵活标签，让海量提示词井然有序。一键收藏沉淀最有价值的内容。',
    gradient: 'linear-gradient(135deg, #3b82f6, #06b6d4)',
  },
  {
    icon: TrendCharts,
    title: '智能推荐',
    desc: '基于浏览、收藏、评分等多维数据构建排序策略。热门趋势一目了然，优质内容不再石沉大海。',
    gradient: 'linear-gradient(135deg, #10b981, #14b8a6)',
  },
  {
    icon: ChatLineSquare,
    title: '社区分享',
    desc: '一键发布提示词到社区，与其他创作者交流讨论。灵感碰撞，让好想法不断进化。',
    gradient: 'linear-gradient(135deg, #f59e0b, #ef4444)',
  },
  {
    icon: FolderOpened,
    title: '个人知识库',
    desc: '将收藏的提示词整理成专属知识体系，按场景快速检索。积累越多，效率越高。',
    gradient: 'linear-gradient(135deg, #ec4899, #f43f5e)',
  },
  {
    icon: Monitor,
    title: '随处可用',
    desc: '响应式设计适配桌面与移动端，无论在哪都能随时查找、编辑和使用你的提示词库。',
    gradient: 'linear-gradient(135deg, #0ea5e9, #6366f1)',
  },
]
</script>

<template>
  <section id="features" class="features">
    <div class="section-header">
      <h2 class="section-header__title">
        一套完整的
        <span class="text-gradient">提示词管理方案</span>
      </h2>
      <p class="section-header__desc">
        从创作、组织到发现，覆盖提示词全生命周期
      </p>
    </div>

    <div class="features__grid">
      <article
        v-for="(feat, idx) in features"
        :key="feat.title"
        class="feature-card"
        :style="{ '--gradient': feat.gradient, animationDelay: `${idx * 0.08}s` }"
      >
        <div class="feature-card__icon-wrap">
          <el-icon :size="22"><component :is="feat.icon" /></el-icon>
        </div>
        <div class="feature-card__text">
          <h3>{{ feat.title }}</h3>
          <p>{{ feat.desc }}</p>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
.features { padding: 100px 24px 80px; }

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

.features__grid {
  max-width: 1200px; margin: 0 auto;
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 18px;
}

.feature-card {
  display: flex; gap: 18px;
  padding: 28px;
  border-radius: 20px;
  background: #fff;
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  transition: all 0.3s ease;
  animation: feature-in 0.5s ease-out both;
}

@keyframes feature-in {
  from { opacity: 0; transform: translateY(16px); }
  to   { opacity: 1; transform: translateY(0); }
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 40px rgba(0,0,0,0.08);
  border-color: rgba(99,102,241,0.2);
}

.feature-card__icon-wrap {
  width: 48px; height: 48px;
  flex-shrink: 0;
  display: grid; place-items: center;
  border-radius: 14px;
  background: var(--gradient);
  color: #fff;
  box-shadow: 0 6px 16px rgba(0,0,0,0.15);
  transition: transform 0.3s;
}
.feature-card:hover .feature-card__icon-wrap {
  transform: scale(1.1) rotate(-5deg);
}

.feature-card__text h3 {
  margin: 0 0 6px;
  font-size: 16px; font-weight: 800;
  color: #1e293b; letter-spacing: -0.01em;
}

.feature-card__text p {
  margin: 0; font-size: 13.5px; color: #64748b; line-height: 1.65;
}

@media (max-width: 1024px) {
  .features__grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 640px) {
  .features__grid { grid-template-columns: 1fr; }
}
</style>
