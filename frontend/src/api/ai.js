import api from '@/utils/api'

// AI 自由对话（不缓存，超时 2 分钟，适配慢模型）
export function chatApi({ message, systemPrompt, provider }) {
  return api.post('/ai/chat', { message, systemPrompt, provider }, { timeout: 120000 })
}

// AI 优化 Prompt 内容（代理模式：带缓存）
export function enhanceApi({ content, provider }) {
  return api.post('/ai/enhance', { content, provider }, { timeout: 60000 })
}

// AI 生成 Prompt 优化建议
export function suggestApi({ content, provider }) {
  return api.post('/ai/suggest', { content, provider }, { timeout: 60000 })
}

// 获取可用 AI 服务商列表（含配置状态、模型信息）
export function getProvidersApi() {
  return api.get('/ai/providers')
}

// 获取当前激活的 AI 服务商
export function getCurrentProviderApi() {
  return api.get('/ai/providers/current')
}

// 切换 AI 服务商
export function switchProviderApi(name) {
  return api.put('/ai/providers/switch', null, { params: { name } })
}
