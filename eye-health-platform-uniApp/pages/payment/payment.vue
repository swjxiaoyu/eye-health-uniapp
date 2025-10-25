<template>
	<view class="container">
		<!-- 订单信息 -->
		<view class="order-info">
			<view class="order-header">
				<text class="order-title">订单信息</text>
				<text class="order-no">订单号：{{ orderInfo.orderNo }}</text>
			</view>
			<view class="order-amount">
				<text class="amount-label">支付金额</text>
				<text class="amount-value">¥{{ orderInfo.payAmount }}</text>
			</view>
		</view>

		<!-- 支付方式 -->
		<view class="payment-methods">
			<text class="section-title">选择支付方式</text>
			<view class="method-list">
				<view 
					v-for="method in paymentMethods" 
					:key="method.id"
					:class="['method-item', { active: selectedMethod === method.id }]"
					@click="selectMethod(method.id)"
				>
					<view class="method-info">
						<text class="method-icon">{{ method.icon }}</text>
						<view class="method-details">
							<text class="method-name">{{ method.name }}</text>
							<text class="method-desc">{{ method.description }}</text>
						</view>
					</view>
					<view class="method-radio">
						<text :class="['radio-icon', { checked: selectedMethod === method.id }]">
							{{ selectedMethod === method.id ? '●' : '○' }}
						</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 支付说明 -->
		<view class="payment-tips">
			<text class="tips-title">支付说明</text>
			<text class="tips-content">• 支付成功后，订单将自动确认</text>
			<text class="tips-content">• 如有问题，请联系客服</text>
			<text class="tips-content">• 支持7天无理由退货</text>
		</view>

		<!-- 底部支付按钮 -->
		<view class="bottom-bar">
			<view class="payment-info">
				<text class="payment-label">实付：</text>
				<text class="payment-amount">¥{{ orderInfo.payAmount }}</text>
			</view>
			<button 
				class="pay-btn" 
				@click="handlePayment"
				:disabled="!selectedMethod || isPaying"
			>
				{{ isPaying ? '支付中...' : '立即支付' }}
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const orderInfo = ref({
	orderId: '',
	orderNo: '',
	payAmount: '0.00'
})
const selectedMethod = ref('')
const isPaying = ref(false)

// 支付方式列表
const paymentMethods = ref([
	{
		id: 'wechat',
		name: '微信支付',
		description: '推荐使用，安全便捷',
		icon: '💚',
		available: true
	},
	{
		id: 'alipay',
		name: '支付宝',
		description: '支持花呗分期',
		icon: '🔵',
		available: true
	},
	{
		id: 'wallet',
		name: '钱包余额',
		description: '余额：¥128.50',
		icon: '💰',
		available: true
	},
	{
		id: 'card',
		name: '银行卡',
		description: '支持储蓄卡和信用卡',
		icon: '💳',
		available: false
	}
])

// 方法
const selectMethod = (methodId) => {
	const method = paymentMethods.value.find(m => m.id === methodId)
	if (method && method.available) {
		selectedMethod.value = methodId
	}
}

const handlePayment = async () => {
	if (!selectedMethod.value) {
		uni.showToast({
			title: '请选择支付方式',
			icon: 'none'
		})
		return
	}

	isPaying.value = true

	try {
		// 调用支付API
		const paymentData = {
			orderId: orderInfo.value.orderId,
			paymentMethod: selectedMethod.value,
			amount: orderInfo.value.payAmount
		}

		const response = await api.payment.createPayment(paymentData)

		// 根据支付方式处理
		if (selectedMethod.value === 'wechat') {
			await handleWechatPayment(response.data)
		} else if (selectedMethod.value === 'alipay') {
			await handleAlipayPayment(response.data)
		} else if (selectedMethod.value === 'wallet') {
			await handleWalletPayment(response.data)
		}

	} catch (error) {
		console.error('支付失败:', error)
		uni.showToast({
			title: error.message || '支付失败，请重试',
			icon: 'none'
		})
	} finally {
		isPaying.value = false
	}
}

const handleWechatPayment = async (paymentData) => {
	// 模拟微信支付
	uni.showLoading({
		title: '正在调起微信支付...'
	})

	// 模拟支付过程
	setTimeout(() => {
		uni.hideLoading()
		uni.showToast({
			title: '支付成功',
			icon: 'success'
		})

		// 跳转到支付成功页面
		setTimeout(() => {
			navigation.navigate(`/pages/payment-success/payment-success?orderId=${orderInfo.value.orderId}`)
		}, 1500)
	}, 2000)
}

