<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'
import { listPromptsApi } from '@/api/prompts'
import { listCategoriesApi } from '@/api/common'
import { Star, View, ChatDotSquare, Clock, Search, TrendCharts, Trophy } from '@element-plus/icons-vue'

const router = useRouter()

const keyword = ref('')
const categoryId = ref(null)
const sortBy = ref('LATEST')
const page = ref(0)
const pageSize = ref(12)

const prompts = ref([])
const categories = ref([])
const totalElements = ref(0)
const loading = ref(false)

const sortOptions = [
  { value: 'LATEST', label: '最新', icon: Clock },
  { value: 'POPULARITY', label: '热门', icon: TrendCharts },
  { value: 'RATING', label: '高分', icon: Trophy },
]

const statusMap = {
  DRAFT: { color: '#94a3b8', bg: 'rgba(148,163,184,0.1)', label: '草稿' },
  PENDING: { color: '#f59e0b', bg: 'rgba(245,158,11,0.1)', label: '待审核' },
  PUBLISHED: { color: '#10b981', bg: 'rgba(16,185,129,0.1)', label: '已发布' },
  OFFLINE: { color: '#ef4444', bg: 'rgba(239,68,68,0.1)', label: '已下架' },
}

const typeGradients = {
  CODE: ['#8b5cf6', '#6366f1'],
  ESSAY: ['#3b82f6', '#0ea5e9'],
  TRANSLATE: ['#10b981', '#14b8a6'],
  CUSTOM: ['#f59e0b', '#f97316'],
}

async function fetchData() {
  loading.value = true
  try {
    const res = await listPromptsApi({
      categoryId: categoryId.value || undefined,
      keyword: keyword.value || undefined,
      sortBy: sortBy.value,
      page: page.value,
      size: pageSize.value,
    })
    prompts.value = res.content
    totalElements.value = res.totalElements
  } catch { /* handled by interceptor */ }
  loading.value = false
}

async function fetchCategories() {
  try {
    const res = await listCategoriesApi()
    categories.value = res || []
  } catch { /* ignore */ }
}

function handleSearch() {
  page.value = 0
  fetchData()
}

function handlePageChange(p) {
  page.value = p - 1
  fetchData()
}

function goToDetail(id) {
  router.push(`/prompts/${id}`)
}

onMounted(() => {
  fetchCategories()
  fetchData()
})

watch([categoryId, sortBy], () => {
  page.value = 0
  fetchData()
})
</script>

