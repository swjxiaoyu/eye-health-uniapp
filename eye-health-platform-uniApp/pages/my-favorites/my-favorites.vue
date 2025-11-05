<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">我的收藏</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 分类标签 -->
		<view class="category-tabs">
			<scroll-view class="tabs-scroll" scroll-x="true" show-scrollbar="false">
				<view class="tabs-list">
					<view 
						class="tab-item" 
						:class="{ active: currentTab === item.value }"
						v-for="item in tabList" 
						:key="item.value"
						@click="switchTab(item.value)"
					>
						<text class="tab-text">{{ item.label }}</text>
					</view>
				</view>
			</scroll-view>
		</view>
		
		<!-- 收藏列表 -->
		<view class="favorites-content">
			<!-- 护眼产品 -->
			<view v-if="currentTab === 'products'" class="product-list">
				<view v-if="productFavorites.length > 0">
					<view 
						class="product-item" 
						v-for="product in productFavorites" 
						:key="product.id"
						@click="viewProduct(product)"
					>
						<image class="product-image" :src="product.image" mode="aspectFill"></image>
						<view class="product-info">
							<text class="product-name">{{ product.name }}</text>
							<text class="product-desc">{{ product.description }}</text>
							<view class="product-price-row">
								<text class="product-price">¥{{ product.price }}</text>
								<text class="product-original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</text>
							</view>
							<view class="product-tags">
								<text class="tag" v-for="tag in product.tags" :key="tag">{{ tag }}</text>
							</view>
						</view>
						<view class="product-actions">
							<view class="action-btn" @click.stop="removeFromFavorites(product.id, 'product')">
								<component :is="renderIcon(StarFilled, 24, '#e74c3c')" />
							</view>
						</view>
					</view>
				</view>
				<view v-else class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Star, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无收藏的护眼产品</text>
					<button class="go-shopping-btn" @click="goShopping">
						<component :is="renderIcon(ShoppingBag, 28, '#ffffff')" class="btn-icon" />
						<text class="btn-text">去逛逛</text>
					</button>
				</view>
			</view>
			
			<!-- 健康档案 -->
			<view v-if="currentTab === 'records'" class="record-list">
				<view v-if="recordFavorites.length > 0">
					<view 
						class="record-item" 
						v-for="record in recordFavorites" 
						:key="record.id"
						@click="viewRecord(record)"
					>
						<view class="record-icon-wrapper">
							<component :is="renderIcon(Document, 48, '#3498db')" />
						</view>
						<view class="record-info">
							<text class="record-name">{{ record.name }}</text>
							<text class="record-desc">{{ record.description }}</text>
							<text class="record-time">{{ formatTime(record.createdTime) }}</text>
						</view>
						<view class="record-actions">
							<view class="action-btn" @click.stop="removeFromFavorites(record.id, 'record')">
								<component :is="renderIcon(StarFilled, 24, '#e74c3c')" />
							</view>
						</view>
					</view>
				</view>
				<view v-else class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Document, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无收藏的健康档案</text>
					<button class="go-shopping-btn" @click="goToHealthRecord">
						<component :is="renderIcon(Plus, 28, '#ffffff')" class="btn-icon" />
						<text class="btn-text">去创建</text>
					</button>
				</view>
			</view>
			
			<!-- 健康知识 -->
			<view v-if="currentTab === 'articles'" class="article-list">
				<view v-if="articleFavorites.length > 0">
					<view 
						class="article-item" 
						v-for="article in articleFavorites" 
						:key="article.id"
						@click="viewArticle(article)"
					>
						<image class="article-image" :src="article.image" mode="aspectFill"></image>
						<view class="article-info">
							<text class="article-title">{{ article.title }}</text>
							<text class="article-summary">{{ article.summary }}</text>
							<view class="article-meta">
								<text class="article-author">{{ article.author }}</text>
								<text class="article-time">{{ formatTime(article.publishTime) }}</text>
								<text class="article-views">{{ article.views }}阅读</text>
							</view>
						</view>
						<view class="article-actions">
							<view class="action-btn" @click.stop="removeFromFavorites(article.id, 'article')">
								<component :is="renderIcon(StarFilled, 24, '#e74c3c')" />
							</view>
						</view>
					</view>
				</view>
				<view v-else class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Document, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无收藏的健康知识</text>
					<button class="go-shopping-btn" @click="goToKnowledge">
						<component :is="renderIcon(Reading, 28, '#ffffff')" class="btn-icon" />
						<text class="btn-text">去学习</text>
					</button>
				</view>
			</view>
			
			<!-- 服务项目 -->
			<view v-if="currentTab === 'services'" class="service-list">
				<view v-if="serviceFavorites.length > 0">
					<view 
						class="service-item" 
						v-for="service in serviceFavorites" 
						:key="service.id"
						@click="viewService(service)"
					>
						<view class="service-icon-wrapper">
							<component :is="renderIcon(Service, 48, '#3498db')" />
						</view>
						<view class="service-info">
							<text class="service-name">{{ service.name }}</text>
							<text class="service-desc">{{ service.description }}</text>
							<view class="service-meta">
								<text class="service-price">¥{{ service.price }}</text>
								<text class="service-duration">{{ service.duration }}</text>
							</view>
						</view>
						<view class="service-actions">
							<view class="action-btn" @click.stop="removeFromFavorites(service.id, 'service')">
								<component :is="renderIcon(StarFilled, 24, '#e74c3c')" />
							</view>
						</view>
					</view>
				</view>
				<view v-else class="empty-state">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Service, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无收藏的服务项目</text>
					<button class="go-shopping-btn" @click="goToServices">
						<component :is="renderIcon(Calendar, 28, '#ffffff')" class="btn-icon" />
						<text class="btn-text">去预约</text>
					</button>
				</view>
			</view>
		</view>
		
		<!-- 加载状态 -->
		<view class="loading-state" v-if="loading">
			<text class="loading-text">加载中...</text>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import api from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'
