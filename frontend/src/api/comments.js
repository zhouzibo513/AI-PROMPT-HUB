import api from '@/utils/api'

// 发布评论
export function addCommentApi(promptId, data) {
  return api.post(`/comments/${promptId}`, data)
}

// 删除评论
export function deleteCommentApi(commentId) {
  return api.delete(`/comments/${commentId}`)
}

// 查询某 Prompt 的评论列表
export function listCommentsApi(promptId, params) {
  return api.get(`/comments/prompt/${promptId}`, { params })
}

// 查询我的评论
export function myCommentsApi(params) {
  return api.get('/comments/my', { params })
}
