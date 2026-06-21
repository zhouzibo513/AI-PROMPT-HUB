import api from '@/utils/api'

// ===== 分类 =====
export function listCategoriesApi() {
  return api.get('/categories')
}

export function createCategoryApi(data) {
  return api.post('/categories', data)
}

export function updateCategoryApi(id, data) {
  return api.put(`/categories/${id}`, data)
}

export function deleteCategoryApi(id) {
  return api.delete(`/categories/${id}`)
}

// ===== 标签 =====
export function listTagsApi() {
  return api.get('/tags')
}

export function searchTagsApi(keyword) {
  return api.get('/tags/search', { params: { keyword } })
}

// ===== 关注 =====
export function followAuthorApi(authorId) {
  return api.post(`/follows/${authorId}`)
}

export function unfollowAuthorApi(authorId) {
  return api.delete(`/follows/${authorId}`)
}

export function myFollowingApi() {
  return api.get('/follows/following')
}

export function myFollowersApi() {
  return api.get('/follows/followers')
}

export function checkFollowApi(authorId) {
  return api.get(`/follows/check/${authorId}`)
}

// ===== 管理后台 =====

// 用户管理
export function listUsersApi(params) {
  return api.get('/users/admin', { params })
}

export function toggleUserStatusApi(id, enabled) {
  return api.put(`/users/admin/${id}/status`, null, { params: { enabled } })
}

export function changeUserRoleApi(id, role) {
  return api.put(`/users/admin/${id}/role`, null, { params: { role } })
}

// 操作日志
export function listLogsApi(params) {
  return api.get('/logs', { params })
}

export function listUserLogsApi(userId, params) {
  return api.get(`/logs/user/${userId}`, { params })
}

export function recentLogsApi() {
  return api.get('/logs/recent')
}

// ===== 通知 =====
export function listNotificationsApi(params) {
  return api.get('/notifications', { params })
}

export function listUnreadNotificationsApi() {
  return api.get('/notifications/unread')
}

export function countUnreadNotificationsApi() {
  return api.get('/notifications/unread/count')
}

export function markNotificationReadApi(id) {
  return api.put(`/notifications/${id}/read`)
}

export function markAllNotificationsReadApi() {
  return api.put('/notifications/read-all')
}

// ===== 首页公开统计（无需登录） =====
export function getPublicStatsApi() {
  return api.get('/public/stats')
}

export function getTopPromptsApi() {
  return api.get('/public/top-prompts')
}

// ===== 管理后台 Dashboard =====
export function getAdminStatsApi() {
  return api.get('/admin/stats')
}

// ===== 管理员通知 =====
export function broadcastNotificationApi(data) {
  return api.post('/admin/notifications/broadcast', data)
}

// ===== 敏感词管理 =====
export function listSensitiveWordsApi(params) {
  return api.get('/admin/sensitive-words', { params })
}

export function sensitiveWordCategoriesApi() {
  return api.get('/admin/sensitive-words/categories')
}

export function createSensitiveWordApi(data) {
  return api.post('/admin/sensitive-words', data)
}

export function batchCreateSensitiveWordsApi(data) {
  return api.post('/admin/sensitive-words/batch', data)
}

export function updateSensitiveWordApi(id, data) {
  return api.put(`/admin/sensitive-words/${id}`, data)
}

export function deleteSensitiveWordApi(id) {
  return api.delete(`/admin/sensitive-words/${id}`)
}

export function toggleSensitiveWordApi(id) {
  return api.put(`/admin/sensitive-words/${id}/toggle`)
}

export function refreshSensitiveWordCacheApi() {
  return api.post('/admin/sensitive-words/refresh-cache')
}

// ===== 系统配置管理 =====
export function listSystemConfigsApi() {
  return api.get('/admin/system-configs')
}

export function getSystemConfigApi(configKey) {
  return api.get(`/admin/system-configs/${configKey}`)
}

export function saveSystemConfigApi(data) {
  return api.post('/admin/system-configs', data)
}

export function deleteSystemConfigApi(id) {
  return api.delete(`/admin/system-configs/${id}`)
}

export function refreshSystemConfigCacheApi() {
  return api.post('/admin/system-configs/refresh-cache')
}

// ===== AI 配置管理 =====
export function listAIConfigsApi() {
  return api.get('/admin/ai-configs')
}

export function saveAIConfigApi(data) {
  return api.post('/admin/ai-configs', data)
}

export function batchSaveAIConfigsApi(data) {
  return api.post('/admin/ai-configs/batch', data)
}

export function resetAIConfigApi(configKey) {
  return api.post(`/admin/ai-configs/reset/${configKey}`)
}
