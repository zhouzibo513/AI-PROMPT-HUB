<script setup>
import { ref, computed, nextTick, watch, onMounted, onUnmounted } from 'vue'
import { chatApi, getProvidersApi, getCurrentProviderApi, switchProviderApi } from '@/api/ai'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'
import {
  ChatDotRound, Close, Position, Promotion, UserFilled,
  Loading, ArrowDown,
} from '@element-plus/icons-vue'

// ==================== 状态 ====================
const isOpen = ref(false)
const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const providers = ref([])
const selectedProvider = ref(null) // null = 使用当前激活的服务商

// 面板拖拽
const panelRef = ref(null)
const isDragging = ref(false)
const dragOffset = ref({ x: 0, y: 0 })
const panelPos = ref({ x: 0, y: 0 }) // 相对于右下角的偏移

// 面板尺寸
const panelWidth = 420
const panelHeight = 560
const collapsed = ref(false)

// 聊天容器引用
const chatBodyRef = ref(null)
const autoScroll = ref(true)

// ==================== 计算属性 ====================
const panelStyle = computed(() => {
  if (!panelPos.value.x && !panelPos.value.y) return {}
  return {
    right: `${-panelPos.value.x}px`,
    bottom: `${-panelPos.value.y}px`,
  }
})

const selectedLabel = computed(() => {
  if (!selectedProvider.value) {
    // 显示当前激活的服务商名称
    if (providers.value.length > 0) {
      const active = providers.value.find(p => p.active)
      if (active) return active.provider
    }
    return '默认'
  }
  return selectedProvider.value
})

const showProviderMenu = ref(false)

function toggleProviderMenu() {
  showProviderMenu.value = !showProviderMenu.value
}

async function selectProvider(provider) {
  showProviderMenu.value = false
  if (provider) {
    try {
      await switchProviderApi(provider)
      selectedProvider.value = provider
      await fetchProviders()
      ElMessage.success(`已切换至 ${provider}`)
    } catch (e) {
      ElMessage.error(e.response?.data?.message || `切换至 ${provider} 失败`)
    }
  } else {
    selectedProvider.value = null
    await fetchCurrentProvider()
    await fetchProviders()
  }
}

function closeProviderMenu() {
  showProviderMenu.value = false
}

// ==================== 方法 ====================
async function fetchProviders() {
  try {
    const res = await getProvidersApi()
    providers.value = res || []
  } catch { /* ignore */ }
}

async function fetchCurrentProvider() {
  try {
    const res = await getCurrentProviderApi()
    if (res?.provider) {
      selectedProvider.value = res.provider
    }
  } catch { /* ignore */ }
}

function toggleOpen() {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    collapsed.value = false
    fetchProviders()
    fetchCurrentProvider()
    nextTick(() => scrollToBottom())
  }
}

function handleCollapse() {
  collapsed.value = !collapsed.value
}

function scrollToBottom() {
  nextTick(() => {
    if (chatBodyRef.value) {
      chatBodyRef.value.scrollTop = chatBodyRef.value.scrollHeight
    }
  })
}

function onChatScroll() {
  if (!chatBodyRef.value) return
  const el = chatBodyRef.value
  const atBottom = el.scrollHeight - el.scrollTop - el.clientHeight < 60
  autoScroll.value = atBottom
}

