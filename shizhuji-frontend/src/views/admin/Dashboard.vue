<template>
  <!-- 管理后台仪表盘 -->
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="12" :sm="6" v-for="(item, index) in statCards" :key="index">
        <div class="stat-card" :style="{ borderTopColor: item.color }">
          <div class="stat-info">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
          <div class="stat-icon" :style="{ backgroundColor: item.color + '15', color: item.color }">
            <el-icon :size="28"><component :is="item.icon" /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第一行图表: 销售趋势 + 分类占比 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="16">
        <div class="chart-card">
          <div class="chart-title">近7天销售额趋势</div>
          <div ref="salesTrendRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :md="8">
        <div class="chart-card">
          <div class="chart-title">商品分类销售占比</div>
          <div ref="categorySalesRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行图表: 订单状态 + 热销商品 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="8">
        <div class="chart-card">
          <div class="chart-title">订单状态分布</div>
          <div ref="orderStatusRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :md="16">
        <div class="chart-card">
          <div class="chart-title">热销商品TOP10</div>
          <div ref="topProductsRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 第三行图表: 用户角色分布 + 商品库存分布 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :md="12">
        <div class="chart-card">
          <div class="chart-title">用户角色分布</div>
          <div ref="userTrendRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="chart-card">
          <div class="chart-title">商品库存分布</div>
          <div ref="orderTrendRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 最近订单列表 -->
    <div class="chart-card" style="margin-top: 20px;">
      <div class="chart-title">最近订单</div>
      <el-table :data="recentOrders" stripe style="width: 100%">
        <el-table-column prop="orderNo" label="订单编号" />
        <el-table-column prop="userId" label="用户ID" />
        <el-table-column prop="totalAmount" label="订单金额">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.status)" size="small">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
/**
 * 管理后台仪表盘
 * 展示平台核心数据和6+1个数据可视化图表
 */
import { ref, onMounted, onBeforeUnmount, nextTick, markRaw } from 'vue'
import * as echarts from 'echarts'
import { formatTime } from '@/utils/time'
import {
  getStats,
  getSalesTrend,
  getCategorySales,
  getOrderStatus,
  getTopProducts,
  getUserRoleStats,
  getProductStockStats,
  getRecentOrders
} from '@/api/dashboard'
import { Money, ShoppingCart, User, Goods } from '@element-plus/icons-vue'

// 主题色
const COLORS = ['#1B4D6E', '#2C7A7B', '#C6923F', '#38A169', '#E53E3E', '#3182CE']

// ===== 统计卡片 =====
const statCards = ref([
  { label: '总销售额', value: '¥0', color: '#C6923F', icon: markRaw(Money) },
  { label: '总订单数', value: '0', color: '#1B4D6E', icon: markRaw(ShoppingCart) },
  { label: '总用户数', value: '0', color: '#2C7A7B', icon: markRaw(User) },
  { label: '总商品数', value: '0', color: '#38A169', icon: markRaw(Goods) }
])

// ===== 图表 DOM 引用 =====
const salesTrendRef = ref(null)
const categorySalesRef = ref(null)
const orderStatusRef = ref(null)
const topProductsRef = ref(null)
const userTrendRef = ref(null)
const orderTrendRef = ref(null)

// 图表实例缓存
let chartInstances = []

// 最近订单
const recentOrders = ref([])

// 订单状态映射
const statusMap = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '已退款' }
const statusTypeMap = { 0: 'info', 1: 'warning', 2: '', 3: 'success', 4: 'info', 5: 'danger' }
const orderStatusText = (s) => statusMap[s] || '未知'
const orderStatusType = (s) => statusTypeMap[s] || 'info'

/** 统一处理饼图数据字段差异（value/amount/count） */
function normalizePieData(list, nameGetter) {
  const normalized = (list || []).map((item, idx) => {
    const rawValue = item.value ?? item.amount ?? item.count ?? 0
    const value = Number(rawValue) || 0
    return {
      name: nameGetter(item),
      value,
      itemStyle: { color: COLORS[idx % COLORS.length] }
    }
  })

  // ECharts 饼图在全 0/空数据时会出现空白，给一个占位项提升可读性
  const total = normalized.reduce((sum, i) => sum + i.value, 0)
  if (!normalized.length || total <= 0) {
    return [{ name: '暂无数据', value: 1, itemStyle: { color: '#D9DEE7' } }]
  }
  return normalized
}

/** 初始化一个 ECharts 实例 */
function initChart(domRef, option) {
  if (!domRef) return null
  const chart = echarts.init(domRef)
  chart.setOption(option)
  chartInstances.push(chart)
  return chart
}

