<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">我的评价</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 评价列表 -->
		<view class="reviews-list" v-if="reviews.length > 0">
			<view 
				v-for="review in reviews" 
				:key="review.id" 
				class="review-item"
			>
				<!-- 商品信息 -->
				<view class="goods-info" @click="viewGoodsDetail(review.goodsId)">
					<image 
						:src="review.goodsImage || '/static/images/default-product.jpg'" 
						class="goods-image" 
						mode="aspectFill"
						@error="handleImageError"
					></image>
					<view class="goods-details">
						<text class="goods-name">{{ review.goodsName || '商品' }}</text>
						<text class="review-time">{{ formatTime(review.createdTime) }}</text>
					</view>
				</view>
				
				<!-- 评分 -->
				<view class="rating-section">
					<text class="rating-label">评分：</text>
					<view class="stars">
						<text 
							v-for="(star, index) in 5" 
							:key="index"
							class="star"
							:class="{ active: review.rating >= star }"
						>
							⭐
						</text>
					</view>
					<text class="rating-score">{{ review.rating }}分</text>
				</view>
				
				<!-- 评价标签 -->
				<view class="tags-section" v-if="review.tags && review.tags.length > 0">
					<text 
						v-for="tag in review.tags" 
						:key="tag"
						class="tag"
					>
						{{ tag }}
					</text>
				</view>
				
				<!-- 评价内容 -->
				<view class="comment-section" v-if="review.comment">
					<text class="comment-text">{{ review.comment }}</text>
				</view>
				
				<!-- 评价图片 -->
				<view class="images-section" v-if="review.images && review.images.length > 0">
					<scroll-view class="images-scroll" scroll-x="true">
						<view 
							v-for="(image, index) in review.images" 
							:key="index"
							class="image-item"
						>
							<image :src="image" class="review-image" mode="aspectFill" @click="previewImage(image, review.images)"></image>
						</view>
					</scroll-view>
				</view>
				
				<!-- 底部操作 -->
				<view class="review-actions">
					<button class="action-btn primary" @click="viewGoodsDetail(review.goodsId)">
						<component :is="renderIcon(ShoppingBag, 20, '#ffffff')" class="btn-icon" />
						<text class="btn-text">查看商品</text>
					</button>
					<button class="action-btn secondary" @click="deleteReview(review.id)">
						<component :is="renderIcon(Delete, 20, '#e74c3c')" class="btn-icon" />
						<text class="btn-text">删除评价</text>
					</button>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view class="empty-state" v-else>
			<view class="empty-icon-wrapper">
				<component :is="renderIcon(Star, 120, '#ccc')" />
			</view>
			<text class="empty-text">还没有评价</text>
			<text class="empty-tip">快去购买商品并留下评价吧</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'
import { navigation } from '@/utils/navigation.js'
// ElementPlus 图标
import { ArrowLeft, ShoppingBag, Delete, Star } from '@element-plus/icons-vue'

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
const reviews = ref([])
const loading = ref(false)

// 方法
const formatTime = (timeStr) => {
	if (!timeStr) return ''
	const date = new Date(timeStr)
	const year = date.getFullYear()
	const month = String(date.getMonth() + 1).padStart(2, '0')
	const day = String(date.getDate()).padStart(2, '0')
	const hour = String(date.getHours()).padStart(2, '0')
	const minute = String(date.getMinutes()).padStart(2, '0')
	return `${year}-${month}-${day} ${hour}:${minute}`
}

const loadReviews = async () => {
	try {
		loading.value = true
		const response = await api.goods.getMyReviews()
		reviews.value = response.data || []
		console.log('评价列表加载成功:', reviews.value)
		
		// 调试：打印每条评价的商品图片信息
		reviews.value.forEach((review, index) => {
			console.log(`评价 ${index + 1} - 商品图片:`, review.goodsImage, '商品ID:', review.goodsId)
		})
	} catch (error) {
		console.error('加载评价列表失败:', error)
		uni.showToast({
			title: '加载评价列表失败',
			icon: 'none'
		})
	} finally {
		loading.value = false
	}
}

