<template>
  <div class="home-container">
    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-background">
        <div class="hero-gradient"></div>
      </div>
      <div class="hero-content fade-in">
        <h1 class="hero-title">
          <span class="gradient-text">守护您的眼部健康</span>
        </h1>
        <p class="hero-subtitle">专业的眼健康管理平台，让您的世界更清晰</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" class="hero-btn" @click="$router.push('/mall')">
            <el-icon><ShoppingBag /></el-icon>
            开始购物
          </el-button>
          <el-button size="large" class="hero-btn-secondary" @click="$router.push('/health')">
            <el-icon><Document /></el-icon>
            健康档案
          </el-button>
        </div>
      </div>
      
      <!-- 轮播图 -->
      <div class="banner-section">
        <el-carousel height="500px" :interval="5000" arrow="hover" class="banner-carousel">
          <el-carousel-item v-for="(banner, index) in banners" :key="banner.id || index">
            <div class="banner-item" :style="{ backgroundImage: `url(${banner.image})` }" @click="handleBannerClick(banner)">
              <div class="banner-overlay"></div>
              <div class="banner-content">
                <h2 class="banner-title">{{ banner.title }}</h2>
                <p class="banner-description">{{ banner.description }}</p>
                <el-button type="primary" class="banner-btn" @click.stop="handleBannerClick(banner)">了解更多</el-button>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </section>

    <!-- 快捷功能 -->
    <section class="quick-functions-section">
      <div class="section-container">
        <h2 class="section-title">
          <span class="title-icon">✨</span>
          快捷功能
        </h2>
        <div class="functions-grid">
          <div
            v-for="func in quickFunctions"
            :key="func.name"
            class="function-card glass-effect"
            @click="handleFunctionClick(func.route)"
          >
            <div class="function-icon-wrapper">
              <el-icon :size="40" class="function-icon">
                <component :is="func.icon" />
              </el-icon>
            </div>
            <h3 class="function-name">{{ func.name }}</h3>
            <p class="function-desc">{{ func.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 推荐产品 -->
    <section class="products-section">
      <div class="section-container">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">🔥</span>
            推荐产品
          </h2>
          <el-button type="primary" text @click="$router.push('/mall')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        
        <el-skeleton v-if="loading" :loading="loading" :rows="4" animated />
        
        <div v-else class="products-grid">
          <div
            v-for="product in recommendedProducts"
            :key="product.id"
            class="product-card glass-effect"
            @click="$router.push(`/product/${product.id}`)"
          >
            <div class="product-image-wrapper">
              <el-image
                :src="product.image || product.images?.[0] || '/default-product.jpg'"
                fit="cover"
                class="product-image"
                :lazy="true"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="product-overlay">
                <el-button type="primary" circle @click.stop="addToCart(product)">
                  <el-icon><ShoppingCart /></el-icon>
                </el-button>
              </div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.description || '优质护眼产品' }}</p>
              <div class="product-footer">
                <span class="product-price">
                  <span class="currency">¥</span>
                  <span class="amount">{{ product.price }}</span>
                </span>
                <el-rate
                  v-model="product.rating"
                  disabled
                  size="small"
                  show-score
                  text-color="#ff9900"
                />
              </div>
            </div>
          </div>
        </div>
        
        <el-empty v-if="!loading && recommendedProducts.length === 0" description="暂无推荐产品" />
      </div>
    </section>

    <!-- 健康档案预览 -->
    <section v-if="authStore.isAuthenticated" class="health-section">
      <div class="section-container">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">📊</span>
            健康档案
          </h2>
          <el-button type="primary" text @click="$router.push('/health')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        
        <div class="health-stats-grid">
          <div
            v-for="stat in healthStats"
            :key="stat.label"
            class="stat-card glass-effect"
            @click="handleStatClick(stat.label)"
          >
            <div class="stat-icon-wrapper">
              <el-icon :size="32" class="stat-icon">
                <component :is="stat.icon" />
              </el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 特色功能 -->
    <section class="features-section">
      <div class="section-container">
        <h2 class="section-title">
          <span class="title-icon">💎</span>
          平台特色
        </h2>
        <div class="features-grid">
          <div
            v-for="feature in features"
            :key="feature.title"
            class="feature-card glass-effect"
            @click="handleFeatureClick(feature.title)"
          >
            <div class="feature-icon">{{ feature.icon }}</div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-desc">{{ feature.desc }}</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, markRaw } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Document, Connection, Lock, ChatDotRound, Star,
  ShoppingCart, Picture, ArrowRight, View, DataAnalysis
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import goodsApi from '@/apis/goods'
import cartApi from '@/apis/cart'
import healthApi from '@/apis/health'
import bannerApi from '@/apis/banner'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const banners = ref([])
const recommendedProducts = ref([])
const healthStats = ref([
  { label: '健康记录', value: 0, icon: markRaw(Document) },
  { label: '视力检测', value: 0, icon: markRaw(View) },
  { label: 'AI分析', value: 0, icon: markRaw(DataAnalysis) },
  { label: '建议数量', value: 0, icon: markRaw(Star) }
])

