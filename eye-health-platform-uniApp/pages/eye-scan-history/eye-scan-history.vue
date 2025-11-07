<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="back-btn" @click="goBack">
					<text class="back-icon">←</text>
				</view>
				<text class="header-title">扫描历史</text>
				<view class="empty-space"></view>
			</view>
		</view>

		<!-- 扫描记录列表 -->
		<view class="record-list">
			<!-- 加载状态 -->
			<view v-if="isLoading" class="loading-state">
				<text class="loading-text">加载中...</text>
			</view>

			<!-- 空状态 -->
			<view v-else-if="records.length === 0" class="empty-state">
				<text class="empty-icon">📋</text>
				<text class="empty-text">暂无扫描记录</text>
				<button class="empty-btn" @click="goToScan">立即扫描</button>
			</view>

			<!-- 记录列表 -->
			<view v-else class="records">
				<view v-for="record in records" :key="record.id" class="record-item" @click="viewRecord(record)">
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
					<view class="record-arrow">→</view>
				</view>
			</view>
		</view>

		<!-- 悬浮按钮 -->
		<view class="fab" @click="goToScan">
			<text class="fab-icon">📷</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { api } from '@/utils/api.js'

// 响应式数据
const records = ref([])
const isLoading = ref(false)

// 方法
const goBack = () => {
	uni.navigateBack()
}

const goToScan = () => {
	uni.navigateTo({
		url: '/pages/eye-scan/eye-scan'
	})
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
	background: #f5f5f5;
}

/* 头部样式 */
.header {
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	padding: 20rpx 40rpx;
	color: white;
	position: sticky;
	top: 0;
	z-index: 100;
}

.header-content {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.back-btn {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.back-icon {
	font-size: 36rpx;
}

.header-title {
	font-size: 36rpx;
	font-weight: bold;
	flex: 1;
	text-align: center;
}

.empty-space {
	width: 60rpx;
}

/* 记录列表 */
.record-list {
	padding: 30rpx;
}

.loading-state {
	padding: 100rpx 0;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: #999;
}

.empty-state {
	padding: 150rpx 0;
	text-align: center;
}

.empty-icon {
	font-size: 120rpx;
	display: block;
	margin-bottom: 30rpx;
}

.empty-text {
	display: block;
	font-size: 28rpx;
	color: #999;
	margin-bottom: 40rpx;
}

.empty-btn {
	padding: 20rpx 60rpx;
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	color: white;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.records {
	display: flex;
	flex-direction: column;
	gap: 30rpx;
}

.record-item {
	background: white;
	border-radius: 20rpx;
	padding: 30rpx;
	display: flex;
	align-items: center;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.record-image {
	position: relative;
	width: 160rpx;
	height: 160rpx;
	border-radius: 16rpx;
	overflow: hidden;
	margin-right: 30rpx;
	flex-shrink: 0;
}

.image {
	width: 100%;
	height: 100%;
}

.score-badge {
	position: absolute;
	top: 10rpx;
	right: 10rpx;
	padding: 8rpx 16rpx;
	border-radius: 30rpx;
	font-size: 22rpx;
	font-weight: bold;
}

.score-badge.score-good {
	background: #e8f5e8;
	color: #27ae60;
}

.score-badge.score-normal {
	background: #fff3e0;
	color: #f57c00;
}

.score-badge.score-poor {
	background: #ffebee;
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
	margin-bottom: 20rpx;
}

.record-time {
	font-size: 24rpx;
	color: #999;
}

.risk-badge {
	padding: 6rpx 16rpx;
	border-radius: 30rpx;
	font-size: 22rpx;
}

.risk-badge.risk-low {
	background: #e8f5e8;
	color: #27ae60;
}

.risk-badge.risk-medium {
	background: #fff3e0;
	color: #f57c00;
}

.risk-badge.risk-high {
	background: #ffebee;
	color: #e74c3c;
}

.risk-text {
	font-size: 20rpx;
}

.record-symptoms {
	margin-bottom: 15rpx;
}

.symptom-label {
	font-size: 24rpx;
	color: #666;
	margin-right: 10rpx;
}

.symptom-text {
	font-size: 24rpx;
	color: #333;
}

.record-recommendations {
	margin-top: 10rpx;
}

.recommendation-text {
	font-size: 24rpx;
	color: #999;
	line-height: 1.5;
}

.record-arrow {
	font-size: 32rpx;
	color: #ccc;
	margin-left: 20rpx;
}

/* 悬浮按钮 */
.fab {
	position: fixed;
	right: 40rpx;
	bottom: 120rpx;
	width: 100rpx;
	height: 100rpx;
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 20rpx rgba(39, 174, 96, 0.3);
	z-index: 999;
}

.fab-icon {
	font-size: 40rpx;
}
</style>


