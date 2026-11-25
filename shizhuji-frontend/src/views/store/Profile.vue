<template>
  <!-- 个人中心页 -->
  <div class="profile-page">
    <div class="profile-container">
      <h1 class="page-title">个人中心</h1>

      <!-- 用户信息卡片 -->
      <div class="user-card">
        <el-avatar :size="72" :src="userInfo.avatar" class="user-avatar">
          {{ userInfo.nickname?.charAt(0) || userInfo.username?.charAt(0) || 'U' }}
        </el-avatar>
        <div class="user-meta">
          <h2 class="user-nickname">{{ userInfo.nickname || userInfo.username }}</h2>
          <p class="user-email" v-if="userInfo.email">{{ userInfo.email }}</p>
          <p class="user-phone" v-if="userInfo.phone">{{ userInfo.phone }}</p>
          <div class="user-points" v-if="userInfo.points !== undefined">
            <el-icon><Medal /></el-icon>
            <span>积分：{{ userInfo.points }}</span>
          </div>
        </div>
      </div>

      <!-- 快捷入口 -->
      <div class="quick-links">
        <div class="quick-link-item" @click="$router.push('/store/orders')">
          <el-icon :size="28"><Document /></el-icon>
          <span>我的订单</span>
        </div>
        <div class="quick-link-item" @click="$router.push('/store/address')">
          <el-icon :size="28"><Location /></el-icon>
          <span>收货地址</span>
        </div>
        <div class="quick-link-item" @click="$router.push('/store/favorites')">
          <el-icon :size="28"><Star /></el-icon>
          <span>我的收藏</span>
        </div>
        <div class="quick-link-item" @click="$router.push('/store/cart')">
          <el-icon :size="28"><ShoppingCart /></el-icon>
          <span>购物车</span>
        </div>
      </div>

      <!-- 编辑个人信息 -->
      <div class="section-card">
        <h3 class="card-title">编辑个人信息</h3>
        <el-form :model="profileForm" label-width="100px" style="max-width: 500px;">
          <el-form-item label="头像">
            <ImageUpload v-model="profileForm.avatar" />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleUpdateProfile" :loading="updating" class="btn-save">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 修改密码 -->
      <div class="section-card">
        <h3 class="card-title">修改密码</h3>
        <el-form :model="passwordForm" label-width="100px" style="max-width: 500px;">
          <el-form-item label="旧密码">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleChangePassword" :loading="changingPwd" class="btn-save">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 个人中心页
 * 用户信息展示、编辑、密码修改
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, changePassword } from '@/api/auth'
import { useUserStore } from '@/store/user'
import ImageUpload from '@/components/ImageUpload.vue'
import { Document, Location, Star, ShoppingCart, Medal } from '@element-plus/icons-vue'

const userStore = useUserStore()

// 用户信息
const userInfo = ref({})

// 编辑表单
const profileForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})
const updating = ref(false)

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const changingPwd = ref(false)

/** 加载用户信息 */
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200 && res.data) {
      userInfo.value = res.data
      profileForm.nickname = res.data.nickname || ''
      profileForm.phone = res.data.phone || ''
      profileForm.email = res.data.email || ''
      profileForm.avatar = res.data.avatar || ''
      userStore.setUser(res.data)
    }
  } catch (e) {
    console.error('加载用户信息失败', e)
  }
}

/** 更新个人信息 */
const handleUpdateProfile = async () => {
  updating.value = true
  try {
    await updateUserInfo({
      nickname: profileForm.nickname,
      phone: profileForm.phone,
      email: profileForm.email,
      avatar: profileForm.avatar
    })
    ElMessage.success('保存成功')
    loadUserInfo()
  } catch (e) {
    console.error('更新失败', e)
  } finally {
    updating.value = false
  }
}

/** 修改密码 */
const handleChangePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('请填写密码')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('密码不能少于6位')
    return
  }
  changingPwd.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (e) {
    console.error('修改密码失败', e)
  } finally {
    changingPwd.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  background: #FAFBFC;
  min-height: 80vh;
}
.profile-container {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1B4D6E;
  margin: 0 0 24px;
}

/* 用户卡片 */
.user-card {
  background: linear-gradient(135deg, #1B4D6E 0%, #2C7A7B 100%);
  border-radius: 16px;
  padding: 32px;
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 24px;
  color: #fff;
}
.user-avatar {
  background-color: #C6923F;
  font-size: 24px;
  font-weight: 600;
  flex-shrink: 0;
}
.user-nickname {
  font-size: 20px;
  margin: 0 0 4px;
}
.user-email, .user-phone {
  font-size: 14px;
  margin: 2px 0;
  opacity: 0.8;
}
.user-points {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 14px;
  color: #C6923F;
}

/* 快捷入口 */
.quick-links {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}
.quick-link-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  color: #606266;
}
.quick-link-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(27,77,110,0.12);
  color: #1B4D6E;
}
.quick-link-item span {
  font-size: 13px;
}

/* 区块 */
.section-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f2f3f5;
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
