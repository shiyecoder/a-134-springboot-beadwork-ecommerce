/**
 * 订单相关 API
 * 包含用户端和管理端的订单操作接口
 */
import request from '../utils/request'

/**
 * 获取当前用户的订单列表
 * @param {Object} params - 查询参数 { page, size, status }
 */
export function getOrderList(params) {
  return request.get('/api/order/list', { params })
}

/**
 * 获取订单详情
 * @param {number} id - 订单 ID
 */
export function getOrderDetail(id) {
  return request.get(`/api/order/detail/${id}`)
}

/**
 * 创建订单
 * @param {Object} data - 订单信息 { addressId, cartItemIds, remark }
 */
export function createOrder(data) {
  return request.post('/api/order/create', data)
}

/**
 * 支付订单
 * @param {number} id - 订单 ID
 */
export function payOrder(id) {
  return request.put(`/api/order/pay/${id}`)
}

/**
 * 取消订单
 * @param {number} id - 订单 ID
 */
export function cancelOrder(id) {
  return request.put(`/api/order/cancel/${id}`)
}

/**
 * 确认收货
 * @param {number} id - 订单 ID
 */
export function receiveOrder(id) {
  return request.put(`/api/order/receive/${id}`)
}

/**
 * 获取所有订单列表（管理员）
 * @param {Object} params - 查询参数 { page, size, status, keyword }
 */
export function getAdminOrderList(params) {
  return request.get('/api/order/admin/list', { params })
}

/**
 * 获取订单详情（管理员）
 * @param {number} id - 订单 ID
 */
export function getAdminOrderDetail(id) {
  return request.get(`/api/order/admin/detail/${id}`)
}

/**
 * 订单发货（管理员）
 * @param {number} id - 订单 ID
 */
export function shipOrder(id) {
  return request.put(`/api/order/admin/ship/${id}`)
}

/**
 * 订单退款（管理员）
 * @param {number} id - 订单 ID
 */
export function refundOrder(id) {
  return request.put(`/api/order/admin/refund/${id}`)
}
