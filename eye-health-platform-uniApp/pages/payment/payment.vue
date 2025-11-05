<template>
	<view class="container">
		<!-- 支付倒计时提示 -->
		<view class="countdown-section" v-if="countdown > 0">
			<component :is="renderIcon(Clock, 32, '#ffffff')" class="countdown-icon" />
			<text class="countdown-text">请在 {{ formatTime(countdown) }} 内完成支付</text>
		</view>
		
		<!-- 超时提示 -->
		<view class="timeout-section" v-if="countdown <= 0 && !orderCancelled">
			<component :is="renderIcon(Warning, 40, '#ffffff')" class="timeout-icon" />
			<text class="timeout-text">订单已超时，正在自动取消...</text>
		</view>
		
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
						<view class="method-icon-wrapper" :class="method.id">
							<component :is="renderIcon(method.iconComponent, 32, '#ffffff')" />
						</view>
						<view class="method-details">
							<text class="method-name">{{ method.name }}</text>
							<text class="method-desc">{{ method.description }}</text>
						</view>
					</view>
					<view class="method-radio">
						<view v-if="selectedMethod === method.id" class="radio-checked">
							<component :is="renderIcon(CircleCheck, 32, '#3498db')" class="radio-icon" />
						</view>
						<view v-else class="radio-unchecked"></view>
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
				:disabled="!selectedMethod || isPaying || countdown <= 0 || orderCancelled"
			>
				{{ isPaying ? '支付中...' : countdown <= 0 || orderCancelled ? '订单已取消' : '立即支付' }}
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, h } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
import { connectWallet, isWeb3Supported, formatAddress } from '@/utils/blockchain.js'
// ElementPlus 图标
import { Clock, Warning, CircleCheck, Money, Wallet, CreditCard } from '@element-plus/icons-vue'

// 图标渲染函数
const renderIcon = (IconComponent, size = 28, color = '#333') => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: size + 'rpx', 
			height: size + 'rpx',
			color: color,
			fill: 'currentColor'
		} 
	})
}

// 响应式数据
const orderInfo = ref({
	orderId: '',
	orderNo: '',
	payAmount: '0.00'
})
const selectedMethod = ref('')
const isPaying = ref(false)
const walletAddress = ref('')
const isWeb3Available = ref(false)
const countdown = ref(30 * 60) // 30分钟 = 1800秒
const orderCancelled = ref(false)
let countdownTimer = null

