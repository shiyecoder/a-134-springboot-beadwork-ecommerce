<template>
  <!-- 确认订单页 -->
  <div class="checkout-page">
    <div class="checkout-container">
      <h1 class="page-title">确认订单</h1>

      <!-- 收货地址 -->
      <div class="section-card">
        <h3 class="card-title">收货地址</h3>
        <div class="address-selected" v-if="selectedAddress">
          <div class="address-info-main">
            <span class="address-name">{{ selectedAddress.receiverName }}</span>
            <span class="address-phone">{{ selectedAddress.phone }}</span>
            <el-tag v-if="selectedAddress.isDefault === 1" size="small" type="warning">默认</el-tag>
          </div>
          <div class="address-detail">
            {{ selectedAddress.province }} {{ selectedAddress.city }} {{ selectedAddress.district }} {{ selectedAddress.detailAddress }}
          </div>
          <el-button type="primary" link @click="showAddressDialog = true">更换地址</el-button>
        </div>
        <div v-else class="no-address">
          <el-button type="primary" @click="showAddressDialog = true">选择收货地址</el-button>
          <span class="no-address-tip">暂无收货地址，请先添加</span>
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="section-card">
        <h3 class="card-title">商品清单</h3>
        <div class="order-item" v-for="item in checkoutItems" :key="item.id">
          <img :src="item.product?.mainImage" class="order-item-img" v-if="item.product?.mainImage" />
          <div class="order-item-img placeholder" v-else>
            <el-icon><Picture /></el-icon>
          </div>
          <div class="order-item-info">
            <div class="order-item-name">{{ item.product?.name }}</div>
            <div class="order-item-spec" v-if="item.product?.specification">{{ item.product.specification }}</div>
          </div>
          <div class="order-item-price">&yen;{{ item.product?.price }}</div>
          <div class="order-item-qty">x{{ item.quantity }}</div>
          <div class="order-item-subtotal">&yen;{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</div>
        </div>
      </div>

      <!-- 订单备注 -->
      <div class="section-card">
        <h3 class="card-title">订单备注</h3>
        <el-input v-model="remark" type="textarea" :rows="2" placeholder="选填，请输入订单备注" maxlength="200" show-word-limit />
      </div>

      <!-- 金额汇总 -->
      <div class="section-card amount-summary">
        <div class="amount-row">
          <span>商品金额</span>
          <span>&yen;{{ orderTotal }}</span>
        </div>
        <div class="amount-row">
          <span>运费</span>
          <span class="free-shipping">免运费</span>
        </div>
        <div class="amount-row total-row">
          <span>应付总额</span>
          <span class="pay-amount">&yen;{{ orderTotal }}</span>
        </div>
      </div>

      <!-- 提交按钮 -->
      <div class="submit-bar">
        <el-button
          type="primary"
          size="large"
          class="btn-submit"
          :loading="submitting"
          :disabled="!selectedAddress || checkoutItems.length === 0"
          @click="handleSubmit"
        >
          提交订单
        </el-button>
      </div>
    </div>

    <!-- 地址选择对话框 -->
    <el-dialog v-model="showAddressDialog" title="选择收货地址" width="640px">
      <div class="address-list-dialog">
        <div
          v-for="addr in addressList"
          :key="addr.id"
          class="address-option"
          :class="{ selected: selectedAddress?.id === addr.id }"
          @click="selectAddress(addr)"
        >
          <div class="address-option-main">
            <span class="address-name">{{ addr.receiverName }}</span>
            <span class="address-phone">{{ addr.phone }}</span>
            <el-tag v-if="addr.isDefault === 1" size="small" type="warning">默认</el-tag>
          </div>
          <div class="address-option-detail">
            {{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detailAddress }}
          </div>
        </div>
        <el-empty v-if="addressList.length === 0" description="暂无收货地址" :image-size="60">
          <el-button type="primary" @click="$router.push('/store/address')">去添加</el-button>
        </el-empty>
      </div>
    </el-dialog>

    <!-- 模拟支付对话框 -->
    <el-dialog v-model="showPayDialog" title="模拟支付" width="420px" :close-on-click-modal="false">
      <div class="pay-dialog-body">
        <el-icon :size="48" color="#C6923F"><CreditCard /></el-icon>
        <p class="pay-order-no">订单号：{{ createdOrderNo }}</p>
        <p class="pay-amount-text">支付金额：<b>&yen;{{ orderTotal }}</b></p>
        <p class="pay-tip">（这是模拟支付，点击确认即完成支付）</p>
      </div>
      <template #footer>
        <el-button @click="showPayDialog = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="handlePay" class="btn-pay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 确认订单页
 * 选择地址、确认商品、提交订单、模拟支付
 */
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCartList } from '@/api/cart'
import { getAddressList } from '@/api/address'
import { createOrder, payOrder } from '@/api/order'
import { Picture, CreditCard } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

// 结算商品
const checkoutItems = ref([])
const cartItemIds = ref([])

// 收货地址
const addressList = ref([])
const selectedAddress = ref(null)
const showAddressDialog = ref(false)

// 备注
const remark = ref('')

// 提交状态
const submitting = ref(false)
const createdOrderId = ref(null)
const createdOrderNo = ref('')

// 支付
const showPayDialog = ref(false)
const paying = ref(false)

// 订单总额
const orderTotal = computed(() => {
  return checkoutItems.value
    .reduce((sum, item) => sum + (item.product?.price || 0) * item.quantity, 0)
    .toFixed(2)
})