const handleImageError = (e) => {
	console.error('图片加载失败:', e)
	// 图片加载失败时的处理，可以设置默认图片或隐藏
	if (e.target) {
		e.target.src = '/static/images/default-product.jpg'
	}
}

const viewGoodsDetail = (goodsId) => {
	uni.navigateTo({
		url: `/pages/product-detail/product-detail?id=${goodsId}`
	})
}

const deleteReview = (reviewId) => {
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这条评价吗？',
		success: async (res) => {
			if (res.confirm) {
				try {
					await api.goods.deleteReview(reviewId)
					uni.showToast({
						title: '删除成功',
						icon: 'success'
					})
					// 重新加载列表
					loadReviews()
				} catch (error) {
					console.error('删除评价失败:', error)
					uni.showToast({
						title: '删除评价失败',
						icon: 'none'
					})
				}
			}
		}
	})
}

const previewImage = (currentImage, images) => {
	uni.previewImage({
		urls: images,
		current: currentImage
	})
}

// 生命周期
onLoad(() => {
	console.log('我的评价页面加载')
})

onMounted(() => {
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	// 加载评价列表
	loadReviews()
})
</script>

<style scoped>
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

.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-top: 0;
	padding: 20rpx;
	padding-bottom: 40rpx;
}

.reviews-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.review-item {
	background-color: white;
	border-radius: 16rpx;
	padding: 30rpx;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.goods-info {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
}

.goods-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 10rpx;
	margin-right: 20rpx;
	background-color: #f8f9fa;
}

.goods-details {
	flex: 1;
}

.goods-name {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	margin-bottom: 10rpx;
	display: block;
}

.review-time {
	font-size: 24rpx;
	color: #999;
}

.rating-section {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
}

.rating-label {
	font-size: 26rpx;
	color: #666;
	margin-right: 15rpx;
}

.stars {
	display: flex;
	gap: 5rpx;
	margin-right: 15rpx;
}

.star {
	font-size: 32rpx;
	opacity: 0.3;
}

.star.active {
	opacity: 1;
}

.rating-score {
	font-size: 26rpx;
	color: #ff6b6b;
	font-weight: bold;
}

.tags-section {
	display: flex;
	flex-wrap: wrap;
	gap: 15rpx;
	margin-bottom: 20rpx;
}

.tag {
	padding: 8rpx 20rpx;
	background-color: #EBF5FB;
	color: #3498db;
	border-radius: 20rpx;
	font-size: 24rpx;
}

.comment-section {
	margin-bottom: 20rpx;
	padding: 20rpx;
	background-color: #f8f9fa;
	border-radius: 10rpx;
}

.comment-text {
	font-size: 26rpx;
	color: #666;
	line-height: 1.6;
}

.images-section {
	margin-bottom: 20rpx;
}

.images-scroll {
	white-space: nowrap;
}

.image-item {
	display: inline-block;
	margin-right: 15rpx;
}

.review-image {
	width: 160rpx;
	height: 160rpx;
	border-radius: 10rpx;
}

.review-actions {
	display: flex;
	gap: 20rpx;
	margin-top: 20rpx;
	padding-top: 20rpx;
	border-top: 1rpx solid #f0f0f0;
}

.action-btn {
	flex: 1;
	height: 70rpx;
	line-height: 70rpx;
	border-radius: 10rpx;
	font-size: 26rpx;
	text-align: center;
	border: none;
}

.action-btn.primary {
	background-color: #3498db;
	color: white;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
}

.action-btn.secondary {
	background-color: #ffffff;
	color: #e74c3c;
	border: 2rpx solid #e74c3c;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
}

.btn-icon {
	flex-shrink: 0;
}

.btn-text {
	font-size: 26rpx;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding-top: 200rpx;
}

.empty-icon-wrapper {
	width: 200rpx;
	height: 200rpx;
	margin-bottom: 30rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	opacity: 0.4;
}

.empty-text {
	font-size: 32rpx;
	color: #333;
	margin-bottom: 20rpx;
	font-weight: 600;
}

.empty-tip {
	font-size: 26rpx;
	color: #999;
}
</style>

