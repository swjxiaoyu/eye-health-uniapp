<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="header-text">
					<text class="title">全球去中心化眼健康平台</text>
					<text class="subtitle">守护您的眼部健康</text>
				</view>
				<view class="user-section" @click="handleUserClick">
					<text class="user-name">{{ userInfo.nickname || '用户' }}</text>
				</view>
			</view>
		</view>

		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-input" @click="handleSearch">
				<text class="search-icon">🔍</text>
				<text class="search-placeholder">搜索产品、症状...</text>
			</view>
		</view>

		<!-- 快捷功能 -->
		<view class="quick-functions">
			<view class="section-title">快捷功能</view>
			<view class="function-grid">
				<view class="function-item" @click="navigateTo('/pages/health-record/health-record')">
					<view class="function-icon health">📋</view>
					<text class="function-text">健康档案</text>
				</view>
			<view class="function-item" @click="navigateToBlockchain">
				<view class="function-icon blockchain">⛓️</view>
				<text class="function-text">区块链溯源</text>
			</view>
			<view class="function-item" @click="navigateTo('/pages/data-authorization/data-authorization')">
				<view class="function-icon authorization">🔐</view>
				<text class="function-text">数据授权</text>
			</view>
			<view class="function-item" @click="navigateTo('/pages/ai-recommend/ai-recommend')">
				<view class="function-icon ai">🤖</view>
				<text class="function-text">AI推荐</text>
			</view>
				<view class="function-item" @click="navigateTo('/pages/multimodal-chat/multimodal-chat')">
					<view class="function-icon chat">💬</view>
					<text class="function-text">AI对话</text>
				</view>
			</view>
		</view>

		<!-- 推荐产品 -->
		<view class="recommended-products">
			<view class="section-header">
				<text class="section-title">推荐产品</text>
				<text class="more-btn" @click="navigateTo('/pages/mall/mall')">更多 ></text>
			</view>
			
			<!-- 加载状态 -->
			<view v-if="isLoadingProducts" class="loading-state">
				<text class="loading-text">正在加载推荐产品...</text>
			</view>
			
			<!-- 产品列表 -->
			<scroll-view v-else class="product-scroll" scroll-x="true" show-scrollbar="false">
				<view class="product-list">
					<view 
						v-for="product in recommendedProducts" 
						:key="product.id" 
						class="product-card"
						@click="navigateToProductDetail(product.id)"
					>
						<image :src="product.image" class="product-image" mode="aspectFill" @error="handleImageError"></image>
						<view class="product-info">
							<text class="product-name">{{ product.name }}</text>
							<text class="product-price">¥{{ product.price }}</text>
							<text class="product-desc">{{ product.description }}</text>
						</view>
					</view>
				</view>
			</scroll-view>
			
			<!-- 空状态 -->
			<view v-if="!isLoadingProducts && recommendedProducts.length === 0" class="empty-products">
				<text class="empty-icon">📦</text>
				<text class="empty-text">暂无推荐产品</text>
			</view>
		</view>

		<!-- 健康档案预览 -->
		<view class="health-preview">
			<view class="section-title">健康档案</view>
			<view class="health-stats">
				<view class="stat-item">
					<text class="stat-number">{{ healthStats.totalRecords }}</text>
					<text class="stat-label">总记录</text>
				</view>
				<view class="stat-item">
					<text class="stat-number">{{ healthStats.thisMonth }}</text>
					<text class="stat-label">本月新增</text>
				</view>
				<view class="stat-item">
					<text class="stat-number">{{ healthStats.avgScore }}</text>
					<text class="stat-label">平均评分</text>
				</view>
			</view>
			<view class="health-actions">
				<button class="action-btn primary" @click="navigateTo('/pages/health-record/health-record')">
					查看档案
				</button>
				<button class="action-btn secondary" @click="addHealthRecord">
					添加记录
				</button>
				<button class="action-btn tertiary" @click="navigateTo('/pages/health-record-blockchain/health-record-blockchain')">
					区块链档案
				</button>
			</view>
		</view>

		<!-- 悬浮购物车按钮 -->
		<view class="floating-cart" @click="navigateTo('/pages/cart/cart')">
			<text class="cart-icon">🛒</text>
			<view v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const userInfo = reactive({
	nickname: '用户',
	isLogin: false
})

const recommendedProducts = ref([])
const isLoadingProducts = ref(false)

const healthStats = reactive({
	totalRecords: 0,
	thisMonth: 0,
	avgScore: 8.0
})

const cartCount = ref(0)

