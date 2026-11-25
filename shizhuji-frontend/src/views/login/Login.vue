<template>
  <div class="login-page">
    <!-- 左侧装饰区域 -->
    <div class="login-decor">
      <div class="decor-content">
        <!-- 品牌标识 -->
        <h1 class="decor-brand">拾珠记</h1>
        <p class="decor-tagline">传承文化，品味生活</p>
        <!-- 装饰线条 -->
        <div class="decor-divider">
          <span class="divider-dot"></span>
          <span class="divider-line"></span>
          <span class="divider-dot"></span>
        </div>
        <p class="decor-desc">甄选天然珠串 · 匠心手工制作</p>
      </div>
      <!-- 背景装饰圆圈 -->
      <div class="decor-circle decor-circle--1"></div>
      <div class="decor-circle decor-circle--2"></div>
      <div class="decor-circle decor-circle--3"></div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-form-area">
      <div class="form-container">
        <h2 class="form-title">欢迎回来</h2>
        <p class="form-subtitle">登录您的账户继续购物之旅</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <span class="footer-text">没有账号？</span>
          <router-link to="/register" class="footer-link">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 登录页面
 * 提供用户名密码登录功能
 */
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, message: '密码长度不能少于4个字符', trigger: 'blur' }
  ]
}

/** 处理登录 */
const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login({
        username: form.username,
        password: form.password
      })
      if (res.code === 200) {
        // 保存用户信息
        userStore.setUser(res.data)
        ElMessage.success('登录成功')
        // 优先跳回原目标页；无目标时按角色分流
        const redirect = typeof route.query.redirect === 'string'
          ? route.query.redirect
          : ''
        const roleDefaultPath = res.data?.role === 'ADMIN'
          ? '/admin/dashboard'
          : '/store/home'
        const targetPath = (redirect && redirect !== '/login' && redirect !== '/register')
          ? redirect
          : roleDefaultPath
        router.push(targetPath)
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
.login-page {
  display: flex;
  min-height: 100vh;
  background-color: #ffffff;
}

/* ========== 左侧装饰 ========== */
.login-decor {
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

/* 背景装饰圆圈 */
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
.login-form-area {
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

/* 表单样式 */
:deep(.el-input__wrapper) {
  border-radius: 8px;
  padding: 4px 12px;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1B4D6E inset;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1B4D6E;
  border-color: #1B4D6E;
}

:deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1B4D6E;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  font-size: 16px;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #1B4D6E, #2C7A7B);
  border: none;
}

.login-btn:hover {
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

/* ========== 响应式 ========== */
@media (max-width: 768px) {
  .login-decor {
    display: none;
  }
}
</style>
