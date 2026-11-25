/**
 * 收货地址相关 API
 * 包含地址的增删改查及设置默认地址接口
 */
import request from '../utils/request'

/**
 * 获取当前用户的收货地址列表
 */
export function getAddressList() {
  return request.get('/api/address/list')
}

/**
 * 新增收货地址
 * @param {Object} data - 地址信息 { receiver, phone, province, city, district, detail, isDefault }
 */
export function addAddress(data) {
  return request.post('/api/address/add', data)
}

/**
 * 更新收货地址
 * @param {Object} data - 地址信息（需包含 id）
 */
export function updateAddress(data) {
  return request.put('/api/address/update', data)
}

/**
 * 删除收货地址
 * @param {number} id - 地址 ID
 */
export function deleteAddress(id) {
  return request.delete(`/api/address/${id}`)
}

/**
 * 设置默认收货地址
 * @param {number} id - 地址 ID
 */
export function setDefaultAddress(id) {
  return request.put(`/api/address/default/${id}`)
}