// 方法
const handleUserClick = () => {
	if (userInfo.isLogin) {
		navigation.switchTab('/pages/profile/profile')
	} else {
		navigation.navigate('/pages/login/login')
	}
}

const handleSearch = () => {
	navigation.switchTab('/pages/mall/mall')
}

const navigateTo = (url) => {
	navigation.navigateTo(url)
}

const navigateToBlockchain = () => {
	// 直接跳转到区块链溯源页面
	uni.navigateTo({
		url: '/pages/product-trace-blockchain/product-trace-blockchain'
	})
}

const navigateToProductDetail = (productId) => {
	uni.navigateTo({
		url: `/pages/product-detail/product-detail?id=${productId}`
	})
}

const addHealthRecord = () => {
	navigation.navigate('/pages/add-health-record/add-health-record')
}

const navigateToVisionTest = () => {
	console.log('点击健康档案')
	navigation.navigate('/pages/add-health-record/add-health-record')
}

// 生命周期
onMounted(() => {
	// 检查登录状态
	checkLoginStatus()
	// 加载推荐产品
	loadRecommendedProducts()
	// 加载购物车数量
	loadCartCount()
	// 加载健康档案统计
	loadHealthStats()
	
	// 监听购物车数量变化事件
	uni.$on('cartCountChanged', () => {
		console.log('首页收到购物车数量变化事件，重新加载购物车数量')
		loadCartCount()
	})
	
	// 监听健康档案更新事件
	uni.$on('healthRecordUpdated', () => {
		console.log('首页收到健康档案更新事件，重新加载统计数据')
		loadHealthStats()
	})
})

onUnmounted(() => {
	// 移除事件监听
	uni.$off('cartCountChanged')
	uni.$off('healthRecordUpdated')
})

const checkLoginStatus = async () => {
	// 检查登录状态
	const token = uni.getStorageSync('token')
	if (token) {
		userInfo.isLogin = true
		// 从后端API获取用户信息
		try {
			const response = await api.user.getUserInfo()
			console.log('首页获取用户信息:', response)
			
		if (response && response.data) {
			userInfo.nickname = response.data.nickname || '用户'
			
			// 更新本地存储 - 保存完整的用户信息，包括id
			const fullUserInfo = response.data
			uni.setStorageSync('userInfo', fullUserInfo)
			console.log('首页已保存完整userInfo:', fullUserInfo)
		}
		} catch (error) {
			console.error('首页获取用户信息失败:', error)
			// 失败时使用本地存储的数据
			const storedUserInfo = uni.getStorageSync('userInfo')
			if (storedUserInfo) {
				userInfo.nickname = storedUserInfo.nickname || '用户'
			}
		}
	}
}

const loadRecommendedProducts = async () => {
	try {
		isLoadingProducts.value = true
		console.log('开始加载推荐产品...')
		
		const response = await api.goods.getRecommendGoods()
		console.log('推荐产品API响应:', response)
		
		if (response.data && response.data.length > 0) {
			recommendedProducts.value = response.data.map(product => ({
				id: product.id,
				name: product.name,
				price: product.price,
				description: product.description || '优质护眼产品',
				image: product.image || product.images?.[0] || '/static/images/default-product.jpg'
			}))
		} else {
			// 如果没有数据，使用默认推荐产品
			recommendedProducts.value = [
				{
					id: 1,
					name: '护眼叶黄素',
					price: 89.00,
					description: '天然叶黄素，保护视网膜',
					image: 'http://47.110.78.6/images/1.jpg'
				},
				{
					id: 2,
					name: '蓝光护目镜',
					price: 199.00,
					description: '防蓝光，减少眼疲劳',
					image: 'http://47.110.78.6/images/2.jpg'
				},
				{
					id: 3,
					name: '眼部按摩仪',
					price: 299.00,
					description: '智能按摩，缓解眼疲劳',
					image: 'http://47.110.78.6/images/3.jpg'
				},
				{
					id: 4,
					name: '护眼灯',
					price: 159.00,
					description: '无频闪，护眼更健康',
					image: 'http://47.110.78.6/images/4.jpg'
				},
				{
					id: 5,
					name: '眼贴',
					price: 39.00,
					description: '草本精华，舒缓眼部',
					image: 'http://47.110.78.6/images/5.jpg'
				}
			]
		}
		
		console.log('推荐产品加载完成:', recommendedProducts.value)
		
	} catch (error) {
		console.error('加载推荐产品失败:', error)
		
		// 出错时使用默认数据
		recommendedProducts.value = [
			{
				id: 1,
				name: '护眼叶黄素',
				price: 89.00,
				description: '天然叶黄素，保护视网膜',
				image: 'http://47.110.78.6/images/1.jpg'
			},
			{
				id: 2,
				name: '蓝光护目镜',
				price: 199.00,
				description: '防蓝光，减少眼疲劳',
				image: 'http://47.110.78.6/images/2.jpg'
			},
			{
				id: 3,
				name: '眼部按摩仪',
				price: 299.00,
				description: '智能按摩，缓解眼疲劳',
				image: 'http://47.110.78.6/images/3.jpg'
			}
		]
	} finally {
		isLoadingProducts.value = false
	}
}

