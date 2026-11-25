<template>
  <!-- 收货地址管理页 -->
  <div class="address-page">
    <div class="address-container">
      <div class="page-header">
        <h1 class="page-title">收货地址</h1>
        <el-button type="primary" @click="openAddDialog" class="btn-add">
          <el-icon><Plus /></el-icon> 新增地址
        </el-button>
      </div>

      <!-- 地址列表 -->
      <div class="address-list" v-loading="loading">
        <div
          class="address-card"
          v-for="addr in addressList"
          :key="addr.id"
          :class="{ 'is-default': addr.isDefault === 1 }"
        >
          <div class="address-card-main">
            <div class="address-card-top">
              <span class="addr-name">{{ addr.receiverName }}</span>
              <span class="addr-phone">{{ addr.phone }}</span>
              <el-tag v-if="addr.isDefault === 1" size="small" type="warning">默认</el-tag>
            </div>
            <div class="addr-detail">
              {{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detailAddress }}
            </div>
          </div>
          <div class="address-card-actions">
            <el-button type="primary" link size="small" @click="handleEdit(addr)">编辑</el-button>
            <el-button v-if="addr.isDefault !== 1" type="primary" link size="small" @click="handleSetDefault(addr)">设为默认</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(addr)">删除</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && addressList.length === 0" description="暂无收货地址" />
    </div>

    <!-- 新增 / 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑地址' : '新增地址'" width="560px">
      <el-form :model="addrForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addrForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="addrForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <el-input v-model="addrForm.province" placeholder="省份" />
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="addrForm.city" placeholder="城市" />
        </el-form-item>
        <el-form-item label="区/县" prop="district">
          <el-input v-model="addrForm.district" placeholder="区/县" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="addrForm.detailAddress" type="textarea" :rows="2" placeholder="街道、门牌号等" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addrForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting" class="btn-save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 收货地址管理页
 * 增删改查、设默认
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, addAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/address'
import { Plus } from '@element-plus/icons-vue'

const addressList = ref([])
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitting = ref(false)

// 表单
const defaultForm = {
  receiverName: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
}
const addrForm = reactive({ ...defaultForm })

// 校验规则
const rules = {
  receiverName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区/县', trigger: 'blur' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

/** 加载地址列表 */
const loadAddresses = async () => {
  loading.value = true
  try {
    const res = await getAddressList()
    if (res.code === 200) {
      addressList.value = res.data || []
    }
  } catch (e) {
    console.error('加载地址失败', e)
  } finally {
    loading.value = false
  }
}

/** 打开新增对话框 */
const openAddDialog = () => {
  isEdit.value = false
  Object.assign(addrForm, { ...defaultForm })
  dialogVisible.value = true
}

/** 编辑 */
const handleEdit = (addr) => {
  isEdit.value = true
  Object.assign(addrForm, {
    id: addr.id,
    receiverName: addr.receiverName,
    phone: addr.phone,
    province: addr.province,
    city: addr.city,
    district: addr.district,
    detailAddress: addr.detailAddress,
    isDefault: addr.isDefault
  })
  dialogVisible.value = true
}

/** 提交表单 */
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateAddress({ ...addrForm })
    } else {
      await addAddress({ ...addrForm })
    }
    ElMessage.success(isEdit.value ? '修改成功' : '添加成功')
    dialogVisible.value = false
    loadAddresses()
  } catch (e) {
    console.error('保存地址失败', e)
  } finally {
    submitting.value = false
  }
}

/** 删除 */
const handleDelete = async (addr) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', { type: 'warning' })
    await deleteAddress(addr.id)
    ElMessage.success('已删除')
    loadAddresses()
  } catch { /* 用户取消 */ }
}

/** 设为默认 */
const handleSetDefault = async (addr) => {
  try {
    await setDefaultAddress(addr.id)
    ElMessage.success('已设为默认地址')
    loadAddresses()
  } catch (e) {
    console.error('设置默认失败', e)
  }
}

onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.address-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.address-container {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1B4D6E;
  margin: 0;
}
.btn-add {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
}
.btn-add:hover {
  background-color: #164060;
  border-color: #164060;
}

/* 地址卡片 */
.address-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  border: 2px solid transparent;
  transition: all 0.2s;
}
.address-card:hover {
  box-shadow: 0 4px 16px rgba(27,77,110,0.08);
}
.address-card.is-default {
  border-color: #C6923F;
  background: #FFFBF5;
}
.address-card-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.addr-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.addr-phone {
  font-size: 14px;
  color: #606266;
}
.addr-detail {
  font-size: 14px;
  color: #909399;
}
.address-card-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}
.btn-save {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
}
.btn-save:hover {
  background-color: #164060;
  border-color: #164060;
}
</style>
