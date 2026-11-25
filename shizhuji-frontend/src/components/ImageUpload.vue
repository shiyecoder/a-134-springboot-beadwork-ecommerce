<template>
  <!-- 单图上传组件 -->
  <div class="image-upload">
    <el-upload
      class="image-uploader"
      :action="action"
      :show-file-list="false"
      :on-success="handleSuccess"
      :before-upload="beforeUpload"
      :with-credentials="true"
      accept=".jpg,.jpeg,.png,.gif"
    >
      <!-- 图片预览 -->
      <img v-if="modelValue" :src="modelValue" class="upload-preview" />
      <!-- 上传按钮 -->
      <div v-else class="upload-placeholder">
        <el-icon class="upload-icon"><Plus /></el-icon>
        <span class="upload-text">上传图片</span>
      </div>
    </el-upload>
  </div>
</template>

<script setup>
/**
 * 单图上传组件
 * 支持图片预览、格式校验、大小限制
 */
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const props = defineProps({
  /** 当前图片URL */
  modelValue: {
    type: String,
    default: ''
  },
  /** 上传接口地址 */
  action: {
    type: String,
    default: '/api/upload/image'
  }
})

const emit = defineEmits(['update:modelValue'])

/** 上传前校验 */
const beforeUpload = (file) => {
  // 校验文件类型
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只能上传 JPG、PNG、GIF 格式的图片')
    return false
  }

  // 校验文件大小（最大 5MB）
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
    emit('update:modelValue', response.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}

.image-uploader :deep(.el-upload) {
  width: 148px;
  height: 148px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s;
}

.image-uploader :deep(.el-upload:hover) {
  border-color: #1B4D6E;
}

.upload-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
}

.upload-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 12px;
}
</style>
