import api from '@/utils/api'

// 分页查询已发布的 Prompt 列表
export function listPromptsApi(params) {
  return api.get('/prompts', { params })
}

// 查询 Prompt 详情
export function getPromptApi(id) {
  return api.get(`/prompts/${id}`)
}

// 查询 Prompt 增强详情（装饰器模式）
export function getPromptDetailApi(id) {
  return api.get(`/prompts/${id}/detail`)
}

// 创建 Prompt
export function createPromptApi(data) {
  return api.post('/prompts', data)
}

// 编辑 Prompt
export function updatePromptApi(id, data) {
  return api.put(`/prompts/${id}`, data)
}

// 删除 Prompt
export function deletePromptApi(id) {
  return api.delete(`/prompts/${id}`)
}

// 查询我的 Prompt 列表
export function myPromptsApi(params) {
  return api.get('/prompts/my', { params })
}

// 管理员查询所有 Prompt 列表（支持状态过滤）
export function adminListPromptsApi(params) {
  return api.get('/prompts/admin', { params })
}

// ===== 状态管理 =====

// 提交审核 DRAFT → PENDING
export function submitForReviewApi(id) {
  return api.post(`/prompts/${id}/submit`)
}

// 发布 Prompt PENDING → PUBLISHED
export function publishPromptApi(id, comment) {
  return api.post(`/prompts/${id}/publish`, null, { params: { comment } })
}

// 下架 Prompt PUBLISHED → OFFLINE
export function offlinePromptApi(id, comment) {
  return api.post(`/prompts/${id}/offline`, null, { params: { comment } })
}

// 拒绝审核 PENDING → DRAFT
export function rejectPromptApi(id, comment) {
  return api.post(`/prompts/${id}/reject`, null, { params: { comment } })
}

// 退回草稿 OFFLINE → DRAFT
export function revertToDraftApi(id) {
  return api.post(`/prompts/${id}/revert`)
}
