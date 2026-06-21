<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import AppLayout from '@/components/layout/AppLayout.vue'
import { getPromptApi } from '@/api/prompts'
import { chatApi } from '@/api/ai'
import { listCommentsApi, addCommentApi, deleteCommentApi } from '@/api/comments'
import { addFavoriteApi, removeFavoriteApi, checkFavoriteApi } from '@/api/favorites'
import { ratePromptApi, checkRatingApi } from '@/api/ratings'
import { followAuthorApi, unfollowAuthorApi, checkFollowApi } from '@/api/common'
import { exportPromptApi } from '@/api/export'
import { formatDateTime as formatDate } from '@/utils/date'
import { marked } from 'marked'
import { ElMessage } from 'element-plus'
import {
  Star, StarFilled, Clock, View, ChatDotSquare, UserFilled,
  CopyDocument, EditPen, Delete, Promotion, Check, Position,
  Download, ArrowDown,
} from '@element-plus/icons-vue'

// 配置 marked，安全渲染
marked.setOptions({
  breaks: true,
  gfm: true,
})

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const promptId = computed(() => route.params.id)
const prompt = ref(null)
const loading = ref(false)
const errorMsg = ref('')

// 收藏 / 评分 / 关注状态
const isFavorited = ref(false)
const hasRated = ref(false)
const isFollowing = ref(false)
const ratingScore = ref(0)

// 评论
const comments = ref([])
const commentText = ref('')
const commentLoading = ref(false)
const commentsTotal = ref(0)
const commentPage = ref(0)

// 状态颜色映射
const statusMap = {
  DRAFT: { type: 'info', label: '草稿' },
  PENDING: { type: 'warning', label: '待审核' },
  PUBLISHED: { type: 'success', label: '已发布' },
  OFFLINE: { type: 'danger', label: '已下架' },
}

const isAuthor = computed(() => authStore.isLoggedIn && prompt.value?.authorId === authStore.userId)

async function fetchPrompt() {
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await getPromptApi(promptId.value)
    prompt.value = res
  } catch (e) {
    errorMsg.value = e.response?.data?.message || e.message || '加载失败'
  }
  loading.value = false
}

async function fetchComments() {
  try {
    const res = await listCommentsApi(promptId.value, { page: commentPage.value, size: 10 })
    comments.value = res.content
    commentsTotal.value = res.totalElements
  } catch { /* ignore */ }
}

async function checkStatuses() {
  if (!authStore.isLoggedIn) return
  try {
    const [favRes, rateRes, followRes] = await Promise.allSettled([
      checkFavoriteApi(promptId.value),
      checkRatingApi(promptId.value),
      checkFollowApi(prompt.value?.authorId),
    ])
    if (favRes.status === 'fulfilled') isFavorited.value = favRes.value
    if (rateRes.status === 'fulfilled') hasRated.value = rateRes.value
    if (followRes.status === 'fulfilled') isFollowing.value = followRes.value
  } catch { /* ignore */ }
}

async function toggleFavorite() {
  if (!authStore.isLoggedIn) { router.push('/auth?mode=login'); return }
  try {
    if (isFavorited.value) {
      await removeFavoriteApi(promptId.value)
      isFavorited.value = false
    } else {
      await addFavoriteApi(promptId.value)
      isFavorited.value = true
    }
    fetchPrompt()
  } catch { /* handled */ }
}

async function handleRate(score) {
  if (!authStore.isLoggedIn) { router.push('/auth?mode=login'); return }
  try {
    await ratePromptApi(promptId.value, { score })
    ratingScore.value = score
    hasRated.value = true
    fetchPrompt()
  } catch { /* handled */ }
}

async function toggleFollow() {
  if (!authStore.isLoggedIn) { router.push('/auth?mode=login'); return }
  try {
    if (isFollowing.value) {
      await unfollowAuthorApi(prompt.value.authorId)
      isFollowing.value = false
    } else {
      await followAuthorApi(prompt.value.authorId)
      isFollowing.value = true
    }
  } catch { /* handled */ }
}

async function handleAddComment() {
  if (!commentText.value.trim()) return
  commentLoading.value = true
  try {
    await addCommentApi(promptId.value, { content: commentText.value })
    commentText.value = ''
    fetchComments()
    fetchPrompt()
  } catch { /* handled */ }
  commentLoading.value = false
}

async function handleDeleteComment(commentId) {
  try {
    await deleteCommentApi(commentId)
    fetchComments()
    fetchPrompt()
  } catch { /* handled */ }
}

