<template>
  <AdminLayout>
    <div class="admin-users-page">
      <h1 class="page-title">用户管理</h1>

      <!-- 搜索 -->
      <div class="filter-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索用户名、昵称、邮箱..."
          clearable
          style="width: 300px"
          @keyup.enter="fetchData"
          @clear="fetchData"
        />
        <el-button type="primary" @click="fetchData" :loading="loading">搜索</el-button>
      </div>

      <!-- 列表 -->
      <el-table :data="users" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="130" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ row.nickname || '-' }}</template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">{{ row.email || '-' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ROLE_ADMIN' ? 'danger' : 'primary'" size="small">
              {{ row.role === 'ROLE_ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
              {{ row.enabled ? '正常' : '已封禁' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录" width="170">
          <template #default="{ row }">{{ formatTime(row.lastLoginTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!isSelf(row)"
              link
              :type="row.enabled ? 'danger' : 'success'"
              @click="handleToggleStatus(row)"
            >
              {{ row.enabled ? '封禁' : '解封' }}
            </el-button>
            <el-button
              v-if="!isSelf(row)"
              link
              type="primary"
              @click="handleChangeRole(row)"
            >
              {{ row.role === 'ROLE_ADMIN' ? '设为用户' : '设为管理员' }}
            </el-button>
            <span v-if="isSelf(row)" class="self-label">当前账号</span>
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

      <el-empty v-if="!loading && users.length === 0" description="暂无用户数据" />
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import { useAuthStore } from '@/stores/auth'
import { listUsersApi, toggleUserStatusApi, changeUserRoleApi } from '@/api/common'
import { formatTime } from '@/utils/date'

const authStore = useAuthStore()
const loading = ref(false)
const users = ref([])
const page = ref(1)
const pageSize = ref(15)
const total = ref(0)
const keyword = ref('')

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  try {
    const params = {
      page: page.value - 1,
      size: pageSize.value,
    }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    // axios 拦截器已解包 Result<T>，res 直接是 Page 对象
    const res = await listUsersApi(params)
    users.value = res?.content || []
    total.value = res?.totalElements || 0
  } catch (e) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

function isSelf(row) {
  return row.id === authStore.userId
}

async function handleToggleStatus(row) {
  const action = row.enabled ? '封禁' : '解封'
  try {
    await ElMessageBox.confirm(
      `确定要${action}用户「${row.username}」吗？`,
      `${action}确认`,
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await toggleUserStatusApi(row.id, !row.enabled)
    ElMessage.success(`${action}成功`)
    fetchData()
  } catch {
    // 用户取消或请求失败
  }
}

async function handleChangeRole(row) {
  const newRole = row.role === 'ROLE_ADMIN' ? 'ROLE_USER' : 'ROLE_ADMIN'
  const label = newRole === 'ROLE_ADMIN' ? '管理员' : '普通用户'
  try {
    await ElMessageBox.confirm(
      `确定将用户「${row.username}」的角色修改为「${label}」吗？`,
      '角色变更确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await changeUserRoleApi(row.id, newRole)
    ElMessage.success('角色已更新')
    fetchData()
  } catch {
    // 用户取消或请求失败
  }
}
</script>

<style scoped>
.admin-users-page {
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
.self-label {
  font-size: 12px;
  color: #909399;
}
</style>
