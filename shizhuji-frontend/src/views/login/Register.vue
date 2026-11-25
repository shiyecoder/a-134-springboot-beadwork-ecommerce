<template>
  <div class="register-page">
    <!-- 左侧装饰区域 -->
    <div class="register-decor">
      <div class="decor-content">
        <h1 class="decor-brand">拾珠记</h1>
        <p class="decor-tagline">传承文化，品味生活</p>
        <div class="decor-divider">
          <span class="divider-dot"></span>
          <span class="divider-line"></span>
          <span class="divider-dot"></span>
        </div>
        <p class="decor-desc">加入我们，开启珠串之旅</p>
      </div>
      <div class="decor-circle decor-circle--1"></div>
      <div class="decor-circle decor-circle--2"></div>
      <div class="decor-circle decor-circle--3"></div>
    </div>

    <!-- 右侧注册表单 -->
    <div class="register-form-area">
      <div class="form-container">
        <h2 class="form-title">创建账户</h2>
        <p class="form-subtitle">注册账号，享受专属购物体验</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          @keyup.enter="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名（3-20个字符）"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码（4-20个字符）"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item prop="nickname">
            <el-input
              v-model="form.nickname"
              placeholder="请输入昵称（选填）"
              :prefix-icon="UserFilled"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
            >
              注 册
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">已有账号？</span>
          <router-link to="/login" class="footer-link">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 注册页面
 * 提供用户注册功能，包含表单验证
 */
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: ''
})

/** 自定义验证：确认密码 */
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, max: 20, message: '密码长度为4-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { max: 20, message: '昵称最多20个字符', trigger: 'blur' }
  ]
}

/** 处理注册 */
const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await register({
        username: form.username,
        password: form.password,
        nickname: form.nickname || undefined
      })
      if (res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      }
    } catch {
      // 错误已在请求拦截器中统一处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* ========== 页面容器 ========== */
.register-page {
  display: flex;
  min-height: 100vh;
  background-color: #ffffff;
}

/* ========== 左侧装饰 ========== */
.register-decor {
  flex: 0 0 45%;
  background:
    linear-gradient(135deg, rgba(27, 77, 110, 0.68) 0%, rgba(44, 122, 123, 0.58) 100%),
    url('../../assets/images/shizhuji-auth-bg.png') center/cover no-repeat;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.decor-content {
  text-align: center;
  position: relative;
  z-index: 2;
}

.decor-brand {
  font-size: 52px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 8px;
  font-family: 'STZhongsong', 'SimSun', serif;
  margin-bottom: 16px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.12);
}

.decor-tagline {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.85);
  letter-spacing: 6px;
  margin-bottom: 28px;
}

.decor-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 28px;
}

.divider-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #C6923F;
}

.divider-line {
  width: 60px;
  height: 1px;
  background-color: rgba(198, 146, 63, 0.6);
}

.decor-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  letter-spacing: 3px;
}

.decor-circle {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.06);
}

.decor-circle--1 {
  width: 400px;
  height: 400px;
  top: -120px;
  left: -100px;
}

.decor-circle--2 {
  width: 300px;
  height: 300px;
  bottom: -80px;
  right: -60px;
}

.decor-circle--3 {
  width: 180px;
  height: 180px;
  bottom: 20%;
  left: 10%;
  background-color: rgba(255, 255, 255, 0.02);
}

/* ========== 右侧表单 ========== */
.register-form-area {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-container {
  width: 100%;
  max-width: 380px;
}

.form-title {
  font-size: 28px;
  font-weight: 600;
  color: #2C3E50;
  margin-bottom: 8px;
}

.form-subtitle {
  font-size: 14px;
  color: #8E9AAF;
  margin-bottom: 36px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 4px 12px;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1B4D6E inset;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #1B4D6E, #2C7A7B);
  border: none;
  margin-top: 8px;
}

.register-btn:hover {
  background: linear-gradient(135deg, #164160, #256969);
}

/* 底部链接 */
.form-footer {
  text-align: center;
  margin-top: 24px;
}

.footer-text {
  color: #8E9AAF;
  font-size: 14px;
}

.footer-link {
  color: #1B4D6E;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  margin-left: 4px;
}

.footer-link:hover {
  color: #2C7A7B;
  text-decoration: underline;
}

@media (max-width: 768px) {
  .register-decor {
    display: none;
  }
}
</style>
