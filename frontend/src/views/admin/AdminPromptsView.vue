<template>
  <AdminLayout>
    <div class="admin-prompts-page">
      <h1 class="page-title">Prompt 审核管理</h1>

      <!-- 筛选 -->
      <div class="filter-bar">
        <el-select v-model="statusFilter" placeholder="筛选状态" clearable style="width: 160px" @change="fetchData">
          <el-option label="全部" value="" />
          <el-option label="待审核 (PENDING)" value="PENDING" />
          <el-option label="草稿 (DRAFT)" value="DRAFT" />
          <el-option label="已发布 (PUBLISHED)" value="PUBLISHED" />
          <el-option label="已下架 (OFFLINE)" value="OFFLINE" />
        </el-select>
        <el-button type="primary" @click="fetchData" :loading="loading">刷新</el-button>
      </div>

      <!-- 列表 -->
      <el-table :data="prompts" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="作者" width="120">
          <template #default="{ row }">{{ row.authorNickname || row.authorUsername || '-' }}</template>
        </el-table-column>
        <el-table-column prop="promptType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.promptType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" v-if="row.status === 'PENDING'" @click="openReview(row, 'publish')">通过</el-button>
            <el-button link type="danger" v-if="row.status === 'PENDING'" @click="openReview(row, 'reject')">拒绝</el-button>
            <el-button link type="warning" v-if="row.status === 'PUBLISHED'" @click="openReview(row, 'offline')">下架</el-button>
            <el-button link type="info" v-if="row.status === 'OFFLINE'" @click="handleRevert(row.id)">退回草稿</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next, total"
          @current-change="fetchData"
        />
      </div>

      <el-empty v-if="!loading && prompts.length === 0" description="暂无数据" />

      <!-- 审核弹窗 -->
      <el-dialog
        v-model="reviewVisible"
        :title="reviewDialogTitle"
        width="680px"
        top="5vh"
        destroy-on-close
      >
        <div class="review-dialog-body" v-if="currentPrompt">
          <!-- Prompt 详情展示 -->
          <div class="prompt-detail-section">
            <div class="detail-meta">
              <el-tag :type="statusTagType(currentPrompt.status)" size="small">{{ currentPrompt.status }}</el-tag>
              <el-tag size="small" type="info">{{ currentPrompt.promptType }}</el-tag>
              <span class="meta-text" v-if="currentPrompt.categoryName">分类：{{ currentPrompt.categoryName }}</span>
              <span class="meta-text">作者：{{ currentPrompt.authorNickname || currentPrompt.authorUsername }}</span>
              <span class="meta-text">创建：{{ formatTime(currentPrompt.createTime) }}</span>
            </div>

            <h3 class="detail-title">{{ currentPrompt.title }}</h3>

            <div class="detail-tags" v-if="currentPrompt.tags?.length">
              <el-tag v-for="tag in currentPrompt.tags" :key="tag.id" size="small" effect="plain">{{ tag.name }}</el-tag>
            </div>

            <div class="detail-summary" v-if="currentPrompt.summary">
              <strong>摘要：</strong>{{ currentPrompt.summary }}
            </div>

            <div class="detail-content">
              <strong>内容：</strong>
              <pre class="content-pre">{{ currentPrompt.content }}</pre>
            </div>

            <div class="detail-stats">
              <span>浏览 {{ currentPrompt.viewCount || 0 }}</span>
              <span>收藏 {{ currentPrompt.favoriteCount || 0 }}</span>
              <span>评论 {{ currentPrompt.commentCount || 0 }}</span>
              <span v-if="currentPrompt.ratingAvg">评分 {{ currentPrompt.ratingAvg }}</span>
            </div>
          </div>

          <!-- 审核意见栏 -->
          <div class="review-action-section">
            <el-divider />
            <div class="review-comment-label">
              审核意见
              <span class="required-mark" v-if="reviewAction === 'reject'">*</span>
            </div>
            <el-input
              v-model="reviewComment"
              type="textarea"
              :rows="3"
              :placeholder="reviewPlaceholder"
              maxlength="500"
              show-word-limit
            />
          </div>
        </div>

        <template #footer>
          <el-button @click="reviewVisible = false">取消</el-button>
          <el-button :type="reviewButtonType" @click="submitReview" :loading="submitting">
            {{ reviewButtonText }}
          </el-button>
        </template>
      </el-dialog>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import {
  adminListPromptsApi,
  publishPromptApi,
  rejectPromptApi,
  offlinePromptApi,
  revertToDraftApi,
} from '@/api/prompts'
import { formatTime } from '@/utils/date'

