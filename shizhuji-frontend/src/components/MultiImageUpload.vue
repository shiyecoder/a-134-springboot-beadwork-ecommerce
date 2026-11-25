<template>
  <!-- 多图上传组件 -->
  <div class="multi-image-upload">
    <el-upload
      :action="action"
      list-type="picture-card"
      :file-list="fileList"
      :on-success="handleSuccess"
      :on-remove="handleRemove"
      :before-upload="beforeUpload"
      :on-preview="handlePreview"
      :limit="limit"
      :on-exceed="handleExceed"
      :with-credentials="true"
      accept=".jpg,.jpeg,.png,.gif"
      drag
      multiple
    >
      <el-icon class="upload-icon"><Plus /></el-icon>
    </el-upload>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px" append-to-body>
      <img :src="previewUrl" class="preview-image" />
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 多图上传组件
 * 支持多图上传、拖拽上传、图片预览和删除
 */
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const props = defineProps({
  /** 已上传图片 URL 列表 */
  modelValue: {
    type: Array,
    default: () => []
  },
  /** 最大上传数量 */
  limit: {
    type: Number,
    default: 5
  },
  /** 上传接口地址 */
  action: {
    type: String,
    default: '/api/upload/image'
  }
})

const emit = defineEmits(['update:modelValue'])

// 预览状态
const previewVisible = ref(false)
const previewUrl = ref('')

/**
 * 将 URL 列表转为 el-upload 需要的 fileList 格式
 */
const fileList = computed(() => {
  return (props.modelValue || []).map((url, index) => ({
    name: `image-${index}`,
    url
  }))
})

/** 上传前校验 */
const beforeUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只能上传 JPG、PNG、GIF 格式的图片')
    return false
  }

  const maxSize = 5 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }

  return true
}

/** 上传成功回调 */
const handleSuccess = (response) => {
  if (response.code === 200 && response.data) {
    const newList = [...(props.modelValue || []), response.data]
    emit('update:modelValue', newList)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/** 删除图片 */
const handleRemove = (file) => {
  const url = file.url
  const newList = (props.modelValue || []).filter((item) => item !== url)
  emit('update:modelValue', newList)
}

/** 预览图片 */
const handlePreview = (file) => {
  previewUrl.value = file.url
  previewVisible.value = true
}

/** 超出限制提示 */
const handleExceed = () => {
  ElMessage.warning(`最多只能上传 ${props.limit} 张图片`)
}
</script>

<style scoped>
.multi-image-upload :deep(.el-upload--picture-card) {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border-color: #d9d9d9;
  transition: border-color 0.2s;
}

.multi-image-upload :deep(.el-upload--picture-card:hover) {
  border-color: #1B4D6E;
}

.multi-image-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 120px;
  height: 120px;
  border-radius: 8px;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.preview-image {
  width: 100%;
  display: block;
}
</style>