<template>
  <AppLayout>
    <div class="plaza">
      <!-- ===== Hero ===== -->
      <section class="hero">
        <div class="hero__orb hero__orb--1"></div>
        <div class="hero__orb hero__orb--2"></div>
        <div class="hero__orb hero__orb--3"></div>
        <div class="hero__grid-bg"></div>

        <div class="hero__content">
          <div class="hero__badge">AI PromptHub</div>
          <h1 class="hero__title">Prompt 广场</h1>
          <p class="hero__desc">发现、收藏、分享优质 AI 提示词<br class="hero__br" />让每一次 AI 对话都更高效</p>

          <div class="hero__search">
            <div class="search-box">
              <el-icon class="search-box__icon" :size="18"><Search /></el-icon>
              <el-input
                v-model="keyword"
                placeholder="搜索提示词..."
                clearable
                @keyup.enter="handleSearch"
                @clear="handleSearch"
                size="large"
                class="search-box__input"
              />
              <el-button type="primary" @click="handleSearch" round class="search-box__btn">
                搜索
              </el-button>
            </div>
          </div>
        </div>
      </section>

      <!-- ===== 内容区 ===== -->
      <section class="content">
        <!-- 工具栏 -->
        <div class="toolbar">
          <div class="toolbar__categories">
            <button class="chip" :class="{ 'chip--active': !categoryId }" @click="categoryId = null">全部</button>
            <button
              v-for="cat in categories" :key="cat.id"
              class="chip" :class="{ 'chip--active': categoryId === cat.id }"
              @click="categoryId = cat.id"
            >{{ cat.name }}</button>
          </div>
          <div class="toolbar__right">
            <span class="toolbar__count" v-if="!loading">
              共 <strong>{{ totalElements }}</strong> 条
            </span>
            <div class="sort-tabs">
              <button
                v-for="opt in sortOptions" :key="opt.value"
                class="sort-tab" :class="{ 'sort-tab--active': sortBy === opt.value }"
                @click="sortBy = opt.value"
              >
                <el-icon :size="13"><component :is="opt.icon" /></el-icon>
                {{ opt.label }}
              </button>
            </div>
          </div>
        </div>

        <!-- 卡片网格 -->
        <div class="grid" v-loading="loading">
          <TransitionGroup name="card-list">
            <article
              v-for="prompt in prompts" :key="prompt.id"
              class="card"
              @click="goToDetail(prompt.id)"
            >
              <!-- 悬浮光晕 -->
              <div class="card__glow" :style="{
                background: `radial-gradient(circle at 30% 0%, ${typeGradients[prompt.promptType]?.[0] || '#3b82f6'}18 0%, transparent 60%)`
              }"></div>

              <!-- 顶部装饰线 -->
              <div class="card__accent" :style="{
                background: `linear-gradient(90deg, ${typeGradients[prompt.promptType]?.[0] || '#3b82f6'}, ${typeGradients[prompt.promptType]?.[1] || '#0ea5e9'})`
              }"></div>

              <div class="card__body">
                <!-- 标签 -->
                <div class="card__meta">
                  <span class="badge" :style="{ color: statusMap[prompt.status]?.color, background: statusMap[prompt.status]?.bg }">
                    {{ statusMap[prompt.status]?.label || prompt.status }}
                  </span>
                  <span v-if="prompt.categoryName" class="badge badge--cat">{{ prompt.categoryName }}</span>
                </div>

                <h3 class="card__title">{{ prompt.title }}</h3>
                <p class="card__summary">{{ prompt.summary || '暂无摘要' }}</p>

                <!-- 标签 -->
                <div class="card__tags" v-if="prompt.tags?.length">
                  <span v-for="tag in prompt.tags.slice(0, 3)" :key="tag.id" class="tag">{{ tag.name }}</span>
                </div>

                <!-- 底栏 -->
                <div class="card__footer">
                  <div class="card__author">
                    <div class="avatar" :style="{
                      background: `linear-gradient(135deg, ${typeGradients[prompt.promptType]?.[0] || '#3b82f6'}, ${typeGradients[prompt.promptType]?.[1] || '#0ea5e9'})`
                    }">{{ (prompt.authorNickname || prompt.authorUsername || '?').charAt(0) }}</div>
                    <span>{{ prompt.authorNickname || prompt.authorUsername }}</span>
                  </div>
                  <div class="card__stats">
                    <span class="stat"><el-icon :size="12"><View /></el-icon>{{ prompt.viewCount || 0 }}</span>
                    <span class="stat"><el-icon :size="12"><Star /></el-icon>{{ prompt.favoriteCount || 0 }}</span>
                    <span class="stat"><el-icon :size="12"><ChatDotSquare /></el-icon>{{ prompt.commentCount || 0 }}</span>
                  </div>
                </div>
              </div>
            </article>
          </TransitionGroup>

          <!-- 空状态 -->
          <div v-if="!loading && prompts.length === 0" class="empty-state">
            <div class="empty-state__visual">
              <div class="empty-state__circle"></div>
              <span class="empty-state__emoji">🔍</span>
            </div>
            <h3>暂无提示词</h3>
            <p>还没有人发布提示词，成为第一个创作者吧！</p>
            <el-button type="primary" round size="large" @click="router.push('/prompts/create')">创建第一个 Prompt</el-button>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination" v-if="totalElements > pageSize">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="totalElements"
            :page-size="pageSize"
            :current-page="page + 1"
            @current-change="handlePageChange"
          />
        </div>
      </section>
    </div>
  </AppLayout>
</template>

<style scoped>
/* ========== HERO ========== */
.hero {
  position: relative;
  padding: 80px 24px 56px;
  overflow: hidden;
  text-align: center;
}

