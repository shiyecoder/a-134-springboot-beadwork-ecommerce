<template>
  <!-- 后台管理系统布局 -->
  <div class="admin-layout">
    <!-- 左侧边栏 -->
    <aside class="admin-sidebar" :class="{ 'is-collapsed': isCollapsed }">
      <!-- Logo 区域 -->
      <div class="sidebar-logo">
        <span v-if="!isCollapsed" class="logo-text">拾珠记管理后台</span>
        <span v-else class="logo-text logo-text--mini">珠</span>
      </div>

      <!-- 侧边栏菜单 -->
      <el-menu
        :default-active="currentPath"
        :collapse="isCollapsed"
        router
        background-color="#1B4D6E"
        text-color="#EAF3FF"
        active-text-color="#ffffff"
        class="sidebar-menu"
        :collapse-transition="false"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <template #title>数据概览</template>
        </el-menu-item>
        <el-menu-item index="/admin/products">
          <el-icon><Goods /></el-icon>
          <template #title>商品管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Menu /></el-icon>
          <template #title>分类管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <template #title>订单管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/reviews">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>评价管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/banners">
          <el-icon><Picture /></el-icon>
          <template #title>轮播图管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/profile">
          <el-icon><User /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
      </el-menu>
    </aside>

    <!-- 右侧内容区 -->
    <div class="admin-body">
      <!-- 顶部操作栏 -->
      <header class="admin-header">
        <div class="header-left">
          <!-- 折叠按钮 -->
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 前台入口 -->
          <el-tooltip content="前往商城前台" placement="bottom">
            <el-button text @click="$router.push('/store/home')">
              <el-icon><Monitor /></el-icon>
            </el-button>
          </el-tooltip>

          <!-- 用户信息 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="admin-user-trigger">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar" class="admin-avatar">
                {{ userStore.userInfo?.username?.charAt(0) || 'A' }}
              </el-avatar>
              <span class="admin-user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '管理员' }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 主内容 -->
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
/**
 * 后台管理布局组件
 * 包含侧边栏菜单、面包屑导航和主内容区域
 */
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { logout as apiLogout } from '@/api/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  DataLine,
  Goods,
  Menu,
  Document,
  User,
  ChatDotRound,
  Picture,
  Fold,
  Expand,
  ArrowDown,
  SwitchButton,
  Monitor
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 侧边栏是否折叠
const isCollapsed = ref(false)

// 当前路由路径（用于高亮菜单项）
const currentPath = computed(() => route.path)

// 当前页面标题
const currentTitle = computed(() => route.meta?.title || '')

/** 切换侧边栏折叠状态 */
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

/** 处理下拉菜单命令 */
const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/admin/profile')
    return
  }

  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await apiLogout()
      userStore.clearUser()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch {
      // 用户取消
    }
  }
}
</script>

<style scoped>
/* ========== 整体布局 ========== */
.admin-layout {
  display: flex;
  min-height: 100vh;
  background-color: #F0F2F5;
}

/* ========== 侧边栏 ========== */
.admin-sidebar {
  width: 220px;
  background-color: #1B4D6E;
  display: flex;
  flex-direction: column;
  transition: width 0.28s ease;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 1001;
  overflow: hidden;
}

.admin-sidebar.is-collapsed {
  width: 64px;
}

/* Logo */
.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.logo-text {
  font-size: 16px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 2px;
  font-family: 'STZhongsong', 'SimSun', serif;
  white-space: nowrap;
}

.logo-text--mini {
  font-size: 20px;
  letter-spacing: 0;
}

/* 菜单样式覆盖 */
.sidebar-menu {
  flex: 1;
  border-right: none;
  overflow-y: auto;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  color: #EAF3FF !important;
  font-weight: 500;
  text-shadow: 0 1px 1px rgba(0, 0, 0, 0.15);
}

.sidebar-menu :deep(.el-menu-item .el-icon) {
  color: #F5FAFF !important;
  opacity: 0.92;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.12);
  color: #ffffff !important;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(217, 167, 84, 0.56) 0%, rgba(217, 167, 84, 0.34) 100%);
  color: #ffffff !important;
  border-right: 3px solid #F2C26B;
  border-left: 4px solid #FFD58C;
  box-shadow: inset 0 0 0 1px rgba(255, 223, 162, 0.35);
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #ffffff !important;
  opacity: 1;
}

/* ========== 右侧内容区 ========== */
.admin-body {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.28s ease;
}

.admin-sidebar.is-collapsed + .admin-body {
  margin-left: 64px;
}

/* 顶部栏 */
.admin-header {
  height: 56px;
  background-color: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 999;
}

.admin-header .header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #5A6B7D;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #1B4D6E;
}

.admin-header .header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #3A4A5C;
}

.admin-avatar {
  background-color: #1B4D6E;
  font-size: 14px;
  color: #ffffff;
}

.admin-user-name {
  font-size: 14px;
}

/* 主内容 */
.admin-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>
