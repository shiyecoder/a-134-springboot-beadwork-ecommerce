/**
 * 轮播图/广告横幅相关 API
 * 包含轮播图的增删改查接口
 */
import request from '../utils/request'

/**
 * 获取轮播图列表
 * @param {Object} params - 查询参数 { page, size }
 */
export function getBannerList(params) {
  return request.get('/api/banner/list', { params })
}

/**
 * 新增轮播图（管理员）
 * @param {Object} data - 轮播图信息 { title, imageUrl, linkUrl, sort, status }
 */
export function addBanner(data) {
  return request.post('/api/banner/add', data)
}

/**
 * 更新轮播图（管理员）
 * @param {Object} data - 轮播图信息（需包含 id）
 */
export function updateBanner(data) {
  return request.put('/api/banner/update', data)
}

/**
 * 删除轮播图（管理员）
 * @param {number} id - 轮播图 ID
 */
export function deleteBanner(id) {
  return request.delete(`/api/banner/${id}`)
}
