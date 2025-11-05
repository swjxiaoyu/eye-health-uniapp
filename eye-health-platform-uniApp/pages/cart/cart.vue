<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="header-left" @click="goBack">
					<component :is="renderIcon(ArrowLeft, 36)" class="back-icon" />
				</view>
				<view class="header-text">
					<text class="title">购物车</text>
				</view>
				<view class="header-right"></view>
			</view>
		</view>
		
		<!-- 购物车列表 -->
		<view v-if="cartItems.length > 0" class="cart-content">
			<!-- 全选栏 -->
			<view class="select-all-bar">
				<view class="select-all" @click="toggleSelectAll">
					<view :class="['checkbox-wrapper', { checked: isAllSelected }]">
						<component 
							v-if="isAllSelected" 
							:is="renderIcon(Check, 24)" 
							class="checkbox-icon checked"
						/>
					</view>
					<text class="select-text">全选</text>
				</view>
				<text class="delete-btn" @click="deleteSelected" v-if="selectedItems.length > 0">
					删除({{ selectedItems.length }})
				</text>
			</view>

			<!-- 购物车商品列表 -->
			<view class="cart-list">
				<view v-for="item in cartItems" :key="item.id" class="cart-item">
					<view class="item-select" @click="toggleSelect(item.id)">
						<view :class="['checkbox-wrapper', { checked: item.selected }]">
							<component 
								v-if="item.selected" 
								:is="renderIcon(Check, 24)" 
								class="checkbox-icon checked"
							/>
						</view>
					</view>
					
					<image :src="item.image || '/static/images/default-product.jpg'" class="item-image" mode="aspectFill"></image>
					
					<view class="item-info">
						<text class="item-name">{{ item.name }}</text>
						<text class="item-spec">{{ formatSpecs(item.specs) }}</text>
						<view class="item-price-row">
							<text class="item-price">¥{{ item.price }}</text>
							<view class="quantity-control">
								<view class="quantity-btn" @click="decreaseQuantity(item.id)">
									<component :is="renderIcon(Minus, 24)" class="quantity-icon" />
								</view>
								<text class="quantity-value">{{ item.quantity }}</text>
								<view class="quantity-btn" @click="increaseQuantity(item.id)">
									<component :is="renderIcon(Plus, 24)" class="quantity-icon" />
								</view>
							</view>
						</view>
					</view>
					
					<view class="item-delete" @click="deleteItem(item.id)">
						<component :is="renderIcon(Delete, 32)" class="delete-icon" />
					</view>
				</view>
			</view>

			<!-- 推荐商品 -->
			<view class="recommended-section">
				<text class="section-title">为你推荐</text>
				<scroll-view class="recommended-scroll" scroll-x="true" show-scrollbar="false">
					<view class="recommended-list">
						<view 
							v-for="product in recommendedProducts" 
							:key="product.id" 
							class="recommended-item"
							@click="navigateToProductDetail(product.id)"
						>
							<image :src="product.image || '/static/images/default-product.jpg'" class="recommended-image" mode="aspectFill"></image>
							<view class="recommended-info">
								<text class="recommended-name">{{ product.name }}</text>
								<text class="recommended-price">¥{{ product.price }}</text>
							</view>
						</view>
					</view>
				</scroll-view>
			</view>
		</view>

		<!-- 空购物车 -->
		<view v-else class="empty-cart">
			<view class="empty-icon-wrapper">
				<component :is="renderIcon(ShoppingCart, 120)" class="empty-icon" />
			</view>
			<text class="empty-text">购物车空空如也</text>
			<text class="empty-desc">快去挑选心仪的商品吧</text>
			<button class="go-shopping-btn" @click="goShopping">去购物</button>
		</view>

		<!-- 底部结算栏 -->
		<view v-if="cartItems.length > 0" class="bottom-bar">
			<view class="total-info">
				<text class="total-text">
					合计：<text class="total-price">¥{{ totalPrice }}</text>
				</text>
				<text class="total-desc">已选{{ selectedItems.length }}件商品</text>
			</view>
			<button 
				class="checkout-btn" 
				:class="{ disabled: selectedItems.length === 0 }"
				@click="checkout"
			>
				结算({{ selectedItems.length }})
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
import { cartManager } from '@/utils/cartManager.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'
// ElementPlus 图标
import { Delete, ShoppingCart, Check, CircleCheck, Minus, Plus, ArrowLeft } from '@element-plus/icons-vue'

// 图标渲染函数
const renderIcon = (IconComponent, size = 28) => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: size + 'rpx', 
			height: size + 'rpx',
			color: 'inherit'
		} 
	})
}