const handleAlipayPayment = async (paymentData) => {
	// 模拟支付宝支付
	uni.showLoading({
		title: '正在调起支付宝...'
	})

	setTimeout(() => {
		uni.hideLoading()
		uni.showToast({
			title: '支付成功',
			icon: 'success'
		})

		setTimeout(() => {
			navigation.navigate(`/pages/payment-success/payment-success?orderId=${orderInfo.value.orderId}`)
		}, 1500)
	}, 2000)
}

const handleWalletPayment = async (paymentData) => {
	// 模拟钱包支付
	uni.showModal({
		title: '确认支付',
		content: `确认使用钱包余额支付 ¥${orderInfo.value.payAmount}？`,
		success: (res) => {
			if (res.confirm) {
				uni.showLoading({
					title: '支付中...'
				})

				setTimeout(() => {
					uni.hideLoading()
					uni.showToast({
						title: '支付成功',
						icon: 'success'
					})

					setTimeout(() => {
						navigation.navigate(`/pages/payment-success/payment-success?orderId=${orderInfo.value.orderId}`)
					}, 1500)
				}, 1500)
			}
		}
	})
}

// uniApp页面生命周期 - 获取页面参数
onLoad((options) => {
	console.log('支付页面onLoad参数:', options)
	
	if (options.orderId) {
		orderInfo.value.orderId = options.orderId
		loadOrderInfo(options.orderId)
		console.log('成功获取订单ID:', options.orderId)
	} else {
		console.error('未获取到订单ID')
		uni.showToast({
			title: '订单ID缺失',
			icon: 'none'
		})
	}
})

// 生命周期
onMounted(() => {
	console.log('支付页面已挂载')
	
	// 设置默认支付方式
	selectedMethod.value = 'wechat'
})

const loadOrderInfo = async (orderId) => {
	try {
		// 调用获取订单信息API
		const response = await api.order.getOrderDetail(orderId)
		const order = response.data
		
		orderInfo.value = {
			orderId: order.id,
			orderNo: order.orderNo,
			payAmount: order.payAmount
		}
	} catch (error) {
		console.error('获取订单信息失败:', error)
		// 使用模拟数据
		orderInfo.value = {
			orderId: orderId,
			orderNo: 'EH' + Date.now(),
			payAmount: '299.00'
		}
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 订单信息 */
.order-info {
	background-color: white;
	margin-bottom: 20rpx;
	padding: 30rpx;
}

.order-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.order-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.order-no {
	font-size: 24rpx;
	color: #999;
}

.order-amount {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 0;
	border-top: 1rpx solid #f0f0f0;
}

.amount-label {
	font-size: 28rpx;
	color: #666;
}

.amount-value {
	font-size: 36rpx;
	font-weight: bold;
	color: #27ae60;
}

/* 支付方式 */
.payment-methods {
	background-color: white;
	margin-bottom: 20rpx;
}

.section-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	padding: 30rpx 30rpx 20rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.method-list {
	padding: 0 30rpx 30rpx;
}

.method-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 30rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.method-item:last-child {
	border-bottom: none;
}

.method-item.active {
	background-color: #f8f9fa;
	margin: 0 -30rpx;
	padding-left: 30rpx;
	padding-right: 30rpx;
}

.method-info {
	display: flex;
	align-items: center;
	flex: 1;
}

.method-icon {
	font-size: 40rpx;
	margin-right: 20rpx;
}

.method-details {
	flex: 1;
}

.method-name {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 8rpx;
	display: block;
}

.method-desc {
	font-size: 24rpx;
	color: #999;
}

.method-radio {
	margin-left: 20rpx;
}

.radio-icon {
	font-size: 32rpx;
	color: #ccc;
}

.radio-icon.checked {
	color: #27ae60;
}

/* 支付说明 */
.payment-tips {
	background-color: white;
	padding: 30rpx;
	margin-bottom: 20rpx;
}

.tips-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.tips-content {
	font-size: 24rpx;
	color: #666;
	line-height: 1.6;
	margin-bottom: 10rpx;
	display: block;
}

/* 底部支付栏 */
.bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: white;
	padding: 20rpx 30rpx;
	border-top: 1rpx solid #eee;
	display: flex;
	align-items: center;
	z-index: 999;
}

.payment-info {
	flex: 1;
	display: flex;
	align-items: center;
}

.payment-label {
	font-size: 26rpx;
	color: #666;
}

.payment-amount {
	font-size: 36rpx;
	font-weight: bold;
	color: #27ae60;
	margin-left: 10rpx;
}

.pay-btn {
	background-color: #27ae60;
	color: white;
	padding: 24rpx 40rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	margin-left: 20rpx;
}

.pay-btn:disabled {
	background-color: #ccc;
	color: #999;
}
</style>