async function sendMessage() {
  const text = inputText.value.trim()
  if (!text || sending.value) return

  // 添加用户消息
  messages.value.push({ role: 'user', content: text, time: Date.now() })
  inputText.value = ''
  scrollToBottom()

  // 添加 AI 占位消息
  const aiMsg = { role: 'ai', content: '', time: Date.now(), loading: true }
  messages.value.push(aiMsg)
  scrollToBottom()

  sending.value = true
  try {
    const res = await chatApi({
      message: text,
      provider: selectedProvider.value || undefined,
    })
    aiMsg.content = res
    aiMsg.loading = false
  } catch (e) {
    aiMsg.content = e.message || '网络异常，请稍后重试。'
    aiMsg.loading = false
    aiMsg.error = true
  }
  sending.value = false
  scrollToBottom()
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

function clearMessages() {
  messages.value = []
}

function formatTime(ts) {
  return new Date(ts).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function renderMarkdown(text) {
  if (!text) return ''
  return marked(text, { breaks: true, gfm: true })
}

// ==================== 拖拽 ====================
function onPanelPointerDown(e) {
  // 只在标题栏拖拽
  if (!e.target.closest('.ai-chat__header')) return
  isDragging.value = true
  dragOffset.value = {
    x: e.clientX - panelPos.value.x,
    y: e.clientY - panelPos.value.y,
  }
  e.target.setPointerCapture(e.pointerId)
}

function onPanelPointerMove(e) {
  if (!isDragging.value) return
  const newX = e.clientX - dragOffset.value.x
  const newY = e.clientY - dragOffset.value.y

  // 限制在可视区域内
  const maxX = window.innerWidth - 80
  const maxY = window.innerHeight - 80
  panelPos.value = {
    x: Math.max(-maxX, Math.min(0, newX)),
    y: Math.max(-maxY, Math.min(0, newY)),
  }
}

function onPanelPointerUp() {
  isDragging.value = false
}

// ==================== 生命周期 ====================
onMounted(() => {
  window.addEventListener('pointermove', onPanelPointerMove)
  window.addEventListener('pointerup', onPanelPointerUp)
})

onUnmounted(() => {
  window.removeEventListener('pointermove', onPanelPointerMove)
  window.removeEventListener('pointerup', onPanelPointerUp)
})

// ==================== 暴露方法 ====================
defineExpose({ isOpen, toggleOpen, clearMessages })
</script>

<template>
  <Teleport to="body">
    <!-- ===== 浮动按钮 ===== -->
    <Transition name="float-btn">
      <button
        v-if="!isOpen"
        class="ai-float-btn"
        @click="toggleOpen"
        title="AI 助手"
      >
        <div class="ai-float-btn__pulse"></div>
        <div class="ai-float-btn__inner">
          <el-icon :size="24"><Promotion /></el-icon>
        </div>
      </button>
    </Transition>

    <!-- ===== 聊天面板 ===== -->
    <Transition name="chat-panel">
      <div
        v-if="isOpen"
        ref="panelRef"
        class="ai-chat"
        :class="{ 'ai-chat--collapsed': collapsed, 'ai-chat--dragging': isDragging }"
        :style="panelStyle"
        @pointerdown="onPanelPointerDown"
      >
        <!-- 头部 -->
        <div class="ai-chat__header">
          <div class="ai-chat__header-left">
            <div class="ai-chat__logo">
              <el-icon :size="18"><Promotion /></el-icon>
            </div>
            <span class="ai-chat__title">AI 助手</span>
          </div>
          <div class="ai-chat__header-actions">
            <!-- 模型选择（自定义下拉） -->
            <div class="ai-chat__provider-picker" @click.stop>
              <button class="provider-trigger" @click="toggleProviderMenu" :class="{ 'provider-trigger--open': showProviderMenu }">
                {{ selectedLabel }}
                <el-icon :size="12" class="provider-trigger__arrow"><ArrowDown /></el-icon>
              </button>
              <div class="provider-menu" v-if="showProviderMenu">
                <button
                  class="provider-menu__item"
                  :class="{ 'provider-menu__item--active': !selectedProvider }"
                  @click="selectProvider(null)"
                >
                  <span>默认</span>
                  <span class="provider-menu__hint">跟随系统当前激活</span>
                </button>
                <button
                  v-for="p in providers"
                  :key="p.provider"
                  class="provider-menu__item"
                  :class="{
                    'provider-menu__item--active': selectedProvider === p.provider,
                    'provider-menu__item--disabled': !p.switchable
                  }"
                  :disabled="!p.switchable"
                  @click="selectProvider(p.provider)"
                >
                  <span>
                    {{ p.provider }}
                    <el-tag v-if="p.active" size="small" type="success" effect="dark" class="provider-menu__tag">当前</el-tag>
                  </span>
                  <span class="provider-menu__hint">
                    {{ p.model }}
                    <template v-if="!p.switchable">— 未配置 API Key</template>
                  </span>
                </button>
              </div>
            </div>
            <!-- 点击外部关闭菜单 -->
            <div v-if="showProviderMenu" class="provider-overlay" @click="closeProviderMenu"></div>
            <el-button :icon="ArrowDown" link size="small" @click="handleCollapse" title="折叠/展开" />
            <el-button link size="small" @click="clearMessages" title="清空对话">清空</el-button>
            <el-button :icon="Close" link size="small" @click="toggleOpen" title="关闭" />
          </div>
        </div>

        <!-- 消息区 -->
        <div
          v-if="!collapsed"
          ref="chatBodyRef"
          class="ai-chat__body"
          @scroll="onChatScroll"
        >
          <!-- 欢迎提示 -->
          <div v-if="messages.length === 0" class="ai-chat__welcome">
            <div class="ai-chat__welcome-icon">
              <el-icon :size="36"><Promotion /></el-icon>
            </div>
            <h4>有什么可以帮助你的？</h4>
            <p>我是 AI PromptHub 的智能助手，可以帮你解答 Prompt 相关问题。</p>
            <div class="ai-chat__quick-actions">
              <button @click="inputText = '如何写出高质量的 Prompt？'; sendMessage()">
                如何写出高质量的 Prompt？
              </button>
              <button @click="inputText = '请帮我分析一下 Prompt 的结构要素'; sendMessage()">
                帮我分析 Prompt 结构要素
              </button>
              <button @click="inputText = '请帮我优化这段 Prompt：请写一篇关于人工智能的文章'; sendMessage()">
                帮我优化一段 Prompt
              </button>
            </div>
          </div>

          <!-- 消息列表 -->
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="ai-msg"
            :class="{ 'ai-msg--user': msg.role === 'user', 'ai-msg--ai': msg.role === 'ai' }"
          >
            <div class="ai-msg__avatar">
              <el-icon v-if="msg.role === 'user'" :size="16"><UserFilled /></el-icon>
              <el-icon v-else :size="16"><Promotion /></el-icon>
            </div>
            <div class="ai-msg__bubble">
              <div v-if="msg.loading" class="ai-msg__loading">
                <span class="dot"></span><span class="dot"></span><span class="dot"></span>
              </div>
              <!-- 用户消息：纯文本 -->
              <div
                v-else-if="msg.role === 'user'"
                class="ai-msg__text"
                :class="{ 'ai-msg__text--error': msg.error }"
                v-text="msg.content"
              ></div>
              <!-- AI 消息：渲染 Markdown -->
              <div
                v-else
                class="ai-msg__text ai-msg__text--md"
                :class="{ 'ai-msg__text--error': msg.error }"
                v-html="renderMarkdown(msg.content)"
              ></div>
              <div class="ai-msg__time">{{ formatTime(msg.time) }}</div>
            </div>
          </div>

          <!-- 回到底部按钮 -->
          <Transition name="fade">
            <button v-if="!autoScroll && messages.length > 0" class="ai-chat__scroll-bottom" @click="scrollToBottom(); autoScroll = true;">
              <el-icon :size="16"><ArrowDown /></el-icon>
            </button>
          </Transition>
        </div>

        <!-- 输入区 -->
        <div v-if="!collapsed" class="ai-chat__footer">
          <div class="ai-chat__input-row">
            <el-input
              v-model="inputText"
              type="textarea"
              :rows="2"
              placeholder="输入消息，Enter 发送，Shift+Enter 换行"
              :disabled="sending"
              resize="none"
              @keydown="handleKeydown"
              class="ai-chat__input"
            />
            <el-button
              type="primary"
              :icon="sending ? Loading : Promotion"
              :loading="sending"
              circle
              class="ai-chat__send-btn"
              @click="sendMessage"
              :disabled="!inputText.trim() || sending"
            />
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
/* ==================== 浮动按钮 ==================== */
.ai-float-btn {
  position: fixed;
  right: 28px;
  bottom: 28px;
  z-index: 9990;
  width: 56px;
  height: 56px;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #a855f7 100%);
  box-shadow:
    0 8px 32px rgba(99,102,241,0.35),
    0 4px 12px rgba(0,0,0,0.1),
    inset 0 1px 0 rgba(255,255,255,0.2);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.ai-float-btn:hover {
  transform: scale(1.08);
  box-shadow:
    0 12px 40px rgba(99,102,241,0.45),
    0 6px 16px rgba(0,0,0,0.12),
    inset 0 1px 0 rgba(255,255,255,0.25);
}
.ai-float-btn:active {
  transform: scale(0.96);
  transition: all 0.12s ease;
}

/* 呼吸脉冲 */
.ai-float-btn__pulse {
  position: absolute;
  inset: -6px;
  border-radius: 50%;
  background: transparent;
  border: 2px solid rgba(139,92,246,0.25);
  animation: float-btn-pulse 2.4s ease-in-out infinite;
}
@keyframes float-btn-pulse {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.25); opacity: 0; }
}

