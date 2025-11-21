<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧用户信息卡片 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="6">
        <el-card shadow="never" class="user-card">
          <div class="user-header">
            <el-avatar :size="80" :src="userInfo?.avatar">
              {{ userInfo?.nickname?.charAt(0) || userInfo?.username?.charAt(0) || 'U' }}
            </el-avatar>
            <h2 class="user-name">{{ userInfo?.nickname || userInfo?.username || '用户' }}</h2>
            <p class="user-username">@{{ userInfo?.username || 'username' }}</p>
          </div>
          <el-divider />
          <div class="user-stats">
            <div class="stat-item" @click="$router.push('/order')">
              <div class="stat-value">{{ orderCount }}</div>
              <div class="stat-label">我的订单</div>
            </div>
            <div class="stat-item" @click="$router.push('/favorite')">
              <div class="stat-value">{{ favoriteCount }}</div>
              <div class="stat-label">我的收藏</div>
            </div>
            <div class="stat-item" @click="$router.push('/coupon')">
              <div class="stat-value">{{ couponCount }}</div>
              <div class="stat-label">优惠券</div>
            </div>
          </div>
        </el-card>

        <!-- 快捷菜单 -->
        <el-card shadow="never" class="menu-card" style="margin-top: 20px;">
          <el-menu :default-active="activeMenu" @select="handleMenuSelect">
            <el-menu-item index="info">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="order">
              <el-icon><Document /></el-icon>
              <span>我的订单</span>
            </el-menu-item>
            <el-menu-item index="address">
              <el-icon><Location /></el-icon>
              <span>收货地址</span>
            </el-menu-item>
            <el-menu-item index="favorite">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
            <el-menu-item index="coupon">
              <el-icon><Ticket /></el-icon>
              <span>优惠券</span>
            </el-menu-item>
            <el-menu-item index="health">
              <el-icon><Document /></el-icon>
              <span>健康档案</span>
            </el-menu-item>
            <el-menu-item index="settings">
              <el-icon><Setting /></el-icon>
              <span>账户设置</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <!-- 右侧内容区域 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="18">
        <el-card shadow="never" class="content-card">
          <template #header>
            <h3>个人信息</h3>
          </template>

          <div v-if="loading" class="loading-section">
            <el-skeleton :rows="10" animated />
          </div>

          <el-form
            v-else
            ref="formRef"
            :model="userForm"
            :rules="rules"
            label-width="100px"
            label-position="left"
          >
            <el-form-item label="头像">
              <div class="avatar-upload">
                <el-avatar :size="100" :src="userForm.avatar">
                  {{ userForm.nickname?.charAt(0) || userForm.username?.charAt(0) || 'U' }}
                </el-avatar>
                <el-button type="primary" link @click="showAvatarDialog = true">
                  更换头像
                </el-button>
              </div>
            </el-form-item>

            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
              <span class="form-tip">用户名不可修改</span>
            </el-form-item>

            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入邮箱" />
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input v-model="userForm.phone" placeholder="请输入手机号" />
            </el-form-item>

            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="userForm.gender">
                <el-radio :label="0">未知</el-radio>
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="生日" prop="birthday">
              <el-date-picker
                v-model="userForm.birthday"
                type="date"
                placeholder="选择生日"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="钱包地址">
              <el-input v-model="userForm.walletAddress" disabled />
              <span class="form-tip" v-if="userForm.walletAddress">
                已绑定钱包地址
              </span>
              <span class="form-tip" v-else>
                未绑定钱包地址
              </span>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleSubmit" :loading="submitting">
                保存修改
              </el-button>
              <el-button @click="handleReset">重置</el-button>
              <el-button type="danger" link @click="handleLogout">
                退出登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <!-- 头像上传对话框 -->
    <el-dialog
      v-model="showAvatarDialog"
      title="更换头像"
      width="500px"
    >
      <el-upload
        class="avatar-uploader"
        action="#"
        :show-file-list="false"
        :before-upload="beforeAvatarUpload"
        :http-request="handleAvatarUpload"
      >
        <el-avatar v-if="avatarUrl" :src="avatarUrl" :size="150" />
        <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
      </el-upload>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmAvatar">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Document, Location, Star, Ticket, Setting, Plus
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import http from '@/apis/http'
import userApi from '@/apis/user'
import favoriteApi from '@/apis/favorite'
import couponApi from '@/apis/coupon'
import orderApi from '@/apis/order'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const activeMenu = ref('info')
const showAvatarDialog = ref(false)
const avatarUrl = ref('')
const userInfo = ref(null)
const orderCount = ref(0)
const favoriteCount = ref(0)
const couponCount = ref(0)

const userForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  gender: 0,
  birthday: '',
  avatar: '',
  walletAddress: ''
})

