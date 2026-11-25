<template>
  <!-- 订单详情页 -->
  <div class="order-detail-page" v-loading="loading">
    <div class="order-detail-container" v-if="order">
      <h1 class="page-title">订单详情</h1>

      <!-- 订单状态时间线 -->
      <div class="section-card status-card">
        <div class="status-header">
          <el-tag :type="statusTagType(order.status)" size="large">{{ statusText(order.status) }}</el-tag>
          <span class="order-no-text">订单号：{{ order.orderNo }}</span>
        </div>
        <el-timeline class="order-timeline">
          <el-timeline-item
            v-if="order.createTime"
            timestamp=""
            color="#1B4D6E"
          >
            <div class="timeline-label">创建订单</div>
            <div class="timeline-time">{{ formatTime(order.createTime) }}</div>
          </el-timeline-item>
          <el-timeline-item
            v-if="order.payTime"
            timestamp=""
            color="#C6923F"
          >
            <div class="timeline-label">支付成功</div>
            <div class="timeline-time">{{ formatTime(order.payTime) }}</div>
          </el-timeline-item>
          <el-timeline-item
            v-if="order.shipTime"
            timestamp=""
            color="#2C7A7B"
          >
            <div class="timeline-label">商家发货</div>
            <div class="timeline-time">{{ formatTime(order.shipTime) }}</div>
          </el-timeline-item>
          <el-timeline-item
            v-if="order.receiveTime"
            timestamp=""
            color="#67C23A"
          >
            <div class="timeline-label">确认收货</div>
            <div class="timeline-time">{{ formatTime(order.receiveTime) }}</div>
          </el-timeline-item>
          <el-timeline-item
            v-if="order.status === 4"
            timestamp=""
            color="#909399"
          >
            <div class="timeline-label">订单已取消</div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 收货信息 -->
      <div class="section-card">
        <h3 class="card-title">收货信息</h3>
        <div class="address-display">
          <p><b>{{ order.receiverName }}</b> &nbsp; {{ order.receiverPhone }}</p>
          <p class="address-text">{{ order.receiverAddress }}</p>
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="section-card">
        <h3 class="card-title">商品清单</h3>
        <div class="order-item" v-for="item in order.items" :key="item.id">
          <img :src="item.productImage" class="order-item-img" v-if="item.productImage" />
          <div class="order-item-img placeholder" v-else>
            <el-icon><Picture /></el-icon>
          </div>
          <div class="order-item-info">
            <div class="order-item-name" @click="goProduct(item.productId)">{{ item.productName }}</div>
          </div>
          <div class="order-item-price">&yen;{{ item.price }}</div>
          <div class="order-item-qty">x{{ item.quantity }}</div>
          <div class="order-item-subtotal">&yen;{{ item.totalPrice }}</div>
        </div>
      </div>

      <!-- 金额 -->
      <div class="section-card amount-card">
        <div class="amount-row">
          <span>商品总额</span>
          <span>&yen;{{ order.totalAmount }}</span>
        </div>
        <div class="amount-row">
          <span>运费</span>
          <span>{{ order.freightAmount > 0 ? '¥' + order.freightAmount : '免运费' }}</span>
        </div>
        <div class="amount-row" v-if="order.discountAmount > 0">
          <span>优惠</span>
          <span class="discount">-&yen;{{ order.discountAmount }}</span>
        </div>
        <div class="amount-row total-row">
          <span>实付金额</span>
          <span class="pay-amount">&yen;{{ order.payAmount || order.totalAmount }}</span>
        </div>
      </div>

      <!-- 备注 -->
      <div class="section-card" v-if="order.remark">
        <h3 class="card-title">订单备注</h3>
        <p class="remark-text">{{ order.remark }}</p>
      </div>

      <!-- 操作区 -->
      <div class="action-bar">
        <el-button @click="$router.push('/store/orders')">返回订单列表</el-button>
        <!-- 待付款 -->
        <template v-if="order.status === 0">
          <el-button @click="handleCancel">取消订单</el-button>
          <el-button type="primary" @click="handlePay" class="btn-action">去支付</el-button>
        </template>
        <!-- 待收货 -->
        <template v-if="order.status === 2">
          <el-button type="primary" @click="handleReceive" class="btn-action">确认收货</el-button>
        </template>
        <!-- 已完成 -->
        <template v-if="order.status === 3">
          <el-button
            :type="hasReviewed ? 'info' : 'warning'"
            :plain="hasReviewed"
            @click="handleOpenReview"
          >
            {{ hasReviewed ? '已评价' : '去评价' }}
          </el-button>
          <el-button type="primary" @click="handleBuyAgain" class="btn-action">再次购买</el-button>
        </template>
      </div>
    </div>

    <el-empty v-if="!loading && !order" description="订单不存在" />

    <!-- 评价对话框 -->
    <el-dialog v-model="reviewDialogVisible" title="订单评价" width="560px" :close-on-click-modal="false">
      <el-form label-width="90px">
        <el-form-item label="评价商品">
          <el-select v-model="reviewForm.productId" placeholder="请选择商品" style="width: 100%;">
            <el-option
              v-for="item in (order?.items || [])"
              :key="item.id"
              :label="item.productName"
              :value="item.productId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :colors="['#C6923F', '#C6923F', '#C6923F']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="分享一下商品体验吧"
          />
        </el-form-item>
        <el-form-item label="上传图片">
          <MultiImageUpload v-model="reviewForm.images" :limit="5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewing" @click="handleSubmitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 模拟支付对话框 -->
    <el-dialog v-model="showPayDialog" title="模拟支付" width="420px" :close-on-click-modal="false">
      <div class="pay-dialog-body">
        <el-icon :size="48" color="#C6923F"><CreditCard /></el-icon>
        <p class="pay-order-no">订单号：{{ order?.orderNo }}</p>
        <p class="pay-amount-text">支付金额：<b>&yen;{{ order?.payAmount || order?.totalAmount }}</b></p>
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
 * 订单详情页
 * 展示订单状态时间线、收货信息、商品、金额
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, payOrder, cancelOrder, receiveOrder } from '@/api/order'
import { addToCart } from '@/api/cart'
import { addReview, getOrderReviewStatus } from '@/api/review'
import { formatTime } from '@/utils/time'
import { Picture, CreditCard } from '@element-plus/icons-vue'
import MultiImageUpload from '@/components/MultiImageUpload.vue'

