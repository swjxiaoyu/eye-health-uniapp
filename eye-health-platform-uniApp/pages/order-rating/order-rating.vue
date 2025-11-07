<template>
	<view class="container">
		<!-- 评价标题 -->
		<view class="header">
			<component :is="renderIcon(Star, 32, '#3498db')" class="header-icon" />
			<text class="title">评价商品</text>
			<text class="subtitle">请为您的订单商品进行评价</text>
		</view>
		
		<!-- 商品列表 -->
		<view class="goods-section">
			<view 
				v-for="(goods, index) in goodsList" 
				:key="goods.goodsId || index" 
				class="goods-item"
			>
				<image :src="goods.goodsImage" class="goods-image" mode="aspectFill"></image>
				<view class="goods-info">
					<text class="goods-name">{{ goods.goodsName }}</text>
					<text class="goods-spec">规格：{{ formatSpecs(goods.specs) }}</text>
				</view>
			</view>
		</view>
		
		<!-- 评价内容 -->
		<view class="rating-section">
			<view class="section-title">满意度评分</view>
			<view class="rating-box">
				<text class="rating-label">整体评价：</text>
				<view class="stars">
					<text 
						v-for="(star, index) in 5" 
						:key="index"
						class="star"
						:class="{ active: overallRating >= star }"
						@click="setOverallRating(star)"
					>
						⭐
					</text>
				</view>
			</view>
			
			<view class="rating-tags">
				<text 
					v-for="tag in ratingTags" 
					:key="tag"
					:class="['tag', { selected: selectedTags.includes(tag) }]"
					@click="toggleTag(tag)"
				>
					{{ tag }}
				</text>
			</view>
		</view>
		
		<!-- 评价详情 -->
		<view class="comment-section">
			<view class="section-title">评价详情（选填）</view>
			<textarea 
				v-model="comment" 
				placeholder="请输入您的评价内容，您的评价对其他用户很有帮助"
				class="comment-input"
				maxlength="500"
			></textarea>
			<view class="char-count">{{ comment.length }}/500</view>
		</view>
		
		<!-- 上传图片 -->
		<view class="upload-section">
			<view class="section-title">上传图片（选填）</view>
			<view class="upload-images">
				<view 
					v-for="(image, index) in images" 
					:key="index"
					class="image-item"
				>
					<image :src="image" class="upload-image" mode="aspectFill"></image>
					<text class="delete-btn" @click="removeImage(index)">×</text>
				</view>
				<view 
					v-if="images.length < 6" 
					class="upload-btn" 
					@click="uploadImage"
				>
					<component :is="renderIcon(Picture, 40, '#3498db')" class="upload-icon" />
					<text class="upload-text">添加图片</text>
				</view>
			</view>
		</view>
		
		<!-- 底部提交按钮 -->
		<view class="bottom-bar">
			<button 
				class="submit-btn" 
				@click="submitRating"
				:disabled="!canSubmit"
			>
				提交评价
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, computed, onMounted, h } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { Star, Picture } from '@element-plus/icons-vue'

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
const orderId = ref(null)
const goodsList = ref([])
const overallRating = ref(0)
const selectedTags = ref([])
const comment = ref('')
const images = ref([])

// 评价标签
const ratingTags = ref([
	'质量很好',
	'物美价廉',
	'包装精美',
	'发货迅速',
	'服务态度好',
	'产品质量差',
	'不满意'
])

// 计算属性
const canSubmit = computed(() => {
	return overallRating.value > 0
})

// 方法
const formatSpecs = (specs) => {
	if (!specs || typeof specs === 'string') {
		return specs || '标准'
	}
	return Object.entries(specs).map(([key, value]) => `${key}:${value}`).join(' ')
}

const setOverallRating = (rating) => {
	overallRating.value = rating
}

const toggleTag = (tag) => {
	const index = selectedTags.value.indexOf(tag)
	if (index > -1) {
		selectedTags.value.splice(index, 1)
	} else {
		if (selectedTags.value.length < 5) {
			selectedTags.value.push(tag)
		}
	}
}

const uploadImage = async () => {
	uni.chooseImage({
		count: 6 - images.value.length,
		success: async (res) => {
			const tempFilePaths = res.tempFilePaths
			
			// 上传图片到服务器
			for (const tempFilePath of tempFilePaths) {
				try {
					uni.showLoading({
						title: '上传图片中...',
						mask: true
					})
					
					// 调用上传接口
					const response = await api.upload.uploadImage(tempFilePath, 'goods-reviews')
					
					// 保存服务器返回的URL
					images.value.push(response.data)
					
					console.log('图片上传成功:', response.data)
					
				} catch (error) {
					console.error('上传图片失败:', error)
					uni.showToast({
						title: error.message || '上传图片失败',
						icon: 'none'
					})
				} finally {
					uni.hideLoading()
				}
			}
		}
	})
}

const removeImage = async (index) => {
	const imageUrl = images.value[index]
	
	// 如果是完整的URL（已上传到服务器），尝试删除服务器上的图片
	if (imageUrl && imageUrl.startsWith('http')) {
		try {
			await api.upload.deleteImage(imageUrl)
		} catch (error) {
			console.error('删除服务器图片失败:', error)
			// 即使删除失败也继续删除本地引用
		}
	}
	
	images.value.splice(index, 1)
}