const applyLoading = ref(false)

// ==================== 应用区状态 ====================
const showApplyArea = ref(false)
const applyMessages = ref([])   // {role: 'user'|'ai', content: string}
const applyInput = ref('')
const applySending = ref(false)
const applyBodyRef = ref(null)

function copyContent() {
  if (prompt.value?.content) {
    navigator.clipboard.writeText(prompt.value.content)
    ElMessage.success('内容已复制到剪贴板')
  }
}

// 打开应用区
function openApplyArea() {
  showApplyArea.value = true
  if (applyMessages.value.length === 0) {
    // 首次打开，显示欢迎消息
    applyMessages.value.push({
      role: 'ai',
      content: `已加载 Prompt「**${prompt.value.title}**」作为系统指令。\n\n请在下方输入你的问题，我将基于该 Prompt 为你生成回答。`
    })
  }
}

// 发送消息
async function sendApplyMessage() {
  if (!applyInput.value.trim() || applySending.value) return
  const userMsg = applyInput.value.trim()
  applyInput.value = ''
  applyMessages.value.push({ role: 'user', content: userMsg })
  applySending.value = true
  // 滚动到底部
  await nextTick()
  scrollApplyToBottom()
  try {
    const res = await chatApi({
      message: userMsg,
      systemPrompt: prompt.value.content,
    })
    // res 可能是字符串或对象
    const aiContent = typeof res === 'string' ? res : (res?.reply || res?.content || JSON.stringify(res))
    applyMessages.value.push({ role: 'ai', content: aiContent })
  } catch (e) {
    const errMsg = e.response?.data?.message || e.message || 'AI 请求失败，请稍后重试'
    applyMessages.value.push({ role: 'ai', content: `> ⚠️ 请求失败：${errMsg}` })
  }
  applySending.value = false
  await nextTick()
  scrollApplyToBottom()
}

function scrollApplyToBottom() {
  if (applyBodyRef.value) {
    applyBodyRef.value.scrollTop = applyBodyRef.value.scrollHeight
  }
}

// 清空应用区对话
function clearApplyMessages() {
  applyMessages.value = [{
    role: 'ai',
    content: `对话已清空，Prompt「**${prompt.value.title}**」仍作为系统指令。`
  }]
}

// Markdown 渲染（应用区消息）
function renderMd(text) {
  return marked(text || '')
}

// Markdown 渲染
const renderedContent = computed(() => {
  if (!prompt.value?.content) return ''
  return marked(prompt.value.content)
})

onMounted(async () => {
  await fetchPrompt()
  // fetchPrompt 完成后再加载评论和状态（依赖 prompt.value）
  await Promise.all([fetchComments(), checkStatuses()])
})
</script>

