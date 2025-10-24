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
				<view class="stat-item" @click="navigateTo('/pages/health-record/health-record')">
					<text class="stat-number">{{ userStats.healthRecords }}</text>
					<text class="stat-label">健康档案</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/my-orders/my-orders')">
					<text class="stat-number">{{ userStats.orders }}</text>
					<text class="stat-label">订单数量</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/my-favorites/my-favorites')">
					<text class="stat-number">{{ userStats.favorites }}</text>
					<text class="stat-label">收藏商品</text>
				</view>
				<view class="stat-item" @click="navigateTo('/pages/coupons/coupons')">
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
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">健康管理</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/health-record/health-record')">
						<view class="menu-icon health">📋</view>
						<text class="menu-text">健康档案</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/ai-recommend/ai-recommend')">
						<view class="menu-icon ai">🤖</view>
						<text class="menu-text">AI智能推荐</text>
						<text class="menu-arrow">></text>
					</view>
					<view class="menu-item" @click="navigateTo('/pages/product-trace/product-trace')">
						<view class="menu-icon trace">🔍</view>
						<text class="menu-text">产品溯源</text>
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
import { navigation } from '@/utils/navigation.js'

// 响应式数据
const userInfo = reactive({
	id: '123456789',
	nickname: '用户昵称',
	avatar: '/static/images/avatar.jpg',
	level: 'VIP会员'
})

const userStats = reactive({
	healthRecords: 156,
	orders: 23,
	favorites: 12,
	coupons: 5
})

// 方法
const editProfile = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const navigateTo = (url) => {
	navigation.navigateTo(url)
}

const showSettings = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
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
	// 加载用户信息
	loadUserInfo()
	// 加载用户统计数据
	loadUserStats()
})

const loadUserInfo = async () => {
	try {
		// 先从本地存储获取用户信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, storedUserInfo)
		}
		
		// 然后从服务器获取最新信息
		const response = await api.user.getUserInfo()
		const userData = response.data
		
		// 更新用户信息
		userInfo.id = userData.id
		userInfo.nickname = userData.nickname || userData.username
		userInfo.avatar = userData.avatar || '/static/images/default-avatar.png'
		userInfo.level = 'VIP会员' // 可以根据用户等级设置
		
		// 保存到本地存储
		uni.setStorageSync('userInfo', userInfo)
		
	} catch (error) {
		console.error('获取用户信息失败:', error)
		// 如果获取失败，使用本地存储的信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, storedUserInfo)
		}
	}
}

const loadUserStats = async () => {
	try {
		// 这里可以调用其他API获取统计数据
		// 暂时使用模拟数据
		userStats.healthRecords = 156
		userStats.orders = 23
		userStats.favorites = 12
		userStats.coupons = 5
	} catch (error) {
		console.error('获取统计数据失败:', error)
	}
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
