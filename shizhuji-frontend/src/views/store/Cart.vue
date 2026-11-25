<template>
  <!-- 购物车页面 -->
  <div class="cart-page">
    <div class="cart-container">
      <h1 class="page-title">我的购物车</h1>

      <div v-if="cartList.length" class="cart-content">
        <!-- 购物车表格 -->
        <el-table :data="cartList" style="width: 100%" @selection-change="handleSelectionChange" ref="cartTableRef">
          <el-table-column type="selection" align="center" />
          <el-table-column label="商品信息">
            <template #default="{ row }">
              <div class="cart-product-info" @click="goDetail(row.productId)">
                <img :src="row.product?.mainImage" class="cart-product-img" v-if="row.product?.mainImage" />
                <div class="cart-product-img placeholder" v-else>
                  <el-icon><Picture /></el-icon>
                </div>
                <div class="cart-product-text">
                  <div class="cart-product-name">{{ row.product?.name || '商品已下架' }}</div>
                  <div class="cart-product-spec" v-if="row.product?.specification">{{ row.product.specification }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" align="center">
            <template #default="{ row }">
              <span class="cart-price">&yen;{{ row.product?.price || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" align="center">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="row.product?.stock || 99"
                size="small"
                @change="(val) => handleQuantityChange(row, val)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" align="center">
            <template #default="{ row }">
              <span class="cart-subtotal">&yen;{{ ((row.product?.price || 0) * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center">
            <template #default="{ row }">
              <el-button type="danger" link @click="handleDelete(row)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 底部结算栏 -->
        <div class="cart-footer">
          <div class="cart-footer-left">
            <el-checkbox v-model="isAllSelected" @change="handleSelectAll">全选</el-checkbox>
            <span class="selected-info">已选 <b>{{ selectedItems.length }}</b> 件</span>
          </div>
          <div class="cart-footer-right">
            <span class="total-label">合计：</span>
            <span class="total-amount">&yen;{{ totalAmount }}</span>
            <el-button
              type="primary"
              size="large"
              class="btn-checkout"
              :disabled="selectedItems.length === 0"
              @click="goCheckout"
            >
              去结算
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空购物车 -->
      <el-empty v-else description="购物车是空的" :image-size="120">
        <el-button type="primary" @click="$router.push('/store/products')">去逛逛</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
/**
 * 购物车页面
 * 支持选择、修改数量、删除、全选、去结算
 */
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartList, updateCart, deleteCart } from '@/api/cart'
import { Picture, Delete } from '@element-plus/icons-vue'

const router = useRouter()
const cartTableRef = ref(null)

// 购物车数据
const cartList = ref([])
const selectedItems = ref([])

// 是否全选
const isAllSelected = computed({
  get: () => cartList.value.length > 0 && selectedItems.value.length === cartList.value.length,
  set: () => {}
})

// 合计金额
const totalAmount = computed(() => {
  return selectedItems.value
    .reduce((sum, item) => sum + (item.product?.price || 0) * item.quantity, 0)
    .toFixed(2)
})

/** 加载购物车列表 */
const loadCart = async () => {
  try {
    const res = await getCartList()
    if (res.code === 200) {
      cartList.value = res.data || []
      // 恢复选中状态
      await nextTick()
      cartList.value.forEach(item => {
        if (item.selected === 1) {
          cartTableRef.value?.toggleRowSelection(item, true)
        }
      })
    }
  } catch (e) {
    console.error('加载购物车失败', e)
  }
}

/** 选中项变化 */
const handleSelectionChange = (selection) => {
  selectedItems.value = selection
}

/** 全选 / 取消全选 */
const handleSelectAll = (val) => {
  if (val) {
    cartList.value.forEach(row => {
      cartTableRef.value?.toggleRowSelection(row, true)
    })
  } else {
    cartTableRef.value?.clearSelection()
  }
}

/** 修改数量 */
const handleQuantityChange = async (row, val) => {
  try {
    await updateCart({ id: row.id, quantity: val, selected: row.selected })
  } catch (e) {
    console.error('更新数量失败', e)
    loadCart()
  }
}

/** 删除购物车项 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCart(row.id)
    ElMessage.success('已删除')
    loadCart()
  } catch {
    // 取消删除
  }
}

/** 跳转详情 */
const goDetail = (productId) => {
  if (productId) router.push(`/store/product/${productId}`)
}

/** 去结算 */
const goCheckout = () => {
  const ids = selectedItems.value.map(item => item.id).join(',')
  router.push({ path: '/store/checkout', query: { ids } })
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.cart-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.cart-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1B4D6E;
  margin: 0 0 24px;
}

/* 商品信息列 */
.cart-product-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}
.cart-product-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.cart-product-img.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #dcdfe6;
  font-size: 28px;
}
.cart-product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cart-product-spec {
  font-size: 12px;
  color: #909399;
}
.cart-price {
  color: #606266;
  font-size: 14px;
}
.cart-subtotal {
  color: #C6923F;
  font-weight: 600;
  font-size: 15px;
}

/* 底部栏 */
.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 16px 24px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.04);
}
.cart-footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.selected-info {
  color: #909399;
  font-size: 14px;
}
.selected-info b {
  color: #1B4D6E;
}
.cart-footer-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.total-label {
  font-size: 14px;
  color: #606266;
}
.total-amount {
  font-size: 24px;
  font-weight: 700;
  color: #C6923F;
}
.btn-checkout {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
  padding: 12px 40px;
  height: auto;
  font-size: 16px;
}
.btn-checkout:hover {
  background-color: #164060;
  border-color: #164060;
}
</style>