// ElementPlus 图标
import { ArrowLeft, StarFilled, ShoppingBag, Plus, Reading, Calendar, Document, Service } from '@element-plus/icons-vue'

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
const currentTab = ref('products')
const loading = ref(false)

// 分类标签
const tabList = ref([
	{ label: '护眼产品', value: 'products' },
	{ label: '健康档案', value: 'records' },
	{ label: '健康知识', value: 'articles' },
	{ label: '服务项目', value: 'services' }
])

// 收藏数据
const productFavorites = ref([])
const recordFavorites = ref([])
const articleFavorites = ref([])
const serviceFavorites = ref([])

// 方法
const switchTab = (tabValue) => {
	currentTab.value = tabValue
	loadFavorites()
}

const loadFavorites = async () => {
	try {
		loading.value = true
		console.log('加载收藏数据，分类:', currentTab.value)
		
		switch (currentTab.value) {
			case 'products':
				await loadProductFavorites()
				break
			case 'records':
				await loadRecordFavorites()
				break
			case 'articles':
				await loadArticleFavorites()
				break
			case 'services':
				await loadServiceFavorites()
				break
		}
		
	} catch (error) {
		console.error('加载收藏数据失败:', error)
		uni.showToast({
			title: '加载失败',
			icon: 'none'
		})
	} finally {
		loading.value = false
	}
}

const loadProductFavorites = async () => {
	try {
		const response = await api.goods.getUserFavorites()
		console.log('商品收藏API响应:', response)
		
		if (response && response.data) {
			// 处理API返回的数据（GoodsVO格式）
			productFavorites.value = response.data.map(item => ({
				id: item.id,
				name: item.name,
				description: item.description || '',
				price: item.price || 0,
				originalPrice: item.originalPrice || null,
				image: (item.images && item.images.length > 0) ? item.images[0] : (item.image || '/static/images/default-product.png'),
				tags: []
			}))
		} else {
			productFavorites.value = []
		}
		
		console.log('商品收藏数据:', productFavorites.value)
		
	} catch (error) {
		console.error('加载商品收藏失败:', error)
		productFavorites.value = []
	}
}

const loadRecordFavorites = async () => {
	try {
		// TODO: 实现健康档案收藏API
		console.log('健康档案收藏功能待开发')
		recordFavorites.value = []
		
	} catch (error) {
		console.error('加载健康档案收藏失败:', error)
		recordFavorites.value = []
	}
}

const loadArticleFavorites = async () => {
	try {
		// TODO: 实现健康知识收藏API
		console.log('健康知识收藏功能待开发')
		articleFavorites.value = []
		
	} catch (error) {
		console.error('加载健康知识收藏失败:', error)
		articleFavorites.value = []
	}
}

const loadServiceFavorites = async () => {
	try {
		// TODO: 实现服务项目收藏API
		console.log('服务项目收藏功能待开发')
		serviceFavorites.value = []
		
	} catch (error) {
		console.error('加载服务项目收藏失败:', error)
		serviceFavorites.value = []
	}
}

const removeFromFavorites = async (itemId, type) => {
	try {
		uni.showModal({
			title: '确认取消收藏',
			content: '确定要取消收藏这个项目吗？',
			success: async (res) => {
				if (res.confirm) {
					// 调用API取消收藏
					await api.goods.removeFromFavorites(itemId)
					
					// 从对应列表中移除
					switch (type) {
						case 'product':
							productFavorites.value = productFavorites.value.filter(item => item.id !== itemId)
							break
						case 'record':
							recordFavorites.value = recordFavorites.value.filter(item => item.id !== itemId)
							break
						case 'article':
							articleFavorites.value = articleFavorites.value.filter(item => item.id !== itemId)
							break
						case 'service':
							serviceFavorites.value = serviceFavorites.value.filter(item => item.id !== itemId)
							break
					}
					
					uni.showToast({
						title: '已取消收藏',
						icon: 'success'
					})
				}
			}
		})
	} catch (error) {
		console.error('取消收藏失败:', error)
		uni.showToast({
			title: '取消收藏失败',
			icon: 'none'
		})
	}
}