const quickFunctions = [
  {
    name: '健康档案',
    icon: markRaw(Document),
    route: '/health',
    desc: '记录您的健康数据'
  },
  {
    name: 'AI推荐',
    icon: markRaw(ChatDotRound),
    route: '/ai-recommend',
    desc: '智能产品推荐'
  },
  {
    name: '商城购物',
    icon: markRaw(ShoppingCart),
    route: '/mall',
    desc: '浏览护眼产品'
  },
  {
    name: '区块链溯源',
    icon: markRaw(Connection),
    route: '/mall',
    desc: '产品溯源验证'
  },
  {
    name: '数据授权',
    icon: markRaw(Lock),
    route: '/data-authorization',
    desc: '管理数据权限'
  },
  {
    name: 'AI对话',
    icon: markRaw(ChatDotRound),
    route: '/ai-chat',
    desc: '智能健康咨询'
  }
]

const features = [
  {
    icon: '🔬',
    title: '科学护眼',
    desc: '基于最新眼健康研究，提供科学护眼方案'
  },
  {
    icon: '🤖',
    title: 'AI智能',
    desc: '人工智能分析您的健康数据，个性化推荐'
  },
  {
    icon: '🔗',
    title: '区块链溯源',
    desc: '产品信息上链，确保真实可靠'
  },
  {
    icon: '📱',
    title: '全平台支持',
    desc: 'Web端、移动端全覆盖，随时随地使用'
  }
]

const loadBanners = async () => {
  try {
    const response = await bannerApi.getBanners()
    if (response.code === 200 && response.data) {
      banners.value = Array.isArray(response.data) ? response.data : []
    } else {
      banners.value = [
        {
          image: 'https://images.unsplash.com/photo-1582750433449-648ed127bb54?w=1920&q=80',
          title: '守护您的眼部健康',
          description: '专业的眼健康管理平台'
        },
        {
          image: 'https://images.unsplash.com/photo-1559757148-5c350d0d3c56?w=1920&q=80',
          title: 'AI智能推荐',
          description: '基于您的健康数据个性化推荐'
        }
      ]
    }
  } catch (error) {
    console.error('加载轮播图失败:', error)
    banners.value = [
      {
        image: 'https://images.unsplash.com/photo-1582750433449-648ed127bb54?w=1920&q=80',
        title: '守护您的眼部健康',
        description: '专业的眼健康管理平台'
      }
    ]
  }
}

const loadRecommendedProducts = async () => {
  loading.value = true
  try {
    const response = await goodsApi.getRecommendGoods(8)
    if (response.code === 200 && response.data) {
      recommendedProducts.value = Array.isArray(response.data) ? response.data : []
      // 为产品添加默认评分
      recommendedProducts.value = recommendedProducts.value.map(p => ({
        ...p,
        rating: p.rating || 4.5
      }))
    }
  } catch (error) {
    console.error('加载推荐产品失败:', error)
  } finally {
    loading.value = false
  }
}

