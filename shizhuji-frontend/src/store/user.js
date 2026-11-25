/**
 * 用户状态管理
 * 使用 Pinia 管理用户信息和登录状态
 */
import { defineStore } from 'pinia'
import { getUserInfo } from '../api/auth'

export const useUserStore = defineStore('user', {
  /**
   * 状态定义
   */
  state: () => ({
    // 用户信息对象，包含 id、username、role 等
    userInfo: null,
    // 是否已登录
    isLoggedIn: false,
    // 是否已尝试从服务端恢复登录态
    hasTriedFetch: false
  }),

  /**
   * 计算属性
   */
  getters: {
    // 获取用户角色
    userRole: (state) => state.userInfo?.role || '',
    // 获取用户名
    userName: (state) => state.userInfo?.username || '',
    // 是否为管理员
    isAdmin: (state) => state.userInfo?.role === 'ADMIN'
  },

  /**
   * 操作方法
   */
  actions: {
    /**
     * 设置用户信息
     * @param {Object} user - 用户信息对象
     */
    setUser(user) {
      this.userInfo = user
      this.isLoggedIn = true
    },

    /**
     * 清除用户信息（退出登录）
     */
    clearUser() {
      this.userInfo = null
      this.isLoggedIn = false
      this.hasTriedFetch = true
    },

    /**
     * 从服务器获取用户信息
     * 用于页面刷新后恢复登录状态
     */
    async fetchUserInfo() {
      if (this.hasTriedFetch) return

      try {
        const res = await getUserInfo()
        if (res.code === 200 && res.data) {
          this.userInfo = res.data
          this.isLoggedIn = true
        }
      } catch (error) {
        // 获取失败，清除登录状态
        this.userInfo = null
        this.isLoggedIn = false
      } finally {
        // 无论成功或失败，都避免在单次会话中重复请求
        this.hasTriedFetch = true
      }
    }
  }
})