const submitRating = async () => {
	if (!canSubmit.value) {
		uni.showToast({
			title: '请先进行评分',
			icon: 'none'
		})
		return
	}
	
	if (!goodsList.value || goodsList.value.length === 0) {
		uni.showToast({
			title: '没有可评价的商品',
			icon: 'none'
		})
		return
	}
	
	try {
		uni.showLoading({
			title: '提交中...'
		})
		
		// 提交每个商品的评价
		for (const goods of goodsList.value) {
			const ratingData = {
				orderId: orderId.value,
				goodsId: goods.goodsId,
				rating: overallRating.value,
				tags: selectedTags.value,
				comment: comment.value,
				images: images.value
			}
			
			console.log('提交评价:', ratingData)
			
			// 调用后端API
			await api.goods.submitReview(ratingData)
		}
		
		uni.hideLoading()
		uni.showToast({
			title: '评价成功',
			icon: 'success'
		})
		
		// 返回上一页
		setTimeout(() => {
			uni.navigateBack()
		}, 1500)
		
	} catch (error) {
		console.error('提交评价失败:', error)
		uni.hideLoading()
		uni.showToast({
			title: error.message || '提交评价失败',
			icon: 'none'
		})
	}
}

// 生命周期
onLoad((options) => {
	console.log('订单评价页面加载，参数:', options)
	
	if (options.orderId) {
		orderId.value = options.orderId
		loadOrderGoods()
	} else {
		uni.showToast({
			title: '订单ID缺失',
			icon: 'none'
		})
		uni.navigateBack()
	}
})

const loadOrderGoods = async () => {
	try {
		const response = await api.order.getOrderDetail(orderId.value)
		goodsList.value = response.data.orderGoods || []
		console.log('订单商品列表:', goodsList.value)
	} catch (error) {
		console.error('加载订单商品失败:', error)
		uni.showToast({
			title: '加载订单商品失败',
			icon: 'none'
		})
	}
}

onMounted(() => {
	console.log('订单评价页面已挂载')
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

.header {
	background-color: white;
	padding: 30rpx;
	text-align: center;
	display: flex;
	flex-direction: column;
	align-items: center;
}

.header-icon {
	margin-bottom: 15rpx;
}

.title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 15rpx;
}

.subtitle {
	font-size: 26rpx;
	color: #999;
}

.goods-section {
	background-color: white;
	margin: 20rpx;
	border-radius: 16rpx;
	overflow: hidden;
}

.goods-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.goods-item:last-child {
	border-bottom: none;
}

.goods-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 10rpx;
	margin-right: 20rpx;
	background-color: #f8f9fa;
}

.goods-info {
	flex: 1;
}

.goods-name {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.goods-spec {
	font-size: 24rpx;
	color: #999;
}

.rating-section {
	background-color: white;
	margin: 20rpx;
	padding: 30rpx;
	border-radius: 16rpx;
}

.section-title {
	font-size: 30rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 30rpx;
}

.rating-box {
	display: flex;
	align-items: center;
	margin-bottom: 30rpx;
}

.rating-label {
	font-size: 28rpx;
	color: #666;
	margin-right: 20rpx;
}

.stars {
	display: flex;
	gap: 10rpx;
}

.star {
	font-size: 40rpx;
	cursor: pointer;
	opacity: 0.3;
	transition: all 0.2s;
}

.star.active {
	opacity: 1;
}

.rating-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.tag {
	padding: 15rpx 30rpx;
	background-color: #f8f9fa;
	border: 2rpx solid #e9ecef;
	border-radius: 30rpx;
	font-size: 26rpx;
	color: #666;
	transition: all 0.2s;
}

.tag.selected {
	background-color: #EBF5FB;
	border-color: #3498db;
	color: #3498db;
}

.comment-section {
	background-color: white;
	margin: 20rpx;
	padding: 30rpx;
	border-radius: 16rpx;
}

.comment-input {
	width: 100%;
	min-height: 200rpx;
	background-color: #f8f9fa;
	border-radius: 10rpx;
	padding: 20rpx;
	font-size: 26rpx;
	color: #333;
	margin-bottom: 15rpx;
}

.char-count {
	text-align: right;
	font-size: 24rpx;
	color: #999;
}

.upload-section {
	background-color: white;
	margin: 20rpx;
	padding: 30rpx;
	border-radius: 16rpx;
}

.upload-images {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.image-item {
	position: relative;
	width: 160rpx;
	height: 160rpx;
}

.upload-image {
	width: 100%;
	height: 100%;
	border-radius: 10rpx;
}

.delete-btn {
	position: absolute;
	top: -10rpx;
	right: -10rpx;
	width: 40rpx;
	height: 40rpx;
	background-color: #ff3b30;
	color: white;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 30rpx;
	font-weight: bold;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.15);
}

.upload-btn {
	width: 160rpx;
	height: 160rpx;
	background-color: #f8f9fa;
	border: 2rpx dashed #d0d0d0;
	border-radius: 10rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}

.upload-icon {
	margin-bottom: 10rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.upload-text {
	font-size: 24rpx;
	color: #999;
}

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

.submit-btn {
	width: 100%;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s;
}

.submit-btn:active {
	transform: scale(0.98);
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.3);
}

.submit-btn:disabled {
	background-color: #ccc;
	color: #999;
}
</style>

