/**
 * 认证相关 API
 * 包含登录、注册、用户信息等接口
 */
import request from '../utils/request'

/**
 * 用户登录
 * @param {Object} data - 登录参数 { username, password }
 */
export function login(data) {
  return request.post('/api/auth/login', data)
}

/**
 * 用户注册
 * @param {Object} data - 注册参数 { username, password, nickname, phone, email }
 */
export function register(data) {
  return request.post('/api/auth/register', data)
}

/**
 * 获取当前登录用户信息
 */
export function getUserInfo() {
  return request.get('/api/auth/info')
}

/**
 * 用户退出登录
 */
export function logout() {
  return request.post('/api/auth/logout')
}

/**
 * 更新用户个人信息
 * @param {Object} data - 用户信息 { nickname, phone, email, avatar }
 */
export function updateUserInfo(data) {
  return request.put('/api/auth/update', data)
}

/**
 * 修改密码
 * @param {Object} data - 密码参数 { oldPassword, newPassword }
 */
export function changePassword(data) {
  return request.put('/api/auth/password', data)
}
