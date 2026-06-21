<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import {
  listSystemConfigsApi,
  saveSystemConfigApi,
  deleteSystemConfigApi,
  refreshSystemConfigCacheApi,
} from '@/api/common'

const loading = ref(false)
const configs = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({ configKey: '', configValue: '', description: '' })
const submitting = ref(false)
const editingKey = ref(null)

// 查看全文弹窗
const valueDialogVisible = ref(false)
const valueDialogKey = ref('')
const valueDialogContent = ref('')
const valueDialogDesc = ref('')

function openValueDialog(row) {
  valueDialogKey.value = row.configKey
  valueDialogContent.value = row.configValue
  valueDialogDesc.value = row.description || ''
  valueDialogVisible.value = true
}

// 预置的配置键说明
const configKeyHints = {
  'ai.review.system_prompt': {
    label: 'AI 审核提示词',
    desc: 'AIReviewHandler 使用的 System Prompt，控制审核维度、判定标准和输出格式',
  },
  'ai.review.max_content_chars': {
    label: 'AI 审核内容截断上限',
    desc: '发送给 AI 的内容最大字符数，超过截断（防止 token 超限），默认 4000',
  },
  'review.content.min_title_length': {
    label: '标题最短长度',
    desc: 'ContentQualityHandler 第二道关卡：标题低于此值则拒绝提交，默认 3',
  },
  'review.content.min_content_length': {
    label: '内容最短长度',
    desc: 'ContentQualityHandler 第二道关卡：内容低于此值则拒绝提交，默认 10',
  },
  'review.content.max_content_length': {
    label: '内容最大长度',
    desc: 'ContentQualityHandler 第二道关卡：内容超过此值则拒绝提交，默认 50000',
  },
}

async function fetchData() {
  loading.value = true
  try {
    const res = await listSystemConfigsApi()
    configs.value = res
  } catch {
    // 错误已全局拦截
  } finally {
    loading.value = false
  }
}

