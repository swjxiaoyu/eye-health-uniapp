<template>
	<view class="container">
		<!-- 收货地址 -->
		<view class="address-section" @click="selectAddress">
			<view v-if="selectedAddress" class="address-info">
				<view class="address-header">
					<text class="address-name">{{ selectedAddress.name }}</text>
					<text class="address-phone">{{ selectedAddress.phone }}</text>
				</view>
				<text class="address-detail">{{ selectedAddress.fullAddress }}</text>
			</view>
			<view v-else class="no-address">
				<text class="no-address-text">请选择收货地址</text>
				<text class="add-address-icon">+</text>
			</view>
			<text class="arrow-icon">></text>
		</view>

		<!-- 商品列表 -->
		<view class="goods-section">
			<view class="section-title">商品清单</view>
			<view class="goods-list">
				<view v-for="item in orderItems" :key="item.productId" class="goods-item">
					<image :src="item.image" class="goods-image" mode="aspectFill"></image>
					<view class="goods-info">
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

		<!-- 优惠券 -->
		<view class="coupon-section" @click="selectCoupon">
			<view class="coupon-info">
				<text class="coupon-label">优惠券</text>
				<text class="coupon-value">{{ selectedCoupon ? `-¥${selectedCoupon.discount}` : '暂无可用' }}</text>
			</view>
			<text class="arrow-icon">></text>
		</view>

		<!-- 订单备注 -->
		<view class="remark-section">
			<text class="remark-label">订单备注</text>
			<textarea 
				v-model="orderRemark" 
				placeholder="请输入订单备注（选填）" 
				class="remark-input"
				maxlength="200"
			></textarea>
		</view>

		<!-- 费用明细 -->
		<view class="cost-section">
			<view class="cost-item">
				<text class="cost-label">商品金额</text>
				<text class="cost-value">¥{{ goodsTotal }}</text>
			</view>
			<view class="cost-item">
				<text class="cost-label">运费</text>
				<text class="cost-value">¥{{ shippingFee }}</text>
			</view>
			<view v-if="selectedCoupon" class="cost-item">
				<text class="cost-label">优惠券</text>
				<text class="cost-value discount">-¥{{ selectedCoupon.discount }}</text>
			</view>
			<view class="cost-item total">
				<text class="cost-label">实付金额</text>
				<text class="cost-value">¥{{ finalAmount }}</text>
			</view>
		</view>

		<!-- 底部提交栏 -->
		<view class="bottom-bar">
			<view class="total-info">
				<text class="total-label">实付：</text>
				<text class="total-price">¥{{ finalAmount }}</text>
			</view>
			<button class="submit-btn" @click="submitOrder" :disabled="!selectedAddress">
				提交订单
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'

// 响应式数据
const orderItems = ref([])
const selectedAddress = ref(null)
const selectedCoupon = ref(null)
const orderRemark = ref('')
const shippingFee = ref(0)

// 地址列表
const addressList = ref([])

// 优惠券列表
const couponList = ref([])

// 计算属性
const goodsTotal = computed(() => {
	return orderItems.value.reduce((total, item) => {
		return total + (item.price * item.quantity)
	}, 0).toFixed(2)
})

const finalAmount = computed(() => {
	let total = parseFloat(goodsTotal.value) + shippingFee.value
	if (selectedCoupon.value) {
		total -= selectedCoupon.value.discount
	}
	return Math.max(0, total).toFixed(2)
})

// 方法
// 加载地址列表
const loadAddressList = async () => {
	try {
		console.log('开始加载地址列表...')
		
		const response = await api.address.getAddressList()
		console.log('地址列表API响应:', response)
		
		addressList.value = response.data || []
		console.log('地址列表数据:', addressList.value)
		
		// 设置默认地址
		if (addressList.value.length > 0) {
			selectedAddress.value = addressList.value.find(addr => addr.isDefault === 1) || addressList.value[0]
			console.log('设置默认地址:', selectedAddress.value)
		}
		
	} catch (error) {
		console.error('加载地址列表失败:', error)
		uni.showToast({
			title: '加载地址失败',
			icon: 'none'
		})
	}
}

