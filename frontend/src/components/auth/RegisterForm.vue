<script setup>
import { reactive, ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { User, Lock, Message, UserFilled, Check, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

// ---- 步骤管理 ----
const step = ref(1)
const totalSteps = 2
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  nickname: '',
})

// ---- 密码强度 ----
const passwordStrength = computed(() => {
  const pwd = form.password
  if (!pwd) return { level: 0, label: '', color: '', width: '0%' }

  let score = 0
  if (pwd.length >= 6) score++
  if (pwd.length >= 10) score++
  if (/[A-Z]/.test(pwd)) score++
  if (/[0-9]/.test(pwd)) score++
  if (/[^A-Za-z0-9]/.test(pwd)) score++

  const levels = [
    { level: 1, label: '弱', color: '#ef4444', width: '25%' },
    { level: 2, label: '较弱', color: '#f97316', width: '50%' },
    { level: 3, label: '中等', color: '#f59e0b', width: '65%' },
    { level: 4, label: '强', color: '#84cc16', width: '82%' },
    { level: 5, label: '很强', color: '#10b981', width: '100%' },
  ]

  return levels[Math.min(score, 5) - 1] || { level: 0, label: '', color: '', width: '0%' }
})

// 当切换到第二步时清除校验状态
watch(step, () => {
  formRef.value?.clearValidate()
})

// ---- 校验规则 ----
const step1Rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度应在 3-50 之间', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度应在 6-100 之间', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (!value) callback(new Error('请再次输入密码'))
        else if (value !== form.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur',
    },
  ],
}

const step2Rules = {
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  nickname: [{ max: 100, message: '昵称不能超过 100 个字符', trigger: 'blur' }],
}

const currentRules = computed(() => (step.value === 1 ? step1Rules : step2Rules))

// ---- 步骤操作 ----
async function nextStep() {
  // 只校验当前步骤的字段
  const fields = step.value === 1 ? ['username', 'password', 'confirmPassword'] : ['email', 'nickname']
  const valid = await formRef.value
    .validateField(fields)
    .then(() => true)
    .catch(() => false)
  if (!valid) return
  step.value++
}

