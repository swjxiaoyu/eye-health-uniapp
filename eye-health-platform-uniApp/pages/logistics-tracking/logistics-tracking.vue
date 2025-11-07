<template>
	<view class="container">
		<!-- 加载状态 -->
		<view class="loading-state" v-if="loading">
			<text class="loading-text">加载中...</text>
		</view>
		
		<!-- 内容区域 -->
		<view v-else>
		<!-- 头部 -->
		<view class="header">
			<component :is="renderIcon(Van, 32, '#3498db')" class="header-icon" />
			<text class="title">物流跟踪</text>
		</view>

		<!-- 订单信息 -->
		<view class="order-info">
			<view class="order-header">
				<text class="order-number">订单号：{{ orderInfo.orderNumber }}</text>
				<text class="order-status">{{ orderInfo.status }}</text>
			</view>
			<view class="order-details">
				<text class="order-time">下单时间：{{ orderInfo.orderTime }}</text>
				<text class="delivery-time">预计送达：{{ orderInfo.deliveryTime }}</text>
			</view>
		</view>

		<!-- 物流信息 -->
		<view class="logistics-info">
			<view class="logistics-header">
				<text class="logistics-title">物流信息</text>
				<view class="refresh-btn" @click="refreshLogistics">
					<component :is="renderIcon(Refresh, 24, '#3498db')" class="refresh-icon" />
					<text class="refresh-text">刷新</text>
				</view>
			</view>
			
			<view class="logistics-content">
				<view class="logistics-item" v-for="(item, index) in logisticsList" :key="index">
					<view class="logistics-icon">
						<view :class="['status-dot', { active: index === 0 }]"></view>
						<view v-if="index < logisticsList.length - 1" class="status-line"></view>
					</view>
					<view class="logistics-details">
						<text class="logistics-desc">{{ item.description }}</text>
						<text class="logistics-time">{{ item.time }}</text>
						<view v-if="item.location" class="logistics-location-row">
							<component :is="renderIcon(Location, 20, '#666')" class="location-icon" />
							<text class="logistics-location">{{ item.location }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 快递信息 -->
		<view class="express-info">
			<text class="section-title">快递信息</text>
			<view class="express-details">
				<view class="express-item">
					<text class="express-label">快递公司</text>
					<text class="express-value">{{ expressInfo.company }}</text>
				</view>
				<view class="express-item">
					<text class="express-label">快递单号</text>
					<view class="express-value-row">
						<text class="express-value">{{ expressInfo.trackingNumber }}</text>
						<text class="copy-btn" @click="copyTrackingNumber">复制</text>
					</view>
				</view>
				<view class="express-item">
					<text class="express-label">联系电话</text>
					<text class="express-value">{{ expressInfo.phone }}</text>
				</view>
			</view>
		</view>

		<!-- 商品信息 -->
		<view class="product-info">
			<text class="section-title">商品信息</text>
			<view class="product-list">
				<view v-for="product in orderInfo.products" :key="product.id" class="product-item">
					<image :src="product.image" class="product-image" mode="aspectFill"></image>
					<view class="product-details">
						<text class="product-name">{{ product.name }}</text>
						<text class="product-spec">{{ product.spec }}</text>
						<view class="product-meta">
							<text class="product-price">¥{{ product.price }}</text>
							<text class="product-quantity">x{{ product.quantity }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 收货地址 -->
		<view class="address-info">
			<text class="section-title">收货地址</text>
			<view class="address-details">
				<view class="address-header">
					<text class="receiver-name">{{ orderInfo.address.name }}</text>
					<text class="receiver-phone">{{ orderInfo.address.phone }}</text>
				</view>
				<text class="address-text">{{ orderInfo.address.fullAddress }}</text>
			</view>
		</view>

		<!-- 底部操作 -->
		<view class="bottom-actions">
			<button class="contact-btn" @click="contactService">联系客服</button>
			<button class="confirm-btn" @click="confirmReceipt" v-if="orderInfo.status === '配送中'">
				确认收货
			</button>
		</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, h } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
// ElementPlus 图标
import { Van, Refresh, Location } from '@element-plus/icons-vue'
// 导入 API
import api from '@/utils/api.js'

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
const orderInfo = reactive({
	orderNumber: 'EH202401240001',
	status: '配送中',
	orderTime: '2024-01-24 10:30:00',
	deliveryTime: '2024-01-25 18:00前',
	products: [
		{
			id: 1,
			name: '护眼叶黄素软胶囊',
			spec: '60粒装',
			price: 89.00,
			quantity: 2,
			image: '/static/images/product1.jpg'
		}
	],
	address: {
		name: '张三',
		phone: '138****8000',
		fullAddress: '北京市朝阳区建国路88号SOHO现代城A座1001室'
	}
})

const expressInfo = reactive({
	company: '顺丰速运',
	trackingNumber: 'SF1234567890123',
	phone: '95338'
})

const logisticsList = ref([
	{
		description: '快件已签收，感谢使用顺丰速运',
		time: '2024-01-25 14:30:00',
		location: '北京市朝阳区建国路营业点'
	},
	{
		description: '快件正在派送中，派送员：李师傅 138****1234',
		time: '2024-01-25 09:15:00',
		location: '北京市朝阳区建国路营业点'
	},
	{
		description: '快件已到达【北京市朝阳区建国路营业点】',
		time: '2024-01-25 08:00:00',
		location: '北京市朝阳区建国路营业点'
	},
	{
		description: '快件已从【北京转运中心】发出',
		time: '2024-01-24 20:30:00',
		location: '北京转运中心'
	},
	{
		description: '快件已到达【北京转运中心】',
		time: '2024-01-24 18:45:00',
		location: '北京转运中心'
	},
	{
		description: '快件已从【上海转运中心】发出',
		time: '2024-01-24 15:20:00',
		location: '上海转运中心'
	},
	{
		description: '快件已到达【上海转运中心】',
		time: '2024-01-24 12:10:00',
		location: '上海转运中心'
	},
	{
		description: '快件已从【上海浦东新区营业点】发出',
		time: '2024-01-24 10:30:00',
		location: '上海浦东新区营业点'
	},
	{
		description: '快件已揽收',
		time: '2024-01-24 09:00:00',
		location: '上海浦东新区营业点'
	}
])

// 方法
const refreshLogistics = async () => {
	if (!orderId.value) {
		uni.showToast({
			title: '订单ID缺失',
			icon: 'none'
		})
		return
	}
	
	uni.showLoading({
		title: '刷新中...'
	})
	
	try {
		await loadLogisticsInfo(orderId.value)
		uni.hideLoading()
		uni.showToast({
			title: '物流信息已更新',
			icon: 'success'
		})
	} catch (error) {
		uni.hideLoading()
		uni.showToast({
			title: '刷新失败，请重试',
			icon: 'none'
		})
	}
}

const copyTrackingNumber = () => {
	uni.setClipboardData({
		data: expressInfo.trackingNumber,
		success: () => {
			uni.showToast({
				title: '快递单号已复制',
				icon: 'success'
			})
		}
	})
}

const contactService = () => {
	uni.showActionSheet({
		itemList: ['在线客服', '电话客服', '微信客服'],
		success: (res) => {
			const options = ['在线客服', '电话客服', '微信客服']
			uni.showToast({
				title: `联系${options[res.tapIndex]}`,
				icon: 'none'
			})
		}
	})
}

const confirmReceipt = () => {
	uni.showModal({
		title: '确认收货',
		content: '确认已收到商品吗？',
		success: (res) => {
			if (res.confirm) {
				orderInfo.status = '已完成'
				uni.showToast({
					title: '确认收货成功',
					icon: 'success'
				})
			}
		}
	})
}

// 订单ID
const orderId = ref('')
const loading = ref(false)

// 加载物流信息
const loadLogisticsInfo = async (id) => {
	if (!id) {
		uni.showToast({
			title: '订单ID缺失',
			icon: 'none'
		})
		setTimeout(() => {
			uni.navigateBack()
		}, 1500)
		return
	}
	
	try {
		loading.value = true
		console.log('加载订单详情，订单ID:', id)
		
		// 调用订单详情接口
		const response = await api.order.getOrderDetail(id)
		console.log('订单详情响应:', response)
		
		if (response.code === 200 && response.data) {
			const order = response.data
			
			// 更新订单信息
			orderInfo.orderNumber = order.orderNo || order.id
			orderInfo.status = getStatusText(order.status)
			orderInfo.orderTime = formatTime(order.createdTime)
			if (order.shipTime) {
				orderInfo.deliveryTime = formatTime(order.shipTime)
			}
			
			// 更新商品信息
			if (order.orderGoods && order.orderGoods.length > 0) {
				orderInfo.products = order.orderGoods.map(goods => ({
					id: goods.goodsId,
					name: goods.goodsName,
					spec: goods.specs || '标准',
					price: goods.goodsPrice,
					quantity: goods.quantity,
					image: goods.goodsImage || '/static/images/product1.jpg'
				}))
			}
			
			// 更新收货地址
			if (order.address) {
				orderInfo.address = {
					name: order.address.name,
					phone: order.address.phone,
					fullAddress: `${order.address.province || ''}${order.address.city || ''}${order.address.district || ''}${order.address.address || ''}`
				}
			}
			
			// 更新快递信息（如果有）
			if (order.expressCompany) {
				expressInfo.company = order.expressCompany
			}
			if (order.expressNumber) {
				expressInfo.trackingNumber = order.expressNumber
			}
			
			// 如果有物流跟踪信息，更新物流列表
			if (order.logisticsList && order.logisticsList.length > 0) {
				logisticsList.value = order.logisticsList.map(item => ({
					description: item.description || item.content,
					time: formatTime(item.time || item.createTime),
					location: item.location || ''
				}))
			}
		} else {
			uni.showToast({
				title: response.message || '加载订单信息失败',
				icon: 'none'
			})
		}
	} catch (error) {
		console.error('加载物流信息失败:', error)
		uni.showToast({
			title: error.message || '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		loading.value = false
	}
}

// 格式化时间
const formatTime = (time) => {
	if (!time) return ''
	const date = new Date(time)
	const year = date.getFullYear()
	const month = String(date.getMonth() + 1).padStart(2, '0')
	const day = String(date.getDate()).padStart(2, '0')
	const hours = String(date.getHours()).padStart(2, '0')
	const minutes = String(date.getMinutes()).padStart(2, '0')
	const seconds = String(date.getSeconds()).padStart(2, '0')
	return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 获取订单状态文本
const getStatusText = (status) => {
	const statusMap = {
		1: '待支付',
		2: '待发货',
		3: '配送中',
		4: '已完成',
		5: '已取消',
		6: '已退款'
	}
	return statusMap[status] || '未知状态'
}

// 生命周期
onLoad((options) => {
	console.log('物流跟踪页面加载，参数:', options)
	
	if (options.id) {
		orderId.value = options.id
		loadLogisticsInfo(options.id)
	} else if (options.orderId) {
		orderId.value = options.orderId
		loadLogisticsInfo(options.orderId)
	} else {
		uni.showToast({
			title: '订单ID缺失',
			icon: 'none'
		})
		setTimeout(() => {
			uni.navigateBack()
		}, 1500)
	}
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 加载状态 */
.loading-state {
	padding: 100rpx 40rpx;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: #999;
}

/* 头部 */
.header {
	padding: 30rpx;
	background-color: white;
	text-align: center;
	border-bottom: 1rpx solid #eee;
	display: flex;
	flex-direction: column;
	align-items: center;
}

.header-icon {
	margin-bottom: 15rpx;
}

.title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

/* 订单信息 */
.order-info {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.order-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.order-number {
	font-size: 28rpx;
	color: #333;
}

.order-status {
	font-size: 24rpx;
	color: #3498db;
	background-color: #EBF5FB;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.order-details {
	display: flex;
	flex-direction: column;
	gap: 10rpx;
}

.order-time, .delivery-time {
	font-size: 24rpx;
	color: #666;
}

/* 物流信息 */
.logistics-info {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.logistics-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.logistics-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.refresh-btn {
	font-size: 24rpx;
	color: #3498db;
	padding: 10rpx 20rpx;
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.refresh-icon {
	display: flex;
	align-items: center;
	justify-content: center;
}

.refresh-text {
	color: #3498db;
}

.logistics-content {
	margin-top: 30rpx;
}

.logistics-item {
	display: flex;
	margin-bottom: 40rpx;
}

.logistics-item:last-child {
	margin-bottom: 0;
}

.logistics-icon {
	display: flex;
	flex-direction: column;
	align-items: center;
	margin-right: 30rpx;
}

.status-dot {
	width: 20rpx;
	height: 20rpx;
	border-radius: 50%;
	background-color: #ddd;
}

.status-dot.active {
	background-color: #3498db;
}

.status-line {
	width: 2rpx;
	height: 40rpx;
	background-color: #ddd;
	margin-top: 10rpx;
}

.logistics-details {
	flex: 1;
}

.logistics-desc {
	font-size: 26rpx;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.logistics-time {
	font-size: 22rpx;
	color: #999;
	margin-bottom: 5rpx;
	display: block;
}

.logistics-location-row {
	display: flex;
	align-items: center;
	gap: 8rpx;
	margin-top: 5rpx;
}

.location-icon {
	display: flex;
	align-items: center;
	justify-content: center;
}

.logistics-location {
	font-size: 22rpx;
	color: #666;
}

/* 快递信息 */
.express-info {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.section-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 30rpx;
}

.express-details {
	margin-top: 30rpx;
}

.express-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 25rpx;
	padding-bottom: 25rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.express-item:last-child {
	border-bottom: none;
	margin-bottom: 0;
	padding-bottom: 0;
}

.express-label {
	font-size: 26rpx;
	color: #666;
}

.express-value {
	font-size: 26rpx;
	color: #333;
}

.express-value-row {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.copy-btn {
	font-size: 22rpx;
	color: #3498db;
	padding: 8rpx 16rpx;
	border: 2rpx solid #3498db;
	border-radius: 20rpx;
}

/* 商品信息 */
.product-info {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.product-list {
	margin-top: 30rpx;
}

.product-item {
	display: flex;
	align-items: center;
	padding: 20rpx;
	background-color: #f8f9fa;
	border-radius: 15rpx;
	margin-bottom: 20rpx;
}

.product-item:last-child {
	margin-bottom: 0;
}

.product-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 10rpx;
	background-color: #e9ecef;
	margin-right: 20rpx;
}

.product-details {
	flex: 1;
}

.product-name {
	font-size: 26rpx;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.product-spec {
	font-size: 22rpx;
	color: #999;
	margin-bottom: 15rpx;
	display: block;
}

.product-meta {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.product-price {
	font-size: 28rpx;
	color: #3498db;
	font-weight: bold;
}

.product-quantity {
	font-size: 22rpx;
	color: #666;
}

/* 收货地址 */
.address-info {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.address-details {
	margin-top: 30rpx;
}

.address-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 15rpx;
}

.receiver-name {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
}

.receiver-phone {
	font-size: 24rpx;
	color: #666;
}

.address-text {
	font-size: 26rpx;
	color: #666;
	line-height: 1.5;
}

/* 底部操作 */
.bottom-actions {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 20rpx 30rpx;
	background-color: white;
	border-top: 1rpx solid #eee;
	display: flex;
	gap: 20rpx;
}

.contact-btn {
	flex: 1;
	background-color: #f8f9fa;
	color: #3498db;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: 2rpx solid #3498db;
}

.confirm-btn {
	flex: 1;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
}
</style>
