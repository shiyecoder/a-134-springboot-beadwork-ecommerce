/**
 * 用户管理相关 API
 * 包含用户列表查询、状态更新等管理接口
 */
import request from '@/utils/request'

/**
 * 获取用户列表（管理员）
 * @param {Object} params - 查询参数 { pageNum, pageSize, keyword, status }
 */
export function getUserList(params) {
  return request.get('/api/user/list', { params })
}

/**
 * 更新用户状态（管理员）
 * @param {Object} data - { id, status }
 */
export function updateUserStatus(data) {
  return request.put('/api/user/status', data)
}