function prevStep() {
  step.value--
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.register({
      username: form.username,
      password: form.password,
      email: form.email || undefined,
      nickname: form.nickname || undefined,
    })
    router.push('/')
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

// ---- 步骤定义 ----
const steps = [
  { title: '账号信息', desc: '设置登录凭据' },
  { title: '个人资料', desc: '完善个人信息' },
]
</script>

<template>
  <div class="register-form">
    <!-- 步骤进度条 -->
    <div class="step-progress" role="progressbar" :aria-valuenow="step" :aria-valuemax="totalSteps">
      <div class="step-progress__track">
        <div
          class="step-progress__fill"
          :style="{ width: `${((step - 1) / (totalSteps - 1)) * 100}%` }"
        ></div>
      </div>
      <div class="step-progress__labels">
        <button
          v-for="(s, idx) in steps"
          :key="idx"
          type="button"
          class="step-dot"
          :class="{
            'step-dot--active': idx + 1 <= step,
            'step-dot--current': idx + 1 === step,
          }"
          :disabled="idx + 1 > step"
          :aria-label="`步骤 ${idx + 1}: ${s.title}`"
          @click="idx + 1 < step ? (step = idx + 1) : undefined"
        >
          <span class="step-dot__mark">
            <el-icon v-if="idx + 1 < step" :size="12"><Check /></el-icon>
            <span v-else>{{ idx + 1 }}</span>
          </span>
          <span class="step-dot__text">
            <strong>{{ s.title }}</strong>
            <small>{{ s.desc }}</small>
          </span>
        </button>
      </div>
    </div>

    <!-- 表单 -->
    <el-form
      ref="formRef"
      :model="form"
      :rules="currentRules"
      label-position="top"
      size="large"
      hide-required-asterisk
      @submit.prevent="handleSubmit"
    >
      <!-- ============ Step 1: 账号信息 ============ -->
      <Transition name="step" mode="out-in">
        <div v-if="step === 1" key="step1" class="step-panel">
          <!-- 用户名 -->
          <el-form-item prop="username">
            <template #label><span class="field-label">用户名</span></template>
            <el-input
              v-model="form.username"
              placeholder="3-50 位字母、数字或下划线"
              :prefix-icon="User"
              clearable
              class="glass-input"
            />
          </el-form-item>

          <!-- 密码 -->
          <el-form-item prop="password">
            <template #label><span class="field-label">密码</span></template>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="至少 6 位，建议混合大小写和符号"
              :prefix-icon="Lock"
              show-password
              class="glass-input"
            />
            <!-- 密码强度指示器 -->
            <div v-if="form.password" class="strength-bar">
              <div class="strength-bar__track">
                <div
                  class="strength-bar__fill"
                  :style="{ width: passwordStrength.width, background: passwordStrength.color }"
                ></div>
              </div>
              <span class="strength-bar__label" :style="{ color: passwordStrength.color }">
                {{ passwordStrength.label }}
              </span>
            </div>
          </el-form-item>

          <!-- 确认密码 -->
          <el-form-item prop="confirmPassword">
            <template #label><span class="field-label">确认密码</span></template>
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
              class="glass-input"
            />
          </el-form-item>
        </div>

        <!-- ============ Step 2: 个人资料 ============ -->
        <div v-else key="step2" class="step-panel">
          <!-- 邮箱 -->
          <el-form-item prop="email">
            <template #label
              ><span class="field-label">邮箱 <span class="field-label__optional">选填</span></span></template
            >
            <el-input
              v-model="form.email"
              placeholder="example@mail.com"
              :prefix-icon="Message"
              clearable
              class="glass-input"
            />
          </el-form-item>

          <!-- 昵称 -->
          <el-form-item prop="nickname">
            <template #label
              ><span class="field-label">昵称 <span class="field-label__optional">选填</span></span></template
            >
            <el-input
              v-model="form.nickname"
              placeholder="给自己取个名字"
              :prefix-icon="UserFilled"
              clearable
              class="glass-input"
            />
          </el-form-item>
        </div>
      </Transition>

      <!-- 操作按钮 -->
      <div class="form-actions">
        <button
          v-if="step > 1"
          type="button"
          class="action-btn action-btn--secondary"
          @click="prevStep"
        >
          <el-icon :size="16"><ArrowLeft /></el-icon>
          上一步
        </button>

        <button
          v-if="step < totalSteps"
          type="button"
          class="action-btn action-btn--primary"
          @click="nextStep"
        >
          下一步
          <el-icon :size="16"><ArrowRight /></el-icon>
        </button>

        <button
          v-else
          type="submit"
          class="submit-btn"
          :disabled="loading"
        >
          <span v-if="loading" class="submit-btn__spinner"></span>
          <span>{{ loading ? '创建中...' : '创建账号' }}</span>
        </button>
      </div>
    </el-form>

    <!-- 跳转登录 -->
    <p class="form-footer">
      <span>已有账号？</span>
      <router-link to="/auth?mode=login">立即登录 →</router-link>
    </p>
  </div>
</template>

<style scoped>
/* ---- 容器 ---- */
.register-form {
  width: 100%;
}

/* ---- 步骤进度条 ---- */
.step-progress {
  margin-bottom: 32px;
}

.step-progress__track {
  height: 3px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 2px;
  margin-bottom: 20px;
  overflow: hidden;
}

.step-progress__fill {
  height: 100%;
  background: linear-gradient(90deg, var(--brand-500), var(--brand-400));
  border-radius: 2px;
  transition: width 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

.step-progress__labels {
  display: flex;
  gap: 12px;
}

.step-dot {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: var(--radius-md);
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.03);
  color: rgba(255, 255, 255, 0.35);
  cursor: default;
  transition: all 0.3s var(--ease-out);
}

.step-dot:not(:disabled):hover {
  background: rgba(255, 255, 255, 0.06);
}

.step-dot--active {
  border-color: rgba(96, 165, 250, 0.4);
  background: rgba(59, 130, 246, 0.12);
  color: var(--brand-300);
}

