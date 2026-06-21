<template>
  <AdminLayout>
    <div class="admin-logs-page">
      <h1 class="page-title">操作日志</h1>

      <div class="filter-bar">
        <el-button type="primary" @click="fetchData" :loading="loading">刷新</el-button>
      </div>

      <el-table :data="logs" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="操作人" width="130">
          <template #default="{ row }">{{ row.operatorName || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作描述" min-width="180">
          <template #default="{ row }">
            <el-tag size="small">{{ row.operation || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="methodName" label="方法名" min-width="220" show-overflow-tooltip />
        <el-table-column prop="requestUri" label="请求URI" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP" width="140" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createTime || row.operateTime) }}</template>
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

      <el-empty v-if="!loading && logs.length === 0" description="暂无日志" />
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import { listLogsApi } from '@/api/common'
import { formatTime } from '@/utils/date'

const loading = ref(false)
const logs = ref([])
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    // axios 拦截器已解包 Result<T>，res 直接是 Page 对象
    const res = await listLogsApi({ page: page.value - 1, size: pageSize.value })
    logs.value = res?.content || []
    total.value = res?.totalElements || 0
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-logs-page {
  padding: 24px;
}
.page-title {
  font-size: 22px;
  margin-bottom: 20px;
}
.filter-bar {
  margin-bottom: 16px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