const loadCartCount = async () => {
	try {
		const response = await api.cart.getCartList()
		if (response.data && Array.isArray(response.data)) {
			cartCount.value = response.data.reduce((total, item) => total + (item.quantity || 0), 0)
		}
	} catch (error) {
		console.error('加载购物车数量失败:', error)
		cartCount.value = 0
	}
}

const handleImageError = (e) => {
	console.log('图片加载失败:', e)
	// 可以设置默认图片
	e.target.src = '/static/images/default-product.jpg'
}

// 计算健康评分（从区块链记录）
const calculateHealthScore = (record) => {
	let score = 8.0 // 基础分数
	
	// 从 eyeExamData 中提取视力信息
	if (record.eyeExamData) {
		// 提取左右眼视力
		const leftMatch = record.eyeExamData.match(/左眼[:\s]*(\d+\.\d+)/)
		const rightMatch = record.eyeExamData.match(/右眼[:\s]*(\d+\.\d+)/)
		
		if (leftMatch || rightMatch) {
			const left = parseFloat(leftMatch?.[1] || 0)
			const right = parseFloat(rightMatch?.[1] || 0)
			if (left > 0 || right > 0) {
				const avg = (left + right) / 2
				if (avg >= 1.0) score += 1.0
				else if (avg >= 0.8) score += 0.5
				else if (avg < 0.5) score -= 1.0
			}
		}
		
		// 提取眼压信息
		const pressureMatch = record.eyeExamData.match(/眼压[:\s]*(\d+)mmHg/)
		if (pressureMatch) {
			const pressure = parseInt(pressureMatch[1])
			if (pressure >= 10 && pressure <= 21) score += 0.5
			else if (pressure > 21) score -= 0.5
		}
	}
	
	// 从 medicationRecord 中检查疾病史
	if (record.medicationRecord && record.medicationRecord.includes('疾病:有')) {
		score -= 0.5
	}
	
	return Math.max(0, Math.min(10, score))
}

// 计算统计数据（从区块链记录）
const calculateStats = (records) => {
	try {
		if (records && records.length > 0) {
			healthStats.totalRecords = records.length
			
			// 计算本月新增
			const now = new Date()
			const thisMonthStart = new Date(now.getFullYear(), now.getMonth(), 1)
			healthStats.thisMonth = records.filter(record => {
				const recordDate = new Date(record.timestamp * 1000)
				return recordDate >= thisMonthStart
			}).length
			
			// 计算平均评分
			const scores = records.map(record => calculateHealthScore(record))
			healthStats.avgScore = scores.length > 0 ? (scores.reduce((sum, s) => sum + s, 0) / scores.length).toFixed(1) : 8.0
		} else {
			healthStats.totalRecords = 0
			healthStats.thisMonth = 0
			healthStats.avgScore = 8.0
		}
		
		console.log('统计数据计算完成:', healthStats)
		
	} catch (error) {
		console.error('计算统计数据失败:', error)
		healthStats.totalRecords = 0
		healthStats.thisMonth = 0
		healthStats.avgScore = 8.0
	}
}

