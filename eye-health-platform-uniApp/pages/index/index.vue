<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="header-text">
					<text class="title">EyeHealth</text>
				</view>
				<view class="user-section" @click="handleUserClick">
					<component :is="renderIcon(User, 20, '#3498db')" class="user-icon" />
					<text class="user-name">{{ userInfo.nickname || '用户' }}</text>
				</view>
			</view>
		</view>

		<!-- 轮播图 -->
		<view class="banner-wrapper">
			<swiper 
				v-if="banners.length > 0"
				class="banner-swiper" 
				:indicator-dots="true" 
				:autoplay="true" 
				:interval="3000" 
				:duration="500"
				:circular="true"
				indicator-color="rgba(255, 255, 255, 0.5)"
				indicator-active-color="#333"
				@change="onBannerChange"
			>
				<swiper-item v-for="(banner, index) in banners" :key="banner.id || index" @click="handleBannerClick(banner)">
					<image 
						:src="banner.image" 
						class="banner-image" 
						mode="aspectFill"
						:lazy-load="true"
					></image>
					<view class="banner-overlay" v-if="banner.title || banner.desc">
						<text class="banner-title" v-if="banner.title">{{ banner.title }}</text>
						<text class="banner-desc" v-if="banner.desc">{{ banner.desc }}</text>
					</view>
				</swiper-item>
			</swiper>
			<view v-else-if="isLoadingBanners" class="banner-loading">
				<text class="loading-text">加载中...</text>
			</view>
		</view>

		<!-- 快捷功能 -->
		<view class="quick-functions">
			<view class="section-title">快捷功能</view>
			<view class="function-grid">
				<view class="function-item" @click="navigateToScanTrace">
					<view class="function-icon scan">
						<component :is="renderIcon(Camera)" />
					</view>
					<text class="function-text">产品溯源</text>
				</view>
				<view class="function-item" @click="navigateTo('/pages/my-orders/my-orders')">
					<view class="function-icon orders">
						<component :is="renderIcon(Box)" />
					</view>
					<text class="function-text">我的订单</text>
				</view>
				<view class="function-item" @click="navigateToAssistant">
					<view class="function-icon assistant">
						<component :is="renderIcon(Service)" />
					</view>
					<text class="function-text">智能助手</text>
				</view>
				<view class="function-item" @click="navigateTo('/pages/ai-recommend/ai-recommend')">
					<view class="function-icon ai-recommend">
						<component :is="renderIcon(MagicStick)" />
					</view>
					<text class="function-text">智能推荐</text>
				</view>
			</view>
		</view>

		<!-- 推荐产品 -->
		<view class="recommended-products">
			<view class="section-header">
				<text class="section-title">推荐产品</text>
				<text class="more-btn" @click="navigateTo('/pages/mall/mall')">更多 ></text>
			</view>
			
			<!-- 加载状态 -->
			<view v-if="isLoadingProducts" class="loading-state">
				<text class="loading-text">正在加载推荐产品...</text>
			</view>
			
			<!-- 产品列表 -->
			<scroll-view 
				v-else 
				class="product-scroll" 
				scroll-x="true" 
				show-scrollbar="false"
				scroll-with-animation="true"
				enable-flex="true"
			>
				<view class="product-list">
					<view 
						v-for="(product, index) in recommendedProducts" 
						:key="product.id" 
						class="product-card"
						:data-id="product.id"
						:style="{ animationDelay: index * 0.1 + 's' }"
						@click="navigateToProductDetail(product.id)"
					>
						<view class="product-image-wrapper">
							<image 
								:src="product.image" 
								class="product-image" 
								mode="aspectFill" 
								:lazy-load="true"
								@load="handleImageLoad"
								@error="handleImageError"
							></image>
							<view class="image-overlay"></view>
							<!-- 标签徽章 -->
							<view v-if="product.isNew || product.isHot || product.discount" class="product-badges">
								<view v-if="product.isNew" class="badge badge-new">新品</view>
								<view v-if="product.isHot" class="badge badge-hot">热销</view>
								<view v-if="product.discount" class="badge badge-discount">{{ product.discount }}折</view>
							</view>
						</view>
						<view class="product-info">
							<text class="product-name">{{ product.name }}</text>
							<view class="product-rating-row">
								<text class="rating-text">⭐ {{ product.rating }}</text>
								<text class="sales-text">已售{{ product.sales > 1000 ? (product.sales / 1000).toFixed(1) + 'k' : product.sales }}</text>
							</view>
							<view class="product-price-row">
								<text class="product-price">¥{{ product.price }}</text>
								<text v-if="product.originalPrice && product.originalPrice > product.price" class="product-original-price">¥{{ product.originalPrice }}</text>
							</view>
						</view>
					</view>
				</view>
			</scroll-view>
			
			<!-- 空状态 -->
			<view v-if="!isLoadingProducts && recommendedProducts.length === 0" class="empty-products">
				<text class="empty-icon">📦</text>
				<text class="empty-text">暂无推荐产品</text>
			</view>
		</view>

		<!-- 健康档案预览 -->
		<view class="health-preview">
			<view class="section-title">健康档案</view>
			<view class="health-stats">
				<view class="stat-item">
					<text class="stat-number">{{ healthStats.totalRecords }}</text>
					<text class="stat-label">总记录</text>
				</view>
				<view class="stat-item">
					<text class="stat-number">{{ healthStats.thisMonth }}</text>
					<text class="stat-label">本月新增</text>
				</view>
				<view class="stat-item">
					<text class="stat-number">{{ healthStats.avgScore }}</text>
					<text class="stat-label">平均评分</text>
				</view>
			</view>
			<view class="health-actions">
				<button class="action-btn primary" @click="navigateTo('/pages/health-record/health-record')">
					查看档案
				</button>
				<button class="action-btn tertiary" @click="navigateTo('/pages/health-record-blockchain/health-record-blockchain')">
					区块链档案
				</button>
			</view>
		</view>

		<!-- 悬浮购物车按钮 - 已隐藏 -->
		<!-- <view class="floating-cart" @click="navigateTo('/pages/cart/cart')">
			<text class="cart-icon">🛒</text>
			<view v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</view>
		</view> -->
		
		<!-- 自定义底部导航栏 - 暂时注释掉，测试是否是它导致的问题 -->
		<!-- <custom-tabbar /> -->
	</view>
