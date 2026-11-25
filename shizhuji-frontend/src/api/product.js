/**
 * 商品相关 API
 * 包含商品列表、详情、增删改查等接口
 */
import request from '../utils/request'

/**
 * 获取商品列表（支持分页和搜索）
 * @param {Object} params - 查询参数 { page, size, keyword, categoryId, sort }
 */
export function getProductList(params) {
  return request.get('/api/product/list', { params })
}

/**
 * 获取商品详情
 * @param {number} id - 商品 ID
 */
export function getProductDetail(id) {
  return request.get(`/api/product/detail/${id}`)
}

/**
 * 新增商品（管理员）
 * @param {Object} data - 商品信息
 */
export function addProduct(data) {
  return request.post('/api/product/add', data)
}

/**
 * 更新商品信息（管理员）
 * @param {Object} data - 商品信息（需包含 id）
 */
export function updateProduct(data) {
  return request.put('/api/product/update', data)
}

/**
 * 删除商品（管理员）
 * @param {number} id - 商品 ID
 */
export function deleteProduct(id) {
  return request.delete(`/api/product/delete/${id}`)
}