// 响应式数据
const cartItems = ref([])
const recommendedProducts = ref([])
const isLoading = ref(false)

// 计算属性
const selectedItems = computed(() => {
	return cartItems.value.filter(item => item.selected)
})

const isAllSelected = computed(() => {
	return cartItems.value.length > 0 && cartItems.value.every(item => item.selected)
})

const totalPrice = computed(() => {
	const total = selectedItems.value.reduce((total, item) => {
		console.log('计算合计，商品:', item.name, '价格:', item.price, '数量:', item.quantity)
		const price = parseFloat(item.price) || 0
		const quantity = parseInt(item.quantity) || 0
		const itemTotal = price * quantity
		console.log('商品小计:', itemTotal)
		return total + itemTotal
	}, 0)
	console.log('总合计:', total)
	return total.toFixed(2)
})

// 方法
const toggleSelectAll = () => {
	const newSelectState = !isAllSelected.value
	cartItems.value.forEach(item => {
		item.selected = newSelectState
	})
}

const toggleSelect = (itemId) => {
	const item = cartItems.value.find(item => item.id === itemId)
	if (item) {
		item.selected = !item.selected
	}
}

const increaseQuantity = async (itemId) => {
	const item = cartItems.value.find(item => item.id === itemId)
	if (item) {
		try {
			console.log('增加数量，商品ID:', item.productId, '当前数量:', item.quantity)
			
			// 直接调用后端API更新数量
			await api.cart.updateCartQuantity({
				goodsId: item.productId,
				quantity: item.quantity + 1
			})
			
			// 更新本地显示
			item.quantity++
			
			uni.showToast({
				title: '数量已更新',
				icon: 'success'
			})
			
		} catch (error) {
			console.error('更新数量失败:', error)
			uni.showToast({
				title: '更新失败，请重试',
				icon: 'none'
			})
		}
	}
}

const decreaseQuantity = async (itemId) => {
	const item = cartItems.value.find(item => item.id === itemId)
	if (item && item.quantity > 1) {
		try {
			console.log('减少数量，商品ID:', item.productId, '当前数量:', item.quantity)
			
			// 直接调用后端API更新数量
			await api.cart.updateCartQuantity({
				goodsId: item.productId,
				quantity: item.quantity - 1
			})
			
			// 更新本地显示
			item.quantity--
			
			uni.showToast({
				title: '数量已更新',
				icon: 'success'
			})
			
		} catch (error) {
			console.error('更新数量失败:', error)
			uni.showToast({
				title: '更新失败，请重试',
				icon: 'none'
			})
		}
	}
}

