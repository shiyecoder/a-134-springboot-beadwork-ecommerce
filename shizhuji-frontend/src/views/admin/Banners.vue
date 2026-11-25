<template>
  <!-- 轮播图管理页面 -->
  <div class="page-container">
    <div class="search-bar">
      <el-button type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增轮播图
      </el-button>
    </div>

    <!-- 轮播图表格 -->
    <el-table :data="bannerList" stripe v-loading="loading" style="width: 100%;">
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="title" label="标题" show-overflow-tooltip />
      <el-table-column label="图片">
        <template #default="{ row }">
          <el-image :src="row.imageUrl" style="width: 120px; height: 60px; border-radius: 4px;" fit="cover"
            :preview-src-list="[row.imageUrl]" preview-teleported />
        </template>
      </el-table-column>
      <el-table-column prop="linkUrl" label="链接" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-popconfirm title="确认删除该轮播图？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑轮播图' : '新增轮播图'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="图片" prop="imageUrl">
          <ImageUpload v-model="formData.imageUrl" />
        </el-form-item>
        <el-form-item label="链接地址">
          <el-input v-model="formData.linkUrl" placeholder="请输入链接地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 轮播图管理页面
 * 支持轮播图的增删改查操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/time'
import { getBannerList, addBanner, updateBanner, deleteBanner } from '@/api/banner'
import ImageUpload from '@/components/ImageUpload.vue'

// 查询参数
const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const total = ref(0)
const loading = ref(false)
const bannerList = ref([])

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const defaultForm = { title: '', imageUrl: '', linkUrl: '', sortOrder: 0, status: 1 }
const formData = reactive({ ...defaultForm })

const formRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

/** 加载轮播图列表 */
async function loadList() {
  loading.value = true
  try {
    const res = await getBannerList(queryParams)
    bannerList.value = res.data?.list || res.data?.records || res.data || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

/** 新增 */
function handleAdd() {
  isEdit.value = false
  Object.assign(formData, { ...defaultForm })
  dialogVisible.value = true
}

/** 编辑 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id, title: row.title, imageUrl: row.imageUrl,
    linkUrl: row.linkUrl, sortOrder: row.sortOrder, status: row.status
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateBanner(formData)
      ElMessage.success('更新成功')
    } else {
      await addBanner(formData)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadList()
  } catch (e) {
    console.error(e)
  } finally {
    submitLoading.value = false
  }
}

/** 删除 */
async function handleDelete(id) {
  try {
    await deleteBanner(id)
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
.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