const route = useRoute()
const router = useRouter()

const order = ref(null)
const loading = ref(true)

// 支付
const showPayDialog = ref(false)
const paying = ref(false)

// 评价
const reviewDialogVisible = ref(false)
const reviewing = ref(false)
const hasReviewed = ref(false)
const reviewForm = reactive({
  productId: null,
  rating: 5,
  content: '',
  images: []
})
const reviewTargetProduct = computed(() => (order.value?.items || [])[0] || null)

/** 状态文本 */
const statusText = (status) => {
  const map = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '已退款' }
  return map[status] || '未知'
}
const statusTagType = (status) => {
  const map = { 0: 'warning', 1: 'info', 2: '', 3: 'success', 4: 'info', 5: 'danger' }
  return map[status] || ''
}

/** 加载订单详情 */
const loadOrder = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id)
    if (res.code === 200 && res.data) {
      order.value = res.data
      if (!reviewForm.productId && reviewTargetProduct.value?.productId) {
        reviewForm.productId = reviewTargetProduct.value.productId
      }
      await loadReviewStatus()
    }
  } catch (e) {
    console.error('加载订单详情失败', e)
  } finally {
    loading.value = false
  }
}

/** 查询是否已评价 */
const loadReviewStatus = async () => {
  if (!order.value?.id || order.value.status !== 3) {
    hasReviewed.value = false
    return
  }
  try {
    const res = await getOrderReviewStatus(order.value.id)
    hasReviewed.value = !!res.data
  } catch {
    hasReviewed.value = false
  }
}

/** 跳转商品详情 */
const goProduct = (productId) => {
  if (productId) router.push(`/store/product/${productId}`)
}

/** 取消订单 */
const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    loadOrder()
  } catch { /* 用户取消 */ }
}

/** 去支付 */
const handlePay = () => {
  showPayDialog.value = true
}

/** 确认支付 */
const confirmPay = async () => {
  paying.value = true
  try {
    await payOrder(order.value.id)
    ElMessage.success('支付成功！')
    showPayDialog.value = false
    loadOrder()
  } catch (e) {
    console.error('支付失败', e)
  } finally {
    paying.value = false
  }
}

