<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<text class="back-btn" @click="goBack">‹</text>
			<view class="header-content">
				<text class="header-title">产品溯源</text>
				<text class="header-subtitle">区块链真伪验证</text>
			</view>
			<text class="scan-btn" @click="startScan">📷</text>
		</view>

		<!-- 扫码区域 -->
		<view class="scan-area">
			<view class="scan-box" @click="startScan">
				<text class="scan-icon">📱</text>
			</view>
			<text class="scan-text">点击扫码或手动输入验证码</text>
			<button class="scan-btn-main" @click="startScan" :disabled="isScanning">
				{{ isScanning ? '扫描中...' : '开始扫码' }}
			</button>
		</view>

		<!-- 手动输入 -->
		<view class="manual-input">
			<text class="input-title">手动输入验证码</text>
			<view class="input-group">
				<text class="input-label">产品验证码</text>
				<input 
					v-model="verificationCode" 
					placeholder="请输入产品验证码" 
					class="input-field"
					:class="{ error: errors.code }"
				/>
				<text v-if="errors.code" class="error-text">{{ errors.code }}</text>
			</view>
			<view class="input-group">
				<text class="input-label">批次号（可选）</text>
				<input 
					v-model="batchNumber" 
					placeholder="请输入批次号" 
					class="input-field"
				/>
			</view>
			<button class="verify-btn" @click="verifyProduct" :disabled="!verificationCode.trim()">
				验证产品
			</button>
		</view>

		<!-- 扫码结果 -->
		<view v-if="scanResult" class="scan-result">
			<view class="result-header">
				<view class="result-icon">
					<text>✓</text>
				</view>
				<view class="result-info">
					<text class="result-title">扫码成功</text>
					<text class="result-subtitle">已识别验证码</text>
				</view>
			</view>
			<view class="scanned-code">
				<text class="code-label">识别到的验证码：</text>
				<text class="code-value">{{ scanResult.code }}</text>
			</view>
			<button class="verify-btn" @click="verifyScannedCode">验证此产品</button>
		</view>

		<!-- 溯源结果 -->
		<view v-if="traceabilityResult" class="traceability-result">
			<view class="result-header">
				<view class="result-icon" :class="{ verified: traceabilityResult.isVerified }">
					<text>{{ traceabilityResult.isVerified ? '✓' : '✗' }}</text>
				</view>
				<view class="result-info">
					<text class="result-title">{{ traceabilityResult.isVerified ? '验证通过' : '验证失败' }}</text>
					<text class="result-subtitle">{{ traceabilityResult.message }}</text>
				</view>
			</view>

			<view v-if="traceabilityResult.isVerified" class="trace-info">
				<text class="trace-title">产品溯源信息</text>
				<view class="trace-item">
					<text class="trace-label">产品名称</text>
					<text class="trace-value">{{ traceabilityResult.productName }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">生产日期</text>
					<text class="trace-value">{{ traceabilityResult.productionDate }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">批次号</text>
					<text class="trace-value">{{ traceabilityResult.batchNumber }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">生产厂家</text>
					<text class="trace-value">{{ traceabilityResult.manufacturer }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">区块链哈希</text>
					<text class="trace-value">{{ traceabilityResult.blockchainHash }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">验证时间</text>
					<text class="trace-value">{{ traceabilityResult.verifyTime }}</text>
				</view>
			</view>

			<view class="certificate-section">
				<text class="certificate-title">认证证书</text>
				<view class="certificate-list">
					<view class="certificate-item">
						<text class="certificate-icon">🏆</text>
						<text class="certificate-name">质量认证</text>
						<text class="certificate-status verified">已认证</text>
					</view>
					<view class="certificate-item">
						<text class="certificate-icon">🔒</text>
						<text class="certificate-name">安全认证</text>
						<text class="certificate-status verified">已认证</text>
					</view>
					<view class="certificate-item">
						<text class="certificate-icon">🌱</text>
						<text class="certificate-name">环保认证</text>
						<text class="certificate-status verified">已认证</text>
					</view>
				</view>
			</view>

			<view class="action-buttons">
				<button class="action-btn secondary" @click="viewCertificate">查看证书</button>
				<button class="action-btn primary" @click="shareResult">分享结果</button>
			</view>
		</view>

		<!-- 验证历史 -->
		<view class="history-section">
			<view class="history-header">
				<text class="history-title">验证历史</text>
				<text class="clear-btn" @click="clearHistory">清空</text>
			</view>
			<view v-if="verificationHistory.length > 0" class="history-list">
				<view v-for="history in verificationHistory" :key="history.id" class="history-item">
					<view class="history-info">
						<text class="history-product">{{ history.productName }}</text>
						<text class="history-time">{{ formatTime(history.verifyTime) }}</text>
					</view>
					<view class="history-status" :class="{ verified: history.isVerified }">
						<text class="status-text">{{ history.isVerified ? '✓' : '✗' }}</text>
					</view>
				</view>
			</view>
			<view v-else class="empty-history">
				<text class="empty-text">暂无验证历史</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'

// 响应式数据
const isScanning = ref(false)
const verificationCode = ref('')
const batchNumber = ref('')
const scanResult = ref(null)
const traceabilityResult = ref(null)

const errors = reactive({
	code: ''
})

const verificationHistory = ref([
	{
		id: 1,
		productName: '护眼叶黄素软胶囊',
		verifyTime: '2024-01-20 14:30:00',
		isVerified: true
	},
	{
		id: 2,
		productName: '蓝光护目镜',
		verifyTime: '2024-01-18 10:15:00',
		isVerified: true
	},
	{
		id: 3,
		productName: '眼部按摩仪',
		verifyTime: '2024-01-15 16:45:00',
		isVerified: false
	}
])

// 方法
const goBack = () => {
	uni.navigateBack()
}

const startScan = () => {
	isScanning.value = true
	
	// 模拟扫码过程
	setTimeout(() => {
		isScanning.value = false
		
		// 模拟扫码成功
		const mockCode = 'EH' + Date.now().toString().slice(-8)
		scanResult.value = {
			code: mockCode
		}
		
		uni.showToast({
			title: '扫码成功',
			icon: 'success'
		})
	}, 2000)
}

const verifyProduct = () => {
	if (!verificationCode.value.trim()) {
		errors.code = '请输入产品验证码'
		return
	}
	
	errors.code = ''
	performVerification(verificationCode.value, batchNumber.value)
}

const verifyScannedCode = () => {
	if (scanResult.value) {
		performVerification(scanResult.value.code, batchNumber.value)
	}
}

const performVerification = (code, batch) => {
	uni.showLoading({
		title: '验证中...'
	})
	
	setTimeout(() => {
		uni.hideLoading()
		
		// 模拟验证结果
		const isVerified = Math.random() > 0.2 // 80%通过率
		
		traceabilityResult.value = {
			isVerified: isVerified,
			message: isVerified ? '产品验证通过，为正品' : '产品验证失败，请检查验证码',
			productName: '护眼叶黄素软胶囊',
			productionDate: '2024-01-15',
			batchNumber: batch || 'LT20240115001',
			manufacturer: '康宝莱生物科技有限公司',
			blockchainHash: '0x1234567890abcdef...',
			verifyTime: new Date().toLocaleString()
		}
		
		// 添加到验证历史
		verificationHistory.value.unshift({
			id: Date.now(),
			productName: traceabilityResult.value.productName,
			verifyTime: traceabilityResult.value.verifyTime,
			isVerified: isVerified
		})
		
		uni.showToast({
			title: isVerified ? '验证成功' : '验证失败',
			icon: isVerified ? 'success' : 'none'
		})
	}, 2000)
}

const viewCertificate = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const shareResult = () => {
	uni.showActionSheet({
		itemList: ['微信分享', '复制链接', '保存图片'],
		success: (res) => {
			const options = ['微信分享', '复制链接', '保存图片']
			uni.showToast({
				title: `已${options[res.tapIndex]}`,
				icon: 'success'
			})
		}
	})
}

const clearHistory = () => {
	uni.showModal({
		title: '确认清空',
		content: '确定要清空验证历史吗？',
		success: (res) => {
			if (res.confirm) {
				verificationHistory.value = []
				uni.showToast({
					title: '已清空',
					icon: 'success'
				})
			}
		}
	})
}

const formatTime = (timeString) => {
	const date = new Date(timeString)
	const month = date.getMonth() + 1
	const day = date.getDate()
	const hours = date.getHours().toString().padStart(2, '0')
	const minutes = date.getMinutes().toString().padStart(2, '0')
	return `${month}月${day}日 ${hours}:${minutes}`
}

// 生命周期
onMounted(() => {
	// 初始化页面
	initializePage()
})

const initializePage = () => {
	console.log('产品溯源页面初始化')
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

/* 头部 */
.header {
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	color: white;
	padding: 40rpx 30rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.back-btn {
	font-size: 40rpx;
	color: white;
	padding: 10rpx;
}

.header-content {
	flex: 1;
	text-align: center;
}

.header-title {
	font-size: 36rpx;
	font-weight: bold;
	margin-bottom: 8rpx;
	display: block;
}

.header-subtitle {
	font-size: 24rpx;
	opacity: 0.9;
}

.scan-btn {
	font-size: 32rpx;
	color: white;
	padding: 10rpx;
}

/* 扫码区域 */
.scan-area {
	padding: 60rpx 40rpx;
	background-color: white;
	text-align: center;
}

.scan-box {
	width: 400rpx;
	height: 400rpx;
	border: 4rpx dashed #27ae60;
	border-radius: 30rpx;
	margin: 0 auto 40rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #f8f9fa;
}

.scan-icon {
	font-size: 80rpx;
	color: #27ae60;
}

.scan-text {
	font-size: 28rpx;
	color: #666;
	margin-bottom: 30rpx;
	display: block;
}

.scan-btn-main {
	padding: 24rpx 60rpx;
	background-color: #27ae60;
	color: white;
	border: none;
	border-radius: 50rpx;
	font-size: 28rpx;
	font-weight: bold;
}

.scan-btn-main:disabled {
	background-color: #ccc;
}

/* 手动输入 */
.manual-input {
	padding: 40rpx;
	background-color: white;
	margin-top: 20rpx;
}

.input-title {
	font-size: 32rpx;
	font-weight: bold;
	margin-bottom: 30rpx;
	color: #333;
	display: block;
}

.input-group {
	margin-bottom: 30rpx;
}

.input-label {
	font-size: 26rpx;
	color: #666;
	margin-bottom: 15rpx;
	display: block;
}

.input-field {
	width: 100%;
	padding: 24rpx;
	border: 2rpx solid #e9ecef;
	border-radius: 15rpx;
	font-size: 28rpx;
	background-color: #f8f9fa;
}

.input-field.error {
	border-color: #e74c3c;
}

.error-text {
	font-size: 22rpx;
	color: #e74c3c;
	margin-top: 10rpx;
	display: block;
}

.verify-btn {
	width: 100%;
	padding: 30rpx;
	background-color: #27ae60;
	color: white;
	border: none;
	border-radius: 15rpx;
	font-size: 28rpx;
	font-weight: bold;
}

.verify-btn:disabled {
	background-color: #ccc;
}

/* 扫码结果 */
.scan-result {
	padding: 40rpx;
	background-color: white;
	margin-top: 20rpx;
}

.result-header {
	display: flex;
	align-items: center;
	margin-bottom: 30rpx;
}

.result-icon {
	width: 100rpx;
	height: 100rpx;
	background-color: #e8f5e8;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 30rpx;
	font-size: 48rpx;
	color: #27ae60;
}

.result-info {
	flex: 1;
}

.result-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.result-subtitle {
	font-size: 24rpx;
	color: #666;
}

.scanned-code {
	background-color: #f8f9fa;
	border-radius: 15rpx;
	padding: 30rpx;
	margin-bottom: 30rpx;
}

.code-label {
	font-size: 24rpx;
	color: #666;
	margin-bottom: 10rpx;
	display: block;
}

.code-value {
	font-size: 28rpx;
	color: #333;
	font-family: monospace;
	word-break: break-all;
}

/* 溯源结果 */
.traceability-result {
	padding: 40rpx;
	background-color: white;
	margin-top: 20rpx;
}

.result-icon.verified {
	background-color: #e8f5e8;
	color: #27ae60;
}

.trace-info {
	background-color: #f8f9fa;
	border-radius: 20rpx;
	padding: 40rpx;
	margin-bottom: 30rpx;
}

.trace-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 30rpx;
	display: block;
}

.trace-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #e9ecef;
}

.trace-item:last-child {
	border-bottom: none;
}

.trace-label {
	font-size: 26rpx;
	color: #666;
}

.trace-value {
	font-size: 26rpx;
	color: #333;
	flex: 1;
	text-align: right;
	margin-left: 20rpx;
}

/* 认证证书 */
.certificate-section {
	margin-bottom: 30rpx;
}

.certificate-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.certificate-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.certificate-item {
	display: flex;
	align-items: center;
	padding: 20rpx;
	background-color: #f8f9fa;
	border-radius: 15rpx;
}

.certificate-icon {
	font-size: 32rpx;
	margin-right: 20rpx;
}

.certificate-name {
	flex: 1;
	font-size: 26rpx;
	color: #333;
}

.certificate-status {
	font-size: 22rpx;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.certificate-status.verified {
	background-color: #e8f5e8;
	color: #27ae60;
}

/* 操作按钮 */
.action-buttons {
	display: flex;
	gap: 20rpx;
}

.action-btn {
	flex: 1;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 26rpx;
	border: none;
}

.action-btn.secondary {
	background-color: #f8f9fa;
	color: #27ae60;
	border: 2rpx solid #27ae60;
}

.action-btn.primary {
	background-color: #27ae60;
	color: white;
}

/* 验证历史 */
.history-section {
	padding: 40rpx;
	background-color: white;
	margin-top: 20rpx;
}

.history-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.history-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.clear-btn {
	font-size: 24rpx;
	color: #e74c3c;
	padding: 10rpx 20rpx;
}

.history-list {
	margin-top: 30rpx;
}

.history-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	background-color: #f8f9fa;
	border-radius: 15rpx;
	margin-bottom: 20rpx;
}

.history-item:last-child {
	margin-bottom: 0;
}

.history-info {
	flex: 1;
}

.history-product {
	font-size: 26rpx;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.history-time {
	font-size: 22rpx;
	color: #999;
}

.history-status {
	width: 60rpx;
	height: 60rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #e9ecef;
}

.history-status.verified {
	background-color: #e8f5e8;
}

.status-text {
	font-size: 32rpx;
	color: #27ae60;
}

.history-status:not(.verified) .status-text {
	color: #e74c3c;
}

.empty-history {
	text-align: center;
	padding: 80rpx 40rpx;
}

.empty-text {
	font-size: 26rpx;
	color: #999;
}
</style>