<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { User, Lock, View, Hide } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const passwordVisible = ref(false)

const form = reactive({
  username: '',
  password: '',
  remember: false,
})

// 从 localStorage 恢复"记住的用户名"
const saved = localStorage.getItem('remembered_username')
if (saved) {
  form.username = saved
  form.remember = true
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度应在 3-50 之间', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' },
  ],
}

async function handleSubmit() {
  console.log('进行登录验证')
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    console.log('提交登录表单')
    if (form.remember) {
      localStorage.setItem('remembered_username', form.username)
    } else {
      localStorage.removeItem('remembered_username')
    }
    await authStore.login({ username: form.username, password: form.password })
    router.push('/')
  } catch (e) {
    console.error('[login] 登录失败:', e)
    const httpMsg = e?.response?.data?.message
    if (httpMsg) {
      ElMessage.error(httpMsg)
    } else if (!e.response) {
      ElMessage.error('无法连接服务器，请确认后端是否已启动')
    } else {
      ElMessage.error(e.message || '登录失败')
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      hide-required-asterisk
      class="login-form"
      @submit.prevent="handleSubmit"
    >
      <!-- 用户名 -->
      <el-form-item prop="username">
        <template #label>
          <span class="field-label">用户名</span>
        </template>
        <el-input
          v-model="form.username"
          placeholder="请输入用户名"
          :prefix-icon="User"
          clearable
          class="glass-input"
        />
      </el-form-item>

      <!-- 密码 -->
      <el-form-item prop="password">
        <template #label>
          <span class="field-label">密码</span>
        </template>
        <el-input
          v-model="form.password"
          :type="passwordVisible ? 'text' : 'password'"
          placeholder="请输入密码"
          :prefix-icon="Lock"
          class="glass-input"
        >
          <template #suffix>
            <button
              type="button"
              class="toggle-password"
              :aria-label="passwordVisible ? '隐藏密码' : '显示密码'"
              @click="passwordVisible = !passwordVisible"
            >
              <el-icon :size="18">
                <View v-if="!passwordVisible" />
                <Hide v-else />
              </el-icon>
            </button>
          </template>
        </el-input>
      </el-form-item>

      <!-- 记住我 + 忘记密码 -->
      <div class="form-row">
        <el-checkbox v-model="form.remember" size="small" class="remember-check">
          记住用户名
        </el-checkbox>
        <a class="forgot-link" href="javascript:void(0)">忘记密码？</a>
      </div>

      <!-- 登录按钮 -->
      <button
        type="submit"
        class="submit-btn"
        :disabled="loading"
      >
        <span v-if="loading" class="submit-btn__spinner"></span>
        <span>{{ loading ? '验证中...' : '登 录' }}</span>
      </button>


    </el-form>

    <!-- 跳转注册 -->
    <p class="form-footer">
      <span>还没有账号？</span>
      <router-link to="/auth?mode=register">立即注册 →</router-link>
    </p>
</template>

<style scoped>
/* ---- 表单整体 ---- */
.login-form {
  width: 100%;
}

/* ---- 字段标签 ---- */
.field-label {
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.65);
  letter-spacing: 0.02em;
}

/* ---- 玻璃拟态输入框 ---- */
.glass-input {
  --input-bg: rgba(255, 255, 255, 0.06);
  --input-border: rgba(255, 255, 255, 0.1);
  --input-focus-border: rgba(96, 165, 250, 0.5);
  --input-focus-glow: rgba(59, 130, 246, 0.15);
}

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

/* ---- 密码切换按钮 ---- */
.toggle-password {
  display: grid;
  place-items: center;
  background: none;
  border: none;
  padding: 4px;
  color: rgba(255, 255, 255, 0.35);
  cursor: pointer;
  border-radius: var(--radius-xs);
  transition: color var(--duration-fast) var(--ease-out);
}

.toggle-password:hover {
  color: rgba(255, 255, 255, 0.7);
}

/* ---- 记住我 & 忘记密码 ---- */
.form-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.remember-check {
  --el-checkbox-text-color: rgba(255, 255, 255, 0.6);
  --el-checkbox-checked-text-color: rgba(255, 255, 255, 0.8);
}

.forgot-link {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
  text-decoration: none;
  transition: color var(--duration-fast) var(--ease-out);
}

.forgot-link:hover {
  color: var(--brand-400);
}

/* ---- 渐变发光提交按钮 ---- */
.submit-btn {
  position: relative;
  width: 100%;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
  color: #fff;
  background: linear-gradient(135deg, var(--brand-600) 0%, var(--brand-500) 50%, #6366f1 100%);
  background-size: 200% 200%;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition:
    transform var(--duration-fast) var(--ease-out),
    box-shadow var(--duration-fast) var(--ease-out);
  animation: gradient-shift 4s ease infinite;
  box-shadow:
    0 4px 20px rgba(59, 130, 246, 0.35),
    0 0 0 0 rgba(59, 130, 246, 0.3);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow:
    0 8px 30px rgba(59, 130, 246, 0.45),
    0 0 0 4px rgba(59, 130, 246, 0.1);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0) scale(0.98);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

@keyframes gradient-shift {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

/* 按钮 loading 旋转器 */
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

/* ---- 分隔线 ---- */
.divider {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 24px 0;
}

.divider__line {
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.divider__text {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.3);
  user-select: none;
}

/* ---- 社交登录 ---- */
.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.social-btn {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: var(--radius-md);
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition:
    background var(--duration-fast) var(--ease-out),
    border-color var(--duration-fast) var(--ease-out),
    transform var(--duration-fast) var(--ease-out),
    color var(--duration-fast) var(--ease-out);
}

.social-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
  transform: translateY(-2px);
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

/* ---- Element Plus 表单覆盖 ---- */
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
