import api from '@/utils/api'

// 收藏 Prompt
export function addFavoriteApi(promptId) {
  return api.post(`/favorites/${promptId}`)
}

// 取消收藏
export function removeFavoriteApi(promptId) {
  return api.delete(`/favorites/${promptId}`)
}

// 查询我的收藏列表
export function myFavoritesApi(params) {
  return api.get('/favorites/my', { params })
}

// 检查是否已收藏
export function checkFavoriteApi(promptId) {
  return api.get(`/favorites/check/${promptId}`)
}
