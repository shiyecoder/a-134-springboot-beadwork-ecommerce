<template>
  <!-- 评价管理页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">评价管理</h3>
    </div>

    <!-- 评价表格 -->
    <el-table :data="reviewList" stripe v-loading="loading" style="width: 100%;">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="userId" label="用户ID" />
      <el-table-column prop="productId" label="商品ID" />
      <el-table-column label="评分">
        <template #default="{ row }">
          <el-rate :model-value="row.rating" disabled show-score text-color="#C6923F" />
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
      <el-table-column label="评价图片">
        <template #default="{ row }">
          <div v-if="row.images" class="review-images">
            <el-image
              v-for="(img, idx) in parseImages(row.images)"
              :key="idx"
              :src="img"
              style="width: 40px; height: 40px; border-radius: 4px; margin-right: 4px;"
              fit="cover"
              :preview-src-list="parseImages(row.images)"
              preview-teleported
            />
          </div>
          <span v-else style="color: #999;">无</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-popconfirm title="确认删除该评价？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadList"
        @current-change="loadList"
      />
    </div>
  </div>
</template>

<script setup>
/**
 * 评价管理页面
 * 支持评价的查看和删除操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { formatTime } from '@/utils/time'
import { getAdminReviewList, deleteReview } from '@/api/review'

// 查询参数
const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const total = ref(0)
const loading = ref(false)
const reviewList = ref([])

/** 解析图片字符串为数组 */
function parseImages(images) {
  if (!images) return []
  if (Array.isArray(images)) return images
  return images.split(',').filter(Boolean)
}

/** 加载评价列表 */
async function loadList() {
  loading.value = true
  try {
    const res = await getAdminReviewList(queryParams)
    reviewList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

/** 删除评价 */
async function handleDelete(id) {
  try {
    await deleteReview(id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
}
.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #1B4D6E;
  margin: 0;
}
.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
