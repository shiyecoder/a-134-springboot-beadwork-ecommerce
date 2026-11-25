<template>
  <!-- 商城首页 -->
  <div class="home-page">
    <!-- 轮播图区域 -->
    <section class="banner-section" v-if="bannerList.length">
      <el-carousel height="400px" :interval="5000" arrow="hover" indicator-position="outside">
        <el-carousel-item v-for="banner in bannerList" :key="banner.id">
          <div class="banner-item" @click="handleBannerClick(banner)">
            <img :src="banner.imageUrl" :alt="banner.title" class="banner-img" />
            <div class="banner-overlay" v-if="banner.title">
              <h2 class="banner-title">{{ banner.title }}</h2>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 搜索区域 -->
    <section class="search-section">
      <div class="search-wrapper">
        <el-input
          v-model="keyword"
          placeholder="搜索珠串、手链、项链..."
          size="large"
          clearable
          :prefix-icon="Search"
          @keyup.enter="handleSearch"
          class="home-search"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
    </section>

    <!-- 分类导航 -->
    <section class="category-section" v-if="categoryList.length">
      <div class="section-header">
        <h2 class="section-title">商品分类</h2>
      </div>
      <div class="category-nav">
        <div
          v-for="cat in categoryList"
          :key="cat.id"
          class="category-item"
          @click="goCategory(cat.id)"
        >
          <el-icon :size="28"><Grid /></el-icon>
          <span>{{ cat.name }}</span>
        </div>
      </div>
    </section>

    <!-- 商品推荐 -->
    <section class="product-section">
      <div class="section-header">
        <h2 class="section-title">精选好物</h2>
        <router-link to="/store/products" class="view-all">查看全部 &rarr;</router-link>
      </div>

      <!-- 商品网格 -->
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="12" :sm="8" :md="6" v-for="product in productList" :key="product.id">
          <div class="product-card" @click="goDetail(product.id)">
            <div class="product-img-wrap">
              <img
                v-if="product.mainImage"
                :src="product.mainImage"
                :alt="product.name"
                class="product-img"
              />
              <div v-else class="product-img-placeholder">
                <el-icon :size="48"><Picture /></el-icon>
              </div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <div class="product-price-row">
                <span class="product-price">&yen;{{ product.price }}</span>
                <span class="product-original-price" v-if="product.originalPrice && product.originalPrice > product.price">
                  &yen;{{ product.originalPrice }}
                </span>
              </div>
              <div class="product-sales">已售 {{ product.sales || 0 }} 件</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty v-if="!loading && productList.length === 0" description="暂无商品" />

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 36]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadProducts"
          @current-change="loadProducts"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
/**
 * 商城首页
 * 展示轮播图、分类导航、推荐商品
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getProductList } from '@/api/product'
import { getCategoryList } from '@/api/category'
import { getBannerList } from '@/api/banner'
import { Search, Grid, Picture } from '@element-plus/icons-vue'

const router = useRouter()

// 轮播图数据
const bannerList = ref([])
// 分类数据
const categoryList = ref([])
// 商品数据
const productList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)
// 搜索关键词
const keyword = ref('')

/** 加载轮播图 */
const loadBanners = async () => {
  try {
    const res = await getBannerList({ pageNum: 1, pageSize: 10 })
    if (res.code === 200) {
      // 兼容分页和直接返回列表两种格式
      bannerList.value = res.data?.list || res.data || []
    }
  } catch (e) {
    console.error('加载轮播图失败', e)
  }
}

/** 加载分类列表 */
const loadCategories = async () => {
  try {
    const res = await getCategoryList({ pageNum: 1, pageSize: 50 })
    if (res.code === 200) {
      categoryList.value = res.data?.list || res.data || []
    }
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

/** 加载商品列表 */
const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      status: 1,
      orderBy: 'sales_desc'
    })
    if (res.code === 200 && res.data) {
      productList.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载商品失败', e)
  } finally {
    loading.value = false
  }
}

/** 搜索商品 */
const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ path: '/store/products', query: { keyword: keyword.value.trim() } })
  }
}

/** 跳转分类页 */
const goCategory = (categoryId) => {
  router.push({ path: '/store/products', query: { categoryId } })
}

/** 跳转商品详情 */
const goDetail = (id) => {
  router.push(`/store/product/${id}`)
}

/** 处理轮播图点击 */
const handleBannerClick = (banner) => {
  if (banner.linkUrl) {
    router.push(banner.linkUrl)
  }
}

onMounted(() => {
  loadBanners()
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
/* 首页容器 */
.home-page {
  background-color: #FAFBFC;
  min-height: 100vh;
}

/* 轮播图 */
.banner-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 16px 24px 0;
}
.banner-item {
  position: relative;
  width: 100%;
  height: 400px;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
}
.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24px 32px;
  background: linear-gradient(transparent, rgba(0,0,0,0.5));
}
.banner-title {
  color: #fff;
  font-size: 24px;
  font-weight: 600;
}

/* 搜索区域 */
.search-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px 24px 0;
}
.search-wrapper {
  max-width: 640px;
  margin: 0 auto;
}
.home-search :deep(.el-input-group__append) {
  background-color: #1B4D6E;
  color: #fff;
  border-color: #1B4D6E;
}
.home-search :deep(.el-input-group__append:hover) {
  background-color: #164060;
}

/* 分类导航 */
.category-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px 24px 0;
}
.category-nav {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
}
.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  min-width: 80px;
  padding: 16px 12px;
  background: #fff;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  color: #606266;
}
.category-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(27,77,110,0.12);
  color: #1B4D6E;
}
.category-item span {
  font-size: 13px;
  white-space: nowrap;
}

/* 通用区块标题 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #1B4D6E;
  position: relative;
  padding-left: 14px;
}
.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  bottom: 4px;
  width: 4px;
  background: #C6923F;
  border-radius: 2px;
}
.view-all {
  color: #2C7A7B;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s;
}
.view-all:hover {
  color: #1B4D6E;
}

/* 商品区域 */
.product-section {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}

/* 商品卡片 */
.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(27,77,110,0.12);
}
.product-img-wrap {
  position: relative;
  width: 100%;
  padding-top: 100%;
  background: #f5f5f5;
  overflow: hidden;
}
.product-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.product-card:hover .product-img {
  transform: scale(1.05);
}
.product-img-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #dcdfe6;
}
.product-info {
  padding: 14px;
}
.product-name {
  font-size: 14px;
  color: #303133;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-price-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
}
.product-price {
  font-size: 18px;
  font-weight: 700;
  color: #C6923F;
}
.product-original-price {
  font-size: 12px;
  color: #C0C4CC;
  text-decoration: line-through;
}
.product-sales {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}
</style>