const loadHealthStats = async () => {
  if (!authStore.isAuthenticated) return
  
  try {
    const response = await healthApi.getHealthStats()
    if (response.code === 200 && response.data) {
      const stats = response.data
      healthStats.value = [
        { label: '健康记录', value: stats.totalRecords || 0, icon: markRaw(Document) },
        { label: '视力检测', value: stats.visionTests || 0, icon: markRaw(View) },
        { label: 'AI分析', value: stats.aiAnalysis || 0, icon: markRaw(DataAnalysis) },
        { label: '建议数量', value: stats.recommendations || 0, icon: markRaw(Star) }
      ]
    }
  } catch (error) {
    console.error('加载健康统计失败:', error)
  }
}

const handleBannerClick = (banner) => {
  // 路径转换映射表（uni-app 格式 -> Vue Router 格式）
  const pathMap = {
    '/pages/health-record/health-record': '/health',
    '/pages/health-record-add/health-record-add': '/health/add',
    '/pages/health-record-detail/health-record-detail': '/health',
    '/pages/health-record-edit/health-record-edit': '/health/edit',
    '/pages/vision-test/vision-test': '/vision-test',
    '/pages/product-trace-blockchain/product-trace-blockchain': '/mall',
    '/pages/product-trace/product-trace': '/mall',
    '/pages/ai-recommend/ai-recommend': '/ai-recommend',
    '/pages/ai-chat/ai-chat': '/ai-chat',
    '/pages/multimodal-chat/multimodal-chat': '/ai-chat',
    '/pages/mall/mall': '/mall',
    '/pages/product-detail/product-detail': '/product',
    '/pages/profile/profile': '/profile',
    '/pages/orders/orders': '/orders',
    '/pages/cart/cart': '/cart',
    '/pages/login/login': '/login',
    '/pages/register/register': '/register'
  }
  
  // 处理 linkUrl
  let targetPath = null
  
  if (banner.linkUrl) {
    targetPath = banner.linkUrl
    
    // 如果是 uni-app 格式的路径，转换为 Vue Router 路径
    if (pathMap[targetPath]) {
      targetPath = pathMap[targetPath]
    } else {
      // 处理动态路径，如 /pages/product-detail/product-detail?id=123
      const uniAppPattern = /\/pages\/([^/]+)\/[^/]+/
      const match = targetPath.match(uniAppPattern)
      if (match) {
        const pageName = match[1]
        // 提取参数
        const urlParams = new URLSearchParams(targetPath.split('?')[1] || '')
        const id = urlParams.get('id') || urlParams.get('goodsId') || urlParams.get('productId')
        
        // 根据页面名称和参数构建正确的路径
        if (pageName === 'product-detail' && id) {
          targetPath = `/product/${id}`
        } else if (pageName === 'product-trace' && id) {
          targetPath = `/product-trace/${id}`
        } else if (pageName === 'health-record-detail' && id) {
          targetPath = `/health/${id}`
        } else if (pathMap[targetPath.split('?')[0]]) {
          targetPath = pathMap[targetPath.split('?')[0]]
        }
      }
    }
    
    // 如果是外部链接
    if (targetPath.startsWith('http')) {
      window.open(targetPath, '_blank')
      return
    }
    
    // 跳转到目标路径
    router.push(targetPath)
    return
  }
  
  // 处理 linkType 和 linkValue
  if (banner.linkType === 1 && banner.linkValue) {
    // 跳转到产品详情
    router.push(`/product/${banner.linkValue}`)
  } else if (banner.linkType === 2 && banner.linkValue) {
    // 跳转到分类页面
    router.push(`/mall?category=${banner.linkValue}`)
  } else if (banner.linkType === 3 && banner.linkValue) {
    // 外部链接
    window.open(banner.linkValue, '_blank')
  } else {
    // 默认跳转到商城
    router.push('/mall')
  }
}

const handleFunctionClick = (route) => {
  router.push(route)
}

const handleStatClick = (label) => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  const routeMap = {
    '健康记录': '/health',
    '视力检测': '/vision-test',
    'AI分析': '/ai-recommend',
    '建议数量': '/ai-recommend'
  }
  
  const route = routeMap[label] || '/health'
  router.push(route)
}

