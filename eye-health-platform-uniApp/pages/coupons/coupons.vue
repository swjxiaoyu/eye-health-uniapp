<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">优惠券</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 标签页 -->
		<view class="tabs">
			<view 
				v-for="tab in tabs" 
				:key="tab.value"
				:class="['tab-item', { active: activeTab === tab.value }]"
				@click="switchTab(tab.value)"
			>
				<text class="tab-text">{{ tab.label }}</text>
			</view>
		</view>
		
		<!-- 内容区域 -->
		<view class="content">
			<!-- 可领取优惠券 -->
			<view v-if="activeTab === 'available'" class="coupon-section">
				<view v-if="isLoading" class="loading-state">
					<text class="loading-text">正在加载优惠券...</text>
				</view>
				
				<view v-else-if="availableCoupons.length > 0" class="coupon-list">
					<view v-for="coupon in availableCoupons" :key="coupon.id" class="coupon-item">
						<view class="coupon-content">
							<view class="coupon-left">
								<view class="coupon-amount">
									<text class="amount-symbol">¥</text>
									<text class="amount-value">{{ coupon.discountAmount || coupon.amount }}</text>
								</view>
								<view class="coupon-threshold">
									<text class="threshold-text">满{{ coupon.minAmount || coupon.threshold }}可用</text>
								</view>
							</view>
							
							<view class="coupon-right">
								<view class="coupon-info">
									<text class="coupon-name">{{ coupon.name }}</text>
									<text class="coupon-desc">{{ coupon.description }}</text>
									<text class="coupon-type">{{ coupon.typeName }}</text>
								</view>
								
								<view class="coupon-actions">
									<button class="receive-btn" @click="receiveCoupon(coupon.id)">
										<text class="receive-text">立即领取</text>
									</button>
								</view>
							</view>
						</view>
						
						<view class="coupon-footer">
							<text class="valid-time">有效期：{{ coupon.validStartTime }} 至 {{ coupon.validEndTime }}</text>
							<text class="remaining-count">剩余{{ coupon.remainingCount }}张</text>
						</view>
					</view>
				</view>
				
				<view v-else class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Ticket, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无可用优惠券</text>
					<text class="empty-desc">请关注后续活动</text>
				</view>
			</view>
			
			<!-- 我的优惠券 -->
			<view v-else-if="activeTab === 'my'" class="coupon-section">
				<view v-if="isLoading" class="loading-state">
					<text class="loading-text">正在加载我的优惠券...</text>
				</view>
				
				<view v-else-if="myCoupons.length > 0" class="coupon-list">
					<view v-for="coupon in myCoupons" :key="coupon.id" class="coupon-item">
						<view class="coupon-content">
							<view class="coupon-left">
								<view class="coupon-amount">
									<text class="amount-symbol">¥</text>
									<text class="amount-value">{{ coupon.discountAmount || coupon.amount }}</text>
								</view>
								<view class="coupon-threshold">
									<text class="threshold-text">满{{ coupon.minAmount || coupon.threshold }}可用</text>
								</view>
							</view>
							
							<view class="coupon-right">
								<view class="coupon-info">
									<text class="coupon-name">{{ coupon.name }}</text>
									<text class="coupon-desc">{{ coupon.description }}</text>
									<text class="coupon-type">{{ coupon.typeName }}</text>
								</view>
								
								<view class="coupon-status">
									<text :class="['status-text', getStatusClass(coupon.status)]">
										{{ coupon.statusName }}
									</text>
								</view>
								
								<view class="coupon-actions" v-if="coupon.status === 1">
									<button class="use-btn" @click="useCoupon(coupon)">
										<text class="use-text">去使用</text>
									</button>
								</view>
							</view>
						</view>
						
						<view class="coupon-footer">
							<text class="received-time">领取时间：{{ coupon.createdTime }}</text>
							<text v-if="coupon.usedTime" class="used-time">使用时间：{{ coupon.usedTime }}</text>
						</view>
					</view>
				</view>
				
				<view v-else class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Ticket, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无优惠券</text>
					<text class="empty-desc">快去领取优惠券吧</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { api } from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'