.ai-float-btn__inner {
  position: relative;
  z-index: 1;
  display: flex;
}

/* 按钮过渡 */
.float-btn-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.float-btn-leave-active {
  transition: all 0.25s ease-in;
}
.float-btn-enter-from {
  opacity: 0;
  transform: scale(0.3) translateY(20px);
}
.float-btn-leave-to {
  opacity: 0;
  transform: scale(0.5) translateY(20px);
}

/* ==================== 聊天面板 ==================== */
.ai-chat {
  position: fixed;
  right: 28px;
  bottom: 28px;
  z-index: 9991;
  width: 420px;
  height: 560px;
  background: #fff;
  border-radius: 16px;
  box-shadow:
    0 24px 80px rgba(0,0,0,0.15),
    0 8px 24px rgba(0,0,0,0.08),
    0 0 0 1px rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
  touch-action: none;
  transition: height 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
.ai-chat--collapsed {
  height: auto;
}
.ai-chat--collapsed .ai-chat__header {
  border-radius: 16px;
}
.ai-chat--dragging {
  transition: none;
  cursor: grabbing;
  box-shadow:
    0 32px 96px rgba(0,0,0,0.2),
    0 12px 32px rgba(0,0,0,0.1),
    0 0 0 1px rgba(99,102,241,0.15);
}

/* 面板过渡 */
.chat-panel-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.chat-panel-leave-active {
  transition: all 0.25s ease-in;
}
.chat-panel-enter-from {
  opacity: 0;
  transform: scale(0.85) translateY(20px);
  transform-origin: bottom right;
}
.chat-panel-leave-to {
  opacity: 0;
  transform: scale(0.9) translateY(20px);
  transform-origin: bottom right;
}

/* ==================== 头部 ==================== */
.ai-chat__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--neutral-100);
  background: linear-gradient(135deg, rgba(99,102,241,0.03), rgba(139,92,246,0.02));
  border-radius: 16px 16px 0 0;
  cursor: grab;
  user-select: none;
  gap: 12px;
  flex-shrink: 0;
  min-height: 56px;
}
.ai-chat__header:active {
  cursor: grabbing;
}
.ai-chat__header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  flex-shrink: 0;
}
.ai-chat__logo {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.ai-chat__title {
  font-size: 15px;
  font-weight: 700;
  color: var(--neutral-800);
  white-space: nowrap;
}
.ai-chat__header-actions {
  display: flex;
  align-items: center;
  gap: 2px;
  flex-shrink: 0;
  margin-left: auto;
}
/* 模型选择自定义下拉 */
.ai-chat__provider-picker {
  position: relative;
  margin-right: 4px;
}
.provider-trigger {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: 1px solid var(--neutral-200);
  border-radius: 8px;
  background: rgba(0,0,0,0.03);
  font-size: 12px;
  font-weight: 500;
  color: var(--neutral-700);
  cursor: pointer;
  white-space: nowrap;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: all 0.2s;
}
.provider-trigger:hover {
  border-color: #6366f1;
  background: rgba(99,102,241,0.06);
}
.provider-trigger--open {
  border-color: #6366f1;
  background: #fff;
  box-shadow: 0 0 0 2px rgba(99,102,241,0.1);
}
.provider-trigger__arrow {
  transition: transform 0.2s;
  flex-shrink: 0;
}
.provider-trigger--open .provider-trigger__arrow {
  transform: rotate(180deg);
}

.provider-menu {
  position: absolute;
  top: calc(100% + 4px);
  right: 0;
  z-index: 10000;
  min-width: 200px;
  background: #fff;
  border: 1px solid var(--neutral-100);
  border-radius: 12px;
  box-shadow: 0 12px 40px rgba(0,0,0,0.12), 0 4px 12px rgba(0,0,0,0.06);
  overflow: hidden;
  padding: 4px;
}
.provider-menu__item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  width: 100%;
  padding: 8px 12px;
  border: none;
  border-radius: 8px;
  background: transparent;
  font-size: 13px;
  font-weight: 500;
  color: var(--neutral-800);
  cursor: pointer;
  text-align: left;
  transition: all 0.15s;
}
.provider-menu__item:hover:not(:disabled) {
  background: rgba(99,102,241,0.06);
  color: #6366f1;
}
.provider-menu__item--active {
  background: rgba(99,102,241,0.08);
  color: #6366f1;
}
.provider-menu__item--disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.provider-menu__hint {
  font-size: 11px;
  color: var(--neutral-400);
  font-weight: 400;
}
.provider-menu__tag {
  margin-left: 6px;
  font-size: 10px !important;
}
.provider-overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
}