const handleFeatureClick = (title) => {
  const routeMap = {
    '科学护眼': '/health',
    'AI智能': '/ai-recommend',
    '区块链溯源': '/mall',
    '全平台支持': '/mall'
  }
  
  const route = routeMap[title] || '/mall'
  router.push(route)
}

const addToCart = async (product) => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const response = await cartApi.addToCart({
      goodsId: product.id,
      quantity: 1
    })
    
    if (response.code === 200) {
      ElMessage.success('已添加到购物车')
      // 触发购物车更新事件
      window.dispatchEvent(new CustomEvent('cart-updated'))
    } else {
      ElMessage.error(response.message || '添加失败')
    }
  } catch (error) {
    ElMessage.error('添加失败，请稍后重试')
  }
}

onMounted(() => {
  loadBanners()
  loadRecommendedProducts()
  if (authStore.isAuthenticated) {
    loadHealthStats()
  }
})
</script>

<style scoped>
.home-container {
  position: relative;
  min-height: 100vh;
  overflow-x: hidden;
  color: var(--text-primary) !important;
  background: transparent !important;
}

/* 强制所有文本可见 */
.home-container * {
  color: var(--text-primary) !important;
}

/* 排除渐变文字 */
.home-container .gradient-text {
  color: transparent !important;
}

/* 英雄区域 */
.hero-section {
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 120px 24px 80px;
  overflow: hidden;
}

.hero-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.hero-gradient {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(ellipse at center, rgba(74, 222, 128, 0.15) 0%, rgba(34, 197, 94, 0.08) 30%, transparent 70%);
  animation: breathe 4s ease-in-out infinite, float 6s ease-in-out infinite;
}

/* 呼吸动画 - 模拟眼睛的呼吸节奏 */
@keyframes breathe {
  0%, 100% {
    transform: scale(1);
    opacity: 0.15;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.25;
  }
}

/* 增强的浮动动画 */
@keyframes float {
  0%, 100% {
    transform: translateY(0) translateX(0);
  }
  33% {
    transform: translateY(-20px) translateX(10px);
  }
  66% {
    transform: translateY(10px) translateX(-10px);
  }
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 800px;
  margin-bottom: 60px;
}

.hero-title {
  font-size: 56px;
  font-weight: 800;
  margin-bottom: 24px;
  line-height: 1.2;
  letter-spacing: -1px;
}

.hero-subtitle {
  font-size: 20px;
  color: var(--text-secondary);
  margin-bottom: 40px;
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-btn,
.hero-btn-secondary {
  padding: 16px 32px;
  font-size: 16px;
  border-radius: 12px;
  font-weight: 500;
  transition: all var(--transition-normal);
}

.hero-btn {
  background: var(--gradient-primary);
  border: none;
  box-shadow: var(--shadow-glow);
}

.hero-btn:hover {
  transform: translateY(-4px);
  box-shadow: 0 0 30px rgba(74, 222, 128, 0.5);
}

.hero-btn-secondary {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  color: var(--text-primary);
}

.hero-btn-secondary:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: translateY(-4px);
}

/* 轮播图区域 */
.banner-section {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

.banner-carousel {
  border-radius: 20px;
}

.banner-item {
  position: relative;
  width: 100%;
  height: 500px;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform var(--transition-slow);
}

.banner-item:hover {
  transform: scale(1.02);
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(10, 14, 26, 0.8) 0%, rgba(18, 24, 40, 0.6) 100%);
}

.banner-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
  padding: 40px;
}

.banner-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 16px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.5);
}

.banner-description {
  font-size: 18px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.banner-btn {
  padding: 12px 32px;
  font-size: 16px;
  border-radius: 10px;
}

/* 通用区域样式 */
.section-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 80px 24px;
}

.section-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 48px;
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--text-primary);
}

.title-icon {
  font-size: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 48px;
}

/* 快捷功能 */
.quick-functions-section {
  position: relative;
  padding: 80px 0;
}

