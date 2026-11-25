<template>
  <div class="admin-profile-page">
    <div class="profile-container">
      <h1 class="page-title">个人中心</h1>

      <div class="section-card">
        <h3 class="card-title">个人信息</h3>
        <el-form :model="profileForm" label-width="90px" style="max-width: 560px;">
          <el-form-item label="头像">
            <ImageUpload v-model="profileForm.avatar" />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input :model-value="userInfo.username || '-'" disabled />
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
            <el-button type="primary" :loading="updating" @click="handleUpdateProfile">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="section-card">
        <h3 class="card-title">修改密码</h3>
        <el-form :model="passwordForm" label-width="90px" style="max-width: 560px;">
          <el-form-item label="旧密码">
            <el-input
              v-model="passwordForm.oldPassword"
              type="password"
              show-password
              placeholder="请输入旧密码"
            />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
              show-password
              placeholder="请输入新密码（至少6位）"
            />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              show-password
              placeholder="请再次输入新密码"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="changingPwd" @click="handleChangePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, changePassword } from '@/api/auth'
import { useUserStore } from '@/store/user'
import ImageUpload from '@/components/ImageUpload.vue'

const userStore = useUserStore()
const userInfo = ref({})

const profileForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})
const updating = ref(false)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const changingPwd = ref(false)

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
    await loadUserInfo()
  } catch (e) {
    console.error('更新失败', e)
  } finally {
    updating.value = false
  }
}

const handleChangePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请填写完整的密码信息')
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
.admin-profile-page {
  min-height: 100%;
}

.profile-container {
  max-width: 980px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2d3d;
  margin: 0 0 20px;
}

.section-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f2f3f5;
}
</style>
