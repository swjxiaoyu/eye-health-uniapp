<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">我的订单</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 订单状态筛选 -->
		<view class="filter-tabs">
			<view 
				class="tab-item" 
				:class="{ active: currentTab === item.value }"
				v-for="item in tabList" 
				:key="item.value"
				@click="switchTab(item.value)"
			>
				<view class="tab-icon-wrapper" :class="{ active: currentTab === item.value }">
					<component :is="renderIcon(item.icon, 24, currentTab === item.value ? '#3498db' : '#999')" class="tab-icon" />
				</view>
				<text class="tab-text" :class="{ active: currentTab === item.value }">{{ item.label }}</text>
			</view>
		</view>
		
		<!-- 订单列表 -->
		<view class="order-list" v-if="orders.length > 0">
			<view class="order-item" v-for="order in orders" :key="order.id" @click="viewOrderDetail(order.id)">
				<!-- 倒计时组件 - 仅在待支付状态显示 -->
				<view v-if="order.status === 1" class="order-countdown">
					<order-countdown 
						:createdTime="order.createdTime" 
						@timeout="handleOrderTimeout(order.id)"
					/>
				</view>
				
				<!-- 订单头部 -->
				<view class="order-header">
					<view class="order-info">
						<text class="order-no">订单号：{{ order.orderNo }}</text>
						<text class="order-time">{{ formatTime(order.createdTime) }}</text>
					</view>
					<view class="order-status">
						<text class="status-text" :class="getStatusClass(order.status)">
							{{ order.statusDesc }}
						</text>
					</view>
				</view>
				
				<!-- 商品列表 -->
				<view class="goods-list">
					<view class="goods-item" v-for="goods in order.orderGoods" :key="goods.goodsId">
						<image class="goods-image" :src="goods.goodsImage" mode="aspectFill"></image>
						<view class="goods-info">
							<text class="goods-name">{{ goods.goodsName }}</text>
							<text class="goods-specs">规格：标准</text>
							<view class="goods-price-qty">
								<text class="goods-price">¥{{ goods.goodsPrice }}</text>
								<text class="goods-qty">x{{ goods.quantity }}</text>
							</view>
						</view>
					</view>
				</view>
				
				<!-- 订单底部 -->
				<view class="order-footer">
					<view class="order-total">
						<text class="total-label">实付款：</text>
						<text class="total-amount">¥{{ order.payAmount }}</text>
					</view>
					<view class="order-actions">
						<button 
							class="action-btn secondary" 
							v-if="order.status === 1"
							@click.stop="cancelOrder(order.id)"
						>
							取消订单
						</button>
						<button 
							class="action-btn primary" 
							v-if="order.status === 1"
							@click.stop="payOrder(order.id)"
						>
							立即支付
						</button>
						<button 
							class="action-btn secondary" 
							v-if="order.status === 3"
							@click.stop="confirmOrder(order.id)"
						>
							确认收货
						</button>
						<button 
							class="action-btn secondary" 
							v-if="order.status === 4"
							@click.stop="viewOrderDetail(order.id)"
						>
							查看详情
						</button>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view class="empty-state" v-else-if="!loading">
			<view class="empty-icon-wrapper">
				<component :is="renderIcon(Document, 120, '#ccc')" />
			</view>
			<text class="empty-text">暂无订单</text>
			<button class="go-shopping-btn" @click="goShopping">
				<component :is="renderIcon(ShoppingBag, 28, '#ffffff')" class="btn-icon" />
				<text class="btn-text">去购物</text>
			</button>
		</view>
		
		<!-- 加载状态 -->
		<view class="loading-state" v-if="loading">
			<text class="loading-text">加载中...</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import api from '@/utils/api.js'
import { navigation } from '@/utils/navigation.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'
import OrderCountdown from '@/components/order-countdown/order-countdown.vue'
// ElementPlus 图标
import { ArrowLeft, ShoppingBag, Wallet, Van, CircleCheck, CircleClose, Document } from '@element-plus/icons-vue'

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
const orders = ref([])
const loading = ref(false)
const currentTab = ref(0) // 0-全部，1-待支付，2-已支付，3-已发货，4-已完成，5-已取消

// 订单状态筛选标签（带图标）
const tabList = ref([
	{ label: '全部', value: 0, icon: Document },
	{ label: '待支付', value: 1, icon: Wallet },
	{ label: '已支付', value: 2, icon: CircleCheck },
	{ label: '已发货', value: 3, icon: Van },
	{ label: '已完成', value: 4, icon: ShoppingBag },
	{ label: '已取消', value: 5, icon: CircleClose }
])

// 方法
const loadOrders = async () => {
	try {
		loading.value = true
		console.log('加载订单列表，状态筛选:', currentTab.value)
		
		const params = {}
		if (currentTab.value !== 0) {
			params.status = currentTab.value
		}
		
		const response = await api.order.getOrderList(params)
		console.log('订单列表API响应:', response)
		
		orders.value = response.data || []
		console.log('订单列表数据:', orders.value)
		
	} catch (error) {
		console.error('加载订单列表失败:', error)
		uni.showToast({
			title: '加载订单失败',
			icon: 'none'
		})
	} finally {
		loading.value = false
	}
}

const switchTab = (tabValue) => {
	currentTab.value = tabValue
	loadOrders()
}

const viewOrderDetail = (orderId) => {
	console.log('查看订单详情:', orderId)
	navigation.navigate(`/pages/order-detail/order-detail?id=${orderId}`)
}