/** 加载结算商品 */
const loadCheckoutItems = async () => {
  try {
    // 从路由参数获取选中的购物车项 ID
    const idsStr = route.query.ids || ''
    const ids = idsStr.split(',').filter(Boolean).map(Number)
    cartItemIds.value = ids

    const res = await getCartList()
    if (res.code === 200 && res.data) {
      const allItems = res.data || []
      if (ids.length > 0) {
        checkoutItems.value = allItems.filter(item => ids.includes(item.id))
      } else {
        // 如果没有指定 ID，取所有选中的项
        checkoutItems.value = allItems.filter(item => item.selected === 1)
      }
    }
  } catch (e) {
    console.error('加载结算商品失败', e)
  }
}

/** 加载收货地址 */
const loadAddresses = async () => {
  try {
    const res = await getAddressList()
    if (res.code === 200) {
      addressList.value = res.data || []
      // 选择默认地址
      const defaultAddr = addressList.value.find(a => a.isDefault === 1)
      if (defaultAddr) {
        selectedAddress.value = defaultAddr
      } else if (addressList.value.length > 0) {
        selectedAddress.value = addressList.value[0]
      }
    }
  } catch (e) {
    console.error('加载地址失败', e)
  }
}

/** 选择地址 */
const selectAddress = (addr) => {
  selectedAddress.value = addr
  showAddressDialog.value = false
}

/** 提交订单 */
const handleSubmit = async () => {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  submitting.value = true
  try {
    const ids = checkoutItems.value.map(item => item.id)
    const res = await createOrder({
      addressId: selectedAddress.value.id,
      cartItemIds: ids,
      remark: remark.value
    })
    if (res.code === 200 && res.data) {
      createdOrderId.value = res.data.id || res.data
      createdOrderNo.value = res.data.orderNo || ''
      ElMessage.success('订单创建成功')
      // 弹出支付对话框
      showPayDialog.value = true
    }
  } catch (e) {
    console.error('创建订单失败', e)
  } finally {
    submitting.value = false
  }
}

/** 模拟支付 */
const handlePay = async () => {
  paying.value = true
  try {
    const orderId = createdOrderId.value
    const res = await payOrder(orderId)
    if (res.code === 200) {
      ElMessage.success('支付成功！')
      showPayDialog.value = false
      router.push(`/store/order/${orderId}`)
    }
  } catch (e) {
    console.error('支付失败', e)
  } finally {
    paying.value = false
  }
}

onMounted(() => {
  loadCheckoutItems()
  loadAddresses()
})
</script>

<style scoped>
.checkout-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.checkout-container {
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

/* 区块卡片 */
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

/* 地址 */
.address-selected {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.address-info-main {
  display: flex;
  align-items: center;
  gap: 12px;
}
.address-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.address-phone {
  color: #606266;
  font-size: 14px;
}
.address-detail {
  color: #909399;
  font-size: 14px;
}
.no-address {
  display: flex;
  align-items: center;
  gap: 12px;
}
.no-address-tip {
  color: #909399;
  font-size: 14px;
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
  width: 64px;
  height: 64px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.order-item-img.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #dcdfe6;
}
.order-item-info { flex: 1; min-width: 0; }
.order-item-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.order-item-spec { font-size: 12px; color: #909399; margin-top: 4px; }
.order-item-price { color: #606266; font-size: 14px; width: 80px; text-align: right; }
.order-item-qty { color: #909399; font-size: 14px; width: 50px; text-align: center; }
.order-item-subtotal { color: #C6923F; font-weight: 600; width: 100px; text-align: right; }

/* 金额汇总 */
.amount-summary { text-align: right; }
.amount-row {
  display: flex;
  justify-content: flex-end;
  gap: 24px;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}
.free-shipping { color: #2C7A7B; }
.total-row {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  padding-top: 12px;
  border-top: 1px solid #f2f3f5;
}
.pay-amount {
  font-size: 22px;
  color: #C6923F;
  font-weight: 700;
}

/* 提交栏 */
.submit-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}
.btn-submit {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
  padding: 14px 56px;
  height: auto;
  font-size: 16px;
}
.btn-submit:hover {
  background-color: #164060;
  border-color: #164060;
}

/* 地址选择对话框 */
.address-list-dialog {
  max-height: 400px;
  overflow-y: auto;
}
.address-option {
  padding: 14px 16px;
  border: 2px solid #f2f3f5;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;
}
.address-option:hover {
  border-color: #2C7A7B;
}
.address-option.selected {
  border-color: #1B4D6E;
  background: #F0F7FB;
}
.address-option-main {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}
.address-option-detail {
  color: #909399;
  font-size: 13px;
}

/* 支付对话框 */
.pay-dialog-body {
  text-align: center;
  padding: 20px 0;
}
.pay-order-no {
  color: #909399;
  font-size: 14px;
  margin: 12px 0 4px;
}
.pay-amount-text {
  font-size: 16px;
  color: #303133;
}
.pay-amount-text b {
  font-size: 24px;
  color: #C6923F;
}
.pay-tip {
  color: #C0C4CC;
  font-size: 12px;
  margin-top: 8px;
}
.btn-pay {
  background-color: #C6923F;
  border-color: #C6923F;
}
.btn-pay:hover {
  background-color: #B8842F;
  border-color: #B8842F;
}
</style>