const deleteItem = async (itemId) => {
	const item = cartItems.value.find(item => item.id === itemId)
	if (!item) return
	
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这个商品吗？',
		success: async (res) => {
			if (res.confirm) {
				try {
					console.log('删除商品，商品ID:', item.productId)
					
					// 直接调用后端API删除商品
					await api.cart.removeFromCart(item.productId)
					
					// 从本地列表中移除
					const index = cartItems.value.findIndex(item => item.id === itemId)
					if (index > -1) {
						cartItems.value.splice(index, 1)
					}
					
					uni.showToast({
						title: '已删除',
						icon: 'success'
					})
					
					// 刷新购物车数量
					refreshCartCount()
					
				} catch (error) {
					console.error('删除失败:', error)
					uni.showToast({
						title: '删除失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

const deleteSelected = async () => {
	if (selectedItems.value.length === 0) return
	
	uni.showModal({
		title: '确认删除',
		content: `确定要删除选中的${selectedItems.value.length}个商品吗？`,
		success: async (res) => {
			if (res.confirm) {
				try {
					// 批量删除选中的商品
					for (const item of selectedItems.value) {
						await api.cart.removeFromCart(item.id)
					}
					
					cartItems.value = cartItems.value.filter(item => !item.selected)
					uni.showToast({
						title: '已删除',
						icon: 'success'
					})
					
					// 刷新购物车数量
					refreshCartCount()
				} catch (error) {
					console.error('批量删除失败:', error)
					uni.showToast({
						title: '删除失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

const loadCartData = async () => {
	try {
		isLoading.value = true
		console.log('开始从服务器加载购物车数据...')
		
		// 直接调用后端API获取购物车数据
		const response = await api.cart.getCartList()
		console.log('购物车API响应:', response)
		
		const cartList = response.data || []
		console.log('服务器返回的购物车数据:', cartList)
		
		// 获取每个商品的详细信息
		const cartItemsWithDetails = []
		for (const item of cartList) {
			try {
				// 调用商品详情API获取完整信息
				const goodsResponse = await api.goods.getGoodsDetail(item.goodsId)
				const goodsInfo = goodsResponse.data
				
				console.log(`商品${item.goodsId}的详细信息:`, goodsInfo)
				console.log(`商品${item.goodsId}的价格字段:`, {
					price: goodsInfo?.price,
					goodsPrice: goodsInfo?.goodsPrice,
					amount: goodsInfo?.amount,
					cost: goodsInfo?.cost
				})
				
				// 合并购物车数据和商品信息
				const mappedItem = {
					id: item.goodsId || item.id,
					productId: item.goodsId || item.productId,
					name: goodsInfo?.name || goodsInfo?.goodsName || '商品名称',
					price: goodsInfo?.price || goodsInfo?.goodsPrice || goodsInfo?.amount || goodsInfo?.cost || 0,
					image: goodsInfo?.image || goodsInfo?.goodsImage || goodsInfo?.img || '/static/images/default-product.jpg',
					quantity: item.quantity || 1,
					selected: false,
					specs: goodsInfo?.specs || {}
				}
				
				console.log(`商品${item.goodsId}映射后的数据:`, mappedItem)
				cartItemsWithDetails.push(mappedItem)
			} catch (goodsError) {
				console.error(`获取商品${item.goodsId}详情失败:`, goodsError)
				// 如果获取商品详情失败，使用默认信息
				cartItemsWithDetails.push({
					id: item.goodsId || item.id,
					productId: item.goodsId || item.productId,
					name: '商品名称',
					price: 0,
					image: '/static/images/default-product.jpg',
					quantity: item.quantity || 1,
					selected: false,
					specs: {}
				})
			}
		}
		
		cartItems.value = cartItemsWithDetails
		console.log('最终购物车数据:', cartItems.value)
		
	} catch (error) {
		console.error('加载购物车数据失败:', error)
		cartItems.value = []
		
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

// 刷新购物车数量（通知其他页面更新）
const refreshCartCount = () => {
	// 发送全局事件通知其他页面更新购物车数量
	uni.$emit('cartCountChanged')
	console.log('发送购物车数量变化事件')
}

const loadRecommendedProducts = async () => {
	try {
		const response = await api.goods.getRecommendGoods(3)
		const goodsList = response.data || []
		
		recommendedProducts.value = goodsList.map(goods => ({
			id: goods.id,
			name: goods.name,
			price: goods.price,
			image: goods.image || goods.images?.[0] || '/static/images/default-product.jpg'
		}))
		
	} catch (error) {
		console.error('加载推荐商品失败:', error)
	}
}

const checkout = () => {
	console.log('开始结算，选中的商品:', selectedItems.value)
	console.log('购物车商品总数:', cartItems.value.length)
	
	if (selectedItems.value.length === 0) {
		uni.showToast({
			title: '请选择商品',
			icon: 'none'
		})
		return
	}
	
	const checkoutItems = selectedItems.value.map(item => {
		const checkoutItem = {
			productId: item.productId || item.id,
			name: item.name || '商品名称',
			price: parseFloat(item.price) || 0,
			image: item.image || '/static/images/default-product.jpg',
			quantity: parseInt(item.quantity) || 1,
			specs: item.specs || {}
		}
		console.log('单个结算商品:', checkoutItem)
		return checkoutItem
	})
	
	console.log('结算商品数据:', checkoutItems)
	console.log('跳转URL:', `/pages/order-confirm/order-confirm?items=${encodeURIComponent(JSON.stringify(checkoutItems))}`)
	
	uni.navigateTo({
		url: `/pages/order-confirm/order-confirm?items=${encodeURIComponent(JSON.stringify(checkoutItems))}`
	})
}

const goBack = () => {
	uni.navigateBack()
}

const goShopping = () => {
	uni.switchTab({
		url: '/pages/mall/mall'
	})
}

const navigateToProductDetail = (productId) => {
	uni.navigateTo({
		url: `/pages/product-detail/product-detail?id=${productId}`
	})
}

const formatSpecs = (specs) => {
	return Object.entries(specs).map(([key, value]) => `${key}:${value}`).join(' ')
}

// 生命周期
onMounted(async () => {
	console.log('购物车页面已挂载')
	
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	// 加载购物车数据
	await loadCartData()
	
	// 加载推荐商品
	await loadRecommendedProducts()
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 自定义头部 */
.header {
	background: white;
	padding: 40rpx 40rpx 30rpx;
	color: #333;
	border-bottom: 1rpx solid #f0f0f0;
}

.header-content {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.header-left {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.back-icon {
	color: #333;
	transition: color 0.3s ease;
}

.header-left:active .back-icon {
	color: #27ae60;
}

.header-text {
	flex: 1;
	text-align: center;
}

.title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
	display: block;
}

.header-right {
	width: 60rpx;
}

/* 购物车内容 */
.cart-content {
	padding-bottom: 20rpx;
}

/* 全选栏 */
.select-all-bar {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.select-all {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.checkbox-wrapper {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 40rpx;
	height: 40rpx;
	border: 2rpx solid #e5e5e5;
	border-radius: 50%;
	background-color: transparent;
	transition: all 0.3s ease;
}

.checkbox-wrapper.checked {
	border-color: #27ae60;
	background-color: #27ae60;
}

.checkbox-icon {
	color: #999;
	transition: color 0.3s ease;
}

.checkbox-icon.checked {
	color: white;
}

.select-text {
	font-size: 28rpx;
	color: #333;
}

.delete-btn {
	font-size: 26rpx;
	color: #666;
	padding: 10rpx 20rpx;
	font-weight: 500;
}

/* 购物车列表 */
.cart-list {
	background-color: white;
	margin-bottom: 20rpx;
}

.cart-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.cart-item:last-child {
	border-bottom: none;
}

.item-select {
	margin-right: 20rpx;
}

.item-image {
	width: 160rpx;
	height: 160rpx;
	border-radius: 20rpx;
	background-color: #f8f9fa;
	margin-right: 20rpx;
}

.item-info {
	flex: 1;
}

.item-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.item-spec {
	font-size: 24rpx;
	color: #999;
	margin-bottom: 20rpx;
	display: block;
}

.item-price-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.item-price {
	font-size: 32rpx;
	color: #e74c3c;
	font-weight: bold;
}

.quantity-control {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.quantity-btn {
	width: 50rpx;
	height: 50rpx;
	background-color: #f8f9fa;
	border: 2rpx solid #e9ecef;
	border-radius: 8rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.3s ease;
}

.quantity-btn:active {
	background-color: #e9ecef;
}

.quantity-icon {
	color: #666;
	transition: color 0.3s ease;
}

.quantity-btn:active .quantity-icon {
	color: #333;
}

.quantity-value {
	font-size: 28rpx;
	color: #333;
	min-width: 60rpx;
	text-align: center;
}

.item-delete {
	margin-left: 20rpx;
	padding: 10rpx;
}

.delete-icon {
	color: #999;
	transition: color 0.3s ease;
}

.item-delete:active .delete-icon {
	color: #e74c3c;
}

/* 推荐商品 */
.recommended-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.section-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 30rpx;
}

.recommended-scroll {
	white-space: nowrap;
}

.recommended-list {
	display: flex;
	gap: 20rpx;
}

.recommended-item {
	width: 200rpx;
	background-color: #f8f9fa;
	border-radius: 20rpx;
	overflow: hidden;
	flex-shrink: 0;
}

.recommended-image {
	width: 100%;
	height: 150rpx;
	background-color: #e9ecef;
}

.recommended-info {
	padding: 20rpx;
}

.recommended-name {
	font-size: 24rpx;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.recommended-price {
	font-size: 26rpx;
	color: #e74c3c;
	font-weight: bold;
}

/* 空购物车 */
.empty-cart {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 200rpx 40rpx;
}

.empty-icon-wrapper {
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 40rpx;
}

.empty-icon {
	color: #ccc;
	opacity: 0.5;
}

.empty-text {
	font-size: 32rpx;
	color: #333;
	margin-bottom: 20rpx;
}

.empty-desc {
	font-size: 26rpx;
	color: #999;
	margin-bottom: 60rpx;
}

.go-shopping-btn {
	background-color: #333;
	color: white;
	padding: 24rpx 60rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	transition: background-color 0.3s ease;
}

.go-shopping-btn:active {
	background-color: #555;
}

/* 底部结算栏 */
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
}

.total-text {
	font-size: 28rpx;
	color: #333;
}

.total-price {
	font-size: 36rpx;
	color: #e74c3c;
	font-weight: bold;
}

.total-desc {
	font-size: 22rpx;
	color: #999;
	margin-top: 8rpx;
	display: block;
}

.checkout-btn {
	background-color: #333;
	color: white;
	padding: 24rpx 40rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	margin-left: 20rpx;
	transition: background-color 0.3s ease;
}

.checkout-btn:active:not(.disabled) {
	background-color: #555;
}

.checkout-btn.disabled {
	background-color: #ccc;
	color: #999;
}
</style>