/* ==================== 消息区 ==================== */
.ai-chat__body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: rgba(248,250,252,0.6);
  position: relative;
}

/* 欢迎 */
.ai-chat__welcome {
  text-align: center;
  padding: 24px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.ai-chat__welcome-icon {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(99,102,241,0.1), rgba(139,92,246,0.08));
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6366f1;
  margin-bottom: 16px;
}
.ai-chat__welcome h4 {
  font-size: 17px;
  font-weight: 700;
  color: var(--neutral-800);
  margin-bottom: 6px;
}
.ai-chat__welcome p {
  font-size: 13px;
  color: var(--neutral-500);
  margin-bottom: 20px;
}
.ai-chat__quick-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
  max-width: 300px;
}
.ai-chat__quick-actions button {
  width: 100%;
  padding: 10px 16px;
  border: 1.5px solid var(--neutral-200);
  border-radius: 10px;
  background: #fff;
  font-size: 13px;
  color: var(--neutral-700);
  cursor: pointer;
  text-align: left;
  transition: all 0.2s ease;
}
.ai-chat__quick-actions button:hover {
  border-color: #6366f1;
  color: #6366f1;
  background: rgba(99,102,241,0.04);
  transform: translateX(2px);
}

/* 消息 */
.ai-msg {
  display: flex;
  gap: 10px;
  max-width: 90%;
}
.ai-msg--user {
  align-self: flex-end;
  flex-direction: row-reverse;
}
.ai-msg--ai {
  align-self: flex-start;
}