<template>
  <AppLayout>
    <div class="detail-page" v-loading="loading">
      <template v-if="prompt">
        <!-- 顶部信息 -->
        <div class="detail-header">
          <div class="detail-header__tags">
            <el-tag :type="statusMap[prompt.status]?.type" effect="light">
              {{ statusMap[prompt.status]?.label }}
            </el-tag>
            <el-tag v-if="prompt.categoryName" effect="plain" type="info">{{ prompt.categoryName }}</el-tag>
            <el-tag v-for="tag in prompt.tags" :key="tag.id" size="small" effect="plain">{{ tag.name }}</el-tag>
          </div>

          <h1 class="detail-header__title">{{ prompt.title }}</h1>

          <div class="detail-header__meta">
            <span class="meta-item">
              <el-icon :size="14"><UserFilled /></el-icon>
              {{ prompt.authorNickname || prompt.authorUsername }}
            </span>
            <span class="meta-item">
              <el-icon :size="14"><Clock /></el-icon>
              {{ formatDate(prompt.createTime) }}
            </span>
            <span class="meta-item">
              <el-icon :size="14"><View /></el-icon>
              {{ prompt.viewCount || 0 }} 浏览
            </span>
            <span class="meta-item">
              <el-icon :size="14"><Star /></el-icon>
              {{ prompt.favoriteCount || 0 }} 收藏
            </span>
            <span class="meta-item">
              <el-icon :size="14"><ChatDotSquare /></el-icon>
              {{ prompt.commentCount || 0 }} 评论
            </span>
          </div>
        </div>

        <!-- 操作栏 -->
        <div class="detail-actions">
          <el-button :type="isFavorited ? 'warning' : 'default'" @click="toggleFavorite" round>
            <el-icon :size="16"><StarFilled v-if="isFavorited" /><Star v-else /></el-icon>
            {{ isFavorited ? '已收藏' : '收藏' }}
          </el-button>

          <el-button :type="showApplyArea ? 'success' : 'default'" round @click="showApplyArea ? (showApplyArea = false) : openApplyArea()">
            <el-icon :size="16"><Position /></el-icon>
            {{ showApplyArea ? '收起应用' : '应用 Prompt' }}
          </el-button>

          <el-button round @click="copyContent">
            <el-icon :size="16"><CopyDocument /></el-icon>
            复制内容
          </el-button>

          <el-button
            v-if="!isAuthor && authStore.isLoggedIn"
            :type="isFollowing ? 'default' : 'primary'"
            plain
            round
            @click="toggleFollow"
          >
            <el-icon :size="16"><Promotion /></el-icon>
            {{ isFollowing ? '已关注' : '关注作者' }}
          </el-button>

          <el-button v-if="isAuthor" type="primary" plain round @click="router.push(`/prompts/create?edit=${prompt.id}`)">
            <el-icon :size="16"><EditPen /></el-icon>
            编辑
          </el-button>

          <el-dropdown v-if="prompt.id" @command="(fmt) => exportPromptApi(prompt.id, fmt)">
            <el-button round>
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

        <!-- 内容区 -->
        <div class="detail-content">
          <h3>Prompt 内容</h3>
          <div class="content-box markdown-body" v-html="renderedContent"></div>

          <div v-if="prompt.summary" style="margin-top: 20px;">
            <h3>摘要</h3>
            <p class="content-summary">{{ prompt.summary }}</p>
          </div>
        </div>

        <!-- 应用区 -->
        <div v-if="showApplyArea" class="detail-apply">
          <div class="apply-header">
            <h3>
              <el-icon :size="18" color="var(--brand-600)"><Promotion /></el-icon>
              AI 应用区
              <span class="apply-hint">当前 Prompt 作为系统指令</span>
            </h3>
            <el-button size="small" text @click="clearApplyMessages">清空对话</el-button>
          </div>

          <!-- 对话消息列表 -->
          <div class="apply-body" ref="applyBodyRef">
            <div
              v-for="(msg, idx) in applyMessages"
              :key="idx"
              class="apply-msg"
              :class="`apply-msg--${msg.role}`"
            >
              <div class="apply-msg__avatar">
                <el-icon :size="16" v-if="msg.role === 'user'"><UserFilled /></el-icon>
                <el-icon :size="16" v-else><Promotion /></el-icon>
              </div>
              <div class="apply-msg__bubble markdown-body" v-html="renderMd(msg.content)"></div>
            </div>
            <div v-if="applySending" class="apply-msg apply-msg--ai">
              <div class="apply-msg__avatar">
                <el-icon :size="16"><Promotion /></el-icon>
              </div>
              <div class="apply-msg__bubble apply-typing">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>

          <!-- 输入区 -->
          <div class="apply-footer">
            <el-input
              v-model="applyInput"
              placeholder="输入你的问题，基于当前 Prompt 进行对话..."
              :autosize="{ minRows: 1, maxRows: 4 }"
              type="textarea"
              @keydown.enter.exact.prevent="sendApplyMessage"
              :disabled="applySending"
              maxlength="2000"
            />
            <el-button
              type="primary"
              @click="sendApplyMessage"
              :loading="applySending"
              :disabled="!applyInput.trim()"
              round
            >
              发送
            </el-button>
          </div>
        </div>

        <!-- 评分区 -->
        <div class="detail-rating" v-if="authStore.isLoggedIn">
          <h3>
            {{ hasRated ? '你已评分' : '为这条提示词评分' }}
            <span v-if="prompt.ratingAvg != null" class="rating-avg">
              平均分 {{ Number(prompt.ratingAvg).toFixed(1) }}
            </span>
          </h3>
          <el-rate v-model="ratingScore" @change="handleRate" :disabled="hasRated" size="large" />
        </div>

        <!-- 评论区 -->
        <div class="detail-comments">
          <h3>评论 ({{ commentsTotal }})</h3>

          <!-- 发表评论 -->
          <div v-if="authStore.isLoggedIn" class="comment-input">
            <el-input
              v-model="commentText"
              type="textarea"
              :rows="3"
              placeholder="写下你的评论..."
              maxlength="500"
              show-word-limit
            />
            <el-button type="primary" @click="handleAddComment" :loading="commentLoading" style="margin-top: 8px;">
              发布评论
            </el-button>
          </div>
          <div v-else class="comment-login-hint">
            <router-link to="/auth?mode=login">登录</router-link> 后参与评论
          </div>

          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-item__header">
                <el-icon :size="16"><UserFilled /></el-icon>
                <span class="comment-item__author">{{ comment.username }}</span>
                <span class="comment-item__time">{{ formatDate(comment.createTime) }}</span>
                <el-button
                  v-if="authStore.userId === comment.userId || authStore.isAdmin"
                  type="danger"
                  link
                  size="small"
                  @click="handleDeleteComment(comment.id)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <p class="comment-item__content">{{ comment.content }}</p>
            </div>
            <el-empty v-if="comments.length === 0" description="暂无评论" :image-size="80" />
          </div>
        </div>
      </template>

      <el-empty v-if="!loading && !prompt && !errorMsg" description="提示词不存在或已被删除" />
      <el-empty v-if="!loading && errorMsg" :description="errorMsg">
        <template #default>
          <el-button type="primary" round @click="router.push('/prompts')">返回 Prompt 广场</el-button>
        </template>
      </el-empty>
    </div>
  </AppLayout>