/* 装饰光球 */
.hero__orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
  pointer-events: none;
  animation: float 8s ease-in-out infinite;
}
.hero__orb--1 {
  width: 400px; height: 400px;
  background: radial-gradient(circle, rgba(59,130,246,0.35), transparent 70%);
  top: -120px; left: 15%;
  animation-delay: 0s;
}
.hero__orb--2 {
  width: 300px; height: 300px;
  background: radial-gradient(circle, rgba(139,92,246,0.3), transparent 70%);
  top: -60px; right: 10%;
  animation-delay: -3s;
}
.hero__orb--3 {
  width: 250px; height: 250px;
  background: radial-gradient(circle, rgba(16,185,129,0.2), transparent 70%);
  bottom: -80px; left: 40%;
  animation-delay: -5s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(20px, -15px) scale(1.05); }
  66% { transform: translate(-15px, 10px) scale(0.95); }
}

/* 网格纹理 */
.hero__grid-bg {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(59,130,246,0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(59,130,246,0.04) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(ellipse 70% 60% at 50% 40%, black, transparent);
  pointer-events: none;
}

.hero__content {
  position: relative;
  max-width: 600px;
  margin: 0 auto;
}

.hero__badge {
  display: inline-block;
  padding: 4px 14px;
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--brand-600);
  background: rgba(59,130,246,0.08);
  border: 1px solid rgba(59,130,246,0.15);
  margin-bottom: 16px;
}

.hero__title {
  font-size: 44px;
  font-weight: 800;
  letter-spacing: -0.04em;
  line-height: 1.1;
  background: linear-gradient(135deg, var(--neutral-900) 0%, var(--neutral-700) 50%, var(--brand-600) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero__desc {
  margin-top: 14px;
  font-size: 16px;
  color: var(--neutral-500);
  line-height: 1.8;
}
.hero__br { display: none; }
@media (max-width: 480px) { .hero__br { display: block; } }

/* 搜索框 */
.hero__search {
  margin-top: 32px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
  max-width: 520px;
  margin: 0 auto;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(20px);
  border: 1.5px solid rgba(59,130,246,0.12);
  border-radius: var(--radius-full);
  padding: 5px 5px 5px 18px;
  box-shadow:
    0 4px 24px rgba(0,0,0,0.06),
    inset 0 1px 0 rgba(255,255,255,0.8);
  transition: all 0.3s var(--ease-out);
}

.search-box:focus-within {
  border-color: rgba(59,130,246,0.35);
  box-shadow:
    0 8px 32px rgba(59,130,246,0.12),
    0 0 0 4px rgba(59,130,246,0.06),
    inset 0 1px 0 rgba(255,255,255,0.8);
}

.search-box__icon {
  color: var(--neutral-400);
  flex-shrink: 0;
}

.search-box__input { flex: 1; }
.search-box__input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent !important;
  padding: 0 !important;
}
.search-box__input :deep(input) { font-size: 15px; }
.search-box__btn { flex-shrink: 0; padding: 0 24px; height: 38px; }

/* ========== 内容区 ========== */
.content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 80px;
}

/* ========== 工具栏 ========== */
.toolbar {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;
}

.toolbar__categories {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.chip {
  padding: 7px 18px;
  border: 1.5px solid var(--neutral-200);
  border-radius: var(--radius-full);
  background: #fff;
  color: var(--neutral-600);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s var(--ease-out);
  white-space: nowrap;
}
.chip:hover {
  border-color: var(--brand-300);
  color: var(--brand-600);
  background: var(--brand-50);
  transform: translateY(-1px);
}
.chip--active {
  background: linear-gradient(135deg, var(--brand-600), var(--brand-500));
  color: #fff;
  border-color: transparent;
  box-shadow: 0 3px 12px rgba(37,99,235,0.3);
}
.chip--active:hover {
  background: linear-gradient(135deg, var(--brand-700), var(--brand-600));
  color: #fff;
  transform: translateY(-1px);
}

.toolbar__right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.toolbar__count {
  font-size: 13px;
  color: var(--neutral-400);
}
.toolbar__count strong {
  color: var(--neutral-700);
  font-weight: 700;
}

/* 排序标签 */
.sort-tabs {
  display: flex;
  gap: 2px;
  background: var(--neutral-100);
  border-radius: var(--radius-sm);
  padding: 3px;
}
.sort-tab {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 6px 14px;
  border: none;
  border-radius: var(--radius-xs);
  background: transparent;
  color: var(--neutral-400);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s var(--ease-out);
  white-space: nowrap;
}
.sort-tab:hover { color: var(--neutral-600); }
.sort-tab--active {
  background: #fff;
  color: var(--brand-600);
  font-weight: 600;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

/* ========== 卡片网格 ========== */
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(330px, 1fr));
  gap: 22px;
  min-height: 240px;
}