.ai-msg__avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 14px;
}
.ai-msg--user .ai-msg__avatar {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
}
.ai-msg--ai .ai-msg__avatar {
  background: linear-gradient(135deg, rgba(16,185,129,0.1), rgba(5,150,105,0.08));
  color: #10b981;
}

.ai-msg__bubble {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.ai-msg--user .ai-msg__bubble {
  align-items: flex-end;
}
.ai-msg--ai .ai-msg__bubble {
  align-items: flex-start;
}

.ai-msg__text {
  padding: 10px 16px;
  border-radius: 16px;
  font-size: 13.5px;
  line-height: 1.7;
  word-break: break-word;
  overflow-wrap: anywhere;
  overflow: hidden;
  min-width: 0;
}
.ai-msg--user .ai-msg__text {
  white-space: pre-wrap;  /* 用户消息保留换行 */
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  border-bottom-right-radius: 4px;
}
.ai-msg--ai .ai-msg__text {
  background: #fff;
  border: 1px solid var(--neutral-100);
  color: var(--neutral-800);
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
}
.ai-msg__text--error {
  color: var(--neutral-500);
  font-style: italic;
}

/* ===== AI 消息 Markdown 渲染样式 ===== */
.ai-msg__text--md {
  max-width: 100%;
  overflow-wrap: anywhere;
}

.ai-msg__text--md :deep(img) {
  max-width: 100%;
  height: auto;
}

.ai-msg__text--md :deep(h1),
.ai-msg__text--md :deep(h2),
.ai-msg__text--md :deep(h3),
.ai-msg__text--md :deep(h4) {
  margin: 0.6em 0 0.3em;
  font-weight: 700;
  line-height: 1.35;
  color: var(--neutral-900);
}
.ai-msg__text--md :deep(h1) { font-size: 1.25em; }
.ai-msg__text--md :deep(h2) { font-size: 1.15em; }
.ai-msg__text--md :deep(h3) { font-size: 1.05em; }

.ai-msg__text--md :deep(p) {
  margin: 0.4em 0;
}
.ai-msg__text--md :deep(p:first-child) { margin-top: 0; }
.ai-msg__text--md :deep(p:last-child) { margin-bottom: 0; }

.ai-msg__text--md :deep(ul),
.ai-msg__text--md :deep(ol) {
  margin: 0.3em 0;
  padding-left: 1.5em;
}
.ai-msg__text--md :deep(li) {
  margin: 0.15em 0;
}

.ai-msg__text--md :deep(code) {
  background: rgba(99,102,241,0.08);
  color: #6366f1;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.88em;
  font-family: 'JetBrains Mono', 'Fira Code', 'Cascadia Code', monospace;
}
.ai-msg__text--md :deep(pre) {
  background: #1e1e2e;
  color: #cdd6f4;
  padding: 12px 16px;
  border-radius: 10px;
  overflow-x: auto;
  margin: 0.5em 0;
  font-size: 0.85em;
  line-height: 1.6;
  max-width: 100%;
}
.ai-msg__text--md :deep(pre code) {
  background: transparent;
  color: inherit;
  padding: 0;
  border-radius: 0;
  font-size: inherit;
  white-space: pre-wrap;
  word-break: break-all;
}

.ai-msg__text--md :deep(blockquote) {
  border-left: 3px solid #6366f1;
  margin: 0.4em 0;
  padding: 0.3em 0.8em;
  background: rgba(99,102,241,0.04);
  border-radius: 0 6px 6px 0;
  color: var(--neutral-600);
}

.ai-msg__text--md :deep(a) {
  color: #6366f1;
  text-decoration: underline;
}

.ai-msg__text--md :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 0.5em 0;
  font-size: 0.85em;
}
.ai-msg__text--md :deep(th),
.ai-msg__text--md :deep(td) {
  border: 1px solid var(--neutral-200);
  padding: 6px 10px;
  text-align: left;
}
.ai-msg__text--md :deep(th) {
  background: var(--neutral-50);
  font-weight: 600;
}