</template>

<style scoped>
.detail-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 32px 24px 64px;
}

.detail-header {
  margin-bottom: 24px;
}

.detail-header__tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.detail-header__title {
  font-size: 26px;
  font-weight: 800;
  color: var(--neutral-900);
  letter-spacing: -0.03em;
  line-height: 1.3;
}

.detail-header__meta {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--neutral-400);
}

/* 操作栏 */
.detail-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--neutral-200);
}

/* 内容 */
.detail-content {
  background: #fff;
  border: 1px solid var(--neutral-200);
  border-radius: var(--radius-lg);
  padding: 24px;
  margin-bottom: 24px;
}

.detail-content h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--neutral-800);
  margin-bottom: 12px;
}

.content-box {
  background: var(--neutral-50);
  border: 1px solid var(--neutral-100);
  border-radius: var(--radius-sm);
  padding: 20px;
  font-size: 15px;
  line-height: 1.8;
  color: var(--neutral-700);
  word-break: break-word;
}

/* Markdown 渲染样式 */
.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4) {
  margin-top: 1em;
  margin-bottom: 0.5em;
  font-weight: 700;
  color: var(--neutral-800);
}

.markdown-body :deep(h1) { font-size: 1.5em; }
.markdown-body :deep(h2) { font-size: 1.3em; }
.markdown-body :deep(h3) { font-size: 1.15em; }
.markdown-body :deep(h4) { font-size: 1.05em; }

.markdown-body :deep(p) {
  margin: 0.6em 0;
}

.markdown-body :deep(code) {
  background: var(--neutral-200);
  border-radius: 4px;
  padding: 2px 6px;
  font-size: 0.9em;
  font-family: 'Fira Code', 'Consolas', monospace;
  color: #d63384;
}

.markdown-body :deep(pre) {
  background: var(--neutral-900, #1a1a2e);
  color: #e2e8f0;
  border-radius: var(--radius-sm);
  padding: 16px;
  overflow-x: auto;
  margin: 12px 0;
}

.markdown-body :deep(pre code) {
  background: none;
  color: inherit;
  padding: 0;
  font-size: 0.88em;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  padding-left: 1.8em;
  margin: 0.6em 0;
}

.markdown-body :deep(li) {
  margin: 0.3em 0;
}

.markdown-body :deep(blockquote) {
  border-left: 4px solid var(--brand-300, #93c5fd);
  margin: 12px 0;
  padding: 8px 16px;
  color: var(--neutral-500);
  background: var(--neutral-100);
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
}

.markdown-body :deep(a) {
  color: var(--brand-600);
  text-decoration: underline;
}

.markdown-body :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 12px 0;
}

.markdown-body :deep(th),
.markdown-body :deep(td) {
  border: 1px solid var(--neutral-200);
  padding: 8px 12px;
  text-align: left;
}

.markdown-body :deep(th) {
  background: var(--neutral-100);
  font-weight: 600;
}

.markdown-body :deep(hr) {
  border: none;
  border-top: 1px solid var(--neutral-200);
  margin: 16px 0;
}

.markdown-body :deep(strong) {
  font-weight: 700;
  color: var(--neutral-800);
}

.markdown-body :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-sm);
}