const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const loadUserInfo = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    // 加载用户信息
    const userResponse = await authStore.getCurrentUser()
    if (userResponse) {
      userInfo.value = userResponse
      userForm.username = userResponse.username || ''
      userForm.nickname = userResponse.nickname || ''
      userForm.email = userResponse.email || ''
      userForm.phone = userResponse.phone || ''
      userForm.gender = userResponse.gender || 0
      userForm.birthday = userResponse.birthday || ''
      userForm.avatar = userResponse.avatar || ''
      userForm.walletAddress = userResponse.walletAddress || ''
    }

    // 加载统计数据
    await loadStatistics()
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const loadStatistics = async () => {
  try {
    // 优先使用统一的用户统计API
    try {
      const statsResponse = await userApi.getUserStats()
      if (statsResponse.code === 200 && statsResponse.data) {
        orderCount.value = statsResponse.data.orders || 0
        favoriteCount.value = statsResponse.data.favorites || 0
        couponCount.value = statsResponse.data.coupons || 0
        return
      }
    } catch (error) {
      console.warn('统一统计API不可用，使用分别加载方式:', error)
    }
    
    // 如果统一API不可用，则分别加载各项统计数据
    const [orderResponse, favoriteResponse, couponResponse] = await Promise.allSettled([
      orderApi.getOrderList({ current: 1, size: 1 }).catch(() => ({ code: 200, data: [] })),
      favoriteApi.getFavorites().catch(() => ({ code: 200, data: [] })),
      couponApi.getUserCoupons().catch(() => ({ code: 200, data: [] }))
    ])
    
    // 处理订单数量
    if (orderResponse.status === 'fulfilled' && orderResponse.value.code === 200) {
      const orderData = orderResponse.value.data
      if (orderData.records) {
        orderCount.value = orderData.total || 0
      } else if (Array.isArray(orderData)) {
        orderCount.value = orderData.length
      }
    }
    
    // 处理收藏数量
    if (favoriteResponse.status === 'fulfilled' && favoriteResponse.value.code === 200) {
      const favoriteData = favoriteResponse.value.data
      if (Array.isArray(favoriteData)) {
        favoriteCount.value = favoriteData.length
      }
    }
    
    // 处理优惠券数量
    if (couponResponse.status === 'fulfilled' && couponResponse.value.code === 200) {
      const couponData = couponResponse.value.data
      if (Array.isArray(couponData)) {
        couponCount.value = couponData.length
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const handleMenuSelect = (index) => {
  const routeMap = {
    info: '/profile',
    order: '/orders',
    address: '/address',
    favorite: '/favorites',
    coupon: '/coupons',
    health: '/health',
    settings: '/account-settings'
  }
  if (routeMap[index]) {
    router.push(routeMap[index])
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const response = await http.put('/user/info', {
        nickname: userForm.nickname,
        email: userForm.email,
        phone: userForm.phone,
        gender: userForm.gender,
        birthday: userForm.birthday,
        avatar: userForm.avatar
      })

      if (response.code === 200) {
        ElMessage.success('保存成功')
        await loadUserInfo()
        // 更新 auth store
        await authStore.getCurrentUser()
      } else {
        ElMessage.error(response.message || '保存失败')
      }
    } catch (error) {
      ElMessage.error('保存失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

const handleReset = () => {
  if (userInfo.value) {
    userForm.nickname = userInfo.value.nickname || ''
    userForm.email = userInfo.value.email || ''
    userForm.phone = userInfo.value.phone || ''
    userForm.gender = userInfo.value.gender || 0
    userForm.birthday = userInfo.value.birthday || ''
    userForm.avatar = userInfo.value.avatar || ''
  }
}

const handleLogout = async () => {
  await authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleAvatarUpload = (options) => {
  // TODO: 实现头像上传逻辑
  const file = options.file
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarUrl.value = e.target.result
  }
  reader.readAsDataURL(file)
}

const confirmAvatar = () => {
  if (avatarUrl.value) {
    userForm.avatar = avatarUrl.value
    showAvatarDialog.value = false
    ElMessage.success('头像已更新，请保存修改')
  } else {
    ElMessage.warning('请先选择头像图片')
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.user-card {
  margin-bottom: 20px;
}

.user-header {
  text-align: center;
  padding: 20px 0;
}

.user-name {
  margin: 16px 0 8px 0;
  font-size: 20px;
  color: #333;
  font-weight: 600;
}

.user-username {
  margin: 0;
  font-size: 14px;
  color: #999;
}

.user-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.stat-item {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-2px);
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #27ae60;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 12px;
  color: #666;
}

.menu-card {
  position: sticky;
  top: 20px;
}

.content-card {
  min-height: 600px;
}

.loading-section {
  padding: 40px 0;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-uploader-icon {
  font-size: 80px;
  color: #8c939d;
}

@media (max-width: 768px) {
  .profile-container {
    padding: 10px;
  }

  .user-stats {
    flex-direction: column;
    gap: 20px;
  }
}
</style>