.ai-msg__text--md :deep(hr) {
  border: none;
  border-top: 1px solid var(--neutral-200);
  margin: 0.6em 0;
}

.ai-msg__text--md :deep(strong) {
  font-weight: 700;
  color: var(--neutral-900);
}

.ai-msg__time {
  font-size: 10.5px;
  color: var(--neutral-400);
  padding: 0 4px;
}

/* 加载动画 */
.ai-msg__loading {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: #fff;
  border: 1px solid var(--neutral-100);
  border-radius: 16px;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
}
.ai-msg__loading .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #a5b4fc;
  animation: dot-bounce 1.4s infinite ease-in-out both;
}
.ai-msg__loading .dot:nth-child(1) { animation-delay: -0.32s; }
.ai-msg__loading .dot:nth-child(2) { animation-delay: -0.16s; }
@keyframes dot-bounce {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.4; }
  40% { transform: scale(1); opacity: 1; }
}

/* 回到底部 */
.ai-chat__scroll-bottom {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid var(--neutral-200);
  background: #fff;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--neutral-500);
  transition: all 0.2s;
  z-index: 2;
}
.ai-chat__scroll-bottom:hover {
  color: #6366f1;
  border-color: #6366f1;
  box-shadow: 0 4px 16px rgba(0,0,0,0.12);
}

/* ==================== 输入区 ==================== */
.ai-chat__footer {
  padding: 12px 16px;
  border-top: 1px solid var(--neutral-100);
  background: #fff;
  border-radius: 0 0 16px 16px;
  flex-shrink: 0;
}
.ai-chat__input-row {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}
.ai-chat__input {
  flex: 1;
}
.ai-chat__input :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 10px 14px;
  font-size: 13.5px;
  line-height: 1.6;
  border-color: var(--neutral-200);
  resize: none;
  transition: all 0.25s;
}
.ai-chat__input :deep(.el-textarea__inner:focus) {
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99,102,241,0.08);
}
.ai-chat__send-btn {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  transition: all 0.25s;
}
.ai-chat__send-btn.el-button--primary:hover {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  transform: scale(1.05);
}
.ai-chat__send-btn.el-button--primary:active {
  transform: scale(0.95);
  transition: all 0.1s;
}

/* ==================== 过渡 ==================== */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* ==================== 响应式 ==================== */
@media (max-width: 480px) {
  .ai-chat {
    right: 8px;
    bottom: 8px;
    width: calc(100vw - 16px);
    max-width: 420px;
    height: 480px;
    border-radius: 16px 16px 4px 4px;
  }
  .ai-float-btn {
    right: 16px;
    bottom: 16px;
  }
}
</style>
