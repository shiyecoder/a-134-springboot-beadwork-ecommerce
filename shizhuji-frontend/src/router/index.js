/**
 * 路由配置
 * 定义前台商城和后台管理的所有路由
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

// 路由配置
const routes = [
  // ==================== 登录/注册 ====================
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/login/Register.vue'),
    meta: { title: '注册' }
  },

  // ==================== 前台商城布局 ====================
  {
    path: '/',
    component: () => import('../layouts/StoreLayout.vue'),
    redirect: '/store/home',
    children: [
      {
        path: '/store/home',
        name: 'Home',
        component: () => import('../views/store/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: '/store/products',
        name: 'Products',
        component: () => import('../views/store/Products.vue'),
        meta: { title: '商品列表' }
      },
      {
        path: '/store/product/:id',
        name: 'ProductDetail',
        component: () => import('../views/store/ProductDetail.vue'),
        meta: { title: '商品详情' }
      },
      {
        path: '/store/cart',
        name: 'Cart',
        component: () => import('../views/store/Cart.vue'),
        meta: { title: '购物车', requireAuth: true }
      },
      {
        path: '/store/checkout',
        name: 'Checkout',
        component: () => import('../views/store/Checkout.vue'),
        meta: { title: '确认订单', requireAuth: true }
      },
      {
        path: '/store/orders',
        name: 'Orders',
        component: () => import('../views/store/Orders.vue'),
        meta: { title: '我的订单', requireAuth: true }
      },
      {
        path: '/store/order/:id',
        name: 'OrderDetail',
        component: () => import('../views/store/OrderDetail.vue'),
        meta: { title: '订单详情', requireAuth: true }
      },
      {
        path: '/store/profile',
        name: 'Profile',
        component: () => import('../views/store/Profile.vue'),
        meta: { title: '个人中心', requireAuth: true }
      },
      {
        path: '/store/address',
        name: 'Address',
        component: () => import('../views/store/Address.vue'),
        meta: { title: '收货地址', requireAuth: true }
      },
      {
        path: '/store/favorites',
        name: 'Favorites',
        component: () => import('../views/store/Favorites.vue'),
        meta: { title: '我的收藏', requireAuth: true }
      }
    ]
  },

  // ==================== 后台管理布局 ====================
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requireAuth: true, requireAdmin: true },
    children: [
      {
        path: '/admin/dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue'),
        meta: { title: '仪表盘', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/products',
        name: 'AdminProducts',
        component: () => import('../views/admin/Products.vue'),
        meta: { title: '商品管理', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/categories',
        name: 'AdminCategories',
        component: () => import('../views/admin/Categories.vue'),
        meta: { title: '分类管理', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/orders',
        name: 'AdminOrderManage',
        component: () => import('../views/admin/OrderManage.vue'),
        meta: { title: '订单管理', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/users',
        name: 'AdminUsers',
        component: () => import('../views/admin/Users.vue'),
        meta: { title: '用户管理', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/reviews',
        name: 'AdminReviews',
        component: () => import('../views/admin/Reviews.vue'),
        meta: { title: '评价管理', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/banners',
        name: 'AdminBanners',
        component: () => import('../views/admin/Banners.vue'),
        meta: { title: '轮播图管理', requireAuth: true, requireAdmin: true }
      },
      {
        path: '/admin/profile',
        name: 'AdminProfile',
        component: () => import('../views/admin/Profile.vue'),
        meta: { title: '个人中心', requireAuth: true, requireAdmin: true }
      }
    ]
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局路由守卫
 * 处理登录验证和管理员权限检查
 */
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title
    ? `${to.meta.title} - 拾珠记`
    : '拾珠记 - 珠串类产品电商平台'

  const userStore = useUserStore()

  // 如果用户未登录且未尝试过，尝试获取用户信息（恢复 session）
  if (!userStore.isLoggedIn && !userStore.hasTriedFetch) {
    try {
      await userStore.fetchUserInfo()
    } catch (e) {
      // 获取失败，继续导航
    }
  }

  // 检查是否需要登录
  if (to.meta.requireAuth && !userStore.isLoggedIn) {
    // 需要登录但未登录，跳转到登录页
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  // 检查是否需要管理员权限
  if (to.meta.requireAdmin && userStore.userInfo?.role !== 'ADMIN') {
    // 需要管理员权限但不是管理员，跳转到首页
    next({ path: '/store/home' })
    return
  }

  next()
})

export default router