.content-summary {
  color: var(--neutral-500);
  font-size: 14px;
}

/* ==================== 应用区 ==================== */
.detail-apply {
  background: #fff;
  border: 1px solid var(--neutral-200);
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.apply-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  border-bottom: 1px solid var(--neutral-100);
  background: var(--neutral-50);
}

.apply-header h3 {
  font-size: 15px;
  font-weight: 700;
  color: var(--neutral-800);
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
}

.apply-hint {
  font-size: 12px;
  font-weight: 400;
  color: var(--neutral-400);
  background: var(--neutral-100);
  padding: 2px 8px;
  border-radius: 999px;
}

.apply-body {
  flex: 1;
  max-height: 400px;
  overflow-y: auto;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--neutral-50);
}

.apply-msg {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.apply-msg--user {
  flex-direction: row-reverse;
}

.apply-msg__avatar {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
}

.apply-msg--user .apply-msg__avatar {
  background: var(--brand-600, #4f46e5);
  color: #fff;
}

.apply-msg--ai .apply-msg__avatar {
  background: var(--neutral-200);
  color: var(--neutral-600);
}

.apply-msg__bubble {
  max-width: 75%;
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
}

.apply-msg--user .apply-msg__bubble {
  background: var(--brand-600, #4f46e5);
  color: #fff;
  border-bottom-right-radius: 4px;
}

.apply-msg--ai .apply-msg__bubble {
  background: #fff;
  border: 1px solid var(--neutral-200);
  color: var(--neutral-700);
  border-bottom-left-radius: 4px;
}

/* AI 气泡内 Markdown 样式覆盖 */
.apply-msg--ai .apply-msg__bubble.markdown-body :deep(p) {
  margin: 0.4em 0;
}

.apply-msg--ai .apply-msg__bubble.markdown-body :deep(pre) {
  background: var(--neutral-100);
  color: var(--neutral-800);
  border-radius: 6px;
  padding: 10px 12px;
  margin: 8px 0;
  font-size: 0.87em;
}

.apply-msg--ai .apply-msg__bubble.markdown-body :deep(code) {
  background: var(--neutral-100);
  color: #d63384;
  padding: 1px 4px;
  border-radius: 3px;
}

.apply-msg--ai .apply-msg__bubble.markdown-body :deep(blockquote) {
  border-left: 3px solid var(--neutral-300);
  background: var(--neutral-50);
  padding: 6px 12px;
  margin: 8px 0;
  border-radius: 0 6px 6px 0;
}

/* 正在输入动画 */
.apply-typing {
  display: flex;
  gap: 5px;
  align-items: center;
  padding: 14px 18px !important;
}

.apply-typing span {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--neutral-400);
  animation: typing-dot 1.4s infinite ease-in-out;
}

.apply-typing span:nth-child(2) { animation-delay: 0.2s; }
.apply-typing span:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing-dot {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

.apply-footer {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  padding: 14px 20px;
  border-top: 1px solid var(--neutral-100);
  background: #fff;
}

.apply-footer .el-textarea {
  flex: 1;
}

/* 评分 */
.detail-rating {
  background: #fff;
  border: 1px solid var(--neutral-200);
  border-radius: var(--radius-lg);
  padding: 20px 24px;
  margin-bottom: 24px;
}

.detail-rating h3 {
  font-size: 15px;
  font-weight: 600;
  color: var(--neutral-800);
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-avg {
  font-weight: 400;
  font-size: 13px;
  color: var(--neutral-400);
}

/* 评论 */
.detail-comments {
  background: #fff;
  border: 1px solid var(--neutral-200);
  border-radius: var(--radius-lg);
  padding: 24px;
}

.detail-comments h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--neutral-800);
  margin-bottom: 16px;
}

.comment-input {
  margin-bottom: 24px;
}

.comment-login-hint {
  margin-bottom: 24px;
  font-size: 14px;
  color: var(--neutral-400);
}

.comment-login-hint a {
  color: var(--brand-600);
  font-weight: 600;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  padding: 14px 0;
  border-bottom: 1px solid var(--neutral-100);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-item__header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.comment-item__author {
  font-size: 14px;
  font-weight: 600;
  color: var(--neutral-700);
}

.comment-item__time {
  font-size: 12px;
  color: var(--neutral-400);
  margin-left: auto;
}

.comment-item__content {
  font-size: 14px;
  color: var(--neutral-600);
  line-height: 1.7;
  padding-left: 24px;
}
</style>
