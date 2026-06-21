<template>
  <AppLayout>
    <div class="prompt-create-page">
      <div class="page-header">
        <h1>{{ isEdit ? '编辑 Prompt' : '创建 Prompt' }}</h1>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        class="prompt-form"
        v-loading="loading"
      >
        <el-form-item label="标题" prop="title">
          <div class="field-with-ai">
            <el-input v-model="form.title" placeholder="请输入标题" maxlength="200" show-word-limit />
            <el-button
              class="ai-mini-btn"
              :loading="aiLoading === 'title'"
              :disabled="!form.content"
              @click="aiGenerateTitle"
              title="AI 根据内容生成标题"
            >
              <el-icon :size="16"><Promotion /></el-icon>
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <div class="content-area">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="12"
              placeholder="请输入 Prompt 内容"
            />

            <!-- AI 增强工具栏 -->
            <div class="ai-toolbar">
              <span class="ai-toolbar__label">AI 增强</span>
              <div class="ai-toolbar__actions">
                <el-button
                  size="small"
                  :loading="aiLoading === 'enhance'"
                  :disabled="!form.content"
                  @click="aiEnhance"
                >
                  <el-icon :size="14"><Star /></el-icon>
                  润色优化
                </el-button>
                <el-button
                  size="small"
                  :loading="aiLoading === 'suggest'"
                  :disabled="!form.content"
                  @click="aiSuggest"
                >
                  <el-icon :size="14"><ChatDotSquare /></el-icon>
                  优化建议
                </el-button>
                <el-button
                  size="small"
                  :loading="aiLoading === 'summary'"
                  :disabled="!form.content"
                  @click="aiGenerateSummary"
                >
                  <el-icon :size="14"><Document /></el-icon>
                  生成摘要
                </el-button>
              </div>

              <!-- 模型选择 -->
              <div class="ai-toolbar__provider">
                <span class="ai-toolbar__provider-label">{{ aiProvider || '默认' }}</span>
              </div>
            </div>

            <!-- AI 结果预览 -->
            <Transition name="ai-result">
              <div v-if="aiResult" class="ai-result">
                <div class="ai-result__header">
                  <span class="ai-result__label">
                    <el-icon :size="14"><Promotion /></el-icon>
                    {{ aiResultLabel }}
                  </span>
                  <div class="ai-result__actions">
                    <el-button size="small" type="primary" @click="applyAiResult">
                      <el-icon :size="14"><Check /></el-icon>
                      应用
                    </el-button>
                    <el-button size="small" @click="aiResult = null">
                      <el-icon :size="14"><Close /></el-icon>
                      放弃
                    </el-button>
                  </div>
                </div>
                <div class="ai-result__body" v-html="renderMarkdown(aiResult)"></div>
              </div>
            </Transition>
          </div>
        </el-form-item>

        <el-form-item label="摘要">
          <el-input
            v-model="form.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入摘要（可选，也可用 AI 生成）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="类型" prop="promptType">
          <el-select v-model="form.promptType" placeholder="选择类型" style="width: 240px">
            <el-option label="代码 (CODE)" value="CODE" />
            <el-option label="文章 (ESSAY)" value="ESSAY" />
            <el-option label="翻译 (TRANSLATE)" value="TRANSLATE" />
            <el-option label="自定义 (CUSTOM)" value="CUSTOM" />
          </el-select>
        </el-form-item>

        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="选择分类（可选）" clearable style="width: 320px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="标签">
          <el-select
            v-model="form.tagNames"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入标签名，回车添加（可选）"
            style="width: 100%"
            :reserve-keyword="false"
          >
            <el-option v-for="t in existingTags" :key="t.id" :label="t.name" :value="t.name" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting" size="large">
            {{ isEdit ? '保存修改' : '创建 Prompt' }}
          </el-button>
          <el-button @click="router.push('/prompts')" size="large">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Promotion, Star, ChatDotSquare, Document, Check, Close } from '@element-plus/icons-vue'
import AppLayout from '@/components/layout/AppLayout.vue'
import { createPromptApi, updatePromptApi, getPromptApi } from '@/api/prompts'
import { listCategoriesApi, listTagsApi } from '@/api/common'
import { enhanceApi, suggestApi, chatApi, getCurrentProviderApi } from '@/api/ai'
import { marked } from 'marked'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const existingTags = ref([])

const isEdit = computed(() => !!route.query.edit)
const editId = computed(() => route.query.edit)

