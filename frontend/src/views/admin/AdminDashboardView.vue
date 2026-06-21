<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import { getAdminStatsApi } from '@/api/common'
import { ElMessage } from 'element-plus'
import { UserFilled, Document, FolderOpened, Clock, CircleCheck, Warning, Edit, CircleClose, Refresh } from '@element-plus/icons-vue'

const router = useRouter()
const stats = ref(null)
const loading = ref(true)

async function fetchStats() {
  loading.value = true
  try {
    stats.value = await getAdminStatsApi()
  } catch {
    ElMessage.error('加载统计数据失败')
  } finally {
    loading.value = false
  }
}

const cards = [
  { key: 'totalUsers', label: '注册用户', icon: UserFilled, color: '#6366f1', path: '/admin/users' },
  { key: 'totalPrompts', label: 'Prompt 总数', icon: Document, color: '#3b82f6', path: '/admin/prompts' },
  { key: 'totalCategories', label: '分类总数', icon: FolderOpened, color: '#10b981', path: '/admin/categories' },
]

const statusCards = [
  { key: 'publishedPrompts', label: '已发布', icon: CircleCheck, color: '#10b981' },
  { key: 'pendingPrompts', label: '待审核', icon: Clock, color: '#f59e0b', path: '/admin/prompts' },
  { key: 'draftPrompts', label: '草稿', icon: Edit, color: '#64748b' },
  { key: 'offlinePrompts', label: '已下架', icon: CircleClose, color: '#ef4444' },
]

onMounted(fetchStats)
</script>

<template>
  <AdminLayout>
    <div class="admin-dashboard" v-loading="loading">
      <div class="admin-dashboard__header">
        <h1>数据总览</h1>
        <el-button text type="primary" @click="fetchStats">
          <el-icon :size="16"><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <!-- 核心指标卡片 -->
      <div class="stats-grid">
        <div
          v-for="card in cards"
          :key="card.key"
          class="stat-card"
          :style="{ '--accent': card.color }"
          @click="card.path && router.push(card.path)"
        >
          <div class="stat-card__icon">
            <el-icon :size="28"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-card__info">
            <div class="stat-card__value">{{ stats?.[card.key] ?? '-' }}</div>
            <div class="stat-card__label">{{ card.label }}</div>
          </div>
        </div>
      </div>

      <!-- Prompt 状态分布 -->
      <div class="admin-dashboard__section">
        <h2>Prompt 状态分布</h2>
        <div class="status-grid">
          <div
            v-for="sc in statusCards"
            :key="sc.key"
            class="status-card"
            :style="{ '--accent': sc.color }"
            @click="sc.path && router.push(sc.path)"
          >
            <el-icon :size="22" :style="{ color: sc.color }"><component :is="sc.icon" /></el-icon>
            <div class="status-card__value">{{ stats?.[sc.key] ?? '-' }}</div>
            <div class="status-card__label">{{ sc.label }}</div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.admin-dashboard {
  max-width: 960px;
}

.admin-dashboard__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
}

.admin-dashboard__header h1 {
  font-size: 24px;
  font-weight: 800;
  color: var(--neutral-900);
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 36px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 24px;
  background: white;
  border-radius: var(--radius-md);
  border: 1px solid var(--neutral-200);
  transition: all 0.2s;
  cursor: default;
}

.stat-card[style*='--accent'] {
  cursor: pointer;
}

.stat-card:hover {
  border-color: var(--accent, var(--neutral-300));
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  transform: translateY(-2px);
}

.stat-card__icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: color-mix(in srgb, var(--accent) 12%, transparent);
  color: var(--accent);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card__value {
  font-size: 28px;
  font-weight: 800;
  color: var(--neutral-900);
  line-height: 1.2;
}

.stat-card__label {
  font-size: 13px;
  color: var(--neutral-500);
  margin-top: 2px;
}

.admin-dashboard__section {
  margin-top: 8px;
}

.admin-dashboard__section h2 {
  font-size: 17px;
  font-weight: 700;
  color: var(--neutral-800);
  margin: 0 0 16px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.status-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 16px;
  background: white;
  border-radius: var(--radius-md);
  border: 1px solid var(--neutral-200);
  text-align: center;
  transition: all 0.2s;
}

.status-card[style*='--accent'] {
  cursor: pointer;
}

.status-card:hover {
  border-color: var(--accent, var(--neutral-300));
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.status-card__value {
  font-size: 24px;
  font-weight: 800;
  color: var(--neutral-900);
}

.status-card__label {
  font-size: 12px;
  color: var(--neutral-500);
}

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: 1fr; }
  .status-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