</template>

<script setup>
console.log('[Index] 脚本开始加载')

import { ref, reactive, onMounted, onUnmounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { Folder, Camera, ShoppingCart, Box, User, Service, MagicStick } from '@element-plus/icons-vue'

console.log('[Index] 所有模块导入完成')

// 图标渲染函数
const renderIcon = (IconComponent, size = 48, color = '#333') => {
	try {
		if (!IconComponent) {
			console.warn('[Index] IconComponent 为空')
			return h('view', { style: { width: size + 'rpx', height: size + 'rpx' } })
		}
		return h(IconComponent, { 
			class: 'icon-svg', 
			style: { 
				width: size + 'rpx', 
				height: size + 'rpx', 
				color: color 
			} 
		})
	} catch (error) {
		console.error('[Index] 渲染图标失败:', error)
		return h('view', { style: { width: size + 'rpx', height: size + 'rpx', background: '#ccc' } })
	}
}

// 响应式数据
const userInfo = reactive({
	nickname: '用户',
	isLogin: false
})

const recommendedProducts = ref([])
const isLoadingProducts = ref(false)

const healthStats = reactive({
	totalRecords: 0,
	thisMonth: 0,
	avgScore: 8.0
})

const cartCount = ref(0)

// 轮播图数据
const banners = ref([])
const currentBannerIndex = ref(0)
const isLoadingBanners = ref(false)

// 方法
const onBannerChange = (e) => {
	currentBannerIndex.value = e.detail.current
}

const handleBannerClick = async (banner) => {
	// 记录点击
	if (banner.id) {
		try {
			await api.banner.clickBanner(banner.id)
		} catch (error) {
			console.error('记录轮播图点击失败:', error)
		}
	}
	
	// 跳转链接
	if (banner.linkUrl) {
		navigation.navigate(banner.linkUrl)
	} else if (banner.linkType === 1 && banner.linkValue) {
		// 商品详情
		navigation.navigate(`/pages/product-detail/product-detail?id=${banner.linkValue}`)
	} else if (banner.linkType === 2 && banner.linkValue) {
		// 分类页面
		navigation.navigate(`/pages/mall/mall?categoryId=${banner.linkValue}`)
	} else if (banner.linkType === 3 && banner.linkValue) {
		// 外部链接
		// #ifdef H5
		window.open(banner.linkValue, '_blank')
		// #endif
		// #ifndef H5
		uni.showToast({
			title: '外部链接功能暂不支持',
			icon: 'none'
		})
		// #endif
	}
}

const handleUserClick = () => {
	if (userInfo.isLogin) {
		navigation.switchTab('/pages/profile/profile')
	} else {
		navigation.navigate('/pages/login/login')
	}
}

const handleSearch = () => {
	navigation.switchTab('/pages/mall/mall')
}

const navigateTo = (url) => {
	navigation.navigateTo(url)
}

// 跳转到智能助手（普通页面）
const navigateToAssistant = () => {
	uni.navigateTo({
		url: '/pages/multimodal-chat/multimodal-chat'
	})
}

const navigateToBlockchain = () => {
	// 直接跳转到区块链溯源页面
	uni.navigateTo({
		url: '/pages/product-trace-blockchain/product-trace-blockchain'
	})
}

// 扫码溯源
const navigateToScanTrace = () => {
	// 跳转到区块链溯源页面（扫码页面）
	uni.navigateTo({
		url: '/pages/product-trace-blockchain/product-trace-blockchain'
	})
}

const navigateToProductDetail = (productId) => {
	uni.navigateTo({
		url: `/pages/product-detail/product-detail?id=${productId}`
	})
}

// 加载轮播图
const loadBanners = async () => {
	try {
		isLoadingBanners.value = true
		const response = await api.banner.getBannerList()
		if (response.data && Array.isArray(response.data)) {
			// 转换为前端需要的格式
			banners.value = response.data.map(banner => ({
				id: banner.id,
				image: banner.image,
				title: banner.title,
				desc: banner.description,
				url: banner.linkUrl,
				linkType: banner.linkType,
				linkValue: banner.linkValue
			}))
		}
		
		// 如果没有数据，使用默认数据
		if (banners.value.length === 0) {
			banners.value = [
				{
					image: 'https://via.placeholder.com/750x300/27ae60/ffffff?text=EyeHealth',
					title: '守护您的眼部健康',
					desc: '专业眼科服务，呵护双眼',
					url: '/pages/health-record/health-record'
				},
				{
					image: 'https://via.placeholder.com/750x300/3498db/ffffff?text=区块链溯源',
					title: '区块链产品溯源',
					desc: '真伪验证，品质保障',
					url: '/pages/product-trace-blockchain/product-trace-blockchain'
				},
				{
					image: 'https://via.placeholder.com/750x300/9b59b6/ffffff?text=AI智能推荐',
					title: 'AI智能推荐',
					desc: '个性化眼健康方案',
					url: '/pages/ai-recommend/ai-recommend'
				}
			]
		}
	} catch (error) {
		console.error('加载轮播图失败:', error)
		// 使用默认数据
		banners.value = [
			{
				image: 'https://via.placeholder.com/750x300/27ae60/ffffff?text=眼健康平台',
				title: '守护您的眼部健康',
				desc: '专业眼科服务，呵护双眼',
				url: '/pages/health-record/health-record'
			},
			{
				image: 'https://via.placeholder.com/750x300/3498db/ffffff?text=区块链溯源',
				title: '区块链产品溯源',
				desc: '真伪验证，品质保障',
				url: '/pages/product-trace-blockchain/product-trace-blockchain'
			},
			{
				image: 'https://via.placeholder.com/750x300/9b59b6/ffffff?text=AI智能推荐',
				title: 'AI智能推荐',
				desc: '个性化眼健康方案',
				url: '/pages/ai-recommend/ai-recommend'
			}
		]
	} finally {
		isLoadingBanners.value = false
	}
}

// 生命周期
onMounted(() => {
	console.log('[Index] onMounted 开始执行')
	
	// 延迟初始化，确保页面先渲染
	setTimeout(() => {
		console.log('[Index] 延迟初始化开始')
		try {
			// 检查登录状态
			checkLoginStatus().catch(err => {
				console.error('[Index] 检查登录状态失败:', err)
			})
			// 加载轮播图
			loadBanners().catch(err => {
				console.error('[Index] 加载轮播图失败:', err)
			})
			// 加载推荐产品
			loadRecommendedProducts().catch(err => {
				console.error('[Index] 加载推荐产品失败:', err)
			})
			// 加载购物车数量
			loadCartCount().catch(err => {
				console.error('[Index] 加载购物车数量失败:', err)
			})
			// 加载健康档案统计
			loadHealthStats().catch(err => {
				console.error('[Index] 加载健康档案统计失败:', err)
			})
			
			// 监听购物车数量变化事件
			uni.$on('cartCountChanged', () => {
				console.log('[Index] 收到购物车数量变化事件')
				loadCartCount().catch(err => {
					console.error('[Index] 重新加载购物车数量失败:', err)
				})
			})
			
			// 监听健康档案更新事件
			uni.$on('healthRecordUpdated', () => {
				console.log('[Index] 收到健康档案更新事件')
				loadHealthStats().catch(err => {
					console.error('[Index] 重新加载健康档案统计失败:', err)
				})
			})
			
			console.log('[Index] 初始化完成')
		} catch (error) {
			console.error('[Index] 初始化异常:', error)
			uni.showToast({
				title: '页面加载异常: ' + (error.message || '未知错误'),
				icon: 'none',
				duration: 3000
			})
		}
	}, 100) // 延迟100ms执行，确保页面先渲染
})

onUnmounted(() => {
	// 移除事件监听
	uni.$off('cartCountChanged')
	uni.$off('healthRecordUpdated')
})

const checkLoginStatus = async () => {
	// 检查登录状态
	const token = uni.getStorageSync('token')
	if (token) {
		userInfo.isLogin = true
		// 从后端API获取用户信息
		try {
			const response = await api.user.getUserInfo()
			console.log('首页获取用户信息:', response)
			
		if (response && response.data) {
			userInfo.nickname = response.data.nickname || '用户'
			
			// 更新本地存储 - 保存完整的用户信息，包括id
			const fullUserInfo = response.data
			uni.setStorageSync('userInfo', fullUserInfo)
			console.log('首页已保存完整userInfo:', fullUserInfo)
		}
		} catch (error) {
			console.error('首页获取用户信息失败:', error)
			// 失败时使用本地存储的数据
			const storedUserInfo = uni.getStorageSync('userInfo')
			if (storedUserInfo) {
				userInfo.nickname = storedUserInfo.nickname || '用户'
			}
		}
	}
}

const loadRecommendedProducts = async () => {
	try {
		isLoadingProducts.value = true
		console.log('开始加载推荐产品...')
		
		const response = await api.goods.getRecommendGoods()
		console.log('推荐产品API响应:', response)
		
		if (response.data && response.data.length > 0) {
			recommendedProducts.value = response.data.map((product, index) => {
				const originalPrice = product.originalPrice || (product.price * 1.3)
				const hasDiscount = originalPrice > product.price
				const discount = hasDiscount ? Math.round((product.price / originalPrice) * 10) : null
				
				return {
					id: product.id,
					name: product.name,
					price: product.price,
					originalPrice: hasDiscount ? originalPrice : null,
					description: product.description || '优质护眼产品',
					image: product.image || product.images?.[0] || '/static/images/default-product.jpg',
					rating: product.rating || (4.2 + Math.random() * 0.8).toFixed(1),
					sales: product.sales || Math.floor(100 + Math.random() * 500),
					isNew: index < 2, // 前两个显示新品标签
					isHot: product.sales > 200 || index === 0, // 销量大于200或第一个显示热销标签
					discount: discount
				}
			})
		} else {
			// 如果没有数据，使用默认推荐产品
			recommendedProducts.value = [
				{
					id: 1,
					name: '护眼叶黄素',
					price: 89.00,
					originalPrice: 119.00,
					description: '天然叶黄素，保护视网膜',
					image: 'http://47.110.78.6/images/1.jpg',
					rating: '4.8',
					sales: 256,
					isNew: true,
					isHot: true,
					discount: 7
				},
				{
					id: 2,
					name: '蓝光护目镜',
					price: 199.00,
					originalPrice: 259.00,
					description: '防蓝光，减少眼疲劳',
					image: 'http://47.110.78.6/images/2.jpg',
					rating: '4.6',
					sales: 189,
					isNew: true,
					isHot: false,
					discount: 7
				},
				{
					id: 3,
					name: '眼部按摩仪',
					price: 299.00,
					originalPrice: 399.00,
					description: '智能按摩，缓解眼疲劳',
					image: 'http://47.110.78.6/images/3.jpg',
					rating: '4.9',
					sales: 312,
					isNew: false,
					isHot: true,
					discount: 7
				},
				{
					id: 4,
					name: '护眼灯',
					price: 159.00,
					originalPrice: 199.00,
					description: '无频闪，护眼更健康',
					image: 'http://47.110.78.6/images/4.jpg',
					rating: '4.7',
					sales: 145,
					isNew: false,
					isHot: false,
					discount: 8
				},
				{
					id: 5,
					name: '眼贴',
					price: 39.00,
					description: '草本精华，舒缓眼部',
					image: 'http://47.110.78.6/images/5.jpg',
					rating: '4.5',
					sales: 432,
					isNew: false,
					isHot: true,
					discount: null
				}
			]
		}
		
		console.log('推荐产品加载完成:', recommendedProducts.value)
		
	} catch (error) {
		console.error('加载推荐产品失败:', error)
		
		// 出错时使用默认数据
		recommendedProducts.value = [
			{
				id: 1,
				name: '护眼叶黄素',
				price: 89.00,
				description: '天然叶黄素，保护视网膜',
				image: 'http://47.110.78.6/images/1.jpg'
			},
			{
				id: 2,
				name: '蓝光护目镜',
				price: 199.00,
				description: '防蓝光，减少眼疲劳',
				image: 'http://47.110.78.6/images/2.jpg'
			},
			{
				id: 3,
				name: '眼部按摩仪',
				price: 299.00,
				description: '智能按摩，缓解眼疲劳',
				image: 'http://47.110.78.6/images/3.jpg'
			}
		]
	} finally {
		isLoadingProducts.value = false
	}
}

const loadCartCount = async () => {
	try {
		const response = await api.cart.getCartList()
		if (response.data && Array.isArray(response.data)) {
			cartCount.value = response.data.reduce((total, item) => total + (item.quantity || 0), 0)
		}
	} catch (error) {
		console.error('加载购物车数量失败:', error)
		cartCount.value = 0
	}
}

const handleImageError = (e) => {
	console.log('图片加载失败:', e)
	// 可以设置默认图片
	e.target.src = '/static/images/default-product.jpg'
}

const handleImageLoad = (e) => {
	const img = e.target
	if (img) {
		img.style.opacity = '1'
	}
}

// 计算健康评分（从区块链记录）
const calculateHealthScore = (record) => {
	let score = 8.0 // 基础分数
	
	// 从 eyeExamData 中提取视力信息
	if (record.eyeExamData) {
		// 提取左右眼视力
		const leftMatch = record.eyeExamData.match(/左眼[:\s]*(\d+\.\d+)/)
		const rightMatch = record.eyeExamData.match(/右眼[:\s]*(\d+\.\d+)/)
		
		if (leftMatch || rightMatch) {
			const left = parseFloat(leftMatch?.[1] || 0)
			const right = parseFloat(rightMatch?.[1] || 0)
			if (left > 0 || right > 0) {
				const avg = (left + right) / 2
				if (avg >= 1.0) score += 1.0
				else if (avg >= 0.8) score += 0.5
				else if (avg < 0.5) score -= 1.0
			}
		}
		
		// 提取眼压信息
		const pressureMatch = record.eyeExamData.match(/眼压[:\s]*(\d+)mmHg/)
		if (pressureMatch) {
			const pressure = parseInt(pressureMatch[1])
			if (pressure >= 10 && pressure <= 21) score += 0.5
			else if (pressure > 21) score -= 0.5
		}
	}
	
	// 从 medicationRecord 中检查疾病史
	if (record.medicationRecord && record.medicationRecord.includes('疾病:有')) {
		score -= 0.5
	}
	
	return Math.max(0, Math.min(10, score))
}

// 计算统计数据（从区块链记录）
const calculateStats = (records) => {
	try {
		if (records && records.length > 0) {
			healthStats.totalRecords = records.length
			
			// 计算本月新增
			const now = new Date()
			const thisMonthStart = new Date(now.getFullYear(), now.getMonth(), 1)
			healthStats.thisMonth = records.filter(record => {
				const recordDate = new Date(record.timestamp * 1000)
				return recordDate >= thisMonthStart
			}).length
			
			// 计算平均评分
			const scores = records.map(record => calculateHealthScore(record))
			healthStats.avgScore = scores.length > 0 ? (scores.reduce((sum, s) => sum + s, 0) / scores.length).toFixed(1) : 8.0
		} else {
			healthStats.totalRecords = 0
			healthStats.thisMonth = 0
			healthStats.avgScore = 8.0
		}
		
		console.log('统计数据计算完成:', healthStats)
		
	} catch (error) {
		console.error('计算统计数据失败:', error)
		healthStats.totalRecords = 0
		healthStats.thisMonth = 0
		healthStats.avgScore = 8.0
	}
}

const loadHealthStats = async () => {
	try {
		console.log('开始加载健康档案统计...')
		
		// 使用新的区块链接口
		const response = await api.health.getBlockchainHealthRecords()
		console.log('区块链健康档案API响应:', response)
		
		if (response.data && response.data.length > 0) {
			// 从区块链记录计算统计数据
			calculateStats(response.data)
		} else {
			// 没有数据时重置为0
			healthStats.totalRecords = 0
			healthStats.thisMonth = 0
			healthStats.avgScore = 8.0
		}
		
		console.log('健康档案统计加载完成:', healthStats)
		
	} catch (error) {
		console.error('加载健康档案统计失败:', error)
		
		// 使用默认统计数据
		healthStats.totalRecords = 0
		healthStats.thisMonth = 0
		healthStats.avgScore = 8.0
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
	width: 100%;
	box-sizing: border-box;
}

/* 头部样式 */
.header {
	background: white;
	padding: 40rpx 40rpx 30rpx;
	color: #333;
	border-bottom: 1rpx solid #f0f0f0;
}

.header-content {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.header-text {
	flex: 1;
}

.title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
	display: block;
}

.user-section {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
	padding: 12rpx 24rpx;
	background-color: transparent;
	border-radius: 40rpx;
	min-width: 100rpx;
	transition: all 0.3s ease;
}

.user-section:active {
	transform: scale(0.95);
	background-color: rgba(52, 152, 219, 0.1);
}

.user-icon {
	flex-shrink: 0;
}

.user-name {
	font-size: 26rpx;
	color: #3498db;
	font-weight: 600;
	max-width: 120rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

/* 搜索栏 - 已隐藏 */
.search-bar {
	display: none;
}

/* 轮播图 */
.banner-wrapper {
	width: 100%;
	margin-top: 20rpx;
	margin-bottom: 20rpx;
	padding: 0 30rpx;
	box-sizing: border-box;
}

.banner-swiper {
	width: 100%;
	height: 300rpx;
	position: relative;
	border-radius: 24rpx;
	overflow: hidden;
}

.banner-loading {
	width: 100%;
	height: 300rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #f8f9fa;
	border-radius: 24rpx;
}

.banner-loading .loading-text {
	font-size: 28rpx;
	color: #999;
}

.banner-image {
	width: 100%;
	height: 100%;
	object-fit: cover;
	border-radius: 24rpx;
}

.banner-overlay {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	padding: 40rpx;
	background: linear-gradient(180deg, transparent 0%, rgba(0, 0, 0, 0.6) 100%);
	color: white;
}

.banner-title {
	font-size: 36rpx;
	font-weight: bold;
	margin-bottom: 10rpx;
	display: block;
	text-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.3);
}

.banner-desc {
	font-size: 24rpx;
	opacity: 0.9;
	display: block;
	text-shadow: 0 1rpx 2rpx rgba(0, 0, 0, 0.3);
}

/* 搜索栏 - 已隐藏 */

/* 快捷功能 */
.quick-functions {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.2s both;
}

.section-title {
	font-size: 32rpx;
	font-weight: bold;
	margin-bottom: 30rpx;
	color: #333;
}

.function-grid {
	display: flex;
	justify-content: space-between;
}

.function-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex: 1;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.function-item:active {
	transform: scale(0.95);
}

.function-icon {
	width: 100rpx;
	height: 100rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 40rpx;
	margin-bottom: 20rpx;
	background-color: #f8f9fa;
	transition: all 0.3s ease;
}

.icon-wrapper {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 100%;
	height: 100%;
}

.icon-svg {
	width: 48rpx;
	height: 48rpx;
	color: #333;
}

.function-icon.scan {
	background-color: #EBF5FB;
}

.function-icon.scan .icon-svg {
	color: #3498db;
}

.function-icon.orders {
	background-color: #EBF5FB;
}

.function-icon.orders .icon-svg {
	color: #3498db;
}

.function-icon.assistant {
	background-color: #EBF5FB;
}

.function-icon.assistant .icon-svg {
	color: #9b59b6;
}

.function-icon.ai-recommend {
	background-color: #EBF5FB;
}

.function-icon.ai-recommend .icon-svg {
	color: #3498db;
}

.function-item:active .function-icon {
	transform: scale(0.95);
	background-color: #D6EAF8;
}

.function-text {
	font-size: 24rpx;
	color: #666;
}

/* 推荐产品 */
.recommended-products {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.4s both;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.more-btn {
	font-size: 24rpx;
	color: #666;
}

.product-scroll {
	white-space: nowrap;
	-webkit-overflow-scrolling: touch;
	scroll-behavior: smooth;
	overflow-x: auto;
}

.product-list {
	display: flex;
	gap: 24rpx;
	padding: 0 10rpx;
}

.product-card {
	width: 280rpx;
	background-color: white;
	border-radius: 16rpx;
	overflow: hidden;
	flex-shrink: 0;
	transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.1);
	opacity: 0;
	transform: translateX(50rpx) scale(0.95);
	animation: slideInRight 0.7s cubic-bezier(0.34, 1.56, 0.64, 1) forwards;
	will-change: transform, box-shadow;
	cursor: pointer;
	position: relative;
}

.product-card:hover {
	transform: translateY(-8rpx);
	box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.15);
}

.product-card::before {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, transparent 100%);
	opacity: 0;
	transition: opacity 0.3s ease;
	pointer-events: none;
	z-index: 1;
	border-radius: 16rpx;
}

