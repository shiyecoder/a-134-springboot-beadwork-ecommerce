<template>
  <!-- 订单管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.orderNo" placeholder="搜索订单编号" clearable
        style="width: 220px;" @keyup.enter="handleSearch">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="queryParams.status" placeholder="订单状态" clearable style="width: 140px; margin-left: 12px;">
        <el-option label="待付款" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="待收货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
        <el-option label="退款中" :value="5" />
      </el-select>
      <el-button type="primary" @click="handleSearch" style="margin-left: 12px;">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 订单表格 -->
    <el-table :data="orderList" stripe v-loading="loading" style="width: 100%;">
      <el-table-column prop="orderNo" label="订单编号" show-overflow-tooltip />
      <el-table-column prop="userId" label="用户ID" />
      <el-table-column label="商品总额">
        <template #default="{ row }">¥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column label="实付金额">
        <template #default="{ row }">
          <span style="color: #C6923F; font-weight: 600;">¥{{ row.payAmount }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="statusTypeMap[row.status]" size="small">{{ statusTextMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
          <!-- 待发货: 确认发货 -->
          <el-popconfirm v-if="row.status === 1" title="确认发货？" @confirm="handleShip(row.id)">
            <template #reference>
              <el-button type="success" link size="small">确认发货</el-button>
            </template>
          </el-popconfirm>
          <!-- 退款中: 同意退款 -->
          <el-popconfirm v-if="row.status === 5" title="确认同意退款？" @confirm="handleRefund(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">同意退款</el-button>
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

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <div class="detail-header" v-if="currentOrder">
        <p><strong>订单编号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>下单时间：</strong>{{ formatTime(currentOrder.createTime) }}</p>
        <p><strong>订单状态：</strong>
          <el-tag :type="statusTypeMap[currentOrder.status]" size="small">{{ statusTextMap[currentOrder.status] }}</el-tag>
        </p>
        <p><strong>总金额：</strong><span style="color: #C6923F;">¥{{ currentOrder.totalAmount }}</span>
          &nbsp;&nbsp;<strong>实付：</strong><span style="color: #C6923F;">¥{{ currentOrder.payAmount }}</span></p>
      </div>
      <el-divider />
      <el-table :data="currentOrder?.items || currentOrder?.orderItems || []" stripe>
        <el-table-column prop="productName" label="商品名称" show-overflow-tooltip />
        <el-table-column label="商品图片">
          <template #default="{ row }">
            <el-image :src="row.productImage" style="width: 50px; height: 50px; border-radius: 4px;" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column label="单价">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column label="小计">
          <template #default="{ row }">¥{{ row.totalPrice }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 订单管理页面
 * 支持查询订单、发货、退款等操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/time'
import { getAdminOrderList, getAdminOrderDetail, shipOrder, refundOrder } from '@/api/order'

// 状态映射
const statusTextMap = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '退款中' }
const statusTypeMap = { 0: 'info', 1: 'warning', 2: '', 3: 'success', 4: 'info', 5: 'danger' }

// 查询参数
const queryParams = reactive({ pageNum: 1, pageSize: 10, orderNo: '', status: '' })
const total = ref(0)
const loading = ref(false)
const orderList = ref([])

// 订单详情
const detailVisible = ref(false)
const currentOrder = ref(null)

/** 加载订单列表 */
async function loadList() {
  loading.value = true
  try {
    const res = await getAdminOrderList(queryParams)
    orderList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadList()
}

/** 重置 */
function resetSearch() {
  queryParams.orderNo = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadList()
}

/** 查看订单详情 */
async function handleViewDetail(row) {
  try {
    const res = await getAdminOrderDetail(row.id)
    currentOrder.value = res.data || row
  } catch (e) {
    // 如果详情接口不可用，使用列表行数据
    currentOrder.value = row
  }
  detailVisible.value = true
}

/** 确认发货 */
async function handleShip(id) {
  try {
    await shipOrder(id)
    ElMessage.success('发货成功')
    loadList()
  } catch (e) {
    console.error(e)
  }
}

/** 同意退款 */
async function handleRefund(id) {
  try {
    await refundOrder(id)
    ElMessage.success('退款成功')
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
.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
.detail-header p {
  margin: 8px 0;
  font-size: 14px;
  color: #333;
}
</style>
