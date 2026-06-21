<template>
  <AdminLayout>
    <div class="admin-sw-page">
      <div class="page-header">
        <h1 class="page-title">敏感词管理</h1>
        <div class="page-header__actions">
          <el-button type="primary" @click="openDialog()" :icon="Plus">新增敏感词</el-button>
          <el-button @click="openBatchDialog" :icon="Upload">批量导入</el-button>
        </div>
      </div>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索敏感词 / 分类 / 备注..."
          clearable
          style="width: 300px"
          @clear="fetchData"
          @keydown.enter="fetchData"
        />
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <span class="search-bar__count">共 {{ total }} 条记录</span>
      </div>

      <!-- 表格 -->
      <el-table :data="words" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="word" label="敏感词" min-width="150" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.category" size="small" effect="plain">{{ row.category }}</el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="100">
          <template #default="{ row }">
            <el-tag :type="levelMap[row.level]?.type" size="small" effect="light">
              {{ levelMap[row.level]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.enabled"
              @change="handleToggle(row)"
              active-text="启用"
              inactive-text="禁用"
              inline-prompt
              :loading="row._toggling"
            />
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-if="total > 0"
        style="margin-top: 16px; justify-content: flex-end"
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        v-model:current-page="currentPage"
        @current-change="fetchData"
      />

      <el-empty v-if="!loading && words.length === 0" description="暂无敏感词，点击上方按钮新增" />

      <!-- 新增/编辑弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑敏感词' : '新增敏感词'"
        width="500px"
        destroy-on-close
        @close="resetForm"
      >
        <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
          <el-form-item label="敏感词" prop="word">
            <el-input v-model="form.word" placeholder="请输入敏感词" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="选择分类（可选）" clearable allow-create filterable style="width: 100%">
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
          <el-form-item label="等级" prop="level">
            <el-radio-group v-model="form.level">
              <el-radio-button :value="1">低（警告）</el-radio-button>
              <el-radio-button :value="2">中（拦截）</el-radio-button>
              <el-radio-button :value="3">高（封禁）</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" placeholder="备注说明（可选）" maxlength="255" show-word-limit />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存' : '创建' }}
          </el-button>
        </template>
      </el-dialog>

      <!-- 批量导入弹窗 -->
      <el-dialog v-model="batchDialogVisible" title="批量导入敏感词" width="560px" destroy-on-close>
        <el-form label-width="80px">
          <el-form-item label="敏感词">
            <el-input
              v-model="batchForm.wordsText"
              type="textarea"
              :rows="8"
              placeholder="每行一个敏感词，例如：&#10;赌博&#10;色情&#10;代写论文"
            />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="batchForm.category" placeholder="选择分类（可选）" clearable allow-create filterable style="width: 100%">
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
          <el-form-item label="等级">
            <el-radio-group v-model="batchForm.level">
              <el-radio-button :value="1">低</el-radio-button>
              <el-radio-button :value="2">中</el-radio-button>
              <el-radio-button :value="3">高</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="batchDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleBatchSubmit" :loading="batchSubmitting">导入</el-button>
        </template>
      </el-dialog>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload } from '@element-plus/icons-vue'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import {
  listSensitiveWordsApi,
  sensitiveWordCategoriesApi,
  createSensitiveWordApi,
  batchCreateSensitiveWordsApi,
  updateSensitiveWordApi,
  deleteSensitiveWordApi,
  toggleSensitiveWordApi,
} from '@/api/common'
import { formatTime } from '@/utils/date'

const levelMap = {
  1: { type: 'info', label: '低' },
  2: { type: 'warning', label: '中' },
  3: { type: 'danger', label: '高' },
}

const loading = ref(false)
const words = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('')
const categories = ref([])

// 新增/编辑弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ word: '', category: '', level: 2, remark: '' })
const rules = {
  word: [{ required: true, message: '请输入敏感词', trigger: 'blur' }],
  level: [{ required: true, message: '请选择等级', trigger: 'change' }],
}

// 批量导入弹窗
const batchDialogVisible = ref(false)
const batchSubmitting = ref(false)
const batchForm = reactive({ wordsText: '', category: '', level: 2 })

onMounted(() => {
  fetchData()
  fetchCategories()
})

async function fetchData() {
  loading.value = true
  try {
    const res = await listSensitiveWordsApi({
      keyword: searchKeyword.value || undefined,
      page: currentPage.value - 1,
      size: pageSize.value,
    })
    words.value = res.content || []
    total.value = res.totalElements || 0
  } catch {
    ElMessage.error('加载敏感词列表失败')
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    categories.value = await sensitiveWordCategoriesApi() || []
  } catch { /* ignore */ }
}

function openDialog(row) {
  if (row) {
    isEdit.value = true
    editId.value = row.id
    form.word = row.word
    form.category = row.category || ''
    form.level = row.level
    form.remark = row.remark || ''
  } else {
    isEdit.value = false
    editId.value = null
    form.word = ''
    form.category = ''
    form.level = 2
    form.remark = ''
  }
  dialogVisible.value = true
}

function resetForm() {
  form.word = ''
  form.category = ''
  form.level = 2
  form.remark = ''
  isEdit.value = false
  editId.value = null
}

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const data = {
      word: form.word.trim(),
      category: form.category.trim() || null,
      level: form.level,
      remark: form.remark.trim() || null,
    }
    if (isEdit.value) {
      await updateSensitiveWordApi(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      await createSensitiveWordApi(data)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await fetchData()
    await fetchCategories()
  } catch { /* 由拦截器处理 */ } finally {
    submitting.value = false
  }
}

async function handleToggle(row) {
  row._toggling = true
  try {
    await toggleSensitiveWordApi(row.id)
    row.enabled = !row.enabled
    ElMessage.success(row.enabled ? '已启用' : '已禁用')
  } catch { /* 由拦截器处理 */ } finally {
    row._toggling = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除敏感词「${row.word}」吗？`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch { return }
  try {
    await deleteSensitiveWordApi(row.id)
    ElMessage.success('删除成功')
    await fetchData()
  } catch { /* 由拦截器处理 */ }
}

function openBatchDialog() {
  batchForm.wordsText = ''
  batchForm.category = ''
  batchForm.level = 2
  batchDialogVisible.value = true
}

async function handleBatchSubmit() {
  const lines = batchForm.wordsText.split('\n').map(l => l.trim()).filter(Boolean)
  if (lines.length === 0) {
    ElMessage.warning('请输入至少一个敏感词')
    return
  }
  batchSubmitting.value = true
  try {
    const res = await batchCreateSensitiveWordsApi({
      words: lines,
      category: batchForm.category.trim() || null,
      level: batchForm.level,
    })
    ElMessage.success(`导入完成：成功 ${res.created} 条，跳过 ${res.skipped} 条`)
    batchDialogVisible.value = false
    await fetchData()
    await fetchCategories()
  } catch { /* 由拦截器处理 */ } finally {
    batchSubmitting.value = false
  }
}
</script>

<style scoped>
.admin-sw-page {
  padding: 24px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-title {
  font-size: 22px;
  margin: 0;
}
.page-header__actions {
  display: flex;
  gap: 8px;
}
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}
.search-bar__count {
  margin-left: auto;
  font-size: 13px;
  color: var(--neutral-400);
}
.text-muted {
  color: var(--neutral-300);
}
</style>
