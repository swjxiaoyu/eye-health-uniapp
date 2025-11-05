<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">订单详情</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 加载状态 -->
		<view class="loading-state" v-if="loading">
			<text class="loading-text">加载中...</text>
		</view>
		
		<!-- 订单详情内容 -->
		<view class="order-content" v-else-if="orderDetail.id">
			<!-- 倒计时 - 仅在待支付状态显示 -->
			<view v-if="orderDetail.status === 1" class="countdown-section">
				<order-countdown 
					:createdTime="orderDetail.createdTime" 
					@timeout="handleOrderTimeout"
				/>
			</view>
			
			<!-- 订单状态 -->
			<view class="order-status-section">
				<view class="status-icon" :class="getStatusClass(orderDetail.status)">
					<component :is="renderIcon(getStatusIconComponent(orderDetail.status), 60, getStatusIconColor(orderDetail.status))" />
				</view>
				<text class="status-text">{{ orderDetail.statusDesc }}</text>
				<text class="status-desc" v-if="getStatusDesc(orderDetail.status)">{{ getStatusDesc(orderDetail.status) }}</text>
			</view>
			
			<!-- 收货地址 -->
			<view class="address-section" v-if="orderDetail.address">
				<view class="section-header">
					<component :is="renderIcon(Location, 28, '#3498db')" class="section-icon" />
					<text class="section-title">收货地址</text>
				</view>
				<view class="address-info">
					<view class="address-header">
						<text class="receiver-name">{{ orderDetail.address.name }}</text>
						<text class="receiver-phone">{{ orderDetail.address.phone }}</text>
					</view>
					<text class="address-detail">
						{{ orderDetail.address.province }}{{ orderDetail.address.city }}{{ orderDetail.address.district }}{{ orderDetail.address.address }}
					</text>
				</view>
			</view>
			
			<!-- 商品列表 -->
			<view class="goods-section">
				<view class="section-header">
					<component :is="renderIcon(ShoppingBag, 28, '#3498db')" class="section-icon" />
					<text class="section-title">商品信息</text>
				</view>
				<view class="goods-list">
					<view class="goods-item" v-for="goods in orderDetail.orderGoods" :key="goods.goodsId">
						<image class="goods-image" :src="goods.goodsImage" mode="aspectFill"></image>
						<view class="goods-info">
							<text class="goods-name">{{ goods.goodsName }}</text>
							<text class="goods-specs">规格：标准</text>
							<view class="goods-price-qty">
								<text class="goods-price">¥{{ goods.goodsPrice }}</text>
								<text class="goods-qty">x{{ goods.quantity }}</text>
							</view>
						</view>
						<view class="goods-total">
							<text class="total-price">¥{{ goods.totalPrice }}</text>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 订单信息 -->
			<view class="order-info-section">
				<view class="section-header">
					<component :is="renderIcon(Document, 28, '#3498db')" class="section-icon" />
					<text class="section-title">订单信息</text>
				</view>
				<view class="info-list">
					<view class="info-item">
						<text class="info-label">订单号</text>
						<text class="info-value">{{ orderDetail.orderNo }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">下单时间</text>
						<text class="info-value">{{ formatTime(orderDetail.createdTime) }}</text>
					</view>
					<view class="info-item" v-if="orderDetail.payTime">
						<text class="info-label">支付时间</text>
						<text class="info-value">{{ formatTime(orderDetail.payTime) }}</text>
					</view>
					<view class="info-item" v-if="orderDetail.shipTime">
						<text class="info-label">发货时间</text>
						<text class="info-value">{{ formatTime(orderDetail.shipTime) }}</text>
					</view>
					<view class="info-item" v-if="orderDetail.completeTime">
						<text class="info-label">完成时间</text>
						<text class="info-value">{{ formatTime(orderDetail.completeTime) }}</text>
					</view>
					<view class="info-item" v-if="orderDetail.cancelTime">
						<text class="info-label">取消时间</text>
						<text class="info-value">{{ formatTime(orderDetail.cancelTime) }}</text>
					</view>
					<view class="info-item" v-if="orderDetail.cancelReason">
						<text class="info-label">取消原因</text>
						<text class="info-value">{{ orderDetail.cancelReason }}</text>
					</view>
					<view class="info-item" v-if="orderDetail.remark">
						<text class="info-label">订单备注</text>
						<text class="info-value">{{ orderDetail.remark }}</text>
					</view>
				</view>
			</view>
			
			<!-- 费用明细 -->
			<view class="cost-section">
				<view class="section-header">
					<component :is="renderIcon(Wallet, 28, '#3498db')" class="section-icon" />
					<text class="section-title">费用明细</text>
				</view>
				<view class="cost-list">
					<view class="cost-item">
						<text class="cost-label">商品总价</text>
						<text class="cost-value">¥{{ orderDetail.totalAmount }}</text>
					</view>
					<view class="cost-item" v-if="orderDetail.discountAmount > 0">
						<text class="cost-label">优惠金额</text>
						<text class="cost-value discount">-¥{{ orderDetail.discountAmount }}</text>
					</view>
					<view class="cost-item">
						<text class="cost-label">实付款</text>
						<text class="cost-value total">¥{{ orderDetail.payAmount }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 错误状态 -->
		<view class="error-state" v-else-if="!loading">
			<text class="error-text">订单不存在或已删除</text>
			<button class="retry-btn" @click="loadOrderDetail">重新加载</button>
		</view>
		
		<!-- 底部操作按钮 -->
		<view class="bottom-actions" v-if="orderDetail.id && !loading">
			<button 
				class="action-btn secondary" 
				v-if="orderDetail.status === 1"
				@click="cancelOrder"
			>
				取消订单
			</button>
			<button 
				class="action-btn primary" 
				v-if="orderDetail.status === 1"
				@click="payOrder"
			>
				立即支付
			</button>
			<button 
				class="action-btn secondary" 
				v-if="orderDetail.status === 3"
				@click="confirmOrder"
			>
				确认收货
			</button>
			<button 
				class="action-btn primary" 
				v-if="orderDetail.status === 4 && !orderDetail.commented"
				@click="rateProducts"
			>
				评价商品
			</button>
			<button 
				class="action-btn secondary" 
				v-if="orderDetail.status === 4"
				@click="trackOrder"
			>
				查看物流
			</button>
			<button 
				class="action-btn refund" 
				v-if="orderDetail.status === 4"
				@click="requestRefund"
			>
				申请退款
			</button>
			<button 
				class="action-btn secondary" 
				v-if="orderDetail.status === 5"
				@click="trackOrder"
			>
				重新下单
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import api from '@/utils/api.js'
import { navigation } from '@/utils/navigation.js'
import OrderCountdown from '@/components/order-countdown/order-countdown.vue'
// ElementPlus 图标
import { ArrowLeft, Wallet, CircleCheck, Van, ShoppingBag, CircleClose, Location, Document, Clock, Check } from '@element-plus/icons-vue'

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
const orderDetail = ref({})
const loading = ref(false)
const orderId = ref(null)

// 方法
const loadOrderDetail = async () => {
	try {
		loading.value = true
		console.log('加载订单详情，订单ID:', orderId.value)
		
		const response = await api.order.getOrderDetail(orderId.value)
		console.log('订单详情API响应:', response)
		
		orderDetail.value = response.data || {}
		console.log('订单详情数据:', orderDetail.value)
		
	} catch (error) {
		console.error('加载订单详情失败:', error)
		uni.showToast({
			title: '加载订单详情失败',
			icon: 'none'
		})
	} finally {
		loading.value = false
	}
}

const goBack = () => {
	navigation.goBack()
}

const cancelOrder = async () => {
	try {
		uni.showModal({
			title: '确认取消',
			content: '确定要取消这个订单吗？',
			success: async (res) => {
				if (res.confirm) {
					await api.order.cancelOrder(orderId.value, '用户主动取消')
					uni.showToast({
						title: '订单已取消',
						icon: 'success'
					})
					loadOrderDetail() // 重新加载订单详情
				}
			}
		})
	} catch (error) {
		console.error('取消订单失败:', error)
		uni.showToast({
			title: '取消订单失败',
			icon: 'none'
		})
	}
}

const payOrder = () => {
	console.log('支付订单:', orderId.value)
	navigation.navigate(`/pages/payment/payment?orderId=${orderId.value}`)
}

// 处理订单超时
const handleOrderTimeout = async () => {
	console.log('订单超时，自动取消')
	
	try {
		// 调用取消订单接口
		await api.order.cancelOrder(orderId.value, '系统自动取消：30分钟内未完成支付')
		
		uni.showModal({
			title: '订单已取消',
			content: '由于未在规定时间内完成支付，订单已自动取消',
			showCancel: false,
			success: () => {
				// 重新加载订单详情
				loadOrderDetail()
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

const confirmOrder = async () => {
	try {
		uni.showModal({
			title: '确认收货',
			content: '确定已收到商品吗？',
			success: async (res) => {
				if (res.confirm) {
					await api.order.confirmOrder(orderId.value)
					uni.showToast({
						title: '确认收货成功',
						icon: 'success'
					})
					loadOrderDetail() // 重新加载订单详情
				}
			}
		})
	} catch (error) {
		console.error('确认收货失败:', error)
		uni.showToast({
			title: '确认收货失败',
			icon: 'none'
		})
	}
}

const trackOrder = () => {
	console.log('查看物流:', orderId.value)
	navigation.navigate(`/pages/logistics-tracking/logistics-tracking?orderId=${orderId.value}`)
}

// 评价商品
const rateProducts = () => {
	console.log('评价商品，订单ID:', orderId.value)
	
	// 构建商品列表字符串传递给评价页面
	const goodsList = orderDetail.value.orderGoods || []
	if (goodsList.length === 0) {
		uni.showToast({
			title: '订单中没有商品',
			icon: 'none'
		})
		return
	}
	
	// 跳转到评价页面，传递订单ID和商品信息
	uni.navigateTo({
		url: `/pages/order-rating/order-rating?orderId=${orderId.value}`
	})
}

// 申请退款
const requestRefund = () => {
	console.log('申请退款，订单ID:', orderId.value)
	
	// 获取订单中的商品信息，取第一个商品的productId
	const goodsList = orderDetail.value.orderGoods || []
	if (goodsList.length === 0) {
		uni.showToast({
			title: '订单中没有商品',
			icon: 'none'
		})
		return
	}
	
	// 获取产品ID（从订单商品中获取，或者使用goodsId）
	const productId = goodsList[0].productId || goodsList[0].goodsId || ''
	const amount = orderDetail.value.payAmount || orderDetail.value.totalAmount || ''
	// 使用订单号（orderNo）而不是订单ID，因为区块链合约需要字符串格式的订单号
	const orderNo = orderDetail.value.orderNo || orderId.value
	
	// 跳转到退款申请页面，传递订单ID（数据库ID）和订单号（用于区块链）
	uni.navigateTo({
		url: `/pages/refund-request/refund-request?orderId=${orderId.value}&orderNo=${orderNo}&productId=${productId}&amount=${amount}`
	})
}

const formatTime = (timeStr) => {
	if (!timeStr) return ''
	const date = new Date(timeStr)
	const year = date.getFullYear()
	const month = String(date.getMonth() + 1).padStart(2, '0')
	const day = String(date.getDate()).padStart(2, '0')
	const hours = String(date.getHours()).padStart(2, '0')
	const minutes = String(date.getMinutes()).padStart(2, '0')
	return `${year}-${month}-${day} ${hours}:${minutes}`
}

const getStatusClass = (status) => {
	const statusMap = {
		1: 'status-pending',    // 待支付
		2: 'status-paid',      // 已支付
		3: 'status-shipped',    // 已发货
		4: 'status-completed',  // 已完成
		5: 'status-cancelled'    // 已取消
	}
	return statusMap[status] || 'status-default'
}

const getStatusIconComponent = (status) => {
	const iconMap = {
		1: Clock,      // 待支付
		2: CircleCheck, // 已支付
		3: Van,        // 已发货
		4: ShoppingBag, // 已完成
		5: CircleClose // 已取消
	}
	return iconMap[status] || Document
}

const getStatusIconColor = (status) => {
	const colorMap = {
		1: '#FF9800',   // 待支付 - 橙色
		2: '#27ae60',   // 已支付 - 绿色
		3: '#9C27B0',   // 已发货 - 紫色
		4: '#3498db',   // 已完成 - 蓝色
		5: '#F44336'    // 已取消 - 红色
	}
	return colorMap[status] || '#666'
}

const getStatusDesc = (status) => {
	const descMap = {
		1: '请尽快完成支付，超时订单将自动取消',
		2: '订单已支付，商家正在准备发货',
		3: '商品已发货，请注意查收',
		4: '订单已完成，感谢您的购买',
		5: '订单已取消'
	}
	return descMap[status] || ''
}

// 生命周期
onLoad((options) => {
	console.log('订单详情页面加载，参数:', options)
	if (options.id) {
		orderId.value = options.id
		loadOrderDetail()
	} else {
		console.error('未获取到订单ID')
		uni.showToast({
			title: '订单ID缺失',
			icon: 'none'
		})
	}
})

onMounted(() => {
	console.log('订单详情页面已挂载')
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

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

.loading-state {
	display: flex;
	justify-content: center;
	align-items: center;
	padding: 100rpx;
}

.loading-text {
	font-size: 28rpx;
	color: #999;
}

.order-content {
	padding-bottom: 120rpx;
}

.countdown-section {
	margin: 0 20rpx 20rpx;
}

.order-status-section {
	background-color: white;
	padding: 40rpx;
	text-align: center;
	margin-bottom: 20rpx;
}

.status-icon {
	width: 120rpx;
	height: 120rpx;
	border-radius: 60rpx;
	margin: 0 auto 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
}

.status-pending {
	background-color: #FFF3E0;
}

.status-paid {
	background-color: #E8F5E9;
}

.status-shipped {
	background-color: #F3E5F5;
}

.status-completed {
	background-color: #EBF5FB;
}

.status-cancelled {
	background-color: #FFEBEE;
}

.status-text {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 10rpx;
}

.status-desc {
	font-size: 24rpx;
	color: #666;
}

.address-section, .goods-section, .order-info-section, .cost-section {
	background-color: white;
	margin-bottom: 20rpx;
}

.section-header {
	padding: 30rpx 30rpx 20rpx;
	border-bottom: 1rpx solid #f0f0f0;
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.section-icon {
	flex-shrink: 0;
}

.section-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
}

.address-info {
	padding: 30rpx;
}

.address-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 15rpx;
}

.receiver-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.receiver-phone {
	font-size: 26rpx;
	color: #666;
}

.address-detail {
	font-size: 26rpx;
	color: #666;
	line-height: 1.5;
}

.goods-list {
	padding: 0 30rpx 30rpx;
}

.goods-item {
	display: flex;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.goods-item:last-child {
	border-bottom: none;
}

.goods-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 12rpx;
	margin-right: 20rpx;
}

.goods-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
}

.goods-name {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	margin-bottom: 8rpx;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.goods-specs {
	font-size: 24rpx;
	color: #999;
	margin-bottom: 12rpx;
}

.goods-price-qty {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.goods-price {
	font-size: 26rpx;
	color: #FF5722;
	font-weight: bold;
}

.goods-qty {
	font-size: 24rpx;
	color: #666;
}

.goods-total {
	margin-left: 20rpx;
	display: flex;
	align-items: center;
}

.total-price {
	font-size: 28rpx;
	color: #FF5722;
	font-weight: bold;
}

.info-list, .cost-list {
	padding: 0 30rpx 30rpx;
}

.info-item, .cost-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.info-item:last-child, .cost-item:last-child {
	border-bottom: none;
}

.info-label, .cost-label {
	font-size: 26rpx;
	color: #666;
}

.info-value, .cost-value {
	font-size: 26rpx;
	color: #333;
}

.cost-value.discount {
	color: #3498db;
}

.cost-value.total {
	font-size: 32rpx;
	font-weight: bold;
	color: #FF5722;
}

.error-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 40rpx;
}

.error-text {
	font-size: 28rpx;
	color: #999;
	margin-bottom: 40rpx;
}

.retry-btn {
	padding: 20rpx 40rpx;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	border-radius: 30rpx;
	font-size: 28rpx;
	border: none;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
}

.bottom-actions {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: white;
	padding: 20rpx 30rpx;
	border-top: 1rpx solid #eee;
	display: flex;
	gap: 20rpx;
}

.action-btn {
	flex: 1;
	padding: 20rpx 0;
	border-radius: 30rpx;
	font-size: 28rpx;
	border: none;
}

.action-btn.primary {
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
}

.action-btn.secondary {
	background-color: white;
	color: #666;
	border: 1rpx solid #ddd;
}

.action-btn.refund {
	background-color: #ff9800;
	color: white;
}
</style>
