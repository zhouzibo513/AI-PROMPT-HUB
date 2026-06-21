<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { RefreshRight } from '@element-plus/icons-vue'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import { listAIConfigsApi, saveAIConfigApi, resetAIConfigApi } from '@/api/common'

const loading = ref(false)
const configs = ref([])
const activeGroup = ref('all')
const submitting = ref(false)

// 编辑弹窗
const dialogVisible = ref(false)
const editingConfig = ref(null)
const editValue = ref('')

// 按组分组
const groups = computed(() => {
  const map = {}
  configs.value.forEach(c => {
    const g = c.group || '其他'
    if (!map[g]) map[g] = []
    map[g].push(c)
  })
  return map
})

const filteredGroups = computed(() => {
  if (activeGroup.value === 'all') return groups.value
  const g = activeGroup.value
  return { [g]: groups.value[g] || [] }
})

const groupList = computed(() => Object.keys(groups.value))

// 判断是否为修改过（当前值 ≠ 默认值）
function isModified(c) {
  if (c.key.endsWith('api-key')) return c.currentValue !== '' && c.currentValue !== '******'
  return c.currentValue !== c.defaultValue
}

async function fetchData() {
  loading.value = true
  try {
    configs.value = await listAIConfigsApi()
  } catch { /* 全局拦截 */ }
  finally { loading.value = false }
}

function openEdit(config) {
  editingConfig.value = config
  // API Key 脱敏，编辑时清空让用户重新输入
  editValue.value = config.key.endsWith('api-key') ? '' : config.currentValue
  dialogVisible.value = true
}

async function handleSave() {
  if (!editingConfig.value) return
  const val = editValue.value.trim()
  if (!val && !editingConfig.value.key.endsWith('api-key')) {
    ElMessage.warning('配置值不能为空')
    return
  }
  submitting.value = true
  try {
    await saveAIConfigApi({
      configKey: editingConfig.value.key,
      configValue: val || editingConfig.value.defaultValue,
    })
    ElMessage.success('配置已保存，即时生效')
    dialogVisible.value = false
    fetchData()
  } catch { /* 全局拦截 */ }
  finally { submitting.value = false }
}

async function handleReset(config) {
  try {
    await ElMessageBox.confirm(
      `确定将「${config.description}」重置为默认值吗？`,
      '重置确认',
      { type: 'warning' },
    )
    await resetAIConfigApi(config.key)
    ElMessage.success('已恢复默认值')
    fetchData()
  } catch { /* 取消或错误 */ }
}

// 配置值输入类型
function getInputType(key) {
  if (key.endsWith('api-key')) return 'password'
  if (key.includes('api-url')) return 'text'
  if (key.endsWith('temperature') || key.endsWith('max-tokens') || key.endsWith('max-per-minute')) return 'number'
  return 'text'
}

onMounted(fetchData)
</script>

<template>
  <AdminLayout>
    <div class="ai-config-page">
      <div class="page-header">
        <h1 class="page-title">AI 配置管理</h1>
        <el-button :icon="RefreshRight" @click="fetchData">刷新</el-button>
      </div>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 20px">
        <template #title>
          修改 AI 服务商参数后即时生效，无需重启应用。API Key 显示已脱敏，修改时请输入完整新值。
        </template>
      </el-alert>

      <!-- 分组 Tab -->
      <div class="group-tabs" v-if="groupList.length">
        <el-button
          :type="activeGroup === 'all' ? 'primary' : 'default'"
          size="small"
          @click="activeGroup = 'all'"
        >全部</el-button>
        <el-button
          v-for="g in groupList" :key="g"
          :type="activeGroup === g ? 'primary' : 'default'"
          size="small"
          @click="activeGroup = g"
        >{{ g }}</el-button>
      </div>

      <div v-loading="loading" class="config-groups">
        <div v-for="(items, groupName) in filteredGroups" :key="groupName" class="config-group">
          <h3 class="group-title">{{ groupName }}</h3>
          <div class="config-cards">
            <div v-for="config in items" :key="config.key" class="config-card">
              <div class="config-card__header">
                <div class="config-card__title">{{ config.description }}</div>
                <el-tag v-if="isModified(config)" type="warning" size="small" effect="light">已修改</el-tag>
                <el-tag v-else type="info" size="small" effect="light">默认</el-tag>
              </div>
              <div class="config-card__key">
                <code>{{ config.key }}</code>
              </div>
              <div class="config-card__value">
                <span v-if="config.key.endsWith('api-key') && config.currentValue !== ''">
                  {{ config.currentValue }}
                </span>
                <span v-else-if="config.currentValue">{{ config.currentValue }}</span>
                <span v-else class="text-muted">（未配置）</span>
              </div>
              <div class="config-card__default">
                默认值：<code>{{ config.defaultValue || '（空）' }}</code>
              </div>
              <div class="config-card__actions">
                <el-button size="small" type="primary" text @click="openEdit(config)">编辑</el-button>
                <el-button
                  v-if="isModified(config)"
                  size="small" type="danger" text
                  @click="handleReset(config)"
                >重置</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 编辑弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="editingConfig ? `编辑 - ${editingConfig.description}` : '编辑配置'"
        width="560px"
        :close-on-click-modal="false"
      >
        <el-form label-position="top" v-if="editingConfig">
          <el-form-item label="配置键">
            <el-input :model-value="editingConfig.key" disabled />
          </el-form-item>
          <el-form-item :label="editingConfig.key.endsWith('api-key') ? '新的 API Key' : '配置值'">
            <el-input
              v-model="editValue"
              :type="getInputType(editingConfig.key)"
              :show-password="editingConfig.key.endsWith('api-key')"
              :placeholder="editingConfig.key.endsWith('api-key')
                ? '输入新的 API Key（留空则使用默认值）'
                : `当前：${editingConfig.currentValue || '未配置'}`"
            />
          </el-form-item>
          <el-form-item label="默认值">
            <el-input :model-value="editingConfig.defaultValue || '（空）'" disabled />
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
.ai-config-page { max-width: 1200px; }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--neutral-900);
  margin: 0;
}

.group-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.config-group { margin-bottom: 28px; }

.group-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--neutral-800);
  margin: 0 0 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid var(--brand-200);
}

.config-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 14px;
}

.config-card {
  background: #fff;
  border: 1px solid var(--neutral-200);
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.config-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.config-card__title {
  font-size: 14px;
  font-weight: 600;
  color: var(--neutral-900);
}

.config-card__key {
  font-size: 12px;
  color: var(--neutral-400);
}

.config-card__key code {
  background: var(--neutral-50);
  padding: 2px 6px;
  border-radius: 4px;
}

.config-card__value {
  font-size: 13px;
  color: var(--neutral-700);
  word-break: break-all;
  min-height: 20px;
}

.config-card__default {
  font-size: 12px;
  color: var(--neutral-400);
}

.config-card__default code {
  background: var(--neutral-50);
  padding: 1px 4px;
  border-radius: 3px;
}

.config-card__actions {
  display: flex;
  gap: 8px;
  margin-top: 4px;
}

.text-muted { color: #c0c4cc; }
</style>
