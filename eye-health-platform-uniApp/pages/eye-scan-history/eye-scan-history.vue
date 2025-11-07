<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="header-left">
					<view class="logo-circle">
						<component :is="renderIcon(Clock, 40, '#ffffff')" />
					</view>
					<text class="header-title">分析历史</text>
				</view>
				<view class="header-right">
					<button class="header-btn" @click="goToScan">
						<component :is="renderIcon(Camera, 32, '#3498db')" />
					</button>
				</view>
			</view>
		</view>

		<!-- 扫描记录列表 -->
		<view class="record-list">
			<!-- 加载状态 -->
			<view v-if="isLoading" class="loading-state">
				<text class="loading-text">加载中...</text>
			</view>

			<!-- 空状态 -->
			<view v-else-if="records.length === 0" class="card empty-card">
				<view class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Document, 80, '#cccccc')" />
					</view>
					<text class="empty-text">暂无扫描记录</text>
					<text class="empty-desc">点击右上角相机图标开始扫描</text>
					<button class="empty-btn" @click="goToScan">立即扫描</button>
				</view>
			</view>

			<!-- 记录列表 -->
			<view v-else class="records">
				<view v-for="record in records" :key="record.id" class="card record-item" @click="viewRecord(record)">
					<view class="record-image">
						<image :src="record.imageUrl" mode="aspectFill" class="image"></image>
						<view class="score-badge" :class="getScoreClass(record.healthScore)">
							<text class="score-text">{{ record.healthScore }}分</text>
						</view>
					</view>
					<view class="record-info">
						<view class="record-header">
							<text class="record-time">{{ formatTime(record.createdTime) }}</text>
							<view class="risk-badge" :class="getRiskClass(record.riskLevel)">
								<text class="risk-text">{{ getRiskText(record.riskLevel) }}</text>
							</view>
						</view>
						<view v-if="record.symptoms" class="record-symptoms">
							<text class="symptom-label">症状：</text>
							<text class="symptom-text">{{ record.symptoms }}</text>
						</view>
						<view v-if="record.recommendations" class="record-recommendations">
							<text class="recommendation-text">{{ record.recommendations.substring(0, 50) }}...</text>
						</view>
					</view>
					<view class="record-arrow">
						<component :is="renderIcon(Right, 24, '#ccc')" />
					</view>
				</view>
			</view>
		</view>
		
		<!-- 自定义底部导航栏 -->
		<custom-tabbar />
	</view>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { Camera, Clock, Document, Right } from '@element-plus/icons-vue'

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

// 响应式数据
const records = ref([])
const isLoading = ref(false)

// 方法
const goBack = () => {
	uni.navigateBack()
}

const viewRecord = (record) => {
	uni.navigateTo({
		url: `/pages/eye-scan-detail/eye-scan-detail?id=${record.id}`
	})
}

