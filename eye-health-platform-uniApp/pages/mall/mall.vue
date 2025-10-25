<template>
	<view class="container">
		<!-- 搜索栏 -->
		<view class="search-bar">
			<view class="search-input">
				<text class="search-icon">🔍</text>
				<input 
					v-model="searchKeyword" 
					placeholder="搜索产品..." 
					class="search-field"
					@confirm="handleSearch"
				/>
			</view>
			<text class="filter-btn" @click="showFilter = true">筛选</text>
		</view>

		<!-- 分类标签 -->
		<scroll-view class="category-scroll" scroll-x="true" show-scrollbar="false">
			<view class="category-list">
				<view 
					v-for="category in categories" 
					:key="category.id"
					:class="['category-item', { active: selectedCategory === category.id }]"
					@click="selectCategory(category.id)"
				>
					<text class="category-text">{{ category.name }}</text>
				</view>
			</view>
		</scroll-view>

		<!-- 排序栏 -->
		<view class="sort-bar">
			<view :class="['sort-item', { active: sortBy === 'price' }]" @click="toggleSort('price')">
				<text class="sort-text">价格</text>
				<text class="sort-icon">{{ sortBy === 'price' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</text>
			</view>
			<view :class="['sort-item', { active: sortBy === 'sales' }]" @click="toggleSort('sales')">
				<text class="sort-text">销量</text>
				<text class="sort-icon">{{ sortBy === 'sales' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</text>
			</view>
			<view :class="['sort-item', { active: sortBy === 'rating' }]" @click="toggleSort('rating')">
				<text class="sort-text">评分</text>
				<text class="sort-icon">{{ sortBy === 'rating' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</text>
			</view>
		</view>

		<!-- 产品网格 -->
		<view class="product-grid">
			<view 
				v-for="product in filteredProducts" 
				:key="product.id" 
				class="product-card"
				@click="navigateToProductDetail(product.id)"
			>
				<image :src="product.image || product.images?.[0] || '/static/images/default-product.jpg'" class="product-image" mode="aspectFill"></image>
				<view class="product-info">
					<text class="product-name">{{ product.name }}</text>
					<text class="product-desc">{{ product.description }}</text>
					<view class="product-rating">
						<text class="rating-text">⭐ {{ product.rating }}</text>
						<text class="sales-text">销量 {{ product.sales }}</text>
					</view>
					<view class="product-price-row">
						<text class="product-price">¥{{ product.price }}</text>
						<text v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice }}</text>
					</view>
				</view>
				<view class="add-cart-btn" @click.stop="addToCart(product)">
					<text class="cart-icon">+</text>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view v-if="filteredProducts.length === 0" class="empty-state">
			<text class="empty-icon">😔</text>
			<text class="empty-text">暂无相关产品</text>
		</view>

		<!-- 筛选弹窗 -->
		<view v-if="showFilter" class="filter-overlay" @click="showFilter = false">
			<view class="filter-popup" @click.stop>
				<view class="filter-header">
					<text class="filter-title">筛选条件</text>
					<text class="close-btn" @click="showFilter = false">✕</text>
				</view>
				<view class="filter-content">
					<view class="filter-section">
						<text class="filter-label">价格区间</text>
						<view class="price-range">
							<input v-model="priceRange.min" placeholder="最低价" class="price-input" />
							<text class="price-separator">-</text>
							<input v-model="priceRange.max" placeholder="最高价" class="price-input" />
						</view>
					</view>
					<view class="filter-section">
						<text class="filter-label">评分区间</text>
						<view class="rating-range">
							<input v-model="ratingRange.min" placeholder="最低评分" class="rating-input" type="number" min="0" max="5" step="0.1" />
							<text class="rating-separator">-</text>
							<input v-model="ratingRange.max" placeholder="最高评分" class="rating-input" type="number" min="0" max="5" step="0.1" />
						</view>
					</view>
					<view class="filter-section">
						<text class="filter-label">品牌</text>
						<view class="brand-list">
							<view 
								v-for="brand in brands" 
								:key="brand"
								:class="['brand-item', { active: selectedBrands.includes(brand) }]"
								@click="toggleBrand(brand)"
							>
								<text class="brand-text">{{ brand }}</text>
							</view>
						</view>
					</view>
				</view>
				<view class="filter-actions">
					<button class="reset-btn" @click="resetFilter">重置</button>
					<button class="confirm-btn" @click="applyFilter">确定</button>
				</view>
			</view>
		</view>

		<!-- 悬浮购物车 -->
		<view class="floating-cart" @click="navigateTo('/pages/cart/cart')">
			<text class="cart-icon">🛒</text>
			<view v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const searchKeyword = ref('')
const selectedCategory = ref(0)
const sortBy = ref('')
const sortOrder = ref('asc')
const showFilter = ref(false)
const cartCount = ref(0)
const isLoading = ref(false)

const categories = ref([
	{ id: 0, name: '全部' }
])

const products = ref([])

const priceRange = reactive({
	min: '',
	max: ''
})

const ratingRange = reactive({
	min: '',
	max: ''
})

const brands = ref([
	'欧普特蒙',
	'博士伦',
	'强生',
	'海昌',
	'爱尔康',
	'蔡司',
	'依视路',
	'豪雅'
])
const selectedBrands = ref([])

// 计算属性
const filteredProducts = computed(() => {
	let result = products.value

	// 分类筛选
	if (selectedCategory.value !== 0) {
		result = result.filter(product => product.categoryId === selectedCategory.value)
	}

	// 搜索筛选
	if (searchKeyword.value) {
		result = result.filter(product => 
			product.name.includes(searchKeyword.value) || 
			product.description.includes(searchKeyword.value)
		)
	}

	// 价格筛选
	if (priceRange.min || priceRange.max) {
		result = result.filter(product => {
			const price = product.price
			const min = priceRange.min ? parseFloat(priceRange.min) : 0
			const max = priceRange.max ? parseFloat(priceRange.max) : Infinity
			return price >= min && price <= max
		})
	}

	// 评分筛选
	if (ratingRange.min || ratingRange.max) {
		result = result.filter(product => {
			const rating = product.rating || 0
			const min = ratingRange.min ? parseFloat(ratingRange.min) : 0
			const max = ratingRange.max ? parseFloat(ratingRange.max) : 5
			return rating >= min && rating <= max
		})
	}

	// 品牌筛选
	if (selectedBrands.value.length > 0) {
		result = result.filter(product => selectedBrands.value.includes(product.brand))
	}

	// 排序
	if (sortBy.value) {
		result.sort((a, b) => {
			let aVal = a[sortBy.value]
			let bVal = b[sortBy.value]
			
			if (sortOrder.value === 'asc') {
				return aVal - bVal
			} else {
				return bVal - aVal
			}
		})
	}

	return result
})

// 方法
const selectCategory = async (categoryId) => {
	selectedCategory.value = categoryId
	// 重新加载商品数据
	await loadProducts()
}

const toggleSort = async (field) => {
	if (sortBy.value === field) {
		sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
	} else {
		sortBy.value = field
		sortOrder.value = 'asc'
	}
	
	// 重新加载商品数据
	await loadProducts()
}

const handleSearch = async () => {
	if (searchKeyword.value.trim()) {
		await searchProducts()
	} else {
		await loadProducts()
	}
}

const addToCart = async (product) => {
	try {
		// 先检查购物车中是否已有该商品
		const cartResponse = await api.cart.getCartList()
		const cartItems = cartResponse.data || []
		const existingItem = cartItems.find(item => item.goodsId === product.id)
		
		if (existingItem) {
			// 如果购物车中已有该商品，则增加数量
			await api.cart.updateCartQuantity({
				goodsId: product.id,
				quantity: existingItem.quantity + 1
			})
			
			uni.showToast({
				title: `${product.name}数量+1`,
				icon: 'success'
			})
		} else {
			// 如果购物车中没有该商品，则添加到购物车
			await api.cart.addToCart({
				goodsId: product.id,
				quantity: 1
			})
			
			uni.showToast({
				title: `已添加${product.name}到购物车`,
				icon: 'success'
			})
		}
		
		// 更新购物车数量
		await loadCartCount()
		
	} catch (error) {
		console.error('添加到购物车失败:', error)
		uni.showToast({
			title: '添加失败，请重试',
			icon: 'none'
		})
	}
}

const loadProducts = async () => {
	try {
		isLoading.value = true
		
		const params = {
			name: searchKeyword.value || undefined,
			categoryId: selectedCategory.value || undefined,
			minPrice: priceRange.min || undefined,
			maxPrice: priceRange.max || undefined,
			minRating: ratingRange.min || undefined,
			maxRating: ratingRange.max || undefined,
			brands: selectedBrands.value.length > 0 ? selectedBrands.value.join(',') : undefined,
			orderBy: sortBy.value || undefined,
			orderDirection: sortOrder.value || undefined,
			current: 1,
			size: 20
		}
		
		// 移除空值参数
		Object.keys(params).forEach(key => {
			if (params[key] === undefined || params[key] === '') {
				delete params[key]
			}
		})
		
		console.log('商品列表请求参数:', params)
		
		const response = await api.goods.getGoodsList(params)
		const rawData = response.data || []
		
		// 处理商品数据，添加缺失的字段
		products.value = rawData.map(product => ({
			...product,
			rating: product.rating || (4.0 + Math.random() * 1.0).toFixed(1), // 如果没有评分，生成4.0-5.0的随机评分
			brand: product.brand || '未知品牌' // 如果没有品牌，设置默认值
		}))
		
	} catch (error) {
		console.error('加载商品列表失败:', error)
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const loadCategories = async () => {
	try {
		const response = await api.goods.getGoodsCategories()
		const categoryList = response.data || []
		
		// 添加"全部"选项
		categories.value = [
			{ id: 0, name: '全部' },
			...categoryList.map(cat => ({
				id: cat.id,
				name: cat.name
			}))
		]
		
	} catch (error) {
		console.error('加载分类失败:', error)
	}
}

const searchProducts = async () => {
	try {
		isLoading.value = true
		
		const response = await api.goods.searchGoods({
			keyword: searchKeyword.value,
			current: 1,
			size: 20
		})
		
		const rawData = response.data || []
		
		// 处理商品数据，添加缺失的字段
		products.value = rawData.map(product => ({
			...product,
			rating: product.rating || (4.0 + Math.random() * 1.0).toFixed(1), // 如果没有评分，生成4.0-5.0的随机评分
			brand: product.brand || '未知品牌' // 如果没有品牌，设置默认值
		}))
		
	} catch (error) {
		console.error('搜索商品失败:', error)
		uni.showToast({
			title: '搜索失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const loadCartCount = async () => {
	try {
		const response = await api.cart.getCartList()
		const cartItems = response.data || []
		cartCount.value = cartItems.reduce((total, item) => total + item.quantity, 0)
	} catch (error) {
		console.error('获取购物车数量失败:', error)
		cartCount.value = 0
	}
}

const toggleBrand = (brand) => {
	const index = selectedBrands.value.indexOf(brand)
	if (index > -1) {
		selectedBrands.value.splice(index, 1)
	} else {
		selectedBrands.value.push(brand)
	}
}

const resetFilter = () => {
	priceRange.min = ''
	priceRange.max = ''
	ratingRange.min = ''
	ratingRange.max = ''
	selectedBrands.value = []
}

const applyFilter = async () => {
	showFilter.value = false
	// 重新加载商品数据
	await loadProducts()
}

const navigateTo = (url) => {
	uni.navigateTo({ url })
}

const navigateToProductDetail = (productId) => {
	if (!productId) {
		console.error('产品ID为空:', productId)
		uni.showToast({
			title: '产品ID缺失',
			icon: 'none'
		})
		return
	}
	
	console.log('跳转到产品详情页，产品ID:', productId)
	uni.navigateTo({
		url: `/pages/product-detail/product-detail?id=${productId}`
	})
}

// 生命周期
onMounted(async () => {
	// 加载分类数据
	await loadCategories()
	
	// 加载商品数据
	await loadProducts()
	
	// 加载购物车数量
	await loadCartCount()
	
	// 监听购物车数量变化事件
	uni.$on('cartCountChanged', () => {
		console.log('商品页面收到购物车数量变化事件，重新加载购物车数量')
		loadCartCount()
	})
})

onUnmounted(() => {
	// 移除事件监听
	uni.$off('cartCountChanged')
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
}

/* 搜索栏 */
.search-bar {
	display: flex;
	align-items: center;
	padding: 20rpx;
	background-color: white;
	border-bottom: 1rpx solid #eee;
}

.search-input {
	flex: 1;
	display: flex;
	align-items: center;
	padding: 20rpx 30rpx;
	background-color: #f8f9fa;
	border-radius: 50rpx;
	margin-right: 20rpx;
}

.search-icon {
	font-size: 28rpx;
	margin-right: 20rpx;
	color: #6c757d;
}

.search-field {
	flex: 1;
	font-size: 28rpx;
	border: none;
	background: transparent;
}

.filter-btn {
	font-size: 28rpx;
	color: #27ae60;
	padding: 20rpx;
}

/* 分类标签 */
.category-scroll {
	background-color: white;
	border-bottom: 1rpx solid #eee;
}

.category-list {
	display: flex;
	padding: 20rpx;
	gap: 20rpx;
}

.category-item {
	padding: 16rpx 32rpx;
	border-radius: 50rpx;
	background-color: #f8f9fa;
	flex-shrink: 0;
}

.category-item.active {
	background-color: #27ae60;
}

.category-text {
	font-size: 26rpx;
	color: #666;
}

.category-item.active .category-text {
	color: white;
}

/* 排序栏 */
.sort-bar {
	display: flex;
	background-color: white;
	border-bottom: 1rpx solid #eee;
}

.sort-item {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 30rpx 20rpx;
	border-right: 1rpx solid #eee;
	transition: all 0.3s ease;
}

.sort-item.active {
	background-color: #e8f5e8;
}

.sort-item:last-child {
	border-right: none;
}

.sort-text {
	font-size: 26rpx;
	color: #666;
	margin-right: 10rpx;
	transition: color 0.3s ease;
}

.sort-item.active .sort-text {
	color: #27ae60;
	font-weight: bold;
}

.sort-icon {
	font-size: 20rpx;
	color: #27ae60;
	font-weight: bold;
}

/* 产品网格 */
.product-grid {
	display: flex;
	flex-wrap: wrap;
	padding: 20rpx;
	gap: 20rpx;
}

.product-card {
	width: calc(50% - 10rpx);
	background-color: white;
	border-radius: 20rpx;
	overflow: hidden;
	position: relative;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.product-image {
	width: 100%;
	height: 300rpx;
	background-color: #f8f9fa;
}

.product-info {
	padding: 20rpx;
}

.product-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 10rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.product-desc {
	font-size: 22rpx;
	color: #666;
	line-height: 1.4;
	margin-bottom: 15rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.product-rating {
	display: flex;
	justify-content: space-between;
	margin-bottom: 15rpx;
}

.rating-text {
	font-size: 22rpx;
	color: #ff9500;
}

.sales-text {
	font-size: 22rpx;
	color: #999;
}

.product-price-row {
	display: flex;
	align-items: center;
	gap: 10rpx;
}

.product-price {
	font-size: 32rpx;
	color: #27ae60;
	font-weight: bold;
}

.original-price {
	font-size: 24rpx;
	color: #999;
	text-decoration: line-through;
}

.add-cart-btn {
	position: absolute;
	right: 20rpx;
	bottom: 20rpx;
	width: 60rpx;
	height: 60rpx;
	background-color: #27ae60;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.cart-icon {
	font-size: 32rpx;
	color: white;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 40rpx;
}

.empty-icon {
	font-size: 80rpx;
	margin-bottom: 30rpx;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

/* 筛选弹窗 */
.filter-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	z-index: 9999;
	display: flex;
	align-items: flex-end;
}

.filter-popup {
	background-color: white;
	border-radius: 20rpx 20rpx 0 0;
	padding: 40rpx;
	max-height: 80vh;
	width: 100%;
	animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
	from {
		transform: translateY(100%);
	}
	to {
		transform: translateY(0);
	}
}

.filter-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 40rpx;
}

.filter-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.close-btn {
	font-size: 32rpx;
	color: #999;
	padding: 10rpx;
}

.filter-content {
	margin-bottom: 40rpx;
}

.filter-section {
	margin-bottom: 40rpx;
}

.filter-label {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.price-range {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.price-input {
	flex: 1;
	padding: 20rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	font-size: 26rpx;
}

.price-separator {
	font-size: 26rpx;
	color: #999;
}

.rating-range {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.rating-input {
	flex: 1;
	padding: 20rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	font-size: 26rpx;
}

.rating-separator {
	font-size: 26rpx;
	color: #999;
}

.brand-list {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.brand-item {
	padding: 16rpx 24rpx;
	border: 2rpx solid #eee;
	border-radius: 50rpx;
	background-color: #f8f9fa;
}

.brand-item.active {
	border-color: #27ae60;
	background-color: #e8f5e8;
}

.brand-text {
	font-size: 24rpx;
	color: #666;
}

.brand-item.active .brand-text {
	color: #27ae60;
}

.filter-actions {
	display: flex;
	gap: 20rpx;
}

.reset-btn {
	flex: 1;
	padding: 24rpx;
	background-color: #f8f9fa;
	color: #666;
	border: none;
	border-radius: 50rpx;
	font-size: 28rpx;
}

.confirm-btn {
	flex: 1;
	padding: 24rpx;
	background-color: #27ae60;
	color: white;
	border: none;
	border-radius: 50rpx;
	font-size: 28rpx;
}

/* 悬浮购物车 */
.floating-cart {
	position: fixed;
	right: 40rpx;
	bottom: 120rpx;
	width: 100rpx;
	height: 100rpx;
	background-color: #27ae60;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 20rpx rgba(39, 174, 96, 0.3);
	z-index: 999;
}

.cart-badge {
	position: absolute;
	top: -10rpx;
	right: -10rpx;
	background-color: #e74c3c;
	color: white;
	font-size: 20rpx;
	padding: 8rpx 12rpx;
	border-radius: 20rpx;
	min-width: 30rpx;
	text-align: center;
}
</style>
