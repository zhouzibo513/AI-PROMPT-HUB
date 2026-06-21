import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, registerApi } from '@/api/auth'
import { ElMessage } from 'element-plus'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => user.value?.username || '')
  const userId = computed(() => user.value?.userId || null)
  const userRole = computed(() => user.value?.role || 'ROLE_USER')
  const isAdmin = computed(() => userRole.value === 'ROLE_ADMIN')

  function persist(authData) {
    const t = authData.token || ''
    const u = {
      userId: authData.userId,
      username: authData.username,
      role: authData.role || 'ROLE_USER',
      nickname: authData.nickname || '',
      email: authData.email || '',
      avatar: authData.avatar || '',
      bio: authData.bio || '',
    }
    token.value = t
    user.value = u
    localStorage.setItem('token', t)
    localStorage.setItem('user', JSON.stringify(u))
  }

  function updateUser(data) {
    const u = { ...user.value, ...data }
    user.value = u
    localStorage.setItem('user', JSON.stringify(u))
  }

  function clear() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  // 后端 AuthController 直接返回 AuthResponse，格式为 { token, userId, username, role }
  // axios 拦截器已解包 Result<T>，这里拿到的是纯数据
  async function login(credentials) {
    const res = await loginApi(credentials)
    if (res && res.token) {
      persist(res)
      ElMessage.success(`欢迎回来，${res.username}！`)
      return res
    }
    throw new Error('登录失败：响应格式异常')
  }
  
  async function register(form) {
    const res = await registerApi(form)
    if (res && res.token) {
      persist(res)
      ElMessage.success('注册成功，已自动登录！')
      return res
    }
    throw new Error('注册失败')
  }

  function logout() {
    clear()
    ElMessage.info('已退出登录')
  }

  return { token, user, isLoggedIn, username, userId, userRole, isAdmin, login, register, logout, updateUser }
})
