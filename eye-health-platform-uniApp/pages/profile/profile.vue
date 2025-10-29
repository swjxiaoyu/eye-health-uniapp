<template>
	<view class="container">
		<!-- 用户信息头部 -->
		<view class="user-header">
			<view class="user-info">
				<image :src="userInfo.avatar" class="user-avatar" mode="aspectFill"></image>
				<view class="user-details">
					<text class="user-name">{{ userInfo.nickname }}</text>
					<text class="user-id">ID: {{ userInfo.id }}</text>
					<view class="user-level">
						<text class="level-text">{{ userInfo.level }}</text>
					</view>
				</view>
			</view>
			<view class="edit-btn" @click="editProfile">
				<text class="edit-icon">✏️</text>
			</view>
		</view>

		<!-- 统计数据 -->
		<view class="stats-section">
			<view class="stats-grid">
				<view class="stat-item" @click="navigateToHealthRecord">
					<text class="stat-number">{{ userStats.healthRecords }}</text>
					<text class="stat-label">健康档案</text>
				</view>
				<view class="stat-item" @click="navigateToOrders">
					<text class="stat-number">{{ userStats.orders }}</text>
					<text class="stat-label">订单数量</text>
				</view>
				<view class="stat-item" @click="navigateToFavorites">
					<text class="stat-number">{{ userStats.favorites }}</text>
					<text class="stat-label">收藏商品</text>
				</view>
				<view class="stat-item" @click="navigateToCoupons">
					<text class="stat-number">{{ userStats.coupons }}</text>
					<text class="stat-label">优惠券</text>
				</view>
			</view>
		</view>

		<!-- 功能菜单 -->
		<view class="menu-section">
			<view class="menu-group">
				<text class="group-title">订单管理</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/my-orders/my-orders')">
						<view class="menu-icon order">📦</view>
						<text class="menu-text">我的订单</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/address-manage/address-manage')">
						<view class="menu-icon address">📍</view>
						<text class="menu-text">收货地址</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/my-reviews/my-reviews')">
						<view class="menu-icon review">⭐</view>
						<text class="menu-text">我的评价</text>
						<text class="menu-arrow">></text>
					</view>
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">健康管理</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/health-profile/health-profile')">
						<view class="menu-icon health">📋</view>
						<text class="menu-text">健康档案</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/health-record-blockchain/health-record-blockchain')">
						<view class="menu-icon blockchain">⛓️</view>
						<text class="menu-text">眼健康区块链数据</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/add-health-record/add-health-record')">
						<view class="menu-icon vision">➕</view>
						<text class="menu-text">添加健康档案</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/ai-recommend/ai-recommend')">
						<view class="menu-icon ai">🤖</view>
						<text class="menu-text">AI智能推荐</text>
						<text class="menu-arrow">></text>
					</view>
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">服务支持</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/customer-service/customer-service')">
						<view class="menu-icon service">💬</view>
						<text class="menu-text">客服中心</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/coupons/coupons')">
						<view class="menu-icon coupon">🎫</view>
						<text class="menu-text">优惠券</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/my-favorites/my-favorites')">
						<view class="menu-icon favorite">❤️</view>
						<text class="menu-text">我的收藏</text>
						<text class="menu-arrow">></text>
					</view>
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">设置</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/multimodal-chat/multimodal-chat')">
						<view class="menu-icon chat">💬</view>
						<text class="menu-text">AI对话</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="showSettings">
						<view class="menu-icon settings">⚙️</view>
						<text class="menu-text">设置</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="showAbout">
						<view class="menu-icon about">ℹ️</view>
						<text class="menu-text">关于我们</text>
						<text class="menu-arrow">></text>
					</view>
				</view>
			</view>
		</view>

		<!-- 退出登录 -->
		<view class="logout-section">
			<button class="logout-btn" @click="logout">退出登录</button>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'

// 响应式数据
const userInfo = reactive({
	id: '123456789',
	nickname: '用户昵称',
	avatar: '/static/images/avatar.jpg',
	level: 'VIP会员'
})

const userStats = reactive({
	healthRecords: 0,
	orders: 0,
	favorites: 0,
	coupons: 0
})

// 添加加载状态控制
const isLoadingStats = ref(false)
const lastLoadTime = ref(0)
const isLoadingUserInfo = ref(false)
const lastLoadUserInfoTime = ref(0)
const lastUserInfoUpdateTime = ref(0)

// 方法
const editProfile = () => {
	console.log('跳转到编辑用户信息页面')
	navigation.navigateTo('/pages/edit-profile/edit-profile')
}

const navigateTo = (url) => {
	navigation.navigateTo(url)
}