// 加载优惠券列表
const loadCouponList = async () => {
	try {
		console.log('开始加载优惠券列表...')
		
		// 获取用户优惠券
		const response = await api.coupon.getUserCoupons()
		console.log('用户优惠券API响应:', response)
		
		couponList.value = response.data || []
		console.log('优惠券列表数据:', couponList.value)
		
		// 过滤可用优惠券（根据订单金额）
		const availableCoupons = couponList.value.filter(coupon => {
			// 检查优惠券是否可用（这里可以根据实际业务逻辑调整）
			return coupon.status === 1 && coupon.expireTime > new Date().getTime()
		})
		
		console.log('可用优惠券:', availableCoupons)
		
	} catch (error) {
		console.error('加载优惠券列表失败:', error)
		uni.showToast({
			title: '加载优惠券失败',
			icon: 'none'
		})
	}
}

const selectAddress = () => {
	navigation.navigate('/pages/address-manage/address-manage?select=true')
}

const selectCoupon = () => {
	// 过滤可用优惠券
	const availableCoupons = couponList.value.filter(coupon => {
		// 检查优惠券是否可用
		const isExpired = coupon.expireTime && new Date(coupon.expireTime).getTime() < new Date().getTime()
		const isActive = coupon.status === 1
		const meetsCondition = !coupon.minAmount || goodsTotal.value >= coupon.minAmount
		
		return isActive && !isExpired && meetsCondition
	})
	
	if (availableCoupons.length === 0) {
		uni.showToast({
			title: '暂无可用优惠券',
			icon: 'none'
		})
		return
	}
	
	// 显示优惠券选择弹窗
	const itemList = ['不使用优惠券', ...availableCoupons.map(coupon => 
		`${coupon.name} -¥${coupon.discount}${coupon.minAmount ? ` (满${coupon.minAmount}可用)` : ''}`
	)]
	
	uni.showActionSheet({
		itemList: itemList,
		success: (res) => {
			if (res.tapIndex === 0) {
				selectedCoupon.value = null
			} else {
				const couponIndex = res.tapIndex - 1
				selectedCoupon.value = availableCoupons[couponIndex]
				console.log('选择优惠券:', selectedCoupon.value)
			}
		}
	})
}

const formatSpecs = (specs) => {
	return Object.entries(specs).map(([key, value]) => `${key}:${value}`).join(' ')
}

const submitOrder = async () => {
	if (!selectedAddress.value) {
		uni.showToast({
			title: '请选择收货地址',
			icon: 'none'
		})
		return
	}

	try {
		// 构建订单数据
		const orderData = {
			items: orderItems.value,
			address: selectedAddress.value,
			coupon: selectedCoupon.value,
			remark: orderRemark.value,
			totalAmount: parseFloat(goodsTotal.value),
			shippingFee: shippingFee.value,
			discountAmount: selectedCoupon.value ? selectedCoupon.value.discount : 0,
			payAmount: parseFloat(finalAmount.value)
		}

		// 调用创建订单API
		const response = await api.order.createOrder(orderData)
		
		console.log('订单创建API响应:', response)
		console.log('订单创建API响应数据:', response.data)
		console.log('订单ID:', response.data?.id)
		
		// 订单创建成功后清空购物车
		try {
			await api.cart.clearCart()
			console.log('购物车已清空')
		} catch (cartError) {
			console.error('清空购物车失败:', cartError)
			// 购物车清空失败不影响订单创建成功
		}
		
		uni.showToast({
			title: '订单创建成功',
			icon: 'success'
		})

		// 跳转到支付页面
		setTimeout(() => {
			const orderId = response.data?.id
			console.log('准备跳转到支付页面，订单ID:', orderId)
			
			if (orderId) {
				navigation.navigate(`/pages/payment/payment?orderId=${orderId}`)
			} else {
				console.error('订单ID为空，无法跳转到支付页面')
				uni.showToast({
					title: '订单创建失败，请重试',
					icon: 'none'
				})
			}
		}, 1500)

	} catch (error) {
		console.error('提交订单失败:', error)
		uni.showToast({
			title: error.message || '提交订单失败',
			icon: 'none'
		})
	}
}

