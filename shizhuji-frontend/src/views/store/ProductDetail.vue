<template>
  <!-- 商品详情页 -->
  <div class="detail-page" v-loading="loading">
    <div class="detail-container" v-if="product">
      <!-- 商品主体区域 -->
      <div class="product-main">
        <!-- 左侧：商品图片 -->
        <div class="product-gallery">
          <div class="main-image-wrap">
            <el-image
              :src="currentImage"
              :preview-src-list="allImages"
              fit="cover"
              class="main-image"
            >
              <template #error>
                <div class="image-error">
                  <el-icon :size="64"><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <!-- 缩略图列表 -->
          <div class="thumb-list" v-if="allImages.length > 1">
            <div
              v-for="(img, idx) in allImages"
              :key="idx"
              class="thumb-item"
              :class="{ active: currentImage === img }"
              @click="currentImage = img"
            >
              <img :src="img" alt="" />
            </div>
          </div>
        </div>

        <!-- 右侧：商品信息 -->
        <div class="product-detail-info">
          <h1 class="detail-name">{{ product.name }}</h1>
          <p class="detail-desc" v-if="product.description">{{ product.description }}</p>

          <!-- 价格区域 -->
          <div class="price-area">
            <div class="price-row">
              <span class="price-label">售价</span>
              <span class="detail-price">&yen;{{ product.price }}</span>
              <span class="detail-original-price" v-if="product.originalPrice && product.originalPrice > product.price">
                &yen;{{ product.originalPrice }}
              </span>
            </div>
          </div>

          <!-- 商品属性 -->
          <div class="attr-list">
            <div class="attr-item" v-if="product.brand">
              <span class="attr-label">品牌</span>
              <span class="attr-value">{{ product.brand }}</span>
            </div>
            <div class="attr-item" v-if="product.origin">
              <span class="attr-label">产地</span>
              <span class="attr-value">{{ product.origin }}</span>
            </div>
            <div class="attr-item" v-if="product.material">
              <span class="attr-label">材质</span>
              <span class="attr-value">{{ product.material }}</span>
            </div>
            <div class="attr-item" v-if="product.specification">
              <span class="attr-label">规格</span>
              <span class="attr-value">{{ product.specification }}</span>
            </div>
            <div class="attr-item">
              <span class="attr-label">库存</span>
              <span class="attr-value">{{ product.stock }} 件</span>
            </div>
            <div class="attr-item">
              <span class="attr-label">销量</span>
              <span class="attr-value">{{ product.sales || 0 }} 件</span>
            </div>
          </div>

          <!-- 数量选择 -->
          <div class="quantity-row">
            <span class="attr-label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock || 1" size="large" />
          </div>

          <!-- 操作按钮 -->
          <div class="action-row">
            <el-button type="primary" size="large" class="btn-add-cart" @click="handleAddCart">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button size="large" class="btn-buy-now" @click="handleBuyNow">
              立即购买
            </el-button>
            <el-button
              :icon="isFavorited ? StarFilled : Star"
              size="large"
              :class="{ 'favorited': isFavorited }"
              class="btn-fav"
              @click="toggleFavorite"
            >
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- 商品故事 -->
      <div class="story-section" v-if="product.story">
        <el-collapse>
          <el-collapse-item title="商品故事 / 文化背景" name="story">
            <div class="story-content">{{ product.story }}</div>
          </el-collapse-item>
        </el-collapse>
      </div>

      <!-- 商品评价 -->
      <div class="review-section">
        <h2 class="section-title">商品评价（{{ reviewTotal }}）</h2>
        <div v-if="reviewList.length" class="review-list">
          <div class="review-item" v-for="review in reviewList" :key="review.id">
            <div class="review-header">
              <el-avatar :size="36" :src="review.avatar">
                {{ review.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="review-meta">
                <span class="review-nickname">{{ review.nickname || '匿名用户' }}</span>
                <el-rate v-model="review.rating" disabled :colors="['#C6923F','#C6923F','#C6923F']" />
              </div>
              <span class="review-time">{{ formatTime(review.createTime) }}</span>
            </div>
            <div class="review-content">{{ review.content }}</div>
            <div class="review-images" v-if="review.images">
              <el-image
                v-for="(img, i) in review.images.split(',')"
                :key="i"
                :src="img"
                :preview-src-list="review.images.split(',')"
                fit="cover"
                class="review-img"
              />
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评价" :image-size="80" />

        <!-- 评价分页 -->
        <div class="pagination-wrap" v-if="reviewTotal > 0">
          <el-pagination
            v-model:current-page="reviewPageNum"
            v-model:page-size="reviewPageSize"
            :total="reviewTotal"
            layout="total, prev, pager, next"
            background
            @current-change="loadReviews"
          />
        </div>
      </div>
    </div>

    <!-- 商品未找到 -->
    <el-empty v-if="!loading && !product" description="商品不存在" />
  </div>
</template>

<script setup>
/**
 * 商品详情页
 * 展示图片、属性、操作按钮、评价
 */
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
import { addToCart } from '@/api/cart'
import { addFavorite, deleteFavorite, checkFavorite } from '@/api/favorite'
import { getReviewList } from '@/api/review'
import { formatTime } from '@/utils/time'
import {
  Picture, ShoppingCart, Star, StarFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const product = ref(null)
const loading = ref(true)
const quantity = ref(1)

// 收藏状态
const isFavorited = ref(false)
const favoriteId = ref(null)

// 图片
const currentImage = ref('')
const allImages = computed(() => {
  if (!product.value) return []
  const imgs = []
  if (product.value.mainImage) imgs.push(product.value.mainImage)
  if (product.value.images && product.value.images.length) {
    product.value.images.forEach(img => {
      if (img.imageUrl && !imgs.includes(img.imageUrl)) {
        imgs.push(img.imageUrl)
      }
    })
  }
  return imgs
})

// 评价
const reviewList = ref([])
const reviewTotal = ref(0)
const reviewPageNum = ref(1)
const reviewPageSize = ref(5)

/** 加载商品详情 */
const loadProduct = async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    if (res.code === 200 && res.data) {
      product.value = res.data
      currentImage.value = res.data.mainImage || ''
    }
  } catch (e) {
    console.error('加载商品详情失败', e)
  } finally {
    loading.value = false
  }
}

/** 检查收藏状态 */
const checkFav = async () => {
  try {
    const res = await checkFavorite(route.params.id)
    if (res.code === 200) {
      // data 可能为 boolean 或对象
      if (typeof res.data === 'boolean') {
        isFavorited.value = res.data
      } else if (res.data && res.data.id) {
        isFavorited.value = true
        favoriteId.value = res.data.id
      } else {
        isFavorited.value = !!res.data
      }
    }
  } catch {
    isFavorited.value = false
  }
}

/** 切换收藏 */
const toggleFavorite = async () => {
  try {
    if (isFavorited.value) {
      if (favoriteId.value) {
        await deleteFavorite(favoriteId.value)
      }
      isFavorited.value = false
      favoriteId.value = null
      ElMessage.success('已取消收藏')
    } else {
      const res = await addFavorite({ productId: Number(route.params.id) })
      isFavorited.value = true
      if (res.data) favoriteId.value = res.data
      ElMessage.success('已加入收藏')
    }
  } catch (e) {
    console.error('收藏操作失败', e)
  }
}

/** 加入购物车 */
const handleAddCart = async () => {
  try {
    await addToCart({ productId: Number(route.params.id), quantity: quantity.value })
    ElMessage.success('已加入购物车')
  } catch (e) {
    console.error('加入购物车失败', e)
  }
}

/** 立即购买 */
const handleBuyNow = async () => {
  try {
    const res = await addToCart({ productId: Number(route.params.id), quantity: quantity.value })
    if (res.code === 200) {
      // 直接跳转结算，使用新加入的购物车项
      router.push('/store/cart')
    }
  } catch (e) {
    console.error('操作失败', e)
  }
}

/** 加载评价 */
const loadReviews = async () => {
  try {
    const res = await getReviewList(route.params.id, {
      pageNum: reviewPageNum.value,
      pageSize: reviewPageSize.value
    })
    if (res.code === 200 && res.data) {
      reviewList.value = res.data.list || res.data || []
      reviewTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载评价失败', e)
  }
}

onMounted(() => {
  loadProduct()
  checkFav()
  loadReviews()
})
</script>

<style scoped>
.detail-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.detail-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}

/* 商品主体 */
.product-main {
  display: flex;
  gap: 40px;
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

/* 图片区域 */
.product-gallery {
  flex-shrink: 0;
  width: 480px;
}
.main-image-wrap {
  width: 480px;
  height: 480px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
}
.main-image {
  width: 100%;
  height: 100%;
}
.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #dcdfe6;
}
.thumb-list {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  overflow-x: auto;
}
.thumb-item {
  width: 72px;
  height: 72px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  flex-shrink: 0;
  transition: border-color 0.2s;
}
.thumb-item.active,
.thumb-item:hover {
  border-color: #1B4D6E;
}
.thumb-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 商品信息 */
.product-detail-info {
  flex: 1;
  min-width: 0;
}
.detail-name {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px;
  line-height: 1.4;
}
.detail-desc {
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
  line-height: 1.6;
}

/* 价格 */
.price-area {
  background: linear-gradient(135deg, #FFF8EE 0%, #FFF3E0 100%);
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 20px;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.price-label {
  font-size: 14px;
  color: #909399;
}
.detail-price {
  font-size: 32px;
  font-weight: 700;
  color: #C6923F;
}
.detail-original-price {
  font-size: 16px;
  color: #C0C4CC;
  text-decoration: line-through;
}

/* 属性 */
.attr-list {
  margin-bottom: 20px;
}
.attr-item {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f2f3f5;
}
.attr-label {
  width: 70px;
  color: #909399;
  font-size: 14px;
  flex-shrink: 0;
}
.attr-value {
  color: #303133;
  font-size: 14px;
}

/* 数量 */
.quantity-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-top: 10px;
}

/* 操作按钮 */
.action-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.btn-add-cart {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
  padding: 12px 32px;
  height: auto;
}
.btn-add-cart:hover {
  background-color: #164060;
  border-color: #164060;
}
.btn-buy-now {
  background-color: #C6923F;
  border-color: #C6923F;
  color: #fff;
  padding: 12px 32px;
  height: auto;
}
.btn-buy-now:hover {
  background-color: #B8842F;
  border-color: #B8842F;
  color: #fff;
}
.btn-fav {
  padding: 12px 20px;
  height: auto;
}
.btn-fav.favorited {
  color: #C6923F;
  border-color: #C6923F;
}

/* 商品故事 */
.story-section {
  margin-top: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 8px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.story-content {
  color: #606266;
  line-height: 1.8;
  font-size: 14px;
  white-space: pre-wrap;
}

/* 评价 */
.review-section {
  margin-top: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1B4D6E;
  margin: 0 0 20px;
}
.review-item {
  padding: 16px 0;
  border-bottom: 1px solid #f2f3f5;
}
.review-item:last-child { border-bottom: none; }
.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}
.review-meta {
  flex: 1;
}
.review-nickname {
  display: block;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  margin-bottom: 2px;
}
.review-time {
  color: #C0C4CC;
  font-size: 12px;
  white-space: nowrap;
}
.review-content {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 8px;
}
.review-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.review-img {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  cursor: pointer;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 16px 0 0;
}
</style>
