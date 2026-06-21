<template>
  <AppLayout>
    <div class="my-prompts-page">
      <div class="page-header">
        <h1>我的 Prompt</h1>
        <div style="display:flex;gap:10px">
          <el-button type="primary" @click="router.push('/prompts/create')">创建新 Prompt</el-button>
          <el-dropdown @command="(fmt) => exportPromptsApi(fmt, 100)">
            <el-button>
              <el-icon :size="16"><Download /></el-icon>
              导出
              <el-icon :size="12" style="margin-left:2px"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="json">JSON 格式</el-dropdown-item>
                <el-dropdown-item command="markdown">Markdown 格式</el-dropdown-item>
                <el-dropdown-item command="csv">CSV 格式</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <el-table :data="prompts" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="promptType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.promptType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" align="center" />
        <el-table-column prop="favoriteCount" label="收藏" width="80" align="center" />
        <el-table-column prop="ratingAvg" label="评分" width="80" align="center">
          <template #default="{ row }">
            {{ row.ratingAvg ? Number(row.ratingAvg).toFixed(1) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/prompts/${row.id}`)">查看</el-button>
            <el-button link type="primary" @click="router.push(`/prompts/create?edit=${row.id}`)">编辑</el-button>
            <el-button link type="success" v-if="row.status === 'DRAFT'" @click="handleAction(row.id, 'submit')">提交审核</el-button>
            <el-button link type="warning" v-if="row.status === 'PUBLISHED'" @click="handleAction(row.id, 'offline')">下架</el-button>
            <el-button link type="info" v-if="row.status === 'OFFLINE'" @click="handleAction(row.id, 'revert')">退回草稿</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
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

      <el-empty v-if="!loading && prompts.length === 0" description="暂无 Prompt，点击上方按钮创建" />
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppLayout from '@/components/layout/AppLayout.vue'
import { myPromptsApi, deletePromptApi, submitForReviewApi, offlinePromptApi, revertToDraftApi } from '@/api/prompts'
import { exportPromptsApi } from '@/api/export'
import { Download, ArrowDown } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/date'

const router = useRouter()
const loading = ref(false)
const prompts = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    // 后端 page 从 0 开始，el-pagination 从 1 开始，需要 -1
    // axios 拦截器已解包 Result<T>，res 直接是 Page 对象
    const res = await myPromptsApi({ page: page.value - 1, size: pageSize.value })
    prompts.value = res?.content || []
    total.value = res?.totalElements || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

function statusTagType(status) {
  const map = { DRAFT: 'info', PENDING: 'warning', PUBLISHED: 'success', OFFLINE: 'danger' }
  return map[status] || 'info'
}

async function handleAction(id, action) {
  if (action === 'offline') {
    try {
      const { value: comment } = await ElMessageBox.prompt('请输入下架原因（可选）', '下架 Prompt', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'textarea',
      })
      await offlinePromptApi(id, comment)
      ElMessage.success('操作成功')
      fetchData()
    } catch { /* 取消 */ }
  } else {
    try {
      const actionMap = {
        submit: submitForReviewApi,
        revert: revertToDraftApi,
      }
      await actionMap[action](id)
      ElMessage.success('操作成功')
      fetchData()
    } catch (e) {
      ElMessage.error(e.response?.data?.message || '操作失败')
    }
  }
}

async function handleDelete(id) {
  try {
    await deletePromptApi(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '删除失败')
  }
}
</script>

<style scoped>
.my-prompts-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-header h1 {
  font-size: 24px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