const loadHealthStats = async () => {
	try {
		console.log('开始加载健康档案统计...')
		
		// 使用新的区块链接口
		const response = await api.health.getBlockchainHealthRecords()
		console.log('区块链健康档案API响应:', response)
		
		if (response.data && response.data.length > 0) {
			// 从区块链记录计算统计数据
			calculateStats(response.data)
		} else {
			// 没有数据时重置为0
			healthStats.totalRecords = 0
			healthStats.thisMonth = 0
			healthStats.avgScore = 8.0
		}
		
		console.log('健康档案统计加载完成:', healthStats)
		
	} catch (error) {
		console.error('加载健康档案统计失败:', error)
		
		// 使用默认统计数据
		healthStats.totalRecords = 0
		healthStats.thisMonth = 0
		healthStats.avgScore = 8.0
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
}

/* 头部样式 */
.header {
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	padding: 40rpx 40rpx 30rpx;
	color: white;
}

.header-content {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.header-text {
	flex: 1;
}

.title {
	font-size: 36rpx;
	font-weight: bold;
	display: block;
	margin-bottom: 10rpx;
}

.subtitle {
	font-size: 24rpx;
	opacity: 0.9;
}

.user-section {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 10rpx 20rpx;
	background-color: rgba(255, 255, 255, 0.2);
	border-radius: 30rpx;
	min-width: 80rpx;
}

.user-name {
	font-size: 28rpx;
	color: white;
	font-weight: bold;
}

/* 搜索栏 */
.search-bar {
	padding: 30rpx 40rpx;
	background-color: white;
}

.search-input {
	display: flex;
	align-items: center;
	padding: 20rpx 30rpx;
	background-color: #f8f9fa;
	border-radius: 50rpx;
	border: 2rpx solid #e9ecef;
}

.search-icon {
	font-size: 28rpx;
	margin-right: 20rpx;
	color: #6c757d;
}

.search-placeholder {
	font-size: 28rpx;
	color: #6c757d;
}

/* 快捷功能 */
.quick-functions {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.section-title {
	font-size: 32rpx;
	font-weight: bold;
	margin-bottom: 30rpx;
	color: #333;
}

.function-grid {
	display: flex;
	justify-content: space-between;
}

.function-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex: 1;
}

.function-icon {
	width: 100rpx;
	height: 100rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 40rpx;
	margin-bottom: 20rpx;
}

.function-icon.health {
	background-color: #e8f5e8;
}

.function-icon.trace {
	background-color: #e3f2fd;
}

.function-icon.ai {
	background-color: #f3e5f5;
}

.function-icon.chat {
	background-color: #fff3e0;
}

.function-text {
	font-size: 24rpx;
	color: #666;
}

/* 推荐产品 */
.recommended-products {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.more-btn {
	font-size: 24rpx;
	color: #27ae60;
}

.product-scroll {
	white-space: nowrap;
}

.product-list {
	display: flex;
	gap: 30rpx;
}

.product-card {
	width: 280rpx;
	background-color: #f8f9fa;
	border-radius: 20rpx;
	overflow: hidden;
	flex-shrink: 0;
}

.product-image {
	width: 100%;
	height: 200rpx;
	background-color: #e9ecef;
}

.product-info {
	padding: 20rpx;
}

.product-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 10rpx;
}

.product-price {
	font-size: 32rpx;
	color: #27ae60;
	font-weight: bold;
	display: block;
	margin-bottom: 10rpx;
}

.product-desc {
	font-size: 22rpx;
	color: #666;
	line-height: 1.4;
}

/* 加载状态 */
.loading-state {
	padding: 60rpx 0;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: #999;
}

/* 空状态 */
.empty-products {
	padding: 60rpx 0;
	text-align: center;
}

.empty-icon {
	font-size: 60rpx;
	margin-bottom: 20rpx;
	display: block;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

/* 健康档案预览 */
.health-preview {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.health-stats {
	display: flex;
	justify-content: space-around;
	margin-bottom: 40rpx;
}

.stat-item {
	text-align: center;
}

.stat-number {
	font-size: 48rpx;
	font-weight: bold;
	color: #27ae60;
	display: block;
	margin-bottom: 10rpx;
}

.stat-label {
	font-size: 24rpx;
	color: #666;
}

.health-actions {
	display: flex;
	gap: 20rpx;
}

.action-btn {
	flex: 1;
	padding: 20rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.action-btn.primary {
	background-color: #27ae60;
	color: white;
}

.action-btn.secondary {
	background-color: #f8f9fa;
	color: #27ae60;
	border: 2rpx solid #27ae60;
}

.action-btn.tertiary {
	background-color: #fff8e1;
	color: #f57c00;
	border: 2rpx solid #f57c00;
}

/* 悬浮购物车 */
.floating-cart {
	position: fixed;
	right: 40rpx;
	bottom: 120rpx;
	width: 100rpx;
	height: 100rpx;
	background-color: #27ae60;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 20rpx rgba(39, 174, 96, 0.3);
	z-index: 999;
}

.cart-icon {
	font-size: 40rpx;
	color: white;
}

.cart-badge {
	position: absolute;
	top: -10rpx;
	right: -10rpx;
	background-color: #e74c3c;
	color: white;
	font-size: 20rpx;
	padding: 8rpx 12rpx;
	border-radius: 20rpx;
	min-width: 30rpx;
	text-align: center;
}
</style>