const viewProduct = (product) => {
	console.log('查看商品详情:', product)
	navigation.navigateTo(`/pages/product-detail/product-detail?id=${product.id}`)
}

const viewRecord = (record) => {
	console.log('查看健康档案:', record)
	navigation.navigateTo(`/pages/health-record-detail/health-record-detail?id=${record.id}`)
}

const viewArticle = (article) => {
	console.log('查看健康知识:', article)
	// 跳转到文章详情页面
	uni.showToast({
		title: '文章详情功能开发中',
		icon: 'none'
	})
}

const viewService = (service) => {
	console.log('查看服务详情:', service)
	// 跳转到服务详情页面
	uni.showToast({
		title: '服务详情功能开发中',
		icon: 'none'
	})
}

const goShopping = () => {
	navigation.switchTab('/pages/mall/mall')
}

const goToHealthRecord = () => {
	navigation.navigateTo('/pages/health-record/health-record')
}

const goToKnowledge = () => {
	uni.showToast({
		title: '健康知识功能开发中',
		icon: 'none'
	})
}

const goToServices = () => {
	uni.showToast({
		title: '服务预约功能开发中',
		icon: 'none'
	})
}

const formatTime = (timeStr) => {
	if (!timeStr) return ''
	const date = new Date(timeStr)
	const year = date.getFullYear()
	const month = String(date.getMonth() + 1).padStart(2, '0')
	const day = String(date.getDate()).padStart(2, '0')
	return `${year}-${month}-${day}`
}

// 生命周期
onMounted(() => {
	console.log('我的收藏页面加载完成')
	
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	loadFavorites()
})
</script>

<style scoped>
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

.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

.category-tabs {
	background-color: white;
	border-bottom: 1rpx solid #eee;
}

.tabs-scroll {
	white-space: nowrap;
}

.tabs-list {
	display: flex;
	padding: 0 20rpx;
}

.tab-item {
	padding: 24rpx 32rpx;
	margin-right: 20rpx;
	position: relative;
}

.tab-item.active {
	background-color: #f8f8f8;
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

.tab-text {
	font-size: 28rpx;
	color: #666;
}

.tab-item.active .tab-text {
	color: #3498db;
	font-weight: 600;
}

.favorites-content {
	padding: 20rpx;
}

.product-list, .record-list, .article-list, .service-list {
	background-color: white;
	border-radius: 16rpx;
	overflow: hidden;
}

.product-item, .record-item, .article-item, .service-item {
	display: flex;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	align-items: center;
}

.product-item:last-child, .record-item:last-child, .article-item:last-child, .service-item:last-child {
	border-bottom: none;
}

.product-image, .article-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 12rpx;
	margin-right: 20rpx;
}

.record-icon-wrapper, .service-icon-wrapper {
	width: 120rpx;
	height: 120rpx;
	border-radius: 12rpx;
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(52, 152, 219, 0.05) 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.product-info, .record-info, .article-info, .service-info {
	flex: 1;
}

.product-name, .record-name, .article-title, .service-name {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	display: block;
	margin-bottom: 8rpx;
}

.product-desc, .record-desc, .article-summary, .service-desc {
	font-size: 24rpx;
	color: #666;
	display: block;
	margin-bottom: 8rpx;
	line-height: 1.4;
}

.product-price-row {
	display: flex;
	align-items: center;
	margin-bottom: 8rpx;
}

.product-price {
	font-size: 28rpx;
	color: #FF5722;
	font-weight: bold;
	margin-right: 10rpx;
}

.product-original-price {
	font-size: 24rpx;
	color: #999;
	text-decoration: line-through;
}

.product-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 8rpx;
}

.tag {
	font-size: 20rpx;
	color: #3498db;
	background-color: #EBF5FB;
	padding: 4rpx 8rpx;
	border-radius: 8rpx;
}

.record-time, .article-meta, .service-meta {
	font-size: 22rpx;
	color: #999;
}

.article-meta {
	display: flex;
	gap: 20rpx;
}

.service-meta {
	display: flex;
	gap: 20rpx;
}

.service-price {
	font-size: 26rpx;
	color: #FF5722;
	font-weight: bold;
}

.service-duration {
	font-size: 24rpx;
	color: #666;
}

.product-actions, .record-actions, .article-actions, .service-actions {
	margin-left: 20rpx;
}

.action-btn {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 30rpx;
	background-color: rgba(231, 76, 60, 0.1);
	transition: all 0.3s ease;
}

.action-btn:active {
	background-color: rgba(231, 76, 60, 0.2);
	transform: scale(0.95);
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
	color: #333;
	margin-bottom: 40rpx;
	font-weight: 600;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 40rpx;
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
	transform: translateY(1rpx);
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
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
