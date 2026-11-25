/**
 * 文件上传 API
 * 处理图片等文件的上传
 */
import request from '../utils/request'

/**
 * 上传图片文件
 * @param {File} file - 要上传的图片文件对象
 * @returns {Promise} 返回上传结果，包含图片访问地址
 */
export function uploadImage(file) {
  // 使用 FormData 封装文件数据
  const formData = new FormData()
  formData.append('file', file)

  return request.post('/api/upload/image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