/** 确认收货 */
const handleReceive = async () => {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'info' })
    await receiveOrder(order.value.id)
    ElMessage.success('已确认收货')
    loadOrder()
  } catch { /* 用户取消 */ }
}

/** 打开评价弹窗 */
const handleOpenReview = () => {
  if (hasReviewed.value) {
    ElMessage.info('该订单已评价')
    return
  }
  if (!reviewTargetProduct.value?.productId) {
    ElMessage.warning('订单商品信息缺失，暂时无法评价')
    return
  }
  if (!reviewForm.productId) {
    reviewForm.productId = reviewTargetProduct.value.productId
  }
  reviewDialogVisible.value = true
}

/** 提交评价 */
const handleSubmitReview = async () => {
  if (!reviewForm.productId) {
    ElMessage.warning('请选择要评价的商品')
    return
  }
  if (!reviewForm.content.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  reviewing.value = true
  try {
    await addReview({
      orderId: order.value.id,
      productId: reviewForm.productId,
      rating: reviewForm.rating,
      content: reviewForm.content.trim(),
      images: reviewForm.images.join(',')
    })
    ElMessage.success('评价成功')
    hasReviewed.value = true
    reviewDialogVisible.value = false
    reviewForm.rating = 5
    reviewForm.content = ''
    reviewForm.images = []
  } catch (e) {
    console.error('评价失败', e)
  } finally {
    reviewing.value = false
  }
}

/** 再次购买 */
const handleBuyAgain = async () => {
  try {
    for (const item of (order.value.items || [])) {
      await addToCart({ productId: item.productId, quantity: item.quantity })
    }
    ElMessage.success('已加入购物车')
    router.push('/store/cart')
  } catch (e) {
    console.error('加入购物车失败', e)
  }
}

onMounted(() => {
  loadOrder()
})
</script>

<style scoped>
.order-detail-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.order-detail-container {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1B4D6E;
  margin: 0 0 24px;
}

/* 区块 */
.section-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f2f3f5;
}

/* 状态 */
.status-card { }
.status-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.order-no-text { color: #909399; font-size: 14px; }

/* 时间线 */
.order-timeline {
  padding-left: 4px;
}
.timeline-label {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}
.timeline-time {
  font-size: 12px;
  color: #C0C4CC;
  margin-top: 2px;
}

/* 地址 */
.address-display p {
  margin: 4px 0;
  color: #606266;
  font-size: 14px;
}
.address-text {
  color: #909399 !important;
}

/* 商品项 */
.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f2f3f5;
}
.order-item:last-child { border-bottom: none; }
.order-item-img {
  width: 64px; height: 64px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.order-item-img.placeholder {
  display: flex; align-items: center; justify-content: center;
  background: #f5f5f5; color: #dcdfe6;
}
.order-item-info { flex: 1; min-width: 0; }
.order-item-name {
  font-size: 14px; color: #303133;
  cursor: pointer;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.order-item-name:hover { color: #1B4D6E; }
.order-item-price { color: #606266; width: 80px; text-align: right; }
.order-item-qty { color: #909399; width: 50px; text-align: center; }
.order-item-subtotal { color: #C6923F; font-weight: 600; width: 100px; text-align: right; }

/* 金额 */
.amount-card { text-align: right; }
.amount-row {
  display: flex;
  justify-content: flex-end;
  gap: 24px;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}
.discount { color: #2C7A7B; }
.total-row {
  font-size: 16px; font-weight: 600; color: #303133;
  padding-top: 12px; border-top: 1px solid #f2f3f5;
}
.pay-amount { font-size: 22px; color: #C6923F; font-weight: 700; }

/* 备注 */
.remark-text { color: #606266; font-size: 14px; margin: 0; }

/* 操作区 */
.action-bar {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}
.btn-action {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
}
.btn-action:hover {
  background-color: #164060;
  border-color: #164060;
}

/* 支付对话框 */
.pay-dialog-body { text-align: center; padding: 20px 0; }
.pay-order-no { color: #909399; font-size: 14px; margin: 12px 0 4px; }
.pay-amount-text { font-size: 16px; color: #303133; }
.pay-amount-text b { font-size: 24px; color: #C6923F; }
.pay-tip { color: #C0C4CC; font-size: 12px; margin-top: 8px; }
.btn-pay { background-color: #C6923F; border-color: #C6923F; }
.btn-pay:hover { background-color: #B8842F; border-color: #B8842F; }
</style>