/** 加载所有仪表盘数据 */
async function loadData() {
  try {
    // 并发请求所有数据
    const [statsRes, salesRes, categoryRes, orderStatRes, topRes, userRoleRes, stockRes, recentRes] = await Promise.all([
      getStats(),
      getSalesTrend(),
      getCategorySales(),
      getOrderStatus(),
      getTopProducts(),
      getUserRoleStats(),
      getProductStockStats(),
      getRecentOrders()
    ])

    // 统计卡片
    if (statsRes.data) {
      const s = statsRes.data
      statCards.value[0].value = '¥' + (s.totalSales || 0)
      statCards.value[1].value = String(s.totalOrders || 0)
      statCards.value[2].value = String(s.totalUsers || 0)
      statCards.value[3].value = String(s.totalProducts || 0)
    }

    // 等待 DOM 更新后初始化图表
    await nextTick()

    // 图表1: 销售额趋势（折线图）
    const salesData = salesRes.data || []
    initChart(salesTrendRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: salesData.map(i => i.date), boundaryGap: false },
      yAxis: { type: 'value' },
      series: [{
        name: '销售额',
        type: 'line',
        smooth: true,
        data: salesData.map(i => i.amount),
        itemStyle: { color: '#1B4D6E' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(27,77,110,0.3)' },
          { offset: 1, color: 'rgba(27,77,110,0.02)' }
        ])}
      }]
    })

    // 图表2: 分类销售占比（饼图）
    const categoryData = categoryRes.data || []
    const categoryPieData = normalizePieData(categoryData, (item) => item.name || '未分类')
    initChart(categorySalesRef.value, {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll' },
      series: [{
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '45%'],
        data: categoryPieData,
        label: { show: true, formatter: '{b}\n{d}%' }
      }]
    })

    // 图表3: 订单状态分布（环形图）
    const orderStatData = orderStatRes.data || []
    const orderPieData = normalizePieData(orderStatData, (item) => orderStatusText(item.status))
    initChart(orderStatusRef.value, {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll' },
      series: [{
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '45%'],
        data: orderPieData,
        emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.3)' } }
      }]
    })

    // 图表4: 热销商品TOP10（水平柱状图）
    const topData = topRes.data || []
    initChart(topProductsRef.value, {
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: topData.map(i => i.name).reverse(), axisLabel: { width: 100, overflow: 'truncate' } },
      series: [{
        type: 'bar',
        data: topData.map(i => i.sales).reverse(),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#2C7A7B' },
            { offset: 1, color: '#C6923F' }
          ])
        },
        barMaxWidth: 24
      }]
    })

    // 图表5: 用户角色分布（饼图）
    const userRoleData = normalizePieData(userRoleRes.data || [], (item) => {
      const roleMap = { ADMIN: '管理员', USER: '普通用户' }
      return roleMap[item.name] || item.name || '未知角色'
    })
    initChart(userTrendRef.value, {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll' },
      series: [{
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        data: userRoleData,
        label: { show: true, formatter: '{b}\n{d}%' }
      }]
    })

    // 图表6: 商品库存分布（柱状图）
    const stockData = stockRes.data || []
    const stockOrder = ['库存充足', '库存紧张', '无库存', '已下架']
    const stockMap = new Map(stockData.map(item => [item.name, Number(item.value ?? item.count ?? 0) || 0]))
    const stockXAxis = stockOrder.filter(name => stockMap.has(name))
    const stockValues = stockXAxis.map(name => stockMap.get(name))
    const displayXAxis = stockXAxis.length ? stockXAxis : ['暂无数据']
    const displayValues = stockXAxis.length ? stockValues : [0]
    initChart(orderTrendRef.value, {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '8%', containLabel: true },
      xAxis: { type: 'category', data: displayXAxis },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        name: '商品数量',
        type: 'bar',
        data: displayValues,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#2C7A7B' },
            { offset: 1, color: 'rgba(44,122,123,0.35)' }
          ])
        },
        barMaxWidth: 30
      }]
    })

    // 最近订单
    recentOrders.value = recentRes.data || []

  } catch (err) {
    console.error('仪表盘数据加载失败:', err)
  }
}

/** 窗口尺寸变化时重绘图表 */
function handleResize() {
  chartInstances.forEach(chart => chart && chart.resize())
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart && chart.dispose())
  chartInstances = []
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100%;
}

/* 统计卡片 */
.stat-row {
  margin-bottom: 20px;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 3px solid #1B4D6E;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  margin-bottom: 12px;
}
.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1B4D6E;
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 图表卡片 */
.chart-row {
  margin-bottom: 0;
}
.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  margin-bottom: 20px;
}
.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #1B4D6E;
  margin-bottom: 16px;
  padding-left: 10px;
  border-left: 3px solid #C6923F;
}
.chart-container {
  height: 350px;
  width: 100%;
}
</style>
