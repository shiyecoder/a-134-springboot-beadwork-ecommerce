<template>
  <!-- 前台商城主布局 -->
  <div class="store-layout">
    <!-- 顶部导航栏 -->
    <header class="store-header">
      <div class="header-inner">
        <!-- 左侧：品牌 Logo + 导航 -->
        <div class="header-left">
          <router-link to="/store/home" class="brand-link">
            <span class="brand-name">拾珠记</span>
          </router-link>
          <nav class="main-nav">
            <router-link to="/store/home" class="nav-item" active-class="nav-item--active">首页</router-link>
            <router-link to="/store/products" class="nav-item" active-class="nav-item--active">全部商品</router-link>
          </nav>
        </div>

        <!-- 中间：搜索框 -->
        <div class="header-center">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索珠串、手链、项链..."
            class="search-input"
            :prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
          />
        </div>

        <!-- 右侧：购物车 + 用户信息 -->
        <div class="header-right">
          <!-- 购物车图标 -->
          <router-link to="/store/cart" class="cart-link">
            <el-badge :value="cartCount" :hidden="cartCount === 0" :max="99">
              <el-icon :size="22"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>

          <!-- 已登录：显示用户下拉菜单 -->
          <el-dropdown v-if="userStore.isLoggedIn" trigger="click" @command="handleUserCommand">
            <span class="user-trigger">
              <el-avatar :size="30" :src="userStore.userInfo?.avatar" class="user-avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="orders">
                  <el-icon><Document /></el-icon>我的订单
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon>我的收藏
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <!-- 未登录：显示登录/注册按钮 -->
          <div v-else class="auth-buttons">
            <router-link to="/login" class="auth-btn auth-btn--login">登录</router-link>
            <router-link to="/register" class="auth-btn auth-btn--register">注册</router-link>
          </div>
        </div>
      </div>
    </header>

    <!-- 主内容区域 -->
    <main class="store-main">
      <router-view />
    </main>

    <!-- 底部版权信息 -->
    <footer class="store-footer">
      <div class="footer-inner">
        <div class="footer-top">
          <div class="footer-brand">
            <span class="footer-brand-name">拾珠记</span>
            <p class="footer-slogan">传承文化，品味生活</p>
          </div>
          <div class="footer-links">
            <div class="footer-col">
              <h4>购物指南</h4>
              <p>购物流程</p>
              <p>支付方式</p>
              <p>配送说明</p>
            </div>
            <div class="footer-col">
              <h4>售后服务</h4>
              <p>退换政策</p>
              <p>售后保障</p>
              <p>常见问题</p>
            </div>
            <div class="footer-col">
              <h4>关于我们</h4>
              <p>品牌故事</p>
              <p>联系我们</p>
              <p>加入我们</p>
            </div>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; {{ currentYear }} 拾珠记 — 珠串类产品电商平台 . All rights reserved.</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
/**
 * 前台商城布局组件
 * 包含顶部导航、主内容区域和底部版权信息
 */
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { logout as apiLogout } from '@/api/auth'
import { getCartList } from '@/api/cart'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  ShoppingCart,
  ArrowDown,
  User,
  Document,
  Star,
  SwitchButton
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 搜索关键词
const searchKeyword = ref('')
// 购物车商品数量
const cartCount = ref(0)
// 当前年份
const currentYear = computed(() => new Date().getFullYear())

/** 搜索商品 */
const handleSearch = () => {
  const keyword = searchKeyword.value.trim()
  if (keyword) {
    router.push({ path: '/store/products', query: { keyword } })
  }
}

/** 加载购物车数量 */
const loadCartCount = async () => {
  if (!userStore.isLoggedIn) {
    cartCount.value = 0
    return
  }
  try {
    const res = await getCartList()
    if (res.code === 200 && Array.isArray(res.data)) {
      cartCount.value = res.data.length
    }
  } catch {
    cartCount.value = 0
  }
}

/** 处理用户菜单命令 */
const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/store/profile')
      break
    case 'orders':
      router.push('/store/orders')
      break
    case 'favorites':
      router.push('/store/favorites')
      break
    case 'logout':
      handleLogout()
      break
  }
}

