<template>
	<view class="container">
		<!-- 产品图片轮播 -->
		<swiper class="product-swiper" :indicator-dots="true" :autoplay="false" :circular="true">
			<swiper-item v-for="(image, index) in product.images" :key="index">
				<image :src="image" class="product-image" mode="aspectFill"></image>
			</swiper-item>
		</swiper>

		<!-- 产品基本信息 -->
		<view class="product-info">
			<view class="product-header">
				<text class="product-name">{{ product.name }}</text>
				<view class="product-rating">
					<text class="rating-text">⭐ {{ product.rating }}</text>
					<text class="rating-count">({{ product.reviewCount }}条评价)</text>
				</view>
			</view>
			
			<view class="product-price-row">
				<text class="current-price">¥{{ product.price }}</text>
				<text v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice }}</text>
				<view v-if="product.discount" class="discount-tag">
					<text class="discount-text">{{ product.discount }}折</text>
				</view>
			</view>

			<view class="product-tags">
				<text v-for="tag in product.tags" :key="tag" class="tag">{{ tag }}</text>
			</view>

			<view class="product-desc">
				<text class="desc-text">{{ product.description }}</text>
			</view>
		</view>

		<!-- 规格选择 -->
		<!-- <view class="spec-section">
			<view class="section-title">选择规格</view>
			<view class="spec-list">
				<view 
					v-for="spec in product.specs" 
					:key="spec.name"
					class="spec-item"
				>
					<text class="spec-name">{{ spec.name }}</text>
					<view class="spec-options">
						<view 
							v-for="option in spec.options" 
							:key="option.value"
							:class="['spec-option', { active: selectedSpecs[spec.name] === option.value }]"
							@click="selectSpec(spec.name, option.value)"
						>
							<text class="option-text">{{ option.label }}</text>
						</view>
					</view>
				</view>
			</view>
		</view> -->

		<!-- 数量选择 -->
		<view class="quantity-section">
			<text class="quantity-label">数量</text>
			<view class="quantity-control">
				<text class="quantity-btn" @click="decreaseQuantity">-</text>
				<text class="quantity-value">{{ quantity }}</text>
				<text class="quantity-btn" @click="increaseQuantity">+</text>
			</view>
		</view>

		<!-- 产品详情 -->
		<view class="detail-section">
			<view class="section-title">产品详情</view>
			<view class="detail-content">
				<view class="detail-item">
					<text class="detail-label">主要成分</text>
					<text class="detail-value">{{ product.ingredients }}</text>
				</view>
				<view class="detail-item">
					<text class="detail-label">使用方法</text>
					<text class="detail-value">{{ product.usage }}</text>
				</view>
				<view class="detail-item">
					<text class="detail-label">注意事项</text>
					<text class="detail-value">{{ product.notes }}</text>
				</view>
				<view class="detail-item">
					<text class="detail-label">保质期</text>
					<text class="detail-value">{{ product.expiryDate }}</text>
				</view>
			</view>
		</view>

		<!-- 区块链溯源 -->
		<view class="trace-section">
			<view class="section-title">区块链溯源</view>
			<view class="trace-content">
				<view class="trace-item">
					<text class="trace-label">生产日期</text>
					<text class="trace-value">{{ product.productionDate }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">批次号</text>
					<text class="trace-value">{{ product.batchNumber }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">区块链哈希</text>
					<text class="trace-value">{{ product.blockchainHash }}</text>
				</view>
				<view class="trace-item">
					<text class="trace-label">认证状态</text>
					<view class="certification-status">
						<text class="status-text verified">✓ 已验证</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 用户评价 -->
		<view class="reviews-section">
			<view class="section-header">
				<text class="section-title">用户评价</text>
				<text class="more-reviews" @click="viewAllReviews">查看全部 ></text>
			</view>
			<view class="reviews-list">
				<view v-for="review in product.reviews" :key="review.id" class="review-item">
					<view class="review-header">
						<image :src="review.avatar" class="review-avatar"></image>
						<view class="review-info">
							<text class="review-name">{{ review.name }}</text>
							<text class="review-rating">⭐ {{ review.rating }}</text>
						</view>
						<text class="review-date">{{ review.date }}</text>
					</view>
					<text class="review-content">{{ review.content }}</text>
					<view v-if="review.images" class="review-images">
						<image 
							v-for="(img, index) in review.images" 
							:key="index"
							:src="img" 
							class="review-image"
							mode="aspectFill"
						></image>
					</view>
				</view>
			</view>
		</view>

		<!-- 底部操作栏 -->
		<view class="bottom-bar">
			<view class="action-buttons">
				<button class="action-btn secondary" @click="addToCart">
					<text class="btn-icon">🛒</text>
					<text class="btn-text">{{ isInCart ? '已在购物车' : '加入购物车' }}</text>
				</button>
				<button class="action-btn primary" @click="buyNow">
					<text class="btn-text">立即购买</text>
				</button>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '@/utils/api.js'
import { cartManager } from '@/utils/cartManager.js'

// 响应式数据
const product = reactive({
	id: 1,
	name: '护眼叶黄素软胶囊',
	price: 89.00,
	originalPrice: 129.00,
	discount: 6.9,
	rating: 4.8,
	reviewCount: 1234,
	description: '天然叶黄素提取，有效保护视网膜健康，缓解眼疲劳，适合长期使用电脑的人群。',
	tags: ['天然提取', '护眼', '叶黄素', '无添加'],
	images: [
		'/static/images/product1.jpg',
		'/static/images/product1-2.jpg',
		'/static/images/product1-3.jpg'
	],
	specs: [
		{
			name: '规格',
			options: [
				{ label: '30粒装', value: '30' },
				{ label: '60粒装', value: '60' },
				{ label: '90粒装', value: '90' }
			]
		},
		{
			name: '口味',
			options: [
				{ label: '原味', value: 'original' },
				{ label: '柠檬味', value: 'lemon' }
			]
		}
	],
	ingredients: '叶黄素、玉米黄质、维生素E、明胶、甘油',
	usage: '每日1-2粒，饭后服用，建议连续服用3个月以上效果更佳',
	notes: '本品不能代替药物，如有不适请停止使用',
	expiryDate: '24个月',
	productionDate: '2024-01-15',
	batchNumber: 'LT20240115001',
	blockchainHash: '0x1234567890abcdef...',
	reviews: [
		{
			id: 1,
			name: '张**',
			avatar: '/static/images/avatar1.jpg',
			rating: 5,
			date: '2024-01-20',
			content: '效果很好，眼睛疲劳明显缓解，会继续购买',
			images: ['/static/images/review1.jpg']
		},
		{
			id: 2,
			name: '李**',
			avatar: '/static/images/avatar2.jpg',
			rating: 4,
			date: '2024-01-18',
			content: '包装很好，质量不错，推荐给朋友了',
			images: []
		}
	]
})

const selectedSpecs = reactive({})
const quantity = ref(1)

// 方法
const selectSpec = (specName, value) => {
	selectedSpecs[specName] = value
}

const increaseQuantity = () => {
	quantity.value++
}

const decreaseQuantity = () => {
	if (quantity.value > 1) {
		quantity.value--
	}
}


const viewAllReviews = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

// 响应式数据
const productId = ref(null)

// 生命周期
onMounted(() => {
	// 如果productId已经通过onLoad获取，则加载产品详情
	if (productId.value) {
		loadProductDetail(productId.value)
		
		// 设置默认规格
		if (product.specs.length > 0) {
			product.specs.forEach(spec => {
				if (spec.options.length > 0) {
					selectedSpecs[spec.name] = spec.options[0].value
				}
			})
		}
	}
})

// 购物车相关
const cartCount = ref(0)
const isInCart = ref(false)

// 添加到购物车
const addToCart = async () => {
	try {
		console.log('添加商品到购物车，商品ID:', product.id)
		
		// 直接调用后端API添加到购物车
		await api.cart.addToCart({
			goodsId: product.id,
			quantity: 1
		})
		
		uni.showToast({
			title: '已添加到购物车',
			icon: 'success'
		})
		
		// 更新购物车状态
		updateCartStatus()
		
	} catch (error) {
		console.error('添加到购物车失败:', error)
		uni.showToast({
			title: '添加失败，请重试',
			icon: 'none'
		})
	}
}

// 更新购物车状态
const updateCartStatus = async () => {
	try {
		// 直接调用后端API获取购物车数据
		const response = await api.cart.getCartList()
		const cartItems = response.data || []
		
		// 计算购物车总数
		cartCount.value = cartItems.reduce((total, item) => total + (item.quantity || 0), 0)
		
		// 检查当前商品是否在购物车中
		isInCart.value = cartItems.some(item => item.goodsId === product.id)
		
		console.log('购物车状态更新:', { cartCount: cartCount.value, isInCart: isInCart.value })
		
	} catch (error) {
		console.error('更新购物车状态失败:', error)
		cartCount.value = 0
		isInCart.value = false
	}
}

// 立即购买
const buyNow = async () => {
	try {
		console.log('立即购买，商品ID:', product.id, '数量:', quantity.value)
		
		// 直接跳转到订单确认页面，带上商品信息参数
		uni.navigateTo({
			url: `/pages/order-confirm/order-confirm?goodsId=${product.id}&quantity=${quantity.value}&isDirectBuy=true`
		})
		
	} catch (error) {
		console.error('立即购买失败:', error)
		uni.showToast({
			title: '购买失败，请重试',
			icon: 'none'
		})
	}
}

// uniApp页面生命周期 - 获取页面参数
onLoad((options) => {
	console.log('onLoad获取到的参数:', options)
	productId.value = options.id
	
	if (!productId.value) {
		console.error('未获取到产品ID')
		uni.showToast({
			title: '产品ID缺失',
			icon: 'none'
		})
		return
	}
	
	console.log('成功获取产品ID:', productId.value)
	
	// 更新购物车状态
	updateCartStatus()
})

const loadProductDetail = async (productId) => {
	try {
		console.log('加载产品详情:', productId)
		
		// 调用后端API获取产品详情
		const response = await api.goods.getGoodsDetail(productId)
		const productData = response.data
		
		if (productData) {
			// 更新产品信息
			product.id = productData.id
			product.name = productData.name
			product.price = productData.price
			product.originalPrice = productData.originalPrice
			product.description = productData.description
			product.rating = productData.rating || 4.5
			product.sales = productData.sales || 0
			product.stock = productData.stock || 0
			
			// 处理图片
			if (productData.image) {
				product.images = [productData.image]
			} else if (productData.images) {
				product.images = Array.isArray(productData.images) ? productData.images : [productData.images]
			}
			
			// 处理规格
			if (productData.specifications) {
				try {
					product.specs = JSON.parse(productData.specifications)
				} catch (e) {
					console.error('解析规格失败:', e)
					product.specs = []
				}
			}
			
			console.log('产品详情加载成功:', product)
		} else {
			throw new Error('产品数据为空')
		}
		
	} catch (error) {
		console.error('加载产品详情失败:', error)
		uni.showToast({
			title: '加载产品详情失败',
			icon: 'none'
		})
		
		// 使用模拟数据作为备选
		loadMockProductDetail(productId)
	}
}

const loadMockProductDetail = (productId) => {
	// 模拟产品数据
	product.id = productId
	product.name = '护眼叶黄素软胶囊'
	product.price = 89.00
	product.originalPrice = 128.00
	product.description = '富含叶黄素和玉米黄质，有效保护眼睛健康，缓解眼部疲劳'
	product.rating = 4.8
	product.sales = 1234
	product.stock = 100
	product.images = [
		'/static/images/product1.jpg',
		'/static/images/product2.jpg',
		'/static/images/product3.jpg'
	]
	product.specs = [
		{
			name: '规格',
			options: [
				{ value: '30粒装', price: 89.00 },
				{ value: '60粒装', price: 158.00 },
				{ value: '90粒装', price: 228.00 }
			]
		},
		{
			name: '口味',
			options: [
				{ value: '原味', price: 0 },
				{ value: '蓝莓味', price: 5.00 }
			]
		}
	]
	
	console.log('使用模拟产品数据:', product)
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 产品轮播 */
.product-swiper {
	width: 100%;
	height: 500rpx;
}

.product-image {
	width: 100%;
	height: 100%;
	background-color: #f8f9fa;
}

/* 产品信息 */
.product-info {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.product-header {
	margin-bottom: 20rpx;
}

.product-name {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 15rpx;
}

.product-rating {
	display: flex;
	align-items: center;
	gap: 10rpx;
}

.rating-text {
	font-size: 26rpx;
	color: #ff9500;
}

.rating-count {
	font-size: 24rpx;
	color: #999;
}

.product-price-row {
	display: flex;
	align-items: center;
	gap: 20rpx;
	margin-bottom: 20rpx;
}

.current-price {
	font-size: 48rpx;
	color: #27ae60;
	font-weight: bold;
}

.original-price {
	font-size: 28rpx;
	color: #999;
	text-decoration: line-through;
}

.discount-tag {
	background-color: #e74c3c;
	color: white;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.discount-text {
	font-size: 20rpx;
}

.product-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 15rpx;
	margin-bottom: 20rpx;
}

.tag {
	background-color: #e8f5e8;
	color: #27ae60;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
}

.product-desc {
	margin-top: 20rpx;
}

.desc-text {
	font-size: 28rpx;
	color: #666;
	line-height: 1.6;
}

/* 规格选择 */
.spec-section {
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

.spec-item {
	margin-bottom: 30rpx;
}

.spec-name {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.spec-options {
	display: flex;
	gap: 20rpx;
}

.spec-option {
	padding: 20rpx 30rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	background-color: #f8f9fa;
}

.spec-option.active {
	border-color: #27ae60;
	background-color: #e8f5e8;
}

.option-text {
	font-size: 26rpx;
	color: #666;
}

.spec-option.active .option-text {
	color: #27ae60;
}

/* 数量选择 */
.quantity-section {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.quantity-label {
	font-size: 28rpx;
	color: #333;
}

.quantity-control {
	display: flex;
	align-items: center;
	gap: 30rpx;
}

.quantity-btn {
	width: 60rpx;
	height: 60rpx;
	background-color: #f8f9fa;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 32rpx;
	color: #666;
}

.quantity-value {
	font-size: 32rpx;
	color: #333;
	min-width: 60rpx;
	text-align: center;
}

/* 产品详情 */
.detail-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.detail-content {
	margin-top: 30rpx;
}

.detail-item {
	margin-bottom: 30rpx;
}

.detail-label {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	margin-bottom: 15rpx;
	display: block;
}

.detail-value {
	font-size: 26rpx;
	color: #666;
	line-height: 1.6;
}

/* 区块链溯源 */
.trace-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.trace-content {
	margin-top: 30rpx;
}

.trace-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 25rpx;
	padding-bottom: 25rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.trace-item:last-child {
	border-bottom: none;
	margin-bottom: 0;
	padding-bottom: 0;
}

.trace-label {
	font-size: 28rpx;
	color: #333;
}

.trace-value {
	font-size: 26rpx;
	color: #666;
	flex: 1;
	text-align: right;
	margin-left: 20rpx;
}

.certification-status {
	display: flex;
	align-items: center;
}

.status-text {
	font-size: 26rpx;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.status-text.verified {
	background-color: #e8f5e8;
	color: #27ae60;
}

/* 用户评价 */
.reviews-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.more-reviews {
	font-size: 24rpx;
	color: #27ae60;
}

.reviews-list {
	margin-top: 30rpx;
}

.review-item {
	margin-bottom: 30rpx;
	padding-bottom: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.review-item:last-child {
	border-bottom: none;
	margin-bottom: 0;
	padding-bottom: 0;
}

.review-header {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
}

.review-avatar {
	width: 60rpx;
	height: 60rpx;
	border-radius: 50%;
	background-color: #f8f9fa;
	margin-right: 20rpx;
}

.review-info {
	flex: 1;
}

.review-name {
	font-size: 26rpx;
	color: #333;
	margin-bottom: 8rpx;
	display: block;
}

.review-rating {
	font-size: 22rpx;
	color: #ff9500;
}

.review-date {
	font-size: 22rpx;
	color: #999;
}

.review-content {
	font-size: 26rpx;
	color: #666;
	line-height: 1.6;
	margin-bottom: 20rpx;
}

.review-images {
	display: flex;
	gap: 15rpx;
}

.review-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 10rpx;
	background-color: #f8f9fa;
}

/* 底部操作栏 */
.bottom-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: white;
	padding: 20rpx 30rpx;
	border-top: 1rpx solid #eee;
	z-index: 999;
}

.action-buttons {
	display: flex;
	gap: 20rpx;
}

.action-btn {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	gap: 10rpx;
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

.btn-icon {
	font-size: 32rpx;
}

.btn-text {
	font-size: 28rpx;
}
</style>
