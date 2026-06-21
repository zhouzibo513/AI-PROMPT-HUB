import api from '@/utils/api'

/**
 * 用户登录
 * @param {{ username: string, password: string }} credentials
 * @returns {Promise<{ code: number, message: string, data: { token: string, userId: number, username: string } }>}
 */
export function loginApi(credentials) {
  return api.post('/auth/login', credentials)
}

/**
 * 用户注册
 * @param {{ username: string, password: string, email?: string, nickname?: string }} form
 * @returns {Promise<{ code: number, message: string, data: { token: string, userId: number, username: string } }>}
 */
export function registerApi(form) {
  return api.post('/auth/register', form)
}

/**
 * 修改密码
 * @param {{ oldPassword: string, newPassword: string }} params
 * @returns {Promise}
 */
export function changePasswordApi(params) {
  return api.post('/auth/change-password', null, { params })
}

// 修改个人信息（昵称、邮箱、头像、简介）
export function updateProfileApi(data) {
  return api.put('/auth/profile', data)
}