/** 退出登录 */
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await apiLogout()
    userStore.clearUser()
    cartCount.value = 0
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // 用户取消操作
  }
}

onMounted(() => {
  loadCartCount()
})
</script>

<style scoped>
/* ========== 全局布局 ========== */
.store-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #ffffff;
}

/* ========== 顶部导航 ========== */
.store-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background-color: #1B4D6E;
  box-shadow: 0 2px 12px rgba(27, 77, 110, 0.18);
}

.header-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* 品牌 Logo */
.brand-link {
  text-decoration: none;
  margin-right: 32px;
}

.brand-name {
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 3px;
  font-family: 'STZhongsong', 'SimSun', serif;
}

.header-left {
  display: flex;
  align-items: center;
}

/* 导航链接 */
.main-nav {
  display: flex;
  gap: 8px;
}

.nav-item {
  padding: 6px 16px;
  color: rgba(255, 255, 255, 0.82);
  text-decoration: none;
  font-size: 14px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.nav-item:hover {
  color: #ffffff;
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-item--active {
  color: #ffffff;
  background-color: rgba(255, 255, 255, 0.15);
  font-weight: 500;
}

/* 搜索框 */
.header-center {
  flex: 1;
  max-width: 420px;
  margin: 0 32px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 20px;
  background-color: rgba(255, 255, 255, 0.12);
  box-shadow: none;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.search-input :deep(.el-input__wrapper:hover),
.search-input :deep(.el-input__wrapper.is-focus) {
  background-color: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.4);
}

.search-input :deep(.el-input__inner) {
  color: #ffffff;
}

.search-input :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.5);
}

.search-input :deep(.el-input__prefix .el-icon) {
  color: rgba(255, 255, 255, 0.6);
}

/* 右侧 */
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* 购物车 */
.cart-link {
  display: flex;
  align-items: center;
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  transition: color 0.2s;
  cursor: pointer;
}

.cart-link:hover {
  color: #ffffff;
}

/* 用户菜单 */
.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.85);
}

.user-trigger:hover {
  color: #ffffff;
}

.user-avatar {
  background-color: #C6923F;
  font-size: 13px;
}

.user-name {
  font-size: 14px;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 登录/注册按钮 */
.auth-buttons {
  display: flex;
  gap: 10px;
}

.auth-btn {
  padding: 6px 18px;
  border-radius: 4px;
  text-decoration: none;
  font-size: 13px;
  transition: all 0.2s;
}

.auth-btn--login {
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.6);
}

.auth-btn--login:hover {
  background: rgba(255, 255, 255, 0.12);
  border-color: #ffffff;
}

.auth-btn--register {
  color: #1B4D6E;
  background-color: #ffffff;
  border: 1px solid #ffffff;
}

.auth-btn--register:hover {
  background-color: rgba(255, 255, 255, 0.88);
}

/* ========== 主内容 ========== */
.store-main {
  flex: 1;
  min-height: calc(100vh - 64px - 260px);
}

/* ========== 底部 ========== */
.store-footer {
  background-color: #F5F7FA;
  border-top: 1px solid #E8EBF0;
}

.footer-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.footer-top {
  display: flex;
  justify-content: space-between;
  padding: 40px 0 32px;
}

.footer-brand-name {
  font-size: 20px;
  font-weight: 700;
  color: #1B4D6E;
  letter-spacing: 2px;
  font-family: 'STZhongsong', 'SimSun', serif;
}

.footer-slogan {
  color: #8E9AAF;
  font-size: 13px;
  margin-top: 8px;
}

.footer-links {
  display: flex;
  gap: 64px;
}

.footer-col h4 {
  color: #3A4A5C;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 14px;
}

.footer-col p {
  color: #8E9AAF;
  font-size: 13px;
  line-height: 2;
  cursor: pointer;
  transition: color 0.2s;
}

.footer-col p:hover {
  color: #1B4D6E;
}

.footer-bottom {
  border-top: 1px solid #E8EBF0;
  padding: 18px 0;
  text-align: center;
}

.footer-bottom p {
  color: #A0A8B6;
  font-size: 12px;
}
</style>
