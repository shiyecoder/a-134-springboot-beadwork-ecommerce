<template>
  <!-- 商品管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="queryParams.keyword" placeholder="搜索商品名称" clearable
        style="width: 200px;" @keyup.enter="handleSearch">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="queryParams.categoryId" placeholder="选择分类" clearable style="width: 160px; margin-left: 12px;">
        <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
      <el-select v-model="queryParams.status" placeholder="商品状态" clearable style="width: 130px; margin-left: 12px;">
        <el-option label="上架中" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="handleSearch" style="margin-left: 12px;">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button type="success" @click="handleAdd" style="margin-left: auto;">
        <el-icon><Plus /></el-icon> 新增商品
      </el-button>
    </div>

    <!-- 商品表格 -->
    <el-table :data="productList" stripe v-loading="loading" style="width: 100%;">
      <el-table-column prop="id" label="ID" />
      <el-table-column label="主图">
        <template #default="{ row }">
          <el-image :src="row.mainImage" style="width: 60px; height: 60px; border-radius: 4px;" fit="cover" :preview-src-list="[row.mainImage]" preview-teleported />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" />
      <el-table-column label="售价">
        <template #default="{ row }">
          <span style="color: #C6923F; font-weight: 600;">¥{{ row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" />
      <el-table-column prop="sales" label="销量" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button :type="row.status === 1 ? 'warning' : 'success'" link size="small" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-popconfirm title="确认删除该商品？" @confirm="handleDelete(row.id)">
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="formData.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%;">
                <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="售价" prop="price">
              <el-input-number v-model="formData.price" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价">
              <el-input-number v-model="formData.originalPrice" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="formData.stock" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="formData.brand" placeholder="请输入品牌" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="产地">
              <el-input v-model="formData.origin" placeholder="请输入产地" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="材质">
              <el-input v-model="formData.material" placeholder="请输入材质" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="规格">
          <el-input v-model="formData.specification" placeholder="请输入规格" />
        </el-form-item>
        <el-form-item label="主图" prop="mainImage">
          <ImageUpload v-model="formData.mainImage" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="产品故事">
          <el-input v-model="formData.story" type="textarea" :rows="3" placeholder="请输入产品故事/文化背景" />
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
 * 商品管理页面
 * 支持商品的增删改查、上下架操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/time'
import { getProductList, addProduct, updateProduct, deleteProduct } from '@/api/product'
import { getCategoryList } from '@/api/category'
import ImageUpload from '@/components/ImageUpload.vue'

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: '',
  status: ''
})
const total = ref(0)
const loading = ref(false)
const productList = ref([])
const categoryList = ref([])

// 对话框相关
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

// 表单数据
const defaultForm = {
  name: '', categoryId: '', price: 0, originalPrice: 0, stock: 0,
  brand: '', origin: '', material: '', specification: '',
  mainImage: '', description: '', story: '', status: 1
}
const formData = reactive({ ...defaultForm })

// 表单验证规则
const formRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  mainImage: [{ required: true, message: '请上传主图', trigger: 'change' }]
}

/** 加载商品列表 */
async function loadList() {
  loading.value = true
  try {
    const res = await getProductList(queryParams)
    productList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

/** 加载分类列表 */
async function loadCategories() {
  try {
    const res = await getCategoryList({ pageNum: 1, pageSize: 100 })
    categoryList.value = res.data?.list || res.data?.records || res.data || []
  } catch (e) {
    console.error(e)
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadList()
}

/** 重置搜索 */
function resetSearch() {
  queryParams.keyword = ''
  queryParams.categoryId = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadList()
}

/** 新增商品 */
function handleAdd() {
  isEdit.value = false
  Object.assign(formData, { ...defaultForm })
  dialogVisible.value = true
}

/** 编辑商品 */
function handleEdit(row) {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id, name: row.name, categoryId: row.categoryId,
    price: row.price, originalPrice: row.originalPrice, stock: row.stock,
    brand: row.brand, origin: row.origin, material: row.material,
    specification: row.specification, mainImage: row.mainImage,
    description: row.description, story: row.story, status: row.status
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
      await updateProduct(formData)
      ElMessage.success('更新成功')
    } else {
      await addProduct(formData)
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

/** 切换上下架状态 */
async function handleToggleStatus(row) {
  try {
    await updateProduct({ id: row.id, status: row.status === 1 ? 0 : 1 })
    ElMessage.success('操作成功')
    loadList()
  } catch (e) {
    console.error(e)
  }
}

/** 删除商品 */
async function handleDelete(id) {
  try {
    await deleteProduct(id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadList()
  loadCategories()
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
  gap: 0;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