.card {
  position: relative;
  background: rgba(255,255,255,0.9);
  backdrop-filter: blur(12px);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s var(--ease-out);
  border: 1px solid rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
}
.card:hover {
  transform: translateY(-6px);
  border-color: rgba(59,130,246,0.15);
  box-shadow:
    0 20px 60px rgba(0,0,0,0.08),
    0 8px 20px rgba(0,0,0,0.04);
}

/* 悬浮光晕 */
.card__glow {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.4s var(--ease-out);
}
.card:hover .card__glow { opacity: 1; }

/* 装饰线 */
.card__accent {
  height: 3px;
  width: 100%;
  flex-shrink: 0;
}

.card__body {
  padding: 22px 22px 18px;
  display: flex;
  flex-direction: column;
  flex: 1;
  position: relative;
}

/* 标签 */
.card__meta {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}
.badge {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.02em;
  backdrop-filter: blur(8px);
}
.badge--cat {
  color: var(--neutral-500);
  background: rgba(0,0,0,0.04);
}

.card__title {
  font-size: 17px;
  font-weight: 700;
  color: var(--neutral-900);
  margin-bottom: 8px;
  line-height: 1.35;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  letter-spacing: -0.01em;
  transition: color 0.2s;
}
.card:hover .card__title {
  color: var(--brand-600);
}

.card__summary {
  font-size: 13.5px;
  color: var(--neutral-500);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.card__tags {
  display: flex;
  gap: 6px;
  margin-top: 14px;
  flex-wrap: wrap;
}
.tag {
  font-size: 11.5px;
  color: var(--brand-600);
  background: var(--brand-50);
  padding: 3px 10px;
  border-radius: var(--radius-full);
  font-weight: 500;
  border: 1px solid rgba(59,130,246,0.08);
  transition: all 0.2s;
}
.card:hover .tag {
  background: rgba(59,130,246,0.1);
  border-color: rgba(59,130,246,0.15);
}

/* 底栏 */
.card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18px;
  padding-top: 14px;
  border-top: 1px solid var(--neutral-100);
}
.card__author {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 13px;
  font-weight: 500;
  color: var(--neutral-600);
}
.avatar {
  width: 28px; height: 28px;
  border-radius: 50%;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12);
}
.card__stats {
  display: flex;
  gap: 12px;
}
.stat {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--neutral-400);
  font-weight: 500;
  font-variant-numeric: tabular-nums;
}

/* ========== 空状态 ========== */
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 24px;
}
.empty-state__visual {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
}
.empty-state__circle {
  width: 80px; height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--brand-50), rgba(139,92,246,0.08));
  border: 2px dashed var(--neutral-200);
}
.empty-state__emoji {
  position: absolute;
  top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  font-size: 32px;
}
.empty-state h3 {
  font-size: 20px;
  color: var(--neutral-800);
  margin-bottom: 8px;
}
.empty-state p {
  color: var(--neutral-500);
  margin-bottom: 28px;
  font-size: 15px;
}

/* ========== 分页 ========== */
.pagination {
  margin-top: 48px;
  display: flex;
  justify-content: center;
}

/* ========== 动画 ========== */
.card-list-enter-active {
  transition: all 0.5s var(--ease-out);
}
.card-list-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.97);
}

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .hero { padding: 48px 16px 36px; }
  .hero__title { font-size: 32px; }
  .hero__orb { display: none; }
  .grid { grid-template-columns: 1fr; gap: 16px; }
  .toolbar { flex-direction: column; align-items: flex-start; }
  .toolbar__right { width: 100%; justify-content: space-between; }
  .content { padding: 0 16px 60px; }
  .search-box {
    flex-direction: column;
    border-radius: var(--radius-lg);
    padding: 12px;
    gap: 8px;
  }
  .search-box__btn { width: 100%; }
}
</style>