import { navigation } from '@/utils/navigation.js'
// ElementPlus 图标
import { ArrowLeft, Ticket } from '@element-plus/icons-vue'

// 图标渲染函数
const renderIcon = (IconComponent, size = 28, color = '#333') => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: size + 'rpx', 
			height: size + 'rpx',
			color: color
		} 
	})
}

// 返回上一页
const goBack = () => {
	navigation.goBack()
}

// 响应式数据
const activeTab = ref('available')
const isLoading = ref(false)
const availableCoupons = ref([])
const myCoupons = ref([])

const tabs = ref([
	{ label: '可领取', value: 'available' },
	{ label: '我的优惠券', value: 'my' }
])

// 方法
const switchTab = (tab) => {
	activeTab.value = tab
	if (tab === 'available') {
		loadAvailableCoupons()
	} else if (tab === 'my') {
		loadMyCoupons()
	}
}

const loadAvailableCoupons = async () => {
	try {
		isLoading.value = true
		console.log('开始加载可领取优惠券...')
		
		const response = await api.coupon.getCouponList()
		console.log('可领取优惠券API响应:', response)
		
		if (response.data && response.data.length > 0) {
			availableCoupons.value = response.data
		} else {
			availableCoupons.value = []
		}
		
		console.log('可领取优惠券数据加载完成:', availableCoupons.value)
		
	} catch (error) {
		console.error('加载可领取优惠券失败:', error)
		availableCoupons.value = []
		
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const loadMyCoupons = async () => {
	try {
		isLoading.value = true
		console.log('开始加载我的优惠券...')
		
		const response = await api.coupon.getUserCoupons()
		console.log('我的优惠券API响应:', response)
		
		if (response.data && response.data.length > 0) {
			myCoupons.value = response.data
		} else {
			myCoupons.value = []
		}
		
		console.log('我的优惠券数据加载完成:', myCoupons.value)
		
	} catch (error) {
		console.error('加载我的优惠券失败:', error)
		myCoupons.value = []
		
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const receiveCoupon = async (couponId) => {
	try {
		console.log('开始领取优惠券:', couponId)
		
		const response = await api.coupon.receiveCoupon(couponId)
		console.log('领取优惠券API响应:', response)
		
		uni.showToast({
			title: '领取成功',
			icon: 'success'
		})
		
		// 重新加载可领取优惠券列表
		loadAvailableCoupons()
		
	} catch (error) {
		console.error('领取优惠券失败:', error)
		uni.showToast({
			title: error.message || '领取失败，请重试',
			icon: 'none'
		})
	}
}

const getStatusClass = (status) => {
	switch (status) {
		case 1: return 'status-unused'
		case 2: return 'status-used'
		case 3: return 'status-expired'
		default: return 'status-unknown'
	}
}

const useCoupon = (coupon) => {
	console.log('使用优惠券:', coupon)
	
	// 跳转到商品页面
	uni.switchTab({
		url: '/pages/mall/mall',
		success: () => {
			console.log('跳转到商品页面成功')
			uni.showToast({
				title: '请选择商品使用优惠券',
				icon: 'none',
				duration: 2000
			})
		},
		fail: (error) => {
			console.error('跳转失败:', error)
			uni.showToast({
				title: '跳转失败',
				icon: 'none'
			})
		}
	})
}

// 生命周期
onMounted(() => {
	console.log('优惠券页面加载')
	
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	loadAvailableCoupons()
})
</script>

<style scoped>
/* 头部样式 */
.header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 50rpx 30rpx 30rpx;
	background-color: white;
	color: #333;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	position: relative;
}

.header-left {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.05);
	transition: all 0.3s ease;
}

.header-left:active {
	background: rgba(0, 0, 0, 0.1);
	transform: scale(0.95);
}

.title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
	flex: 1;
	text-align: center;
	letter-spacing: 2rpx;
}

.header-right {
	width: 60rpx;
}

.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

/* 标签页 */
.tabs {
	display: flex;
	background-color: white;
	border-bottom: 2rpx solid #e9ecef;
}

.tab-item {
	flex: 1;
	padding: 30rpx 20rpx;
	text-align: center;
	position: relative;
}

.tab-item.active {
	background-color: #f8f9fa;
}

.tab-item.active::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%);
	width: 60rpx;
	height: 4rpx;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	border-radius: 2rpx;
}

