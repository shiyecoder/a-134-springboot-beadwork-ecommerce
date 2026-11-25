/**
 * 管理后台仪表盘数据 API
 * 包含各类统计数据和图表数据接口
 */
import request from '../utils/request'

/**
 * 获取概览统计数据（用户数、订单数、销售额等）
 */
export function getStats() {
  return request.get('/api/dashboard/stats')
}

/**
 * 获取销售趋势数据（折线图）
 */
export function getSalesTrend() {
  return request.get('/api/dashboard/salesTrend')
}

/**
 * 获取分类销售数据（饼图）
 */
export function getCategorySales() {
  return request.get('/api/dashboard/categorySales')
}

/**
 * 获取订单状态分布数据（饼图）
 */
export function getOrderStatus() {
  return request.get('/api/dashboard/orderStatus')
}

/**
 * 获取热销商品排行（柱状图）
 */
export function getTopProducts() {
  return request.get('/api/dashboard/topProducts')
}

/**
 * 获取用户增长趋势数据（折线图）
 */
export function getUserTrend() {
  return request.get('/api/dashboard/userTrend')
}

/**
 * 获取用户角色分布数据
 */
export function getUserRoleStats() {
  return request.get('/api/dashboard/userRoleStats')
}

/**
 * 获取商品库存分布数据
 */
export function getProductStockStats() {
  return request.get('/api/dashboard/productStockStats')
}

/**
 * 获取最近订单列表
 */
export function getRecentOrders() {
  return request.get('/api/dashboard/recentOrders')
}