// 按需加载的导航方法
const navigateToHealthRecord = async () => {
	console.log('点击健康档案，按需加载数据')
	await loadHealthRecordCount()
	navigation.navigateTo('/pages/health-record/health-record')
}

const navigateToOrders = async () => {
	console.log('点击订单数量，按需加载数据')
	await loadOrderCount()
	navigation.navigateTo('/pages/my-orders/my-orders')
}

const navigateToFavorites = async () => {
	console.log('点击收藏商品，按需加载数据')
	await loadFavoriteCount()
	navigation.navigateTo('/pages/my-favorites/my-favorites')
}

const navigateToCoupons = async () => {
	console.log('点击优惠券，按需加载数据')
	await loadCouponCount()
	navigation.navigateTo('/pages/coupons/coupons')
}

const navigateToVisionTest = () => {
	console.log('点击健康档案')
	uni.navigateTo({
		url: '/pages/health-record/health-record'
	})
}

const showSettings = () => {
	navigation.navigateTo('/pages/account-settings/account-settings')
}

const showAbout = () => {
	uni.showModal({
		title: '关于我们',
		content: '全球去中心化眼健康平台 v1.0.0\n\n致力于守护您的眼部健康',
		showCancel: false
	})
}

const logout = () => {
	uni.showModal({
		title: '确认退出',
		content: '确定要退出登录吗？',
		success: (res) => {
			if (res.confirm) {
				// 清除登录信息
				uni.removeStorageSync('token')
				uni.removeStorageSync('userInfo')
				
				// 清除钱包相关数据
				uni.removeStorageSync('walletAddress')
				uni.removeStorageSync('loginType')
				
				console.log('✅ 已清除所有登录数据和钱包数据')
				
				uni.showToast({
					title: '已退出登录',
					icon: 'success'
				})
				
				// 跳转到登录页
				setTimeout(() => {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}, 1500)
			}
		}
	})
}

// 生命周期
onMounted(() => {
	// 检查登录状态
	if (!checkLoginAndRedirect(false)) {
		// 未登录，会跳转到登录页
		return
	}
	
	// 首次加载用户信息和统计数据（强制刷新）
	loadUserInfo(true)
	loadUserStats(true)
})

// 页面显示时刷新用户信息和统计数据（智能刷新）
onShow(() => {
	console.log('个人中心页面显示，智能刷新用户信息和统计数据')
	
	// 检查登录状态
	if (!checkLoginAndRedirect(false)) {
		// 未登录，会跳转到登录页
		return
	}
	
	// 检查本地存储的用户信息更新时间
	const storedUserInfo = uni.getStorageSync('userInfo')
	const currentTime = Date.now()
	
	// 如果本地存储的用户信息更新时间比上次加载时间新，说明用户信息已更新，需要刷新
	if (storedUserInfo && storedUserInfo.updateTime && storedUserInfo.updateTime > lastLoadUserInfoTime.value) {
		console.log('检测到用户信息已更新，强制刷新')
		loadUserInfo(true)
		loadUserStats(true)  // 同时刷新统计数据
	} else if (lastLoadUserInfoTime.value === 0) {
		// 如果是首次加载，强制刷新
		console.log('首次加载，强制刷新')
		loadUserInfo(true)
		loadUserStats(true)
	} else {
		// 其他情况，智能刷新（检查时间间隔）
		console.log('智能刷新用户信息和统计数据')
		loadUserInfo(false)
		loadUserStats(false)
	}
})

const loadUserInfo = async (forceRefresh = false) => {
	// 防止重复请求
	if (isLoadingUserInfo.value) {
		console.log('用户信息正在加载中，跳过重复请求')
		return
	}
	
	// 如果不是强制刷新，检查是否需要重新加载（3分钟内不重复加载）
	const now = Date.now()
	if (!forceRefresh && now - lastLoadUserInfoTime.value < 3 * 60 * 1000) {
		console.log('用户信息加载时间间隔太短，跳过重复请求')
		return
	}
	
	try {
		isLoadingUserInfo.value = true
		lastLoadUserInfoTime.value = now
		console.log('开始加载用户信息...')
		
		// 先从本地存储获取用户信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, storedUserInfo)
		}
		
		// 然后从服务器获取最新信息
		const response = await api.user.getUserInfo()
		const userData = response.data
		
		// 保存服务器返回的完整用户信息
		uni.setStorageSync('userInfo', userData)
		
		console.log('用户信息加载完成:', userData)
		
	} catch (error) {
		console.error('获取用户信息失败:', error)
		// 如果获取失败，使用本地存储的信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, storedUserInfo)
		}
	} finally {
		isLoadingUserInfo.value = false
	}
}

