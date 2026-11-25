/**
 * 商品分类相关 API
 * 包含分类的增删改查接口
 */
import request from '../utils/request'

/**
 * 获取分类列表
 * @param {Object} params - 查询参数 { page, size }
 */
export function getCategoryList(params) {
  return request.get('/api/category/list', { params })
}

/**
 * 新增分类（管理员）
 * @param {Object} data - 分类信息 { name, description, sort }
 */
export function addCategory(data) {
  return request.post('/api/category/add', data)
}

/**
 * 更新分类信息（管理员）
 * @param {Object} data - 分类信息（需包含 id）
 */
export function updateCategory(data) {
  return request.put('/api/category/update', data)
}

/**
 * 删除分类（管理员）
 * @param {number} id - 分类 ID
 */
export function deleteCategory(id) {
  return request.delete(`/api/category/${id}`)
}
