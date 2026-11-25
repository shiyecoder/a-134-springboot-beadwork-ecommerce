<template>
  <!-- 我的订单页 -->
  <div class="orders-page">
    <div class="orders-container">
      <h1 class="page-title">我的订单</h1>

      <!-- 状态标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="order-tabs">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
      </el-tabs>

      <!-- 订单列表 -->
      <div v-loading="loading">
        <div class="order-card" v-for="order in orderList" :key="order.id">
          <!-- 订单头 -->
          <div class="order-card-header">
            <div class="order-header-left">
              <span class="order-no">订单号：{{ order.orderNo }}</span>
              <span class="order-time">{{ formatTime(order.createTime) }}</span>
            </div>
            <el-tag :type="statusTagType(order.status)" size="small">{{ statusText(order.status) }}</el-tag>
          </div>

          <!-- 商品列表 -->
          <div class="order-card-body" @click="goOrderDetail(order.id)">
            <div class="order-product" v-for="item in order.items" :key="item.id">
              <img :src="item.productImage" class="order-product-img" v-if="item.productImage" />
              <div class="order-product-img placeholder" v-else>
                <el-icon><Picture /></el-icon>
              </div>
              <div class="order-product-info">
                <div class="order-product-name">{{ item.productName }}</div>
                <div class="order-product-meta">
                  <span>&yen;{{ item.price }}</span>
                  <span>x{{ item.quantity }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 订单底部 -->
          <div class="order-card-footer">
            <div class="order-total">
              共 {{ order.items?.length || 0 }} 件商品，合计：
              <span class="order-amount">&yen;{{ order.totalAmount }}</span>
            </div>
            <div class="order-actions">
              <!-- 待付款 -->
              <template v-if="order.status === 0">
                <el-button size="small" @click.stop="handleCancel(order)">取消订单</el-button>
                <el-button type="primary" size="small" @click.stop="handlePay(order)">去支付</el-button>
              </template>
              <!-- 待收货 -->
              <template v-if="order.status === 2">
                <el-button type="primary" size="small" @click.stop="handleReceive(order)">确认收货</el-button>
              </template>
              <!-- 已完成 -->
              <template v-if="order.status === 3">
                <el-button size="small" @click.stop="goReview(order)">去评价</el-button>
                <el-button type="primary" size="small" @click.stop="handleBuyAgain(order)">再次购买</el-button>
              </template>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="!loading && orderList.length === 0" description="暂无订单" />

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </div>

    <!-- 模拟支付对话框 -->
    <el-dialog v-model="showPayDialog" title="模拟支付" width="420px" :close-on-click-modal="false">
      <div class="pay-dialog-body">
        <el-icon :size="48" color="#C6923F"><CreditCard /></el-icon>
        <p class="pay-order-no">订单号：{{ payingOrder?.orderNo }}</p>
        <p class="pay-amount-text">支付金额：<b>&yen;{{ payingOrder?.totalAmount }}</b></p>
        <p class="pay-tip">（这是模拟支付，点击确认即完成支付）</p>
      </div>
      <template #footer>
        <el-button @click="showPayDialog = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="confirmPay" class="btn-pay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 我的订单页
 * 按状态筛选、操作、分页
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, payOrder, cancelOrder, receiveOrder } from '@/api/order'
import { addToCart } from '@/api/cart'
import { formatTime } from '@/utils/time'
import { Picture, CreditCard } from '@element-plus/icons-vue'

const router = useRouter()

const activeTab = ref('all')
const orderList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 支付
const showPayDialog = ref(false)
const payingOrder = ref(null)
const paying = ref(false)

/** 状态文本 */
const statusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '已退款' }
  return map[status] || '未知'
}

/** 状态标签类型 */
const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'info', 2: '', 3: 'success', 4: 'info', 5: 'danger' }
  return map[status] || ''
}

/** 加载订单 */
const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (activeTab.value !== 'all') {
      params.status = Number(activeTab.value)
    }
    const res = await getOrderList(params)
    if (res.code === 200 && res.data) {
      orderList.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载订单失败', e)
  } finally {
    loading.value = false
  }
}

/** 切换标签 */
const handleTabChange = () => {
  pageNum.value = 1
  loadOrders()
}

/** 跳转订单详情 */
const goOrderDetail = (id) => {
  router.push(`/store/order/${id}`)
}

/** 取消订单 */
const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch {
    // 用户取消操作
  }
}

/** 去支付 */
const handlePay = (order) => {
  payingOrder.value = order
  showPayDialog.value = true
}

/** 确认支付 */
const confirmPay = async () => {
  paying.value = true
  try {
    await payOrder(payingOrder.value.id)
    ElMessage.success('支付成功！')
    showPayDialog.value = false
    loadOrders()
  } catch (e) {
    console.error('支付失败', e)
  } finally {
    paying.value = false
  }
}

/** 确认收货 */
const handleReceive = async (order) => {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '确认收货', {
      confirmButtonText: '确认收货',
      cancelButtonText: '取消',
      type: 'info'
    })
    await receiveOrder(order.id)
    ElMessage.success('已确认收货')
    loadOrders()
  } catch {
    // 用户取消
  }
}

/** 去评价 */
const goReview = (order) => {
  router.push(`/store/order/${order.id}`)
}

/** 再次购买 */
const handleBuyAgain = async (order) => {
  try {
    for (const item of (order.items || [])) {
      await addToCart({ productId: item.productId, quantity: item.quantity })
    }
    ElMessage.success('已加入购物车')
    router.push('/store/cart')
  } catch (e) {
    console.error('加入购物车失败', e)
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.orders-container {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1B4D6E;
  margin: 0 0 16px;
}

/* 标签页 */
.order-tabs :deep(.el-tabs__item.is-active) {
  color: #1B4D6E;
}
.order-tabs :deep(.el-tabs__active-bar) {
  background-color: #1B4D6E;
}

/* 订单卡片 */
.order-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  transition: box-shadow 0.2s;
}
.order-card:hover {
  box-shadow: 0 4px 16px rgba(27,77,110,0.08);
}

/* 订单头 */
.order-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  background: #FAFBFC;
  border-bottom: 1px solid #f2f3f5;
}
.order-header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.order-no {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}
.order-time {
  font-size: 12px;
  color: #C0C4CC;
}

/* 商品列表 */
.order-card-body {
  padding: 16px 20px;
  cursor: pointer;
}
.order-product {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}
.order-product:last-child { margin-bottom: 0; }
.order-product-img {
  width: 64px;
  height: 64px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.order-product-img.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #dcdfe6;
}
.order-product-info { flex: 1; min-width: 0; }
.order-product-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.order-product-meta {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

/* 订单底部 */
.order-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  border-top: 1px solid #f2f3f5;
}
.order-total {
  font-size: 14px;
  color: #606266;
}
.order-amount {
  color: #C6923F;
  font-weight: 700;
  font-size: 16px;
}
.order-actions {
  display: flex;
  gap: 8px;
}

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}

/* 支付对话框 */
.pay-dialog-body {
  text-align: center;
  padding: 20px 0;
}
.pay-order-no { color: #909399; font-size: 14px; margin: 12px 0 4px; }
.pay-amount-text { font-size: 16px; color: #303133; }
.pay-amount-text b { font-size: 24px; color: #C6923F; }
.pay-tip { color: #C0C4CC; font-size: 12px; margin-top: 8px; }
.btn-pay { background-color: #C6923F; border-color: #C6923F; }
.btn-pay:hover { background-color: #B8842F; border-color: #B8842F; }
</style>