.product-card.touching::before,
.product-card:hover::before {
	opacity: 1;
}

.product-card.touching {
	transform: scale(0.94) translateY(-6rpx);
	box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.2);
}

.product-image-wrapper {
	position: relative;
	width: 100%;
	height: 200rpx;
	overflow: hidden;
	background-color: #f8f9fa;
}

.product-image {
	width: 100%;
	height: 100%;
	object-fit: cover;
	transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1), opacity 0.5s ease;
	opacity: 0;
	transform: scale(1.05);
	will-change: transform;
}

.product-card .product-image {
	opacity: 1;
	transform: scale(1);
	animation: imageFadeIn 0.6s ease-out forwards;
}

.product-card:hover .product-image,
.product-card.touching .product-image {
	transform: scale(1.1);
}

.image-overlay {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: linear-gradient(to bottom, transparent 0%, transparent 60%, rgba(0, 0, 0, 0.02) 100%);
	pointer-events: none;
}

.product-info {
	padding: 20rpx 20rpx 24rpx;
	position: relative;
	z-index: 2;
	transition: all 0.3s ease;
}

.product-card:hover .product-info {
	transform: translateY(-2rpx);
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
	line-height: 1.4;
}

.product-rating-row {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 12rpx;
}

.rating-text {
	font-size: 22rpx;
	color: #ff9500;
	font-weight: 500;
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
	color: #e74c3c;
	font-weight: bold;
}

