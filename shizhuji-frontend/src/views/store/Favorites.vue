<template>
  <!-- 我的收藏页 -->
  <div class="favorites-page">
    <div class="favorites-container">
      <h1 class="page-title">我的收藏</h1>

      <!-- 商品网格 -->
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="12" :sm="8" :md="6" v-for="fav in favoriteList" :key="fav.id">
          <div class="product-card">
            <div class="product-img-wrap" @click="goDetail(fav.product?.id)">
              <img
                v-if="fav.product?.mainImage"
                :src="fav.product.mainImage"
                :alt="fav.product?.name"
                class="product-img"
              />
              <div v-else class="product-img-placeholder">
                <el-icon :size="48"><Picture /></el-icon>
              </div>
            </div>
            <div class="product-info">
              <h3 class="product-name" @click="goDetail(fav.product?.id)">{{ fav.product?.name || '商品已下架' }}</h3>
              <div class="product-price-row">
                <span class="product-price">&yen;{{ fav.product?.price || 0 }}</span>
                <span class="product-original-price" v-if="fav.product?.originalPrice && fav.product.originalPrice > fav.product.price">
                  &yen;{{ fav.product.originalPrice }}
                </span>
              </div>
              <div class="product-bottom">
                <span class="product-sales">已售 {{ fav.product?.sales || 0 }} 件</span>
                <el-button type="danger" link size="small" @click="handleRemove(fav)" class="btn-remove">
                  <el-icon><Delete /></el-icon> 取消收藏
                </el-button>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty v-if="!loading && favoriteList.length === 0" description="暂无收藏" :image-size="120">
        <el-button type="primary" @click="$router.push('/store/products')">去逛逛</el-button>
      </el-empty>

      <!-- 分页 -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 36]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadFavorites"
          @current-change="loadFavorites"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 我的收藏页
 * 展示收藏的商品，支持取消收藏、分页
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavoriteList, deleteFavorite } from '@/api/favorite'
import { Picture, Delete } from '@element-plus/icons-vue'

const router = useRouter()

const favoriteList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

/** 加载收藏列表 */
const loadFavorites = async () => {
  loading.value = true
  try {
    const res = await getFavoriteList({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if (res.code === 200 && res.data) {
      favoriteList.value = res.data.list || res.data || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载收藏失败', e)
  } finally {
    loading.value = false
  }
}

/** 跳转详情 */
const goDetail = (id) => {
  if (id) router.push(`/store/product/${id}`)
}

/** 取消收藏 */
const handleRemove = async (fav) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteFavorite(fav.id)
    ElMessage.success('已取消收藏')
    loadFavorites()
  } catch {
    // 用户取消
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorites-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.favorites-container {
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

/* 商品卡片 */
.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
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
  cursor: pointer;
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
  font-size: 14px; color: #303133; cursor: pointer;
  margin: 0 0 8px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.product-name:hover { color: #1B4D6E; }
.product-price-row { display: flex; align-items: baseline; gap: 6px; }
.product-price { font-size: 18px; font-weight: 700; color: #C6923F; }
.product-original-price { font-size: 12px; color: #C0C4CC; text-decoration: line-through; }
.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}
.product-sales { font-size: 12px; color: #909399; }
.btn-remove { font-size: 12px; }

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 24px 0;
}
</style>
