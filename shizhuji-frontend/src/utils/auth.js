/**
 * 认证辅助工具
 * 提供用户角色、登录状态等快捷判断方法
 */
import { useUserStore } from '../store/user'

/**
 * 获取当前用户角色
 * @returns {string|null} 用户角色，如 'ADMIN'、'USER'，未登录返回 null
 */
export function getUserRole() {
  const userStore = useUserStore()
  return userStore.userInfo?.role || null
}

/**
 * 获取当前用户 ID
 * @returns {number|null} 用户 ID，未登录返回 null
 */
export function getUserId() {
  const userStore = useUserStore()
  return userStore.userInfo?.id || null
}

/**
 * 检查用户是否已登录
 * @returns {boolean} 是否已登录
 */
export function isLoggedIn() {
  const userStore = useUserStore()
  return userStore.isLoggedIn
}
