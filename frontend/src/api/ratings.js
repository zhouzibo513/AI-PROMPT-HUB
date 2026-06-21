import api from '@/utils/api'

// 给 Prompt 评分
export function ratePromptApi(promptId, data) {
  return api.post(`/ratings/${promptId}`, data)
}

// 查询 Prompt 的所有评分
export function listRatingsApi(promptId) {
  return api.get(`/ratings/prompt/${promptId}`)
}

// 查询我的评分
export function myRatingsApi() {
  return api.get('/ratings/my')
}

// 检查是否已评分
export function checkRatingApi(promptId) {
  return api.get(`/ratings/check/${promptId}`)
}