// 支付方式列表
const paymentMethods = ref([
	{
		id: 'wechat',
		name: '微信支付',
		description: '推荐使用，安全便捷',
		iconComponent: CircleCheck,
		available: true
	},
	{
		id: 'alipay',
		name: '支付宝',
		description: '支持花呗分期',
		iconComponent: CircleCheck,
		available: true
	},
	{
		id: 'wallet',
		name: '钱包余额',
		description: '余额：¥128.50',
		iconComponent: Money,
		available: true
	},
	{
		id: 'web3',
		name: 'Web3钱包',
		description: 'MetaMask等区块链钱包支付',
		iconComponent: Wallet,
		available: false
	},
	{
		id: 'card',
		name: '银行卡',
		description: '支持储蓄卡和信用卡',
		iconComponent: CreditCard,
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

// 格式化时间显示
const formatTime = (seconds) => {
	const minutes = Math.floor(seconds / 60)
	const secs = seconds % 60
	return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 自动取消订单
const autoCancelOrder = async () => {
	if (orderCancelled.value) {
		return
	}
	
	orderCancelled.value = true
	
	try {
		console.log('开始自动取消订单 - 订单ID:', orderInfo.value.orderId)
		
		// 调用取消订单接口
		await api.order.cancelOrder(orderInfo.value.orderId, '系统自动取消：30分钟内未完成支付')
		
		uni.showModal({
			title: '订单已取消',
			content: '由于未在规定时间内完成支付，订单已自动取消',
			showCancel: false,
			success: () => {
				// 返回上一页
				uni.navigateBack()
			}
		})
		
	} catch (error) {
		console.error('自动取消订单失败:', error)
		uni.showToast({
			title: '取消订单失败',
			icon: 'none'
		})
	}
}

// 开始倒计时
const startCountdown = () => {
	countdownTimer = setInterval(() => {
		countdown.value--
		
		if (countdown.value <= 0) {
			clearInterval(countdownTimer)
			autoCancelOrder()
		}
	}, 1000)
}

// 清除倒计时
const stopCountdown = () => {
	if (countdownTimer) {
		clearInterval(countdownTimer)
		countdownTimer = null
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
	
	// 立即停止倒计时
	stopCountdown()

	try {
		// 模拟支付过程（仅用于演示）
		uni.showLoading({
			title: '支付中...'
		})

		// 模拟支付延迟
		await new Promise(resolve => setTimeout(resolve, 1000))

		// 调用后端API更新订单支付状态
		try {
			const paymentData = {
				paymentMethod: selectedMethod.value,
				paymentStatus: 'paid',
				payAmount: orderInfo.value.payAmount,
				paymentTime: new Date().toISOString()
			}
			
			console.log('准备更新订单支付状态:', {
				orderId: orderInfo.value.orderId,
				paymentData
			})
			
			await api.order.updateOrderPaymentStatus(orderInfo.value.orderId, paymentData)
			console.log('订单支付状态更新成功')
		} catch (error) {
			console.error('更新订单支付状态失败:', error)
			// 即使更新状态失败，也继续跳转，因为这是模拟支付
		}

		uni.hideLoading()
		uni.showToast({
			title: '支付成功',
			icon: 'success'
		})

		// 立即跳转到支付成功页面
		setTimeout(() => {
			uni.redirectTo({
				url: `/pages/payment-success/payment-success?orderId=${orderInfo.value.orderId}`
			})
		}, 500)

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

const handleWeb3Payment = async (paymentData) => {
	try {
		// 1. 检查Web3是否可用
		if (!isWeb3Supported()) {
			uni.showModal({
				title: '提示',
				content: '请先安装MetaMask钱包',
				showCancel: false,
				success: () => {
					// 可以引导用户安装MetaMask
				}
			})
			return
		}

		// 2. 连接钱包
		uni.showLoading({
			title: '正在连接钱包...',
			mask: true
		})

		const address = await connectWallet(true)
		walletAddress.value = address
		console.log('钱包地址:', address)

		uni.hideLoading()

		// 3. 确认支付
		const formattedAddress = formatAddress(address)
		uni.showModal({
			title: '确认Web3支付',
			content: `确认使用钱包支付 ¥${orderInfo.value.payAmount}？\n\n支付账户：${formattedAddress}`,
			success: async (res) => {
				if (res.confirm) {
					await processWeb3Payment(address, paymentData)
				}
			}
		})

	} catch (error) {
		uni.hideLoading()
		console.error('Web3支付失败:', error)
		uni.showToast({
			title: error.message || '连接钱包失败',
			icon: 'none',
			duration: 3000
		})
		throw error
	}
}

const processWeb3Payment = async (address, paymentData) => {
	try {
		uni.showLoading({
			title: '正在处理区块链支付...',
			mask: true
		})

		// 这里应该调用后端API或直接与智能合约交互
		// 目前先模拟支付流程
		// TODO: 实现真实的区块链支付逻辑

		// 模拟支付过程
		await new Promise(resolve => setTimeout(resolve, 2000))

		uni.hideLoading()

		uni.showToast({
			title: '支付成功',
			icon: 'success'
		})

		// 跳转到支付成功页面
		setTimeout(() => {
			navigation.navigate(`/pages/payment-success/payment-success?orderId=${orderInfo.value.orderId}`)
		}, 1500)

	} catch (error) {
		uni.hideLoading()
		console.error('处理Web3支付失败:', error)
		uni.showToast({
			title: error.message || '支付失败',
			icon: 'none',
			duration: 3000
		})
		throw error
	}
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

// 检查Web3可用性
const checkWeb3Availability = async () => {
	try {
		isWeb3Available.value = isWeb3Supported()
		
		// 更新Web3支付方式的可用状态
		const web3Method = paymentMethods.value.find(m => m.id === 'web3')
		if (web3Method) {
			web3Method.available = isWeb3Available.value
		}
	} catch (error) {
		console.log('检查Web3可用性失败:', error)
	}
}

// 生命周期
onMounted(async () => {
	console.log('支付页面已挂载')
	
	// 检查Web3可用性
	await checkWeb3Availability()
	
	// 设置默认支付方式
	selectedMethod.value = 'wechat'
	
	// 开始倒计时
	startCountdown()
})

// 页面卸载时清理
onUnmounted(() => {
	stopCountdown()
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
.icon-svg {
	display: inline-block;
	vertical-align: middle;
	fill: currentColor;
}

.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 倒计时提示 */
.countdown-section {
	background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 20rpx 30rpx;
	color: white;
	margin-bottom: 20rpx;
	gap: 12rpx;
}

.countdown-icon {
	flex-shrink: 0;
}

.countdown-text {
	font-size: 28rpx;
	font-weight: bold;
}

/* 超时提示 */
.timeout-section {
	background-color: #ff3b30;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 30rpx;
	color: white;
	margin-bottom: 20rpx;
	gap: 12rpx;
}

.timeout-icon {
	flex-shrink: 0;
}

.timeout-text {
	font-size: 30rpx;
	font-weight: bold;
}

/* 订单信息 */
.order-info {
	background-color: white;
	margin-bottom: 20rpx;
	padding: 30rpx;
	border-radius: 24rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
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
	color: #3498db;
}

/* 支付方式 */
.payment-methods {
	background-color: white;
	margin-bottom: 20rpx;
	border-radius: 24rpx;
	overflow: hidden;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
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
	background-color: #EBF5FB;
	margin: 0 -30rpx;
	padding-left: 30rpx;
	padding-right: 30rpx;
}

.method-item.active .method-icon-wrapper {
	transform: scale(1.05);
}

.method-info {
	display: flex;
	align-items: center;
	flex: 1;
	gap: 20rpx;
}

.method-icon-wrapper {
	width: 80rpx;
	height: 80rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	background-color: #f0f0f0;
}

.method-icon-wrapper.wechat {
	background-color: #07c160;
}

.method-icon-wrapper.alipay {
	background-color: #1677ff;
}

.method-icon-wrapper.wallet {
	background-color: #ffd700;
}

.method-icon-wrapper.web3 {
	background-color: #f6851b;
}

.method-icon-wrapper.card {
	background-color: #e9ecef;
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

.radio-checked {
	display: flex;
	align-items: center;
	justify-content: center;
}

.radio-icon {
	flex-shrink: 0;
}

.radio-unchecked {
	width: 32rpx;
	height: 32rpx;
	border-radius: 50%;
	border: 2rpx solid #ccc;
	flex-shrink: 0;
}

/* 支付说明 */
.payment-tips {
	background-color: white;
	padding: 30rpx;
	margin-bottom: 20rpx;
	border-radius: 24rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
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
	color: #3498db;
	margin-left: 10rpx;
}

.pay-btn {
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	padding: 24rpx 40rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	margin-left: 20rpx;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s ease;
}

.pay-btn:active {
	transform: translateY(1rpx);
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
}

.pay-btn:disabled {
	background-color: #ccc;
	color: #999;
}
</style>