const loading = ref(false)
const prompts = ref([])
const page = ref(1)
const pageSize = ref(15)
const total = ref(0)
const statusFilter = ref('PENDING')

// 审核弹窗状态
const reviewVisible = ref(false)
const currentPrompt = ref(null)
const reviewAction = ref('')
const reviewComment = ref('')
const submitting = ref(false)

const reviewConfig = {
  publish: { title: '通过并发布', placeholder: '请输入审核意见（可选）', btnText: '通过并发布', btnType: 'success', required: false },
  reject: { title: '拒绝审核', placeholder: '请输入拒绝原因（必填）', btnText: '确认拒绝', btnType: 'danger', required: true },
  offline: { title: '下架 Prompt', placeholder: '请输入下架原因（可选）', btnText: '确认下架', btnType: 'warning', required: false },
}

const reviewDialogTitle = computed(() => {
  const cfg = reviewConfig[reviewAction.value]
  return cfg ? `${cfg.title} - ${currentPrompt.value?.title || ''}` : '审核'
})

const reviewPlaceholder = computed(() => reviewConfig[reviewAction.value]?.placeholder || '')
const reviewButtonText = computed(() => reviewConfig[reviewAction.value]?.btnText || '确定')
const reviewButtonType = computed(() => reviewConfig[reviewAction.value]?.btnType || 'primary')

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const params = {
      page: page.value - 1,
      size: pageSize.value,
    }
    if (statusFilter.value) params.status = statusFilter.value
    // axios 拦截器已解包 Result<T>，res 直接是 Page 对象
    const res = await adminListPromptsApi(params)
    prompts.value = res?.content || []
    total.value = res?.totalElements || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function openReview(row, action) {
  currentPrompt.value = row
  reviewAction.value = action
  reviewComment.value = ''
  reviewVisible.value = true
}

async function submitReview() {
  const cfg = reviewConfig[reviewAction.value]
  const comment = reviewComment.value.trim()

  if (cfg.required && !comment) {
    ElMessage.warning('请填写原因')
    return
  }

  submitting.value = true
  try {
    const id = currentPrompt.value.id
    const actionMap = {
      publish: () => publishPromptApi(id, comment || null),
      reject: () => rejectPromptApi(id, comment || null),
      offline: () => offlinePromptApi(id, comment || null),
    }
    await actionMap[reviewAction.value]()
    ElMessage.success('操作成功')
    reviewVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleRevert(id) {
  try {
    await ElMessageBox.confirm('确定将该 Prompt 退回草稿状态吗？', '退回草稿', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await revertToDraftApi(id)
    ElMessage.success('已退回草稿')
    fetchData()
  } catch {
    // 用户取消或操作失败
  }
}

function statusTagType(status) {
  const map = { DRAFT: 'info', PENDING: 'warning', PUBLISHED: 'success', OFFLINE: 'danger' }
  return map[status] || 'info'
}
</script>

<style scoped>
.admin-prompts-page {
  padding: 24px;
}
.page-title {
  font-size: 22px;
  margin-bottom: 20px;
}
.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  align-items: center;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* 审核弹窗 */
.review-dialog-body {
  max-height: 70vh;
  overflow-y: auto;
}

.prompt-detail-section {
  padding: 0 4px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.meta-text {
  font-size: 13px;
  color: #909399;
}

.detail-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 12px;
  color: #303133;
}

.detail-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.detail-summary {
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
  margin-bottom: 16px;
}

.detail-content {
  margin-bottom: 16px;
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
}

.detail-content strong {
  display: block;
  margin-bottom: 8px;
}

.content-pre {
  background: #fafafa;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
  font-size: 14px;
  line-height: 1.8;
  max-height: 260px;
  overflow-y: auto;
  margin: 0;
}

.detail-stats {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

/* 审核意见栏 */
.review-action-section {
  padding: 0 4px;
}

.review-comment-label {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.required-mark {
  color: #f56c6c;
  margin-left: 2px;
}
</style>