.tab-text {
	font-size: 28rpx;
	color: #666;
}

.tab-item.active .tab-text {
	color: #3498db;
	font-weight: 600;
}

/* 内容区域 */
.content {
	padding: 20rpx;
}

.coupon-section {
	margin-top: 20rpx;
}

/* 加载状态 */
.loading-state {
	display: flex;
	justify-content: center;
	align-items: center;
	padding: 80rpx 40rpx;
}

.loading-text {
	font-size: 28rpx;
	color: #666;
}

/* 优惠券列表 */
.coupon-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.coupon-item {
	background-color: white;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.1);
}

.coupon-content {
	display: flex;
	padding: 30rpx;
}

.coupon-left {
	width: 200rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	background: linear-gradient(135deg, #ff6b6b, #ff8e8e);
	border-radius: 15rpx;
	margin-right: 30rpx;
}

.coupon-amount {
	display: flex;
	align-items: baseline;
	margin-bottom: 10rpx;
}

.amount-symbol {
	font-size: 24rpx;
	color: white;
	font-weight: bold;
}

.amount-value {
	font-size: 48rpx;
	color: white;
	font-weight: bold;
}

.coupon-threshold {
	text-align: center;
}

.threshold-text {
	font-size: 20rpx;
	color: white;
	opacity: 0.9;
}

.coupon-right {
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
}

.coupon-info {
	flex: 1;
}

.coupon-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.coupon-desc {
	font-size: 24rpx;
	color: #666;
	margin-bottom: 10rpx;
	display: block;
}

.coupon-type {
	font-size: 22rpx;
	color: #3498db;
	background-color: #EBF5FB;
	padding: 4rpx 12rpx;
	border-radius: 20rpx;
	display: inline-block;
}

.coupon-actions {
	margin-top: 20rpx;
}

.receive-btn {
	background-color: #3498db;
	color: white;
	padding: 16rpx 32rpx;
	border-radius: 50rpx;
	font-size: 24rpx;
	border: none;
}

.use-btn {
	background-color: #ff6b6b;
	color: white;
	padding: 16rpx 32rpx;
	border-radius: 50rpx;
	font-size: 24rpx;
	border: none;
	margin-top: 10rpx;
}

.use-text {
	color: white;
	font-size: 24rpx;
}

.coupon-status {
	margin-top: 20rpx;
}

.status-text {
	font-size: 24rpx;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-weight: bold;
}

.status-unused {
	background-color: #EBF5FB;
	color: #3498db;
}

.status-used {
	background-color: #f8f9fa;
	color: #999;
}

.status-expired {
	background-color: #ffe8e8;
	color: #e74c3c;
}

.status-unknown {
	background-color: #f8f9fa;
	color: #666;
}

.coupon-footer {
	padding: 20rpx 30rpx;
	background-color: #f8f9fa;
	border-top: 2rpx solid #e9ecef;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.valid-time,
.received-time,
.used-time,
.remaining-count {
	font-size: 22rpx;
	color: #999;
}

.remaining-count {
	color: #3498db;
	font-weight: 600;
}

.empty-icon-wrapper {
	width: 200rpx;
	height: 200rpx;
	margin-bottom: 30rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	opacity: 0.4;
}

.empty-text {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 15rpx;
	font-weight: 600;
}

.empty-desc {
	font-size: 24rpx;
	color: #999;
	text-align: center;
	line-height: 1.5;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 40rpx;
}
</style>