const form = reactive({
  title: '',
  content: '',
  summary: '',
  promptType: 'CUSTOM',
  categoryId: null,
  tagNames: [],
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
}

// ===== AI 增强状态 =====
const aiLoading = ref(null)       // 'enhance' | 'suggest' | 'title' | 'summary'
const aiResult = ref('')          // AI 返回的文本
const aiResultTarget = ref('')    // 'content' | 'title' | 'summary' — 应用目标字段
const aiProvider = ref('')        // 当前激活的 AI 服务商

const aiResultLabel = computed(() => {
  const map = { content: 'AI 润色结果', title: 'AI 生成标题', summary: 'AI 生成摘要', suggest: 'AI 优化建议' }
  return map[aiResultTarget.value] || 'AI 结果'
})

async function fetchProvider() {
  try {
    const res = await getCurrentProviderApi()
    aiProvider.value = res?.provider || ''
  } catch { /* ignore */ }
}

// 通用 AI 调用封装
async function runAiAction(action, targetField, systemPrompt) {
  if (!form.content.trim()) {
    ElMessage.warning('请先输入 Prompt 内容')
    return
  }
  aiLoading.value = action
  aiResult.value = ''
  try {
    let result = ''
    if (action === 'enhance') {
      result = await enhanceApi({ content: form.content })
    } else if (action === 'suggest') {
      result = await suggestApi({ content: form.content })
    } else {
      // chat: 生成标题或摘要
      result = await chatApi({ message: form.content, systemPrompt })
    }
    if (result) {
      aiResult.value = result
      aiResultTarget.value = targetField
    } else {
      ElMessage.warning('AI 未返回有效结果')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || 'AI 请求失败，请稍后重试')
  } finally {
    aiLoading.value = null
  }
}

function aiEnhance() {
  runAiAction('enhance', 'content')
}

function aiSuggest() {
  runAiAction('suggest', 'suggest')
}

function aiGenerateTitle() {
  runAiAction('title', 'title', '请根据以下 Prompt 内容生成一个简洁、准确的中文标题（20字以内）。只返回标题，不要加引号或其他修饰。')
}

function aiGenerateSummary() {
  runAiAction('summary', 'summary', '请根据以下 Prompt 内容生成一段简洁的摘要（100字以内）。只返回摘要，不要加引号或其他修饰。')
}

function renderMarkdown(text) {
  if (!text) return ''
  return marked(text, { breaks: true, gfm: true })
}

function applyAiResult() {
  if (!aiResult.value) return
  const target = aiResultTarget.value
  if (target === 'content') {
    form.content = aiResult.value
  } else if (target === 'title') {
    form.title = aiResult.value
  } else if (target === 'summary') {
    form.summary = aiResult.value
  }
  aiResult.value = ''
  aiResultTarget.value = ''
  ElMessage.success('已应用')
}

onMounted(async () => {
  loading.value = true
  try {
    const [catRes, tagRes] = await Promise.all([
      listCategoriesApi(),
      listTagsApi(),
      fetchProvider(),
    ])
    categories.value = catRes || []
    existingTags.value = tagRes || []

    if (isEdit.value) {
      const p = await getPromptApi(editId.value)
      if (p) {
        form.title = p.title || ''
        form.content = p.content || ''
        form.summary = p.summary || ''
        form.promptType = p.promptType || 'CUSTOM'
        form.categoryId = p.category?.id || p.categoryId || null
        form.tagNames = (p.tags || []).map((t) => t.name || t)
      }
    }
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
})

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    const payload = {
      title: form.title,
      content: form.content,
      summary: form.summary || null,
      promptType: form.promptType,
      categoryId: form.categoryId || null,
      tagNames: form.tagNames,
    }
    if (isEdit.value) {
      await updatePromptApi(editId.value, payload)
      ElMessage.success('修改成功')
      router.push(`/prompts/${editId.value}`)
    } else {
      const res = await createPromptApi(payload)
      ElMessage.success('创建成功')
      const newId = res?.id
      router.push(newId ? `/prompts/${newId}` : '/my/prompts')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.prompt-create-page {
  max-width: 860px;
  margin: 0 auto;
  padding: 24px;
}
.page-header h1 {
  font-size: 24px;
  margin-bottom: 24px;
}
.prompt-form {
  margin-top: 16px;
}

/* ===== 标题字段 + AI 按钮 ===== */
.field-with-ai {
  display: flex;
  gap: 8px;
  width: 100%;
}
.field-with-ai .el-input {
  flex: 1;
}
.ai-mini-btn {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  padding: 0;
  border-radius: var(--radius-sm);
  transition: all 0.2s;
}
.ai-mini-btn:not(:disabled):hover {
  border-color: #6366f1;
  color: #6366f1;
  background: rgba(99, 102, 241, 0.06);
}

/* ===== 内容区域 ===== */
.content-area {
  width: 100%;
}

/* ===== AI 工具栏 ===== */
.ai-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 10px;
  padding: 10px 14px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.03), rgba(139, 92, 246, 0.02));
  border: 1px solid rgba(99, 102, 241, 0.1);
  border-radius: var(--radius-md);
  flex-wrap: wrap;
}