.step-dot--current {
  border-color: rgba(96, 165, 250, 0.5);
  background: rgba(59, 130, 246, 0.18);
  color: var(--brand-200);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.step-dot__mark {
  width: 28px;
  height: 28px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  font-size: 13px;
  font-weight: 700;
  flex-shrink: 0;
  transition: background 0.3s var(--ease-out);
}

.step-dot--active .step-dot__mark {
  background: rgba(59, 130, 246, 0.3);
}

.step-dot--current .step-dot__mark {
  background: var(--brand-500);
  color: #fff;
}

.step-dot__text {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.step-dot__text strong {
  font-size: 13px;
}

.step-dot__text small {
  font-size: 11px;
  opacity: 0.6;
}

/* ---- 步骤面板动画 ---- */
.step-panel {
  min-height: 200px;
}

.step-enter-active,
.step-leave-active {
  transition:
    opacity 0.25s ease,
    transform 0.25s ease;
}

.step-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.step-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* ---- 字段标签 ---- */
.field-label {
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.65);
  letter-spacing: 0.02em;
}

.field-label__optional {
  font-weight: 400;
  color: rgba(255, 255, 255, 0.3);
  font-size: 12px;
  margin-left: 4px;
}

/* ---- 玻璃拟态输入框 ---- */
:deep(.glass-input .el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: none !important;
  border-radius: var(--radius-md) !important;
  transition:
    border-color var(--duration-normal) var(--ease-out),
    box-shadow var(--duration-normal) var(--ease-out) !important;
}

:deep(.glass-input .el-input__wrapper:hover) {
  border-color: rgba(255, 255, 255, 0.2) !important;
}

:deep(.glass-input .el-input__wrapper.is-focus) {
  border-color: rgba(96, 165, 250, 0.5) !important;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15) !important;
}

:deep(.glass-input input) {
  color: #fff !important;
}

:deep(.glass-input input::placeholder) {
  color: rgba(255, 255, 255, 0.3) !important;
}

:deep(.glass-input .el-input__prefix .el-icon) {
  color: rgba(255, 255, 255, 0.35);
}

:deep(.glass-input .el-input__clear) {
  color: rgba(255, 255, 255, 0.35);
}

/* ---- 密码强度指示器 ---- */
.strength-bar {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.strength-bar__track {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 2px;
  overflow: hidden;
}

.strength-bar__fill {
  height: 100%;
  border-radius: 2px;
  transition: width 0.4s var(--ease-out), background 0.4s var(--ease-out);
}

.strength-bar__label {
  font-size: 12px;
  font-weight: 600;
  min-width: 32px;
  text-align: right;
  transition: color 0.4s var(--ease-out);
}

/* ---- 操作按钮 ---- */
.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 28px;
}

.action-btn {
  flex: 1;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  border-radius: var(--radius-md);
  border: none;
  cursor: pointer;
  transition:
    transform var(--duration-fast) var(--ease-out),
    box-shadow var(--duration-fast) var(--ease-out),
    background var(--duration-fast) var(--ease-out);
}

.action-btn--primary {
  background: var(--brand-600);
  color: #fff;
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.3);
}

.action-btn--primary:hover {
  background: var(--brand-500);
  box-shadow: 0 6px 24px rgba(37, 99, 235, 0.4);
  transform: translateY(-1px);
}

.action-btn--secondary {
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.action-btn--secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* 最终提交按钮 */
.submit-btn {
  flex: 1;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
  color: #fff;
  background: linear-gradient(135deg, #10b981 0%, #059669 50%, #047857 100%);
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(16, 185, 129, 0.35);
  transition:
    transform var(--duration-fast) var(--ease-out),
    box-shadow var(--duration-fast) var(--ease-out);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow:
    0 8px 30px rgba(16, 185, 129, 0.45),
    0 0 0 4px rgba(16, 185, 129, 0.1);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.submit-btn__spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ---- 底部跳转 ---- */
.form-footer {
  margin: 0;
  text-align: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.4);
  padding-top: 20px;
}

.form-footer a {
  color: var(--brand-400);
  text-decoration: none;
  font-weight: 600;
  margin-left: 4px;
  transition: color var(--duration-fast) var(--ease-out);
}

.form-footer a:hover {
  color: var(--brand-300);
}

/* ---- Element Plus 覆盖 ---- */
:deep(.el-form-item__label) {
  margin-bottom: 6px !important;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item.is-error .el-input__wrapper) {
  border-color: rgba(239, 68, 68, 0.5) !important;
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.1) !important;
}
</style>
