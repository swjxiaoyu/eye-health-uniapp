<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-container">
        <div class="logo-section" @click="$router.push('/')">
          <div class="logo-icon">
            <el-icon :size="32"><View /></el-icon>
          </div>
          <span class="logo-text gradient-text">眼健康平台</span>
        </div>
        
        <div class="nav-section">
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            class="nav-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="home">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-menu-item index="mall">
              <el-icon><ShoppingBag /></el-icon>
              <span>商城</span>
            </el-menu-item>
            <el-menu-item index="health-record">
              <el-icon><Document /></el-icon>
              <span>健康档案</span>
            </el-menu-item>
            <el-menu-item index="ai-recommend">
              <el-icon><ChatDotRound /></el-icon>
              <span>AI推荐</span>
            </el-menu-item>
          </el-menu>
        </div>

        <div class="user-section">
          <!-- 购物车按钮 -->
          <el-badge
            v-if="authStore.isAuthenticated"
            :value="cartCount"
            :hidden="cartCount === 0"
            class="cart-badge"
          >
            <el-button
              type="info"
              circle
              size="large"
              class="cart-btn"
              @click="$router.push('/cart')"
            >
              <el-icon><ShoppingCart /></el-icon>
            </el-button>
          </el-badge>
          
          <el-button
            v-if="!authStore.isAuthenticated"
            type="primary"
            class="login-btn"
            @click="$router.push('/login')"
          >
            登录
          </el-button>
          <el-dropdown v-else @command="handleCommand" class="user-dropdown">
            <span class="user-info">
              <el-avatar :size="36" :src="authStore.userInfo?.avatar" class="user-avatar">
                {{ authStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="user-name">{{ authStore.userInfo?.nickname || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu class="user-menu">
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="orders">
                  <el-icon><Document /></el-icon> 我的订单
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon> 我的收藏
                </el-dropdown-item>
                <el-dropdown-item command="coupons" divided>
                  <el-icon><Ticket /></el-icon> 优惠券
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 底部信息 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-content">
          <p>&copy; 2024 全球去中心化眼健康平台. All rights reserved.</p>
          <p class="footer-subtitle">守护您的眼部健康，让世界更清晰</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  View, User, Document, Star, Ticket, SwitchButton, ArrowDown,
  HomeFilled, ShoppingBag, ChatDotRound, ShoppingCart
} from '@element-plus/icons-vue'
import cartApi from '@/apis/cart'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const cartCount = ref(0)

const activeMenu = computed(() => {
  const name = route.name
  if (name === 'home') return 'home'
  if (name === 'mall') return 'mall'
  if (name === 'health-record' || name?.includes('health')) return 'health-record'
  if (name === 'ai-recommend' || name === 'multimodal-chat') return 'ai-recommend'
  return ''
})

const loadCartCount = async () => {
  if (!authStore.isAuthenticated) {
    cartCount.value = 0
    return
  }
  
  try {
    const response = await cartApi.getCartList()
    if (response.code === 200 && response.data) {
      cartCount.value = Array.isArray(response.data) ? response.data.length : 0
    }
  } catch (error) {
    console.error('加载购物车数量失败:', error)
    cartCount.value = 0
  }
}

const handleMenuSelect = (key) => {
  const map = {
    home: '/',
    mall: '/mall',
    'health-record': '/health',
    'ai-recommend': '/ai-recommend',
  }
  router.push(map[key] || '/')
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'favorites':
      router.push('/favorites')
      break
    case 'coupons':
      router.push('/coupons')
      break
    case 'logout':
      await authStore.logout()
      router.push('/login')
      break
  }
}

// 监听路由变化，刷新购物车数量
watch(() => route.name, () => {
  if (authStore.isAuthenticated) {
    loadCartCount()
  }
})

// 监听购物车更新事件
const handleCartUpdate = () => {
  if (authStore.isAuthenticated) {
    loadCartCount()
  }
}

onMounted(async () => {
  // 如果已登录但没有用户信息，获取用户信息
  if (authStore.isAuthenticated && !authStore.userInfo) {
    await authStore.getCurrentUser()
  }
  // 加载购物车数量
  if (authStore.isAuthenticated) {
    loadCartCount()
  }
  // 监听购物车更新事件
  window.addEventListener('cart-updated', handleCartUpdate)
})

// 组件卸载时移除事件监听
onUnmounted(() => {
  window.removeEventListener('cart-updated', handleCartUpdate)
})
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: rgba(26, 33, 50, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all var(--transition-normal);
}

.header:hover {
  border-bottom-color: var(--border-hover);
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 72px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: transform var(--transition-normal);
  padding: 8px;
  border-radius: 8px;
}

.logo-section:hover {
  transform: scale(1.05);
}

.logo-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--gradient-primary);
  border-radius: 10px;
  color: white;
  box-shadow: var(--shadow-glow);
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 1px;
}

.nav-section {
  flex: 1;
  display: flex;
  justify-content: center;
  margin: 0 40px;
}

.nav-menu {
  border: none;
  background: transparent;
}

.nav-menu .el-menu-item {
  border-radius: 8px;
  margin: 0 4px;
  transition: all var(--transition-normal);
}

.nav-menu .el-menu-item:hover {
  background: rgba(74, 222, 128, 0.1);
  color: var(--primary-color);
}

.nav-menu .el-menu-item.is-active {
  background: rgba(74, 222, 128, 0.15);
  color: var(--primary-color);
}

.user-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-badge {
  margin-right: 8px;
}

.cart-btn {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  color: var(--text-primary);
  transition: all var(--transition-normal);
}

.cart-btn:hover {
  background: var(--bg-tertiary);
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: scale(1.05);
}

.login-btn {
  background: var(--gradient-primary);
  border: none;
  padding: 10px 24px;
  font-weight: 500;
  border-radius: 8px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow);
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px;
  border-radius: 10px;
  transition: all var(--transition-normal);
}

.user-info:hover {
  background: rgba(74, 222, 128, 0.1);
}

.user-avatar {
  border: 2px solid var(--primary-color);
  box-shadow: var(--shadow-glow);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.user-menu {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  backdrop-filter: blur(20px);
}

.user-menu .el-dropdown-menu__item {
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.user-menu .el-dropdown-menu__item:hover {
  background: rgba(74, 222, 128, 0.1);
  color: var(--primary-color);
}

.main-content {
  flex: 1;
  min-height: calc(100vh - 72px - 100px);
  position: relative;
  z-index: 100;
  width: 100%;
  color: var(--text-primary) !important;
}

.footer {
  background: linear-gradient(180deg, transparent 0%, var(--bg-secondary) 100%);
  border-top: 1px solid var(--border-color);
  padding: 32px 0;
  margin-top: auto;
  position: relative;
  z-index: 1;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  text-align: center;
}

.footer-content p {
  color: var(--text-secondary);
  margin: 4px 0;
}

.footer-subtitle {
  font-size: 12px;
  opacity: 0.7;
}
</style>