.product-original-price {
	font-size: 24rpx;
	color: #999;
	text-decoration: line-through;
}

/* 标签徽章 */
.product-badges {
	position: absolute;
	top: 10rpx;
	left: 10rpx;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
	z-index: 3;
}

.badge {
	padding: 4rpx 12rpx;
	border-radius: 8rpx;
	font-size: 20rpx;
	font-weight: bold;
	color: white;
	line-height: 1.2;
	white-space: nowrap;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.15);
}

.badge-new {
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.badge-hot {
	background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.badge-discount {
	background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
	color: #333;
}

/* 加载状态 */
.loading-state {
	padding: 60rpx 0;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: #999;
}

/* 空状态 */
.empty-products {
	padding: 60rpx 0;
	text-align: center;
}

.empty-icon {
	font-size: 60rpx;
	margin-bottom: 20rpx;
	display: block;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
}

/* 动画定义 */
@keyframes fadeInDown {
	from {
		opacity: 0;
		transform: translateY(-30rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}

@keyframes fadeInUp {
	from {
		opacity: 0;
		transform: translateY(30rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}

@keyframes fadeIn {
	from {
		opacity: 0;
	}
	to {
		opacity: 1;
	}
}

@keyframes slideInRight {
	from {
		opacity: 0;
		transform: translateX(50rpx) scale(0.95);
	}
	to {
		opacity: 1;
		transform: translateX(0) scale(1);
	}
}

@keyframes imageFadeIn {
	from {
		opacity: 0;
		transform: scale(1.05);
	}
	to {
		opacity: 1;
		transform: scale(1);
	}
}

@keyframes float {
	0%, 100% {
		transform: translateY(0);
	}
	50% {
		transform: translateY(-6rpx);
	}
}

/* 健康档案预览 */
.health-preview {
	animation: fadeInUp 0.6s ease-out 0.6s both;
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.health-stats {
	display: flex;
	justify-content: space-around;
	margin-bottom: 40rpx;
}

.stat-item {
	text-align: center;
}

.stat-number {
	font-size: 48rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 10rpx;
}

.stat-label {
	font-size: 24rpx;
	color: #666;
}

.health-actions {
	display: flex;
	gap: 20rpx;
}

.action-btn {
	flex: 1;
	padding: 20rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.action-btn.primary {
	background-color: #333;
	color: white;
}

.action-btn.secondary {
	background-color: #f8f9fa;
	color: #333;
	border: 2rpx solid #dee2e6;
}

.action-btn.tertiary {
	background-color: #fff8e1;
	color: #f57c00;
	border: 2rpx solid #f57c00;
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

.cart-icon {
	font-size: 40rpx;
	color: white;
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