const loadRecords = async () => {
	const userInfo = uni.getStorageSync('userInfo')
	if (!userInfo || !userInfo.id) {
		uni.showToast({
			title: '请先登录',
			icon: 'none'
		})
		setTimeout(() => {
			uni.navigateTo({
				url: '/pages/login/login'
			})
		}, 1500)
		return
	}

	try {
		isLoading.value = true
		const response = await api.scan.getScanHistory(userInfo.id)
		
		if (response.code === 200 && response.data) {
			records.value = response.data
		} else {
			throw new Error(response.message || '加载失败')
		}
	} catch (error) {
		console.error('加载记录失败:', error)
		uni.showToast({
			title: error.message || '加载失败',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const formatTime = (time) => {
	if (!time) return ''
	const date = new Date(time)
	const now = new Date()
	const diff = now - date
	
	if (diff < 60000) {
		return '刚刚'
	} else if (diff < 3600000) {
		return `${Math.floor(diff / 60000)}分钟前`
	} else if (diff < 86400000) {
		return `${Math.floor(diff / 3600000)}小时前`
	} else if (diff < 604800000) {
		return `${Math.floor(diff / 86400000)}天前`
	} else {
		const month = date.getMonth() + 1
		const day = date.getDate()
		const hours = date.getHours().toString().padStart(2, '0')
		const minutes = date.getMinutes().toString().padStart(2, '0')
		return `${month}-${day} ${hours}:${minutes}`
	}
}

const getScoreClass = (score) => {
	if (!score) return ''
	if (score >= 80) return 'score-good'
	if (score >= 60) return 'score-normal'
	return 'score-poor'
}

const getRiskClass = (risk) => {
	if (!risk) return ''
	return `risk-${risk}`
}

const getRiskText = (risk) => {
	if (!risk) return '未知'
	const riskMap = {
		low: '低风险',
		medium: '中等风险',
		high: '高风险'
	}
	return riskMap[risk] || '未知'
}

// 生命周期
onMounted(() => {
	loadRecords()
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background: var(--neutral);
	padding-bottom: 100rpx;
}

:root {
	--primary: #165DFF;
	--secondary: #36CFC9;
	--success: #00B42A;
	--warning: #FF7D00;
	--danger: #F53F3F;
	--neutral: #F5F7FA;
	--light: #F2F3F5;
	--dark: #1D2129;
	--gray-light: #C9CDD4;
	--gray-medium: #86909C;
	--gray-dark: #4E5969;
}

/* 头部样式 - 与 eye-scan 一致 */
.header {
	background: #fff;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
	padding: 24rpx 32rpx;
	position: sticky;
	top: 0;
	z-index: 100;
}

.header-content {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.header-left {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.logo-circle {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
}

.header-title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
}

.header-right {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.header-btn {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	background: transparent;
	border: none;
	padding: 0;
	display: flex;
	align-items: center;
	justify-content: center;
}

/* 通用卡片 */
.card {
	background: #fff;
	border-radius: 32rpx;
	padding: 32rpx;
	margin-bottom: 24rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.empty-card {
	margin: 32rpx;
}

/* 记录列表 */
.record-list {
	padding: 24rpx 32rpx;
}

.loading-state {
	padding: 100rpx 0;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: var(--gray-medium);
}

.empty-state {
	padding: 80rpx 0;
	text-align: center;
}

.empty-icon-wrapper {
	width: 160rpx;
	height: 160rpx;
	margin: 0 auto 32rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.empty-text {
	display: block;
	font-size: 32rpx;
	color: var(--gray-dark);
	margin-bottom: 16rpx;
	font-weight: 500;
}

.empty-desc {
	display: block;
	font-size: 26rpx;
	color: var(--gray-medium);
	margin-bottom: 40rpx;
}

.empty-btn {
	padding: 24rpx 60rpx;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
}

.records {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.record-item {
	display: flex;
	align-items: center;
	padding: 0;
	margin-bottom: 0;
	cursor: pointer;
	transition: all 0.3s ease;
}

.record-item:active {
	transform: scale(0.98);
	box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
}

.record-image {
	position: relative;
	width: 160rpx;
	height: 160rpx;
	border-radius: 24rpx;
	overflow: hidden;
	margin-right: 24rpx;
	flex-shrink: 0;
	background: var(--light);
}

.image {
	width: 100%;
	height: 100%;
}

.score-badge {
	position: absolute;
	top: 12rpx;
	right: 12rpx;
	padding: 8rpx 16rpx;
	border-radius: 30rpx;
	font-size: 22rpx;
	font-weight: bold;
	backdrop-filter: blur(8rpx);
}

.score-badge.score-good {
	background: rgba(232, 245, 232, 0.9);
	color: #27ae60;
}

.score-badge.score-normal {
	background: rgba(255, 243, 224, 0.9);
	color: #f57c00;
}

.score-badge.score-poor {
	background: rgba(255, 235, 238, 0.9);
	color: #e74c3c;
}

.score-text {
	font-size: 20rpx;
}

.record-info {
	flex: 1;
	min-width: 0;
}

.record-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 16rpx;
}

.record-time {
	font-size: 24rpx;
	color: var(--gray-medium);
}

.risk-badge {
	padding: 6rpx 16rpx;
	border-radius: 30rpx;
	font-size: 22rpx;
	font-weight: 500;
}

.risk-badge.risk-low {
	background: rgba(232, 245, 232, 0.8);
	color: #27ae60;
}

.risk-badge.risk-medium {
	background: rgba(255, 243, 224, 0.8);
	color: #f57c00;
}

.risk-badge.risk-high {
	background: rgba(255, 235, 238, 0.8);
	color: #e74c3c;
}

.risk-text {
	font-size: 20rpx;
}

.record-symptoms {
	margin-bottom: 12rpx;
}

.symptom-label {
	font-size: 24rpx;
	color: var(--gray-dark);
	margin-right: 8rpx;
	font-weight: 500;
}

.symptom-text {
	font-size: 24rpx;
	color: var(--dark);
	line-height: 1.5;
}

.record-recommendations {
	margin-top: 8rpx;
}

.recommendation-text {
	font-size: 24rpx;
	color: var(--gray-medium);
	line-height: 1.5;
}

.record-arrow {
	margin-left: 16rpx;
	flex-shrink: 0;
	display: flex;
	align-items: center;
	justify-content: center;
}
</style>