const cancelOrder = async (orderId) => {
	try {
		uni.showModal({
			title: '确认取消',
			content: '确定要取消这个订单吗？',
			success: async (res) => {
				if (res.confirm) {
					await api.order.cancelOrder(orderId, '用户主动取消')
					uni.showToast({
						title: '订单已取消',
						icon: 'success'
					})
					loadOrders() // 重新加载订单列表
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

const payOrder = (orderId) => {
	console.log('支付订单:', orderId)
	navigation.navigate(`/pages/payment/payment?orderId=${orderId}`)
}

const confirmOrder = async (orderId) => {
	try {
		uni.showModal({
			title: '确认收货',
			content: '确定已收到商品吗？',
			success: async (res) => {
				if (res.confirm) {
					await api.order.confirmOrder(orderId)
					uni.showToast({
						title: '确认收货成功',
						icon: 'success'
					})
					loadOrders() // 重新加载订单列表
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

const goShopping = () => {
	navigation.switchTab('/pages/mall/mall')
}

// 处理订单超时
const handleOrderTimeout = async (orderId) => {
	console.log('订单超时，自动取消:', orderId)
	
	try {
		// 调用取消订单接口
		await api.order.cancelOrder(orderId, '系统自动取消：30分钟内未完成支付')
		
		uni.showToast({
			title: '订单已自动取消',
			icon: 'none',
			duration: 2000
		})
		
		// 重新加载订单列表
		loadOrders()
		
	} catch (error) {
		console.error('自动取消订单失败:', error)
		uni.showToast({
			title: '取消订单失败',
			icon: 'none'
		})
	}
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

// 生命周期
onLoad((options) => {
	console.log('我的订单页面加载，参数:', options)
	if (options.status) {
		currentTab.value = parseInt(options.status)
	}
})

onMounted(() => {
	console.log('我的订单页面已挂载')
	
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	loadOrders()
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

.filter-tabs {
	display: flex;
	background-color: white;
	border-bottom: 1rpx solid #eee;
	padding: 0 20rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
}

.tab-item {
	flex: 1;
	padding: 24rpx 0;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
	position: relative;
	transition: all 0.3s ease;
}

.tab-item.active {
	background-color: transparent;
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

.tab-icon-wrapper {
	flex-shrink: 0;
	transition: all 0.3s ease;
	display: flex;
	align-items: center;
	justify-content: center;
}

.tab-icon-wrapper.active {
	background: rgba(52, 152, 219, 0.1);
	border-radius: 12rpx;
	padding: 8rpx;
}

.tab-icon {
	flex-shrink: 0;
	transition: all 0.3s ease;
}

.tab-text {
	font-size: 24rpx;
	color: #999;
	transition: all 0.3s ease;
	font-weight: 400;
}

.tab-text.active {
	color: #3498db;
	font-weight: 600;
}

.order-list {
	padding: 20rpx;
}

.order-item {
	background-color: white;
	border-radius: 16rpx;
	margin-bottom: 20rpx;
	overflow: hidden;
}

.order-countdown {
	padding: 20rpx 30rpx;
	background-color: #fff5f5;
	border-bottom: 1rpx solid #ffe0e0;
}

.order-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 24rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.order-info {
	flex: 1;
}

.order-no {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	display: block;
	margin-bottom: 8rpx;
}

.order-time {
	font-size: 24rpx;
	color: #999;
}

.order-status {
	margin-left: 20rpx;
}

.status-text {
	font-size: 24rpx;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.status-pending {
	color: #FF9800;
	background-color: #FFF3E0;
}

.status-paid {
	color: #2196F3;
	background-color: #E3F2FD;
}

.status-shipped {
	color: #9C27B0;
	background-color: #F3E5F5;
}

.status-completed {
	color: #3498db;
	background-color: #EBF5FB;
}

.status-cancelled {
	color: #F44336;
	background-color: #FFEBEE;
}

.goods-list {
	padding: 24rpx;
}

.goods-item {
	display: flex;
	margin-bottom: 20rpx;
}

.goods-item:last-child {
	margin-bottom: 0;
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
	font-size: 28rpx;
	color: #FF5722;
	font-weight: bold;
}

.goods-qty {
	font-size: 24rpx;
	color: #666;
}

.order-footer {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 24rpx;
	border-top: 1rpx solid #f0f0f0;
	background-color: #fafafa;
}

.order-total {
	display: flex;
	align-items: center;
}

.total-label {
	font-size: 24rpx;
	color: #666;
}

.total-amount {
	font-size: 32rpx;
	color: #FF5722;
	font-weight: bold;
}

.order-actions {
	display: flex;
	gap: 16rpx;
}

.action-btn {
	padding: 12rpx 24rpx;
	border-radius: 20rpx;
	font-size: 24rpx;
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

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 40rpx;
}

.empty-icon-wrapper {
	width: 200rpx;
	height: 200rpx;
	margin-bottom: 40rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	opacity: 0.4;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
	margin-bottom: 40rpx;
}

.go-shopping-btn {
	padding: 20rpx 40rpx;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	border-radius: 30rpx;
	font-size: 28rpx;
	border: none;
	display: flex;
	align-items: center;
	gap: 12rpx;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s ease;
}

.go-shopping-btn:active {
	transform: translateY(-2rpx);
	box-shadow: 0 6rpx 20rpx rgba(52, 152, 219, 0.4);
}

.btn-icon {
	flex-shrink: 0;
}

.btn-text {
	font-weight: 600;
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
</style>