// 生命周期
onLoad(async (options) => {
	console.log('订单确认页面加载，参数:', options)
	
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	if (options.items) {
		// 从购物车传来的模式
		try {
			orderItems.value = JSON.parse(decodeURIComponent(options.items))
			console.log('解析订单商品成功:', orderItems.value)
			
			// 计算商品总金额
			const total = orderItems.value.reduce((sum, item) => {
				return sum + (parseFloat(item.price) * parseInt(item.quantity))
			}, 0)
			console.log('订单商品总金额:', total)
			
		} catch (error) {
			console.error('解析订单商品失败:', error)
			uni.showToast({
				title: '订单数据解析失败',
				icon: 'none'
			})
		}
	} else if (options.goodsId && options.isDirectBuy) {
		// 从商品详情直接购买的模式
		try {
			console.log('处理直接购买模式，商品ID:', options.goodsId, '数量:', options.quantity)
			
			// 获取商品详情
			const response = await api.goods.getGoodsDetail(options.goodsId)
			const goodsData = response.data
			
			if (goodsData) {
				// 构建订单项
				orderItems.value = [{
					productId: goodsData.id,
					name: goodsData.name,
					price: goodsData.price,
					quantity: parseInt(options.quantity) || 1,
					image: goodsData.image || '/static/images/default-product.jpg',
					specs: []
				}]
				
				console.log('构建订单项成功:', orderItems.value)
			} else {
				throw new Error('获取商品详情失败')
			}
		} catch (error) {
			console.error('加载商品详情失败:', error)
			uni.showToast({
				title: '加载商品详情失败',
				icon: 'none'
			})
		}
	} else {
		console.log('没有传递有效的订单商品数据')
		uni.showToast({
			title: '订单数据缺失',
			icon: 'none'
		})
	}
})

onMounted(() => {
	console.log('订单确认页面已挂载')
	
	// 加载地址列表
	loadAddressList()
	
	// 加载优惠券列表
	loadCouponList()
	
	// 监听地址选择事件
	uni.$on('addressSelected', (address) => {
		console.log('收到选中的地址:', address)
		selectedAddress.value = address
	})
	
	// 监听地址更新事件
	uni.$on('addressUpdated', () => {
		console.log('收到地址更新事件，重新加载地址列表')
		loadAddressList()
	})
})

// 页面卸载时移除事件监听
onUnmounted(() => {
	uni.$off('addressSelected')
	uni.$off('addressUpdated')
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 收货地址 */
.address-section {
	display: flex;
	align-items: center;
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
	position: relative;
}

.address-info {
	flex: 1;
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

.no-address {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.no-address-text {
	font-size: 28rpx;
	color: #999;
}

.add-address-icon {
	font-size: 32rpx;
	color: #27ae60;
}

.arrow-icon {
	font-size: 24rpx;
	color: #ccc;
	margin-left: 20rpx;
}

/* 商品列表 */
.goods-section {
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

.goods-list {
	padding: 0 30rpx 30rpx;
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

.goods-info {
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

/* 优惠券 */
.coupon-section {
	display: flex;
	align-items: center;
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.coupon-info {
	flex: 1;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.coupon-label {
	font-size: 28rpx;
	color: #333;
}

.coupon-value {
	font-size: 26rpx;
	color: #27ae60;
}

/* 订单备注 */
.remark-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.remark-label {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.remark-input {
	width: 100%;
	height: 120rpx;
	padding: 20rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	font-size: 26rpx;
	color: #333;
	background-color: #f8f9fa;
}

/* 费用明细 */
.cost-section {
	background-color: white;
	padding: 30rpx;
	margin-bottom: 20rpx;
}

.cost-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 15rpx 0;
}

.cost-item.total {
	border-top: 1rpx solid #f0f0f0;
	margin-top: 15rpx;
	padding-top: 25rpx;
}

.cost-label {
	font-size: 26rpx;
	color: #666;
}

.cost-value {
	font-size: 26rpx;
	color: #333;
}

.cost-value.discount {
	color: #27ae60;
}

.cost-item.total .cost-label {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.cost-item.total .cost-value {
	font-size: 32rpx;
	font-weight: bold;
	color: #27ae60;
}

/* 底部提交栏 */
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

.total-info {
	flex: 1;
	display: flex;
	align-items: center;
}

.total-label {
	font-size: 26rpx;
	color: #666;
}

.total-price {
	font-size: 36rpx;
	font-weight: bold;
	color: #27ae60;
	margin-left: 10rpx;
}

.submit-btn {
	background-color: #27ae60;
	color: white;
	padding: 24rpx 40rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	margin-left: 20rpx;
}

.submit-btn:disabled {
	background-color: #ccc;
	color: #999;
}
</style>