// 统一的用户统计数据加载方法
const loadUserStats = async (forceRefresh = false) => {
	// 防止重复请求
	if (isLoadingStats.value) {
		console.log('统计数据正在加载中，跳过重复请求')
		return
	}
	
	// 如果不是强制刷新，检查是否需要重新加载（5分钟内不重复加载）
	const now = Date.now()
	if (!forceRefresh && now - lastLoadTime.value < 5 * 60 * 1000) {
		console.log('统计数据加载时间间隔太短，跳过重复请求')
		return
	}
	
	try {
		isLoadingStats.value = true
		lastLoadTime.value = now
		console.log('开始加载用户统计数据...')
		
		const response = await api.user.getUserStats()
		console.log('用户统计数据API响应:', response)
		
		if (response.data) {
			userStats.healthRecords = response.data.healthRecords || 0
			userStats.orders = response.data.orders || 0
			userStats.favorites = response.data.favorites || 0
			userStats.coupons = response.data.coupons || 0
			
			console.log('用户统计数据加载完成:', userStats)
		}
		
	} catch (error) {
		console.error('加载用户统计数据失败:', error)
		// 如果获取失败，保持默认值
	} finally {
		isLoadingStats.value = false
	}
}

// 按需加载各项统计数据（保留原有方法，但调用统一接口）
const loadHealthRecordCount = async () => {
	await loadUserStats(true)
}

const loadOrderCount = async () => {
	await loadUserStats(true)
}

const loadFavoriteCount = async () => {
	await loadUserStats(true)
}

const loadCouponCount = async () => {
	await loadUserStats(true)
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

/* 用户信息头部 */
.user-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 40rpx 30rpx;
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	color: white;
}

.user-info {
	display: flex;
	align-items: center;
	flex: 1;
}

.user-avatar {
	width: 120rpx;
	height: 120rpx;
	border-radius: 50%;
	background-color: rgba(255, 255, 255, 0.2);
	margin-right: 30rpx;
}

.user-details {
	flex: 1;
}

.user-name {
	font-size: 36rpx;
	font-weight: bold;
	margin-bottom: 10rpx;
	display: block;
}

.user-id {
	font-size: 24rpx;
	opacity: 0.8;
	margin-bottom: 15rpx;
	display: block;
}

.user-level {
	background-color: rgba(255, 255, 255, 0.2);
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	display: inline-block;
}

.level-text {
	font-size: 22rpx;
}

.edit-btn {
	width: 60rpx;
	height: 60rpx;
	background-color: rgba(255, 255, 255, 0.2);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.edit-icon {
	font-size: 28rpx;
}

/* 统计数据 */
.stats-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.stats-grid {
	display: flex;
	gap: 20rpx;
}

.stat-item {
	flex: 1;
	text-align: center;
	padding: 20rpx;
	background-color: #f8f9fa;
	border-radius: 20rpx;
}

.stat-number {
	font-size: 36rpx;
	font-weight: bold;
	color: #27ae60;
	display: block;
	margin-bottom: 10rpx;
}

.stat-label {
	font-size: 22rpx;
	color: #666;
}

/* 功能菜单 */
.menu-section {
	padding: 0 30rpx;
}

.menu-group {
	margin-bottom: 30rpx;
}

.group-title {
	font-size: 28rpx;
	color: #999;
	margin-bottom: 20rpx;
	padding-left: 10rpx;
}

.menu-list {
	background-color: white;
	border-radius: 20rpx;
	overflow: hidden;
}

.menu-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.menu-item:last-child {
	border-bottom: none;
}

.menu-icon {
	width: 60rpx;
	height: 60rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 32rpx;
	margin-right: 30rpx;
}

.menu-icon.order {
	background-color: #e3f2fd;
}

.menu-icon.address {
	background-color: #fff3e0;
}

.menu-icon.health {
	background-color: #e8f5e8;
}

.menu-icon.vision {
	background-color: #fff8e1;
}

.menu-icon.ai {
	background-color: #f3e5f5;
}

.menu-icon.trace {
	background-color: #e0f2f1;
}

.menu-icon.service {
	background-color: #e8eaf6;
}

.menu-icon.coupon {
	background-color: #fff8e1;
}

.menu-icon.favorite {
	background-color: #fce4ec;
}

.menu-icon.chat {
	background-color: #e0f7fa;
}

.menu-icon.settings {
	background-color: #f1f8e9;
}

.menu-icon.about {
	background-color: #e3f2fd;
}

.menu-text {
	flex: 1;
	font-size: 28rpx;
	color: #333;
}

.menu-arrow {
	font-size: 24rpx;
	color: #ccc;
}

/* 退出登录 */
.logout-section {
	padding: 30rpx;
	margin-bottom: 40rpx;
}

.logout-btn {
	width: 100%;
	background-color: #e74c3c;
	color: white;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}
</style>