function openDialog(config) {
  editingKey.value = config ? config.configKey : null
  if (config) {
    dialogTitle.value = '编辑配置'
    form.value = { configKey: config.configKey, configValue: config.configValue, description: config.description || '' }
  } else {
    dialogTitle.value = '新增配置'
    form.value = { configKey: '', configValue: '', description: '' }
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.value.configKey.trim() || !form.value.configValue.trim()) {
    ElMessage.warning('配置键和配置值不能为空')
    return
  }
  submitting.value = true
  try {
    await saveSystemConfigApi({
      configKey: form.value.configKey.trim(),
      configValue: form.value.configValue,
      description: form.value.description || '',
    })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch {
    // 错误已全局拦截
  } finally {
    submitting.value = false
  }
}

async function handleDelete(config) {
  try {
    await ElMessageBox.confirm(
      `确定要删除配置「${config.configKey}」吗？删除后相关功能将使用默认值。`,
      '删除确认',
      { type: 'warning' },
    )
    await deleteSystemConfigApi(config.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // 用户取消或接口错误
  }
}

async function handleRefreshCache() {
  try {
    await refreshSystemConfigCacheApi()
    ElMessage.success('缓存已刷新')
  } catch {
    // 错误已全局拦截
  }
}

function getConfigHint(key) {
  for (const [prefix, hint] of Object.entries(configKeyHints)) {
    if (key.startsWith(prefix)) return hint
  }
  return null
}

// 截断长文本展示——显示首行内容 + 行数/字符数摘要
function formatPreview(val) {
  if (!val) return '-'
  const lines = val.split('\n')
  const firstLine = lines[0].trim()
  const totalLines = lines.length
  const totalChars = val.length

  let preview = firstLine
  if (preview.length > 80) {
    preview = preview.substring(0, 80) + '…'
  }

  let meta = `${totalChars} 字符`
  if (totalLines > 1) {
    meta += ` · ${totalLines} 行`
  }

  return { preview, meta, totalLines, totalChars }
}

onMounted(fetchData)
</script>

<template>
  <AdminLayout>
    <div class="admin-sc-page">
      <div class="page-header">
        <h1 class="page-title">系统配置管理</h1>
        <div class="page-header__actions">
          <el-button type="primary" :icon="Plus" @click="openDialog()">新增配置</el-button>
          <el-button :icon="Refresh" @click="handleRefreshCache">刷新缓存</el-button>
        </div>
      </div>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      >
        <template #title>
          修改配置后即时生效（自动刷新缓存），无需重启服务。
          删除配置后相关功能将使用代码中的默认值。
        </template>
      </el-alert>

      <el-table :data="configs" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="configKey" label="配置键" min-width="240">
          <template #default="{ row }">
            <div>
              <el-tag size="small" effect="plain" style="font-family: monospace">{{ row.configKey }}</el-tag>
            </div>
            <div
              v-if="getConfigHint(row.configKey)"
              style="font-size: 12px; color: #909399; margin-top: 4px"
            >
              {{ getConfigHint(row.configKey).desc }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="配置值" min-width="400">
          <template #default="{ row }">
            <div class="value-cell" v-if="row.configValue">
              <div class="value-preview-text">{{ formatPreview(row.configValue).preview }}</div>
              <div class="value-meta">
                <span>{{ formatPreview(row.configValue).meta }}</span>
                <el-button size="small" text type="primary" @click="openValueDialog(row)">
                  查看全文
                </el-button>
              </div>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.description || '-' }}</template>
        </el-table-column>

        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">
            {{ row.updateTime ? new Date(row.updateTime).toLocaleString('zh-CN') : '-' }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 查看全文弹窗 -->
      <el-dialog
        v-model="valueDialogVisible"
        :title="valueDialogKey"
        width="700px"
        :close-on-click-modal="false"
      >
        <div v-if="valueDialogDesc" style="color: #909399; font-size: 13px; margin-bottom: 16px; padding: 8px 12px; background: #f5f7fa; border-radius: 6px">
          {{ valueDialogDesc }}
        </div>
        <pre class="value-full-content">{{ valueDialogContent }}</pre>
        <div style="color: #909399; font-size: 12px; margin-top: 8px">
          {{ valueDialogContent ? valueDialogContent.length : 0 }} 字符 ·
          {{ valueDialogContent ? valueDialogContent.split('\n').length : 0 }} 行
        </div>
      </el-dialog>

      <!-- 新增/编辑对话框 -->
      <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="680px"
        :close-on-click-modal="false"
      >
        <el-form :model="form" label-position="top">
          <el-form-item label="配置键">
            <el-input
              v-model="form.configKey"
              placeholder="如 ai.review.system_prompt"
              :disabled="!!editingKey"
            />
            <div
              v-if="getConfigHint(form.configKey)"
              style="color: #909399; font-size: 12px; margin-top: 4px"
            >
              💡 {{ getConfigHint(form.configKey).desc }}
            </div>
          </el-form-item>

          <el-form-item label="配置值">
            <el-input
              v-model="form.configValue"
              type="textarea"
              :rows="10"
              placeholder="输入配置值，AI 审核提示词等长文本直接粘贴"
            />
          </el-form-item>

          <el-form-item label="说明（可选）">
            <el-input
              v-model="form.description"
              placeholder="简要描述此配置的用途"
            />
          </el-form-item>
        </el-form>

        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave" :loading="submitting">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </AdminLayout>
</template>

<style scoped>
.admin-sc-page {
  max-width: 1200px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--neutral-900);
  margin: 0;
}

.page-header__actions {
  display: flex;
  gap: 10px;
}

.value-cell {
  max-width: 450px;
}

.value-preview-text {
  font-size: 13px;
  color: var(--neutral-800);
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 3em;
  overflow: hidden;
}

.value-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
  font-size: 12px;
  color: var(--neutral-400);
}

.value-full-content {
  white-space: pre-wrap;
  word-break: break-word;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
  font-size: 13px;
  line-height: 1.7;
  max-height: 450px;
  overflow-y: auto;
  margin: 0;
}

.text-muted {
  color: #c0c4cc;
}
</style>