.ai-toolbar__label {
  font-size: 12px;
  font-weight: 700;
  color: #6366f1;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  white-space: nowrap;
  flex-shrink: 0;
}

.ai-toolbar__actions {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.ai-toolbar__provider {
  margin-left: auto;
  flex-shrink: 0;
}

.ai-toolbar__provider-label {
  font-size: 11px;
  color: var(--neutral-400);
  background: var(--neutral-100);
  padding: 3px 10px;
  border-radius: var(--radius-full);
  font-weight: 500;
}

/* ===== AI 结果预览 ===== */
.ai-result {
  margin-top: 12px;
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.03), rgba(139, 92, 246, 0.02));
  overflow: hidden;
}

.ai-result__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  border-bottom: 1px solid rgba(99, 102, 241, 0.1);
  background: rgba(99, 102, 241, 0.04);
}

.ai-result__label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #6366f1;
}

.ai-result__actions {
  display: flex;
  gap: 6px;
}

.ai-result__body {
  padding: 14px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--neutral-700);
  word-break: break-word;
  max-height: 320px;
  overflow-y: auto;
}

/* ===== AI 结果 Markdown 渲染 ===== */
.ai-result__body :deep(h1),
.ai-result__body :deep(h2),
.ai-result__body :deep(h3),
.ai-result__body :deep(h4) {
  margin: 0.6em 0 0.3em;
  font-weight: 700;
  line-height: 1.35;
  color: var(--neutral-900);
}
.ai-result__body :deep(h1) { font-size: 1.2em; }
.ai-result__body :deep(h2) { font-size: 1.1em; }
.ai-result__body :deep(h3) { font-size: 1.05em; }

.ai-result__body :deep(p) {
  margin: 0.4em 0;
}
.ai-result__body :deep(p:first-child) { margin-top: 0; }
.ai-result__body :deep(p:last-child) { margin-bottom: 0; }

.ai-result__body :deep(ul),
.ai-result__body :deep(ol) {
  margin: 0.3em 0;
  padding-left: 1.5em;
}
.ai-result__body :deep(li) { margin: 0.15em 0; }

.ai-result__body :deep(code) {
  background: rgba(99, 102, 241, 0.08);
  color: #6366f1;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
}
.ai-result__body :deep(pre) {
  background: #1e1e2e;
  color: #cdd6f4;
  padding: 12px 16px;
  border-radius: 10px;
  overflow-x: auto;
  margin: 0.5em 0;
  font-size: 0.88em;
  line-height: 1.6;
}
.ai-result__body :deep(pre code) {
  background: transparent;
  color: inherit;
  padding: 0;
  border-radius: 0;
  font-size: inherit;
}

.ai-result__body :deep(blockquote) {
  border-left: 3px solid #6366f1;
  margin: 0.4em 0;
  padding: 0.3em 0.8em;
  background: rgba(99, 102, 241, 0.04);
  border-radius: 0 6px 6px 0;
  color: var(--neutral-600);
}

.ai-result__body :deep(strong) { font-weight: 700; color: var(--neutral-900); }
.ai-result__body :deep(em) { font-style: italic; }
.ai-result__body :deep(a) { color: #6366f1; text-decoration: underline; }
.ai-result__body :deep(hr) {
  border: none;
  border-top: 1px solid var(--neutral-200);
  margin: 0.6em 0;
}
.ai-result__body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 0.5em 0;
  font-size: 0.9em;
}
.ai-result__body :deep(th),
.ai-result__body :deep(td) {
  border: 1px solid var(--neutral-200);
  padding: 6px 10px;
  text-align: left;
}
.ai-result__body :deep(th) {
  background: var(--neutral-50);
  font-weight: 600;
}

/* ===== AI 结果动画 ===== */
.ai-result-enter-active {
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}
.ai-result-leave-active {
  transition: all 0.2s ease-in;
}
.ai-result-enter-from {
  opacity: 0;
  transform: translateY(-8px);
  max-height: 0;
}
.ai-result-enter-to {
  opacity: 1;
  transform: translateY(0);
  max-height: 400px;
}
.ai-result-leave-from {
  opacity: 1;
  max-height: 400px;
}
.ai-result-leave-to {
  opacity: 0;
  max-height: 0;
}
</style>
