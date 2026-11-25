/**
 * Axios 请求工具封装
 * 统一处理请求拦截、响应拦截、错误处理
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 创建 axios 实例
const request = axios.create({
  // 基础路径为空，由 vite 代理处理 /api 前缀
  baseURL: '',
  // 请求超时时间：15秒
  timeout: 15000,
  // 携带 cookie（用于 session 认证）
  withCredentials: true
})

/**
 * 请求拦截器
 * 可在此处添加 token 等请求头
 */
request.interceptors.request.use(
  (config) => {
    // 当前使用 session 认证，无需额外处理
    return config
  },
  (error) => {
    console.error('请求发送失败:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理后端返回的数据格式和错误码
 */
request.interceptors.response.use(
  (response) => {
    const res = response.data
    const url = response.config?.url || ''
    const isAuthInfoRequest = url.includes('/api/auth/info')

    // 检查业务状态码
    if (res.code === 401) {
      if (isAuthInfoRequest) {
        // 未登录时探测登录态允许返回 401，不触发重定向
        return Promise.reject(new Error('UNAUTHORIZED_AUTH_INFO'))
      }
      // 未登录或登录过期，跳转到登录页
      ElMessage.error('请先登录')
      router.push('/login')
      return Promise.reject(new Error('未登录'))
    }

    if (res.code !== 200) {
      // 业务错误，显示错误消息
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }

    // 请求成功，返回完整响应数据
    return res
  },
  (error) => {
    // HTTP 错误处理
    console.error('请求异常:', error)
    const url = error.config?.url || ''
    const isAuthInfoRequest = url.includes('/api/auth/info')

    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        if (isAuthInfoRequest) {
          // 未登录时探测登录态允许返回 401，不触发重定向
          return Promise.reject(error)
        }
        ElMessage.error('请先登录')
        router.push('/login')
      } else if (status === 403) {
        ElMessage.error('没有访问权限')
      } else if (status === 404) {
        ElMessage.error('请求的资源不存在')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误')
      } else {
        ElMessage.error('网络异常，请稍后重试')
      }
    } else {
      ElMessage.error('网络连接失败，请检查网络')
    }

    return Promise.reject(error)
  }
)

export default request
