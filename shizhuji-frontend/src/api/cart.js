/**
 * 购物车相关 API
 * 包含购物车的增删改查及全选操作接口
 */
import request from '../utils/request'

/**
 * 获取当前用户的购物车列表
 */
export function getCartList() {
  return request.get('/api/cart/list')
}

/**
 * 添加商品到购物车
 * @param {Object} data - 购物车项 { productId, quantity }
 */
export function addToCart(data) {
  return request.post('/api/cart/add', data)
}

/**
 * 更新购物车项（修改数量、选中状态等）
 * @param {Object} data - 购物车项信息（需包含 id）
 */
export function updateCart(data) {
  return request.put('/api/cart/update', data)
}

/**
 * 删除购物车项
 * @param {number} id - 购物车项 ID
 */
export function deleteCart(id) {
  return request.delete(`/api/cart/${id}`)
}

/**
 * 全选购物车
 */
export function selectAll() {
  return request.put('/api/cart/selectAll')
}

/**
 * 取消全选购物车
 */
export function unselectAll() {
  return request.put('/api/cart/unselectAll')
}
