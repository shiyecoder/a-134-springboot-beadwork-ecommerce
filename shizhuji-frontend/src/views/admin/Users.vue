<template>
  <!-- 用户管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.keyword" placeholder="搜索用户名/昵称" clearable
        style="width: 200px;" @keyup.enter="handleSearch">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="queryParams.status" placeholder="用户状态" clearable style="width: 130px; margin-left: 12px;">
        <el-option label="正常" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch" style="margin-left: 12px;">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 用户表格 -->
    <el-table :data="userList" stripe v-loading="loading" style="width: 100%;">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column label="角色">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : ''" size="small">
            {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            @change="(val) => handleToggleStatus(row, val)"
            active-text="正常"
            inactive-text="禁用"
            :disabled="row.role === 'ADMIN'"
          />
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" />
      <el-table-column label="注册时间">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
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
 * 用户管理页面
 * 支持用户查询、状态切换等操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/time'
import { getUserList, updateUserStatus } from '@/api/user'

// 查询参数
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const total = ref(0)
const loading = ref(false)
const userList = ref([])

/** 加载用户列表 */
async function loadList() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    userList.value = res.data?.list || res.data?.records || []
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
  queryParams.keyword = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadList()
}

/** 切换用户状态 */
async function handleToggleStatus(row, val) {
  try {
    await updateUserStatus({ id: row.id, status: val ? 1 : 0 })
    ElMessage.success('操作成功')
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
</style>
