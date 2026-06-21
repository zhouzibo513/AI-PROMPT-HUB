<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getTopPromptsApi } from '@/api/common'
import { View, Star, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const prompts = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    prompts.value = await getTopPromptsApi()
  } catch {
    prompts.value = []
  } finally {
    loading.value = false
  }
})

function goDetail(id) {
  router.push(`/prompts/${id}`)
}

function ratingColor(avg) {
  if (!avg || avg <= 0) return '#94a3b8'
  if (avg >= 4.5) return '#f59e0b'
  if (avg >= 3.5) return '#6366f1'
  return '#94a3b8'
}
</script>

<template>
  <section v-if="!loading && prompts.length > 0" id="top-prompts" class="top-prompts">
    <div class="section-header">
      <h2 class="section-header__title">
        精选
        <span class="text-gradient">提示词</span>
      </h2>
      <p class="section-header__desc">
        社区中最受欢迎的提示词，由真实浏览数据驱动
      </p>
    </div>

    <div class="top-prompts__grid">
      <article
        v-for="(p, idx) in prompts"
        :key="p.id"
        class="prompt-card"
        :style="{ animationDelay: `${idx * 0.06}s` }"
        @click="goDetail(p.id)"
      >
        <div class="prompt-card__rank">{{ idx + 1 }}</div>
        <div class="prompt-card__body">
          <h3 class="prompt-card__title">{{ p.title }}</h3>
          <p class="prompt-card__summary">{{ p.summary || '暂无简介' }}</p>

          <div class="prompt-card__meta">
            <span class="prompt-card__author">
              <el-icon :size="13"><UserFilled /></el-icon>
              {{ p.authorName }}
            </span>
            <span class="prompt-card__stat">
              <el-icon :size="13"><View /></el-icon>
              {{ p.viewCount || 0 }}
            </span>
            <span class="prompt-card__stat">
              <el-icon :size="13"><Star /></el-icon>
              <span :style="{ color: ratingColor(p.ratingAvg), fontWeight: 600 }">
                {{ p.ratingAvg ? Number(p.ratingAvg).toFixed(1) : '-' }}
              </span>
            </span>
          </div>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
.top-prompts {
  padding: 60px 24px 80px;
}

.section-header {
  text-align: center;
  max-width: 600px;
  margin: 0 auto 48px;
}

.section-header__title {
  font-size: clamp(30px, 4.5vw, 44px);
  font-weight: 900;
  letter-spacing: -0.03em;
  color: #0f172a;
  margin: 0;
  line-height: 1.15;
}

.text-gradient {
  background: linear-gradient(135deg, #6366f1, #3b82f6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.section-header__desc {
  font-size: 17px;
  color: #64748b;
  margin: 12px 0 0;
}

.top-prompts__grid {
  max-width: 1100px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.prompt-card {
  display: flex;
  gap: 16px;
  padding: 22px;
  border-radius: 16px;
  background: #fff;
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
  cursor: pointer;
  transition: all 0.3s ease;
  animation: card-in 0.45s ease-out both;
}

@keyframes card-in {
  from { opacity: 0; transform: translateY(14px); }
  to { opacity: 1; transform: translateY(0); }
}

.prompt-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 36px rgba(0, 0, 0, 0.08);
  border-color: rgba(99, 102, 241, 0.2);
}

.prompt-card__rank {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
}

.prompt-card:nth-child(1) .prompt-card__rank {
  background: linear-gradient(135deg, #f59e0b, #fbbf24);
}
.prompt-card:nth-child(2) .prompt-card__rank {
  background: linear-gradient(135deg, #94a3b8, #cbd5e1);
}
.prompt-card:nth-child(3) .prompt-card__rank {
  background: linear-gradient(135deg, #d97706, #f59e0b);
}

.prompt-card__body {
  flex: 1;
  min-width: 0;
}

.prompt-card__title {
  margin: 0 0 6px;
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.prompt-card__summary {
  margin: 0 0 12px;
  font-size: 13px;
  color: #94a3b8;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.prompt-card__meta {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 12px;
  color: #94a3b8;
}

.prompt-card__author,
.prompt-card__stat {
  display: flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}

@media (max-width: 1024px) {
  .top-prompts__grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 640px) {
  .top-prompts__grid { grid-template-columns: 1fr; }
}
</style>
