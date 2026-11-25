<template>
  <!-- 商品列表页 -->
  <div class="products-page">
    <div class="products-container">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索珠串商品..."
          clearable
          :prefix-icon="Search"
          @keyup.enter="handleSearch"
          style="max-width: 480px;"
        >
          <template #append>
            <el-button @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>

      <!-- 分类筛选 -->
      <div class="filter-bar">
        <div class="category-tabs">
          <span class="filter-label">分类：</span>
          <el-button
            v-for="cat in allCategories"
            :key="cat.id"
            :type="currentCategoryId === cat.id ? 'primary' : ''"
            :class="{ 'active-cat': currentCategoryId === cat.id }"
            text
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </el-button>
        </div>
        <div class="sort-options">
          <span class="filter-label">排序：</span>
          <el-button
            v-for="opt in sortOptions"
            :key="opt.value"
            :type="currentSort === opt.value ? 'primary' : ''"
            text
            @click="changeSort(opt.value)"
          >
            {{ opt.label }}
          </el-button>
        </div>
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
      <el-empty v-if="!loading && productList.length === 0" description="未找到相关商品" />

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
    </div>
  </div>
</template>

<script setup>
/**
 * 商品列表页
 * 支持分类筛选、排序、搜索、分页
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProductList } from '@/api/product'
import { getCategoryList } from '@/api/category'
import { Search, Picture } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 分类数据
const categories = ref([])
// 带"全部"的分类列表
const allCategories = computed(() => [{ id: null, name: '全部' }, ...categories.value])
const currentCategoryId = ref(null)

// 排序选项
const sortOptions = [
  { label: '默认', value: '' },
  { label: '价格升序', value: 'price_asc' },
  { label: '价格降序', value: 'price_desc' },
  { label: '销量优先', value: 'sales_desc' }
]
const currentSort = ref('')

// 商品数据
const productList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)
const keyword = ref('')

/** 加载分类 */
const loadCategories = async () => {
  try {
    const res = await getCategoryList({ pageNum: 1, pageSize: 50 })
    if (res.code === 200) {
      categories.value = res.data?.list || res.data || []
    }
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

/** 加载商品 */
const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: 1
    }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (currentCategoryId.value) params.categoryId = currentCategoryId.value
    if (currentSort.value) params.orderBy = currentSort.value

    const res = await getProductList(params)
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

/** 搜索 */
const handleSearch = () => {
  pageNum.value = 1
  loadProducts()
}

/** 选择分类 */
const selectCategory = (id) => {
  currentCategoryId.value = id
  pageNum.value = 1
  loadProducts()
}

/** 切换排序 */
const changeSort = (sort) => {
  currentSort.value = sort
  pageNum.value = 1
  loadProducts()
}

/** 跳转详情 */
const goDetail = (id) => {
  router.push(`/store/product/${id}`)
}

// 监听路由参数变化
watch(() => route.query, (q) => {
  if (q.keyword) keyword.value = q.keyword
  if (q.categoryId) currentCategoryId.value = Number(q.categoryId)
  pageNum.value = 1
  loadProducts()
}, { immediate: false })

onMounted(() => {
  // 读取路由参数
  if (route.query.keyword) keyword.value = route.query.keyword
  if (route.query.categoryId) currentCategoryId.value = Number(route.query.categoryId)
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.products-page {
  background-color: #FAFBFC;
  min-height: 80vh;
}
.products-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}

/* 搜索栏 */
.search-bar {
  margin-bottom: 20px;
}
.search-bar :deep(.el-input-group__append) {
  background-color: #1B4D6E;
  color: #fff;
  border-color: #1B4D6E;
}

/* 筛选栏 */
.filter-bar {
  background: #fff;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
}
.category-tabs,
.sort-options {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  margin-bottom: 8px;
}
.sort-options {
  margin-bottom: 0;
}
.filter-label {
  font-size: 14px;
  color: #606266;
  margin-right: 8px;
  white-space: nowrap;
}
.active-cat {
  font-weight: 600;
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
  top: 0; left: 0;
  width: 100%; height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}
.product-card:hover .product-img { transform: scale(1.05); }
.product-img-placeholder {
  position: absolute;
  top: 0; left: 0;
  width: 100%; height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #dcdfe6;
}
.product-info { padding: 14px; }
.product-name {
  font-size: 14px; color: #303133;
  margin: 0 0 8px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.product-price-row { display: flex; align-items: baseline; gap: 6px; }
.product-price { font-size: 18px; font-weight: 700; color: #C6923F; }
.product-original-price { font-size: 12px; color: #C0C4CC; text-decoration: line-through; }
.product-sales { font-size: 12px; color: #909399; margin-top: 4px; }

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}
</style>
