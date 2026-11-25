/**
 * 商品收藏相关 API
 * 包含收藏的增删查及状态检查接口
 */
import request from '../utils/request'

/**
 * 获取当前用户的收藏列表
 * @param {Object} params - 查询参数 { page, size }
 */
export function getFavoriteList(params) {
  return request.get('/api/favorite/list', { params })
}

/**
 * 添加商品到收藏
 * @param {Object} data - 收藏信息 { productId }
 */
export function addFavorite(data) {
  return request.post('/api/favorite/add', data)
}

/**
 * 取消收藏
 * @param {number} id - 收藏记录 ID
 */
export function deleteFavorite(id) {
  return request.delete(`/api/favorite/${id}`)
}

/**
 * 检查商品是否已收藏
 * @param {number} productId - 商品 ID
 */
export function checkFavorite(productId) {
  return request.get(`/api/favorite/check/${productId}`)
}