.functions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.function-card {
  padding: 32px 24px;
  text-align: center;
  border-radius: 16px;
  cursor: pointer;
  transition: all var(--transition-normal);
  border: 1px solid var(--border-color);
  position: relative;
  overflow: hidden;
}

.function-card::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(74, 222, 128, 0.2) 0%, transparent 70%);
  transform: translate(-50%, -50%);
  transition: all var(--transition-slow);
}

.function-card:hover::before {
  width: 300px;
  height: 300px;
}

.function-card:hover {
  transform: translateY(-8px);
  border-color: var(--primary-color);
  box-shadow: 0 8px 32px rgba(74, 222, 128, 0.3);
}

.function-icon-wrapper {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--gradient-primary);
  border-radius: 20px;
  box-shadow: var(--shadow-glow);
}

.function-icon {
  color: white;
}

.function-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--text-primary);
}

.function-desc {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.5;
}

/* 产品区域 */
.products-section {
  position: relative;
  padding: 80px 0;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 28px;
}

.product-card {
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-normal);
  border: 1px solid var(--border-color);
  position: relative;
}

.product-card::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(74, 222, 128, 0.1) 0%, transparent 70%);
  opacity: 0;
  transition: opacity var(--transition-normal);
  pointer-events: none;
}

.product-card:hover::after {
  opacity: 1;
  animation: rotate 3s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.product-card:hover {
  transform: translateY(-8px);
  border-color: var(--primary-color);
  box-shadow: 0 8px 32px rgba(74, 222, 128, 0.3);
}

.product-image-wrapper {
  position: relative;
  width: 100%;
  height: 280px;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 100%;
  transition: transform var(--transition-slow);
}

.product-card:hover .product-image {
  transform: scale(1.1);
}

.product-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition-normal);
}

.product-card:hover .product-overlay {
  opacity: 1;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-tertiary);
  color: var(--text-tertiary);
}

.product-info {
  padding: 24px;
}

.product-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 16px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.currency {
  font-size: 16px;
  color: var(--primary-color);
  font-weight: 600;
}

.amount {
  font-size: 24px;
  color: var(--primary-color);
  font-weight: 700;
}

/* 健康统计 */
.health-section {
  position: relative;
  padding: 80px 0;
  background: linear-gradient(180deg, transparent 0%, rgba(74, 222, 128, 0.05) 100%);
}

.health-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.stat-card {
  padding: 32px 24px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  border: 1px solid var(--border-color);
  transition: all var(--transition-normal);
  cursor: pointer;
}

.stat-card:hover {
  border-color: var(--primary-color);
  transform: translateY(-4px);
  box-shadow: var(--shadow-glow);
  background: rgba(74, 222, 128, 0.05);
}

.stat-icon-wrapper {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--gradient-primary);
  border-radius: 16px;
  box-shadow: var(--shadow-glow);
}

.stat-icon {
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
}

/* 特色功能 */
.features-section {
  position: relative;
  padding: 80px 0;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 32px;
}

.feature-card {
  padding: 40px 32px;
  border-radius: 20px;
  text-align: center;
  border: 1px solid var(--border-color);
  transition: all var(--transition-normal);
  position: relative;
  overflow: hidden;
}

.feature-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(74, 222, 128, 0.1), transparent);
  transition: left var(--transition-slow);
}

.feature-card:hover::before {
  left: 100%;
}

.feature-card:hover {
  border-color: var(--primary-color);
  transform: translateY(-8px);
  box-shadow: 0 8px 32px rgba(74, 222, 128, 0.3);
}

.feature-icon {
  font-size: 64px;
  margin-bottom: 24px;
  display: block;
}

.feature-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 12px;
  color: var(--text-primary);
}

.feature-desc {
  font-size: 15px;
  color: var(--text-secondary);
  line-height: 1.6;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-title {
    font-size: 36px;
  }
  
  .hero-subtitle {
    font-size: 16px;
  }
  
  .section-title {
    font-size: 28px;
  }
  
  .functions-grid,
  .products-grid,
  .health-stats-grid,
  .features-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 16px;
  }
  
  .banner-title {
    font-size: 28px;
  }
  
  .banner-description {
    font-size: 14px;
  }
}
</style>
