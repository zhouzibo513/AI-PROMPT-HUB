import axios from 'axios'
import { ElMessage } from 'element-plus'

// 开发环境通过 Vite proxy 转发，生产环境直接配置后端地址
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

// 请求拦截器 —— 自动附加 JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = token.startsWith('Bearer ') ? token : `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

// 响应拦截器 —— 自动解包 Result<T>，返回内层 data + 统一错误提示
api.interceptors.response.use(
  (response) => {
    const res = response.data
    // 后端统一返回 { code, message, data }，自动解包取内层 data
    if (res != null && res.code !== undefined) {
      if (res.code === 200) return res.data
      // 业务错误码（非 HTTP 错误）
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // 兼容非 Result 格式的响应（如文件流）
    return res
  },
  (error) => {
    const status = error.response?.status
    // 优先用后端返回的 message，其次用状态码默认提示
    const serverMsg = error.response?.data?.message
    const fallbackMsg = error.message || '请求失败'

    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.error(serverMsg || '登录已过期，请重新登录')
      if (!window.location.pathname.startsWith('/auth')) {
        window.location.href = '/auth?mode=login'
      }
      return Promise.reject(error)
    }

    if (status === 403) {
      ElMessage.error(serverMsg || '没有权限执行此操作')
      return Promise.reject(error)
    }

    if (status === 400) {
      ElMessage.error(serverMsg || '请求参数错误')
      return Promise.reject(error)
    }

    if (!status) {
      ElMessage.error('无法连接服务器，请确认后端已启动')
      return Promise.reject(error)
    }

    ElMessage.error(serverMsg || fallbackMsg)
    return Promise.reject(error)
  },
)

export default api
