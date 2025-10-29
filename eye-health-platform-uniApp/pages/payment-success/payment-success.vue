<template>
	<view class="container">
		<!-- 成功状态 -->
		<view class="success-status">
			<text class="success-icon">✅</text>
			<text class="success-title">支付成功</text>
			<text class="success-desc">您的订单已支付完成，我们将尽快为您发货</text>
		</view>

		<!-- 订单信息 -->
		<view class="order-info">
			<view class="info-item">
				<text class="info-label">订单号</text>
				<text class="info-value">{{ orderInfo.orderNo }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">支付金额</text>
				<text class="info-value amount">¥{{ orderInfo.payAmount }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">支付时间</text>
				<text class="info-value">{{ orderInfo.payTime }}</text>
			</view>
			<view class="info-item">
				<text class="info-label">支付方式</text>
				<text class="info-value">{{ orderInfo.paymentMethod }}</text>
			</view>
		</view>

		<!-- 商品信息 -->
		<view class="goods-info" v-if="orderInfo.goods && orderInfo.goods.length > 0">
			<text class="section-title">商品信息</text>
			<view class="goods-list">
				<view v-for="item in orderInfo.goods" :key="item.id" class="goods-item">
					<image :src="item.image" class="goods-image" mode="aspectFill"></image>
					<view class="goods-details">
						<text class="goods-name">{{ item.name }}</text>
						<text class="goods-spec">{{ formatSpecs(item.specs) }}</text>
						<view class="goods-price-row">
							<text class="goods-price">¥{{ item.price }}</text>
							<text class="goods-quantity">x{{ item.quantity }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 收货信息 -->
		<view class="address-info" v-if="orderInfo.address && orderInfo.address.name">
			<text class="section-title">收货信息</text>
			<view class="address-details">
				<view class="address-header">
					<text class="address-name">{{ orderInfo.address.name }}</text>
					<text class="address-phone">{{ orderInfo.address.phone }}</text>
				</view>
				<text class="address-detail">{{ orderInfo.address.fullAddress }}</text>
			</view>
		</view>

		<!-- 操作按钮 -->
		<view class="action-buttons">
			<button class="secondary-btn" @click="goToOrder">查看订单</button>
			<button class="primary-btn" @click="goToHome">继续购物</button>
		</view>

		<!-- 温馨提示 -->
		<view class="tips-section">
			<text class="tips-title">温馨提示</text>
			<text class="tips-content">• 订单将在1-3个工作日内发货</text>
			<text class="tips-content">• 您可以在"我的订单"中查看物流信息</text>
			<text class="tips-content">• 如有问题，请联系客服</text>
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
	payAmount: '0.00',
	payTime: '',
	paymentMethod: '',
	goods: [],
	address: {
		name: '',
		phone: '',
		fullAddress: ''
	}
})

// 方法
const formatSpecs = (specs) => {
	if (!specs) return ''
	return Object.entries(specs).map(([key, value]) => `${key}:${value}`).join(' ')
}

const goToOrder = () => {
	if (orderInfo.value && orderInfo.value.orderId) {
		navigation.navigate(`/pages/order-detail/order-detail?id=${orderInfo.value.orderId}`)
	} else {
		uni.showToast({
			title: '订单ID不存在',
			icon: 'none'
		})
	}
}

const goToHome = () => {
	navigation.switchTab('/pages/index/index')
}

// 生命周期
onLoad(async (options) => {
	console.log('支付成功页面onLoad参数:', options)
	
	if (options && options.orderId) {
		console.log('获取到订单ID:', options.orderId)
		try {
			await loadOrderInfo(options.orderId)
		} catch (error) {
			console.error('加载订单信息失败，使用模拟数据:', error)
			initMockData()
		}
	} else {
		console.log('没有订单ID，使用模拟数据')
		// 使用模拟数据
		initMockData()
	}
})

onMounted(() => {
	console.log('支付成功页面已挂载')
})

const loadOrderInfo = async (orderId) => {
	try {
		// 调用获取订单详情API
		const response = await api.order.getOrderDetail(orderId)
		const order = response.data
		
		if (order) {
			orderInfo.value = {
				orderId: order.id || orderId,
				orderNo: order.orderNo || 'EH' + Date.now(),
				payAmount: order.payAmount || '0.00',
				payTime: formatTime(order.payTime || new Date()),
				paymentMethod: getPaymentMethodName(order.paymentMethod) || '微信支付',
				goods: order.goods || [],
				address: order.address || {
					name: '',
					phone: '',
					fullAddress: ''
				}
			}
		} else {
			throw new Error('订单数据为空')
		}
	} catch (error) {
		console.error('获取订单信息失败:', error)
		// 使用模拟数据
		initMockData()
	}
}

const initMockData = () => {
	orderInfo.value = {
		orderId: '123456',
		orderNo: 'EH' + Date.now(),
		payAmount: '299.00',
		payTime: formatTime(new Date()),
		paymentMethod: '微信支付',
		goods: [
			{
				id: 1,
				name: '护眼叶黄素软胶囊',
				price: 89.00,
				quantity: 2,
				image: '/static/images/product1.jpg',
				specs: {
					'规格': '60粒装',
					'口味': '原味'
				}
			},
			{
				id: 2,
				name: '蓝光护目镜',
				price: 199.00,
				quantity: 1,
				image: '/static/images/product2.jpg',
				specs: {
					'颜色': '黑色',
					'尺寸': '标准'
				}
			}
		],
		address: {
			name: '张三',
			phone: '13800138000',
			fullAddress: '北京市朝阳区三里屯街道工体北路8号'
		}
	}
}

const formatTime = (time) => {
	if (!time) return ''
	const date = new Date(time)
	return date.toLocaleString('zh-CN', {
		year: 'numeric',
		month: '2-digit',
		day: '2-digit',
		hour: '2-digit',
		minute: '2-digit'
	})
}

const getPaymentMethodName = (method) => {
	const methodMap = {
		'wechat': '微信支付',
		'alipay': '支付宝',
		'wallet': '钱包余额',
		'card': '银行卡'
	}
	return methodMap[method] || method
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 40rpx 30rpx;
}

/* 成功状态 */
.success-status {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 60rpx 0;
	background-color: white;
	border-radius: 20rpx;
	margin-bottom: 30rpx;
}

.success-icon {
	font-size: 120rpx;
	margin-bottom: 30rpx;
}

.success-title {
	font-size: 36rpx;
	font-weight: bold;
	color: #27ae60;
	margin-bottom: 20rpx;
}

.success-desc {
	font-size: 26rpx;
	color: #666;
	text-align: center;
	line-height: 1.5;
}

/* 订单信息 */
.order-info {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 30rpx;
}

.info-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.info-item:last-child {
	border-bottom: none;
}

.info-label {
	font-size: 26rpx;
	color: #666;
}

.info-value {
	font-size: 26rpx;
	color: #333;
}

.info-value.amount {
	font-size: 32rpx;
	font-weight: bold;
	color: #27ae60;
}

/* 商品信息 */
.goods-info {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 30rpx;
}

.section-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.goods-list {
	margin-top: 20rpx;
}

.goods-item {
	display: flex;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.goods-item:last-child {
	border-bottom: none;
}

.goods-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 10rpx;
	background-color: #f8f9fa;
	margin-right: 20rpx;
}

.goods-details {
	flex: 1;
}

.goods-name {
	font-size: 26rpx;
	color: #333;
	margin-bottom: 8rpx;
	display: block;
}

.goods-spec {
	font-size: 22rpx;
	color: #999;
	margin-bottom: 10rpx;
	display: block;
}

.goods-price-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.goods-price {
	font-size: 28rpx;
	color: #27ae60;
	font-weight: bold;
}

.goods-quantity {
	font-size: 24rpx;
	color: #666;
}

/* 收货信息 */
.address-info {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 30rpx;
}

.address-details {
	margin-top: 20rpx;
}

.address-header {
	display: flex;
	align-items: center;
	margin-bottom: 10rpx;
}

.address-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-right: 20rpx;
}

.address-phone {
	font-size: 26rpx;
	color: #666;
}

.address-detail {
	font-size: 26rpx;
	color: #666;
	line-height: 1.4;
}

/* 操作按钮 */
.action-buttons {
	display: flex;
	gap: 20rpx;
	margin-bottom: 30rpx;
}

.secondary-btn {
	flex: 1;
	background-color: white;
	color: #27ae60;
	padding: 24rpx;
	border: 2rpx solid #27ae60;
	border-radius: 50rpx;
	font-size: 28rpx;
}

.primary-btn {
	flex: 1;
	background-color: #27ae60;
	color: white;
	padding: 24rpx;
	border: none;
	border-radius: 50rpx;
	font-size: 28rpx;
}

/* 温馨提示 */
.tips-section {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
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
</style>
