/**
 * 商品评价相关 API
 * 包含评价的查询、添加和管理接口
 */
import request from '../utils/request'

/**
 * 获取商品的评价列表
 * @param {number} productId - 商品 ID
 * @param {Object} params - 查询参数 { page, size }
 */
export function getReviewList(productId, params) {
  return request.get(`/api/review/list/${productId}`, { params })
}

/**
 * 添加商品评价
 * @param {Object} data - 评价信息 { productId, orderId, rating, content, images }
 */
export function addReview(data) {
  return request.post('/api/review/add', data)
}

/**
 * 查询订单是否已评价（当前用户）
 * @param {number} orderId - 订单 ID
 */
export function getOrderReviewStatus(orderId) {
  return request.get(`/api/review/order/${orderId}/status`)
}

/**
 * 获取所有评价列表（管理员）
 * @param {Object} params - 查询参数 { page, size, keyword }
 */
export function getAdminReviewList(params) {
  return request.get('/api/review/admin/list', { params })
}

/**
 * 删除评价（管理员）
 * @param {number} id - 评价 ID
 */
export function deleteReview(id) {
  return request.delete(`/api/review/admin/delete/${id}`)
}
