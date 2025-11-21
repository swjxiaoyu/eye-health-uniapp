<template>
	<view class="container">
		<!-- 用户信息头部 -->
		<view class="user-header" :style="userHeaderStyle" @click="changeBackgroundImage">
			<!-- 背景图遮罩 -->
			<view class="header-overlay"></view>
			
			<!-- 文字遮罩层（增强文字可读性） -->
			<view class="text-overlay"></view>
			
			<!-- 修改背景提示 -->
			<view class="change-bg-hint" v-if="!isChangingBg">
				<component :is="renderIcon(Edit, 20, '#ffffff')" class="hint-icon" />
				<text class="hint-text">点击更换背景</text>
			</view>
			
			<view class="user-info-wrapper">
				<view class="user-info">
					<image :src="userInfo.avatar" class="user-avatar" mode="aspectFill"></image>
					<view class="user-details">
						<text class="user-name">{{ userInfo.nickname || '用户' }}</text>
						<text class="user-id">ID: {{ userInfo.id || '未设置' }}</text>
						<view class="user-level">
							<text class="level-text">{{ userInfo.level || 'VIP会员' }}</text>
						</view>
					</view>
				</view>
				<view class="edit-btn" @click.stop="editProfile">
					<component :is="renderIcon(Edit, 24, '#ffffff')" />
				</view>
			</view>
		</view>

		<!-- 统计数据 -->
		<view class="stats-section">
			<view class="stats-grid">
				<view class="stat-item stat-item-1" @click="navigateToHealthRecord">
					<view class="stat-icon-wrapper">
						<component :is="renderIcon(Document, 28, '#ffffff')" />
					</view>
					<view class="stat-content">
						<text class="stat-number">{{ userStats.healthRecords }}</text>
						<text class="stat-label">健康档案</text>
					</view>
				</view>
				<view class="stat-item stat-item-2" @click="navigateToOrders">
					<view class="stat-icon-wrapper">
						<component :is="renderIcon(ShoppingBag, 28, '#ffffff')" />
					</view>
					<view class="stat-content">
						<text class="stat-number">{{ userStats.orders }}</text>
						<text class="stat-label">订单数量</text>
					</view>
				</view>
				<view class="stat-item stat-item-3" @click="navigateToFavorites">
					<view class="stat-icon-wrapper">
						<component :is="renderIcon(Collection, 28, '#ffffff')" />
					</view>
					<view class="stat-content">
						<text class="stat-number">{{ userStats.favorites }}</text>
						<text class="stat-label">收藏商品</text>
					</view>
				</view>
				<view class="stat-item stat-item-4" @click="navigateToCoupons">
					<view class="stat-icon-wrapper">
						<component :is="renderIcon(Discount, 28, '#ffffff')" />
					</view>
					<view class="stat-content">
						<text class="stat-number">{{ userStats.coupons }}</text>
						<text class="stat-label">优惠券</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 功能菜单 -->
		<view class="menu-section">
			<view class="menu-group">
				<text class="group-title">订单管理</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/my-orders/my-orders')">
						<view class="menu-icon order">
							<component :is="renderIcon(Box, 28, '#3498db')" />
						</view>
						<text class="menu-text">我的订单</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="navigateTo('/pages/address-manage/address-manage')">
						<view class="menu-icon address">
							<component :is="renderIcon(Location, 28, '#e74c3c')" />
						</view>
						<text class="menu-text">收货地址</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="navigateTo('/pages/my-reviews/my-reviews')">
						<view class="menu-icon review">
							<component :is="renderIcon(Star, 28, '#f39c12')" />
						</view>
						<text class="menu-text">我的评价</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">健康管理</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/eye-scan/eye-scan')">
						<view class="menu-icon scan">
							<component :is="renderIcon(Camera, 28, '#27ae60')" />
						</view>
						<text class="menu-text">眼健康分析</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="navigateTo('/pages/health-record-blockchain/health-record-blockchain')">
						<view class="menu-icon blockchain">
							<component :is="renderIcon(Connection, 28, '#9b59b6')" />
						</view>
						<text class="menu-text">眼健康数据</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="navigateTo('/pages/ai-recommend/ai-recommend')">
						<view class="menu-icon ai">
							<component :is="renderIcon(MagicStick, 28, '#3498db')" />
						</view>
						<text class="menu-text">AI智能推荐</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">服务支持</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/customer-service/customer-service')">
						<view class="menu-icon service">
							<component :is="renderIcon(ChatDotRound, 28, '#3498db')" />
						</view>
						<text class="menu-text">客服中心</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="navigateTo('/pages/coupons/coupons')">
						<view class="menu-icon coupon">
							<component :is="renderIcon(Ticket, 28, '#f39c12')" />
						</view>
						<text class="menu-text">优惠券</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="navigateTo('/pages/my-favorites/my-favorites')">
						<view class="menu-icon favorite">
							<component :is="renderIcon(StarFilled, 28, '#e74c3c')" />
						</view>
						<text class="menu-text">我的收藏</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
				</view>
			</view>

			<view class="menu-group">
				<text class="group-title">设置</text>
				<view class="menu-list">
					<view class="menu-item" @click="navigateTo('/pages/multimodal-chat/multimodal-chat')">
						<view class="menu-icon chat">
							<component :is="renderIcon(ChatDotRound, 28, '#3498db')" />
						</view>
						<text class="menu-text">智能助手</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="showSettings">
						<view class="menu-icon settings">
							<component :is="renderIcon(Setting, 28, '#666')" />
						</view>
						<text class="menu-text">设置</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
					<view class="menu-item" @click="showAbout">
						<view class="menu-icon about">
							<component :is="renderIcon(InfoFilled, 28, '#3498db')" />
						</view>
						<text class="menu-text">关于我们</text>
						<component :is="renderIcon(Right, 20, '#ccc')" class="menu-arrow" />
					</view>
				</view>
			</view>
		</view>

		<!-- 退出登录 -->
		<view class="logout-section">
			<view class="logout-item" @click="logout">
				<view class="logout-icon-wrapper">
					<component :is="renderIcon(CircleClose, 28, '#e74c3c')" />
				</view>
				<text class="logout-text">退出登录</text>
			</view>
		</view>
		
		<!-- 自定义底部导航栏 -->
		<custom-tabbar />
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, h } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'
// ElementPlus 图标
import { Edit, Box, Location, Star, Connection, MagicStick, ChatDotRound, Ticket, StarFilled, Setting, InfoFilled, Right, Document, ShoppingBag, Collection, Discount, SwitchButton, CircleClose, Camera } from '@element-plus/icons-vue'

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
const userInfo = reactive({
	id: '123456789',
	nickname: '用户昵称',
	avatar: '/static/images/avatar.jpg',
	backgroundImage: '',
	level: 'VIP会员'
})

const userStats = reactive({
	healthRecords: 0,
	orders: 0,
	favorites: 0,
	coupons: 0
})

// 是否正在修改背景图
const isChangingBg = ref(false)

// 添加加载状态控制
const isLoadingStats = ref(false)
const lastLoadTime = ref(0)
const isLoadingUserInfo = ref(false)
const lastLoadUserInfoTime = ref(0)
const lastUserInfoUpdateTime = ref(0)

// 方法
const editProfile = () => {
	console.log('跳转到编辑用户信息页面')
	navigation.navigateTo('/pages/edit-profile/edit-profile')
}

const navigateTo = (url) => {
	navigation.navigateTo(url)
}

// 按需加载的导航方法
const navigateToHealthRecord = async () => {
	console.log('点击健康档案，按需加载数据')
	await loadHealthRecordCount()
	navigation.navigateTo('/pages/health-record/health-record')
}

const navigateToOrders = async () => {
	console.log('点击订单数量，按需加载数据')
	await loadOrderCount()
	navigation.navigateTo('/pages/my-orders/my-orders')
}

const navigateToFavorites = async () => {
	console.log('点击收藏商品，按需加载数据')
	await loadFavoriteCount()
	navigation.navigateTo('/pages/my-favorites/my-favorites')
}

const navigateToCoupons = async () => {
	console.log('点击优惠券，按需加载数据')
	await loadCouponCount()
	navigation.navigateTo('/pages/coupons/coupons')
}

const navigateToVisionTest = () => {
	console.log('点击健康档案')
	uni.navigateTo({
		url: '/pages/health-record/health-record'
	})
}

const showSettings = () => {
	navigation.navigateTo('/pages/account-settings/account-settings')
}

const showAbout = () => {
	uni.showModal({
		title: '关于我们',
		content: 'EyeHealth v1.0.0\n\n致力于守护您的眼部健康',
		showCancel: false
	})
}

const logout = async () => {
	uni.showModal({
		title: '确认退出',
		content: '确定要退出登录吗？',
		success: async (res) => {
			if (res.confirm) {
				uni.showLoading({ title: '退出中...', mask: true })
				
				try {
					// 清除登录信息
					uni.removeStorageSync('token')
					uni.removeStorageSync('userInfo')
					
					// 清除钱包相关数据
					uni.removeStorageSync('walletAddress')
					uni.removeStorageSync('loginType')
					
					// #ifdef H5
					// 断开 WalletConnect 连接并清除浏览器缓存
					try {
						const { walletConnection } = await import('../../utils/wallet-connection-uniapp.js')
						if (walletConnection) {
							await walletConnection.disconnect()
							console.log('✅ WalletConnect 连接已断开')
						}
					} catch (error) {
						console.warn('断开 WalletConnect 连接失败:', error)
					}
					
					// 清除浏览器 localStorage 中的 WalletConnect 缓存
					// #ifdef H5
					try {
						if (typeof window !== 'undefined' && window.localStorage) {
							// 清除 WalletConnect v1 和 v2 的缓存
							window.localStorage.removeItem('walletconnect')
							window.localStorage.removeItem('walletconnect@2')
							// 清除 Wagmi 的缓存
							const wagmiKeys = Object.keys(window.localStorage).filter(key => 
								key.startsWith('wagmi') || key.startsWith('wc@')
							)
							wagmiKeys.forEach(key => {
								window.localStorage.removeItem(key)
							})
							console.log('✅ WalletConnect 浏览器缓存已清除')
						}
					} catch (error) {
						console.warn('清除 WalletConnect 浏览器缓存失败:', error)
					}
					// #endif
					// #endif
					
					console.log('✅ 已清除所有登录数据和钱包数据')
					
					uni.hideLoading()
					uni.showToast({
						title: '已退出登录',
						icon: 'success'
					})
					
					// 跳转到登录页
					setTimeout(() => {
						uni.reLaunch({
							url: '/pages/login/login'
						})
					}, 1500)
				} catch (error) {
					uni.hideLoading()
					console.error('退出登录失败:', error)
					uni.showToast({
						title: '退出登录失败',
						icon: 'none'
					})
				}
			}
		}
	})
}

// 生命周期
onMounted(async () => {
	// 检查登录状态（异步）
	const isLoggedIn = await checkLoginAndRedirect(false)
	console.log('onMounted - 登录状态检查结果:', isLoggedIn)
	
	if (!isLoggedIn) {
		// 未登录，会跳转到登录页
		console.log('onMounted - 用户未登录，准备跳转到登录页')
		return
	}
	
	// 首次加载用户信息和统计数据（强制刷新）
	loadUserInfo(true)
	loadUserStats(true)
})

// 页面显示时自动刷新数据面板
onShow(async () => {
	console.log('个人中心页面显示，自动刷新数据面板')
	
	// 检查登录状态（异步）
	const isLoggedIn = await checkLoginAndRedirect(false)
	console.log('登录状态检查结果:', isLoggedIn)
	
	if (!isLoggedIn) {
		// 未登录，会跳转到登录页
		console.log('用户未登录，准备跳转到登录页')
		return
	}
	
	// 每次进入页面都强制刷新用户信息和统计数据
	console.log('自动刷新用户信息和统计数据')
	loadUserInfo(true)
	loadUserStats(true)
})

const loadUserInfo = async (forceRefresh = false) => {
	// 防止重复请求
	if (isLoadingUserInfo.value) {
		console.log('用户信息正在加载中，跳过重复请求')
		return
	}
	
	// 如果不是强制刷新，检查是否需要重新加载（3分钟内不重复加载）
	const now = Date.now()
	if (!forceRefresh && now - lastLoadUserInfoTime.value < 3 * 60 * 1000) {
		console.log('用户信息加载时间间隔太短，跳过重复请求')
		return
	}
	
	try {
		isLoadingUserInfo.value = true
		lastLoadUserInfoTime.value = now
		console.log('开始加载用户信息...')
		
		// 先从本地存储获取用户信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, {
				id: storedUserInfo.id,
				nickname: storedUserInfo.nickname || '用户',
				avatar: storedUserInfo.avatar || '/static/images/avatar.jpg',
				backgroundImage: storedUserInfo.backgroundImage || '',
				level: storedUserInfo.level || 'VIP会员'
			})
		}
		
		// 然后从服务器获取最新信息（不显示错误提示，使用本地数据作为后备）
		const response = await api.user.getUserInfo({
			showError: false, // 不显示错误提示，静默失败
			loading: false // 不显示loading，因为已经有本地数据
		})
		const userData = response?.data
		
		// 更新用户信息，包括背景图
		if (userData) {
			Object.assign(userInfo, {
				id: userData.id,
				nickname: userData.nickname || '用户',
				avatar: userData.avatar || '/static/images/avatar.jpg',
				backgroundImage: userData.backgroundImage || '',
				level: userData.level || 'VIP会员'
			})
		}
		
		// 保存服务器返回的完整用户信息
		uni.setStorageSync('userInfo', userData)
		
		console.log('用户信息加载完成:', userData)
		
	} catch (error) {
		console.error('获取用户信息失败:', error)
		// 如果获取失败，使用本地存储的信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, {
				id: storedUserInfo.id,
				nickname: storedUserInfo.nickname || '用户',
				avatar: storedUserInfo.avatar || '/static/images/avatar.jpg',
				backgroundImage: storedUserInfo.backgroundImage || '',
				level: storedUserInfo.level || 'VIP会员'
			})
		}
	} finally {
		isLoadingUserInfo.value = false
	}
}

// 统一的用户统计数据加载方法
const loadUserStats = async (forceRefresh = false) => {
	// 防止重复请求
	if (isLoadingStats.value) {
		console.log('统计数据正在加载中，跳过重复请求')
		return
	}
	
	// 如果不是强制刷新，检查是否需要重新加载（5分钟内不重复加载）
	const now = Date.now()
	if (!forceRefresh && now - lastLoadTime.value < 5 * 60 * 1000) {
		console.log('统计数据加载时间间隔太短，跳过重复请求')
		return
	}
	
	try {
		isLoadingStats.value = true
		lastLoadTime.value = now
		console.log(forceRefresh ? '开始强制刷新用户统计数据...' : '开始加载用户统计数据...')
		
		const response = await api.user.getUserStats({
			showError: false, // 不显示错误提示，静默失败
			loading: false // 不显示loading
		})
		console.log('用户统计数据API响应:', response)
		
		if (response.data) {
			userStats.healthRecords = response.data.healthRecords || 0
			userStats.orders = response.data.orders || 0
			userStats.favorites = response.data.favorites || 0
			userStats.coupons = response.data.coupons || 0
			
			console.log('用户统计数据加载完成:', userStats)
		}
		
	} catch (error) {
		console.error('加载用户统计数据失败:', error)
		// 如果获取失败，保持默认值
	} finally {
		isLoadingStats.value = false
	}
}

// 按需加载各项统计数据（保留原有方法，但调用统一接口）
const loadHealthRecordCount = async () => {
	await loadUserStats(true)
}

const loadOrderCount = async () => {
	await loadUserStats(true)
}

const loadFavoriteCount = async () => {
	await loadUserStats(true)
}

const loadCouponCount = async () => {
	await loadUserStats(true)
}

// 修改背景图
const changeBackgroundImage = async () => {
	if (isChangingBg.value) return
	
	try {
		isChangingBg.value = true
		
		// 选择图片
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],  // 使用压缩模式
			sourceType: ['album', 'camera'],
			success: async (res) => {
				const tempFilePath = res.tempFilePaths[0]
				console.log('选择的背景图:', tempFilePath)
				
				// 检查文件大小（5MB限制）
				uni.getFileInfo({
					filePath: tempFilePath,
					success: (fileInfo) => {
						const maxSize = 5 * 1024 * 1024 // 5MB
						if (fileInfo.size > maxSize) {
							uni.showToast({
								title: '图片太大，请选择小于5MB的图片',
								icon: 'none',
								duration: 2000
							})
							isChangingBg.value = false
							return
						}
						
						// 继续上传流程
						uploadBackgroundImage(tempFilePath)
					},
					fail: (error) => {
						console.error('获取文件信息失败:', error)
						// 如果获取失败，直接尝试上传
						uploadBackgroundImage(tempFilePath)
					}
				})
			},
			fail: (error) => {
				console.error('选择图片失败:', error)
				uni.showToast({
					title: '选择图片失败',
					icon: 'none'
				})
				isChangingBg.value = false
			}
		})
	} catch (error) {
		console.error('修改背景图失败:', error)
		isChangingBg.value = false
	}
}

// 上传背景图的独立函数
const uploadBackgroundImage = async (tempFilePath) => {
	// 显示上传提示
	uni.showLoading({
		title: '上传中...',
		mask: true
	})
	
	try {
		// 上传图片到服务器
		const uploadResult = await api.upload.uploadImage(tempFilePath, 'backgrounds')
		
		if (uploadResult.code === 200) {
			// 获取图片URL，可能在不同字段中
			let imageUrl = ''
			if (uploadResult.data) {
				if (typeof uploadResult.data === 'string') {
					imageUrl = uploadResult.data
				} else if (uploadResult.data.url) {
					imageUrl = uploadResult.data.url
				} else if (uploadResult.data.data && uploadResult.data.data.url) {
					imageUrl = uploadResult.data.data.url
				}
			}
			
			if (!imageUrl) {
				throw new Error('未获取到图片URL')
			}
			
			console.log('背景图上传成功:', imageUrl)
			
			// 更新用户信息中的背景图（排除前端特有的 level 字段）
			const { level, ...userDataWithoutLevel } = userInfo
			const updateData = {
				...userDataWithoutLevel,
				backgroundImage: imageUrl
			}
			
			// 调用更新接口
			const updateResult = await api.user.updateUserInfo(updateData)
			
			if (updateResult.code === 200) {
				// 更新本地用户信息
				userInfo.backgroundImage = imageUrl
				
				// 更新本地存储
				const storedUserInfo = uni.getStorageSync('userInfo')
				if (storedUserInfo) {
					storedUserInfo.backgroundImage = imageUrl
					uni.setStorageSync('userInfo', storedUserInfo)
				}
				
				uni.showToast({
					title: '背景图更换成功',
					icon: 'success'
				})
			} else {
				throw new Error(updateResult.message || '更新失败')
			}
		} else {
			throw new Error(uploadResult.message || '上传失败')
		}
	} catch (error) {
		console.error('上传或更新背景图失败:', error)
		let errorMsg = '操作失败，请重试'
		
		// 判断是否是文件大小超限错误
		if (error.message && error.message.includes('size') || 
		    error.message && error.message.includes('大小')) {
			errorMsg = '图片太大，请选择小于5MB的图片'
		} else if (error.message) {
			errorMsg = error.message
		}
		
		uni.showToast({
			title: errorMsg,
			icon: 'none',
			duration: 2000
		})
	} finally {
		uni.hideLoading()
		isChangingBg.value = false
	}
}

// 计算属性：用户头部样式（包含背景图）
const userHeaderStyle = computed(() => {
	if (userInfo.backgroundImage) {
		return {
			backgroundImage: `url(${userInfo.backgroundImage})`,
			backgroundSize: 'cover',
			backgroundPosition: 'center',
			backgroundRepeat: 'no-repeat'
		}
	}
	// 如果没有背景图，使用透明或浅色背景
	return {
		background: 'transparent'
	}
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
}

/* 用户信息头部 */
.user-header {
	padding: 50rpx 40rpx 40rpx;
	color: white;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.1);
	animation: fadeInDown 0.6s ease-out;
	position: relative;
	overflow: hidden;
	min-height: 300rpx;
	filter: brightness(1.1);
}

.header-overlay {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.15);
	z-index: 1;
}

/* 文字遮罩层 - 增强文字可读性，但保持背景亮度 */
.text-overlay {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: linear-gradient(to bottom, 
		rgba(0, 0, 0, 0.15) 0%, 
		rgba(0, 0, 0, 0.1) 50%, 
		rgba(0, 0, 0, 0.2) 100%);
	z-index: 1;
	pointer-events: none;
}

/* 背景亮度增强 */
.user-header::after {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(255, 255, 255, 0.1);
	z-index: 0;
	pointer-events: none;
	mix-blend-mode: overlay;
}

.change-bg-hint {
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	z-index: 3;
	display: flex;
	align-items: center;
	gap: 8rpx;
	padding: 12rpx 24rpx;
	background: rgba(0, 0, 0, 0.6);
	border-radius: 40rpx;
	backdrop-filter: blur(10rpx);
	opacity: 0;
	transition: opacity 0.3s ease;
	pointer-events: none;
}

.user-header:active .change-bg-hint,
.user-header:hover .change-bg-hint {
	opacity: 1;
}

.hint-icon {
	flex-shrink: 0;
}

.hint-text {
	font-size: 24rpx;
	color: #ffffff;
	text-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.5);
}

.user-header .header-title,
.user-header .user-info-wrapper,
.user-header .edit-btn,
.user-header .user-info,
.user-header .user-details {
	position: relative;
	z-index: 2;
}

/* 确保所有文字元素在遮罩层之上 */
.user-header .user-name,
.user-header .user-id,
.user-header .level-text {
	position: relative;
	z-index: 2;
}

.user-info-wrapper {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.user-info {
	display: flex;
	align-items: center;
	flex: 1;
}

.user-avatar {
	width: 120rpx;
	height: 120rpx;
	border-radius: 50%;
	background-color: rgba(255, 255, 255, 0.2);
	margin-right: 30rpx;
}

.user-details {
	flex: 1;
}

.user-name {
	font-size: 36rpx;
	font-weight: bold;
	margin-bottom: 10rpx;
	display: block;
	text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.5), 0 0 4rpx rgba(0, 0, 0, 0.3);
	position: relative;
	z-index: 2;
}

.user-id {
	font-size: 24rpx;
	opacity: 1;
	margin-bottom: 15rpx;
	display: block;
	text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.5), 0 0 4rpx rgba(0, 0, 0, 0.3);
	position: relative;
	z-index: 2;
}

.user-level {
	background-color: rgba(255, 255, 255, 0.3);
	backdrop-filter: blur(10rpx);
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	display: inline-block;
	border: 1rpx solid rgba(255, 255, 255, 0.2);
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.2);
	position: relative;
	z-index: 2;
}

.level-text {
	font-size: 22rpx;
	text-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.3);
}

.edit-btn {
	width: 60rpx;
	height: 60rpx;
	background-color: rgba(255, 255, 255, 0.25);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.3s ease;
	border: 2rpx solid rgba(255, 255, 255, 0.3);
}

.edit-btn:active {
	transform: scale(0.95);
	background-color: rgba(255, 255, 255, 0.35);
}

.edit-btn .icon-svg {
	color: #ffffff !important;
}

/* 统计数据 */
.stats-section {
	padding: 20rpx 20rpx;
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.2s both;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
	border-radius: 24rpx;
	margin-top: -30rpx;
	position: relative;
	z-index: 10;
}

.stats-grid {
	display: flex;
	gap: 15rpx;
}

.stats-grid > .stat-item {
	flex: 1;
	min-width: 0;
}

.stat-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 20rpx 10rpx;
	border-radius: 20rpx;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	position: relative;
	overflow: hidden;
	cursor: pointer;
}

.stat-item::before {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	opacity: 0;
	transition: opacity 0.3s ease;
	z-index: 0;
}

.stat-item:active {
	transform: translateY(-4rpx) scale(0.98);
}

.stat-item:active::before {
	opacity: 1;
}

.stat-item-1 {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(52, 152, 219, 0.05) 100%);
	border: 2rpx solid rgba(52, 152, 219, 0.2);
}

.stat-item-1::before {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.15) 0%, rgba(52, 152, 219, 0.08) 100%);
}

.stat-item-2 {
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.1) 0%, rgba(231, 76, 60, 0.05) 100%);
	border: 2rpx solid rgba(231, 76, 60, 0.2);
}

.stat-item-2::before {
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.15) 0%, rgba(231, 76, 60, 0.08) 100%);
}

.stat-item-3 {
	background: linear-gradient(135deg, rgba(243, 156, 18, 0.1) 0%, rgba(243, 156, 18, 0.05) 100%);
	border: 2rpx solid rgba(243, 156, 18, 0.2);
}

.stat-item-3::before {
	background: linear-gradient(135deg, rgba(243, 156, 18, 0.15) 0%, rgba(243, 156, 18, 0.08) 100%);
}

.stat-item-4 {
	background: linear-gradient(135deg, rgba(155, 89, 182, 0.1) 0%, rgba(155, 89, 182, 0.05) 100%);
	border: 2rpx solid rgba(155, 89, 182, 0.2);
}

.stat-item-4::before {
	background: linear-gradient(135deg, rgba(155, 89, 182, 0.15) 0%, rgba(155, 89, 182, 0.08) 100%);
}

.stat-icon-wrapper {
	width: 56rpx;
	height: 56rpx;
	border-radius: 14rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 10rpx;
	position: relative;
	z-index: 1;
	transition: all 0.3s ease;
	flex-shrink: 0;
}

.stat-item-1 .stat-icon-wrapper {
	background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
}

.stat-item-2 .stat-icon-wrapper {
	background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
	box-shadow: 0 4rpx 12rpx rgba(231, 76, 60, 0.3);
}

.stat-item-3 .stat-icon-wrapper {
	background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
	box-shadow: 0 4rpx 12rpx rgba(243, 156, 18, 0.3);
}

.stat-item-4 .stat-icon-wrapper {
	background: linear-gradient(135deg, #9b59b6 0%, #8e44ad 100%);
	box-shadow: 0 4rpx 12rpx rgba(155, 89, 182, 0.3);
}

.stat-item:active .stat-icon-wrapper {
	transform: scale(1.1) rotate(5deg);
}

.stat-icon-wrapper .icon-svg {
	color: #ffffff !important;
}

.stat-content {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	width: 100%;
	position: relative;
	z-index: 1;
}

.stat-number {
	font-size: 30rpx;
	font-weight: 700;
	display: block;
	margin-bottom: 4rpx;
	transition: all 0.3s ease;
	background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
	text-align: center;
	line-height: 1.2;
}

.stat-item-1 .stat-number {
	background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
}

.stat-item-2 .stat-number {
	background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
}

.stat-item-3 .stat-number {
	background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
}

.stat-item-4 .stat-number {
	background: linear-gradient(135deg, #9b59b6 0%, #8e44ad 100%);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
}

.stat-item:active .stat-number {
	transform: scale(1.05);
}

.stat-label {
	font-size: 20rpx;
	color: #666;
	font-weight: 500;
	transition: color 0.3s ease;
	display: block;
	text-align: center;
	line-height: 1.2;
}

.stat-item:active .stat-label {
	color: #333;
}

/* 功能菜单 */
.menu-section {
	padding: 0 30rpx;
}

.menu-group {
	margin-bottom: 30rpx;
	animation: fadeInUp 0.6s ease-out both;
}

.menu-group:nth-child(1) { animation-delay: 0.3s; }
.menu-group:nth-child(2) { animation-delay: 0.4s; }
.menu-group:nth-child(3) { animation-delay: 0.5s; }
.menu-group:nth-child(4) { animation-delay: 0.6s; }

.group-title {
	font-size: 28rpx;
	color: #666;
	margin-bottom: 20rpx;
	padding-left: 10rpx;
	font-weight: 500;
}

.menu-list {
	background-color: white;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
}

.menu-item {
	display: flex;
	align-items: center;
	padding: 28rpx 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	transition: all 0.3s ease;
	position: relative;
	overflow: hidden;
}

.menu-item::before {
	content: '';
	position: absolute;
	top: 0;
	left: -100%;
	width: 100%;
	height: 100%;
	background: linear-gradient(90deg, transparent, rgba(39, 174, 96, 0.05), transparent);
	transition: left 0.4s ease;
}

.menu-item:active::before {
	left: 100%;
}

.menu-item:active {
	background-color: #f8f9fa;
	transform: translateX(4rpx);
}

.menu-item:last-child {
	border-bottom: none;
}

.menu-icon {
	width: 64rpx;
	height: 64rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 24rpx;
	transition: all 0.3s ease;
	position: relative;
	z-index: 1;
}

.menu-icon.order {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(93, 173, 226, 0.05) 100%);
}

.menu-icon.address {
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.1) 0%, rgba(236, 112, 99, 0.05) 100%);
}

.menu-icon.review {
	background: linear-gradient(135deg, rgba(243, 156, 18, 0.1) 0%, rgba(241, 196, 15, 0.05) 100%);
}

.menu-icon.blockchain {
	background: linear-gradient(135deg, rgba(155, 89, 182, 0.1) 0%, rgba(142, 68, 173, 0.05) 100%);
}

.menu-icon.scan {
	background: linear-gradient(135deg, rgba(39, 174, 96, 0.1) 0%, rgba(46, 204, 113, 0.05) 100%);
}

.menu-icon.ai {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(93, 173, 226, 0.05) 100%);
}

.menu-icon.service {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(93, 173, 226, 0.05) 100%);
}

.menu-icon.coupon {
	background: linear-gradient(135deg, rgba(243, 156, 18, 0.1) 0%, rgba(241, 196, 15, 0.05) 100%);
}

.menu-icon.favorite {
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.1) 0%, rgba(236, 112, 99, 0.05) 100%);
}

.menu-icon.chat {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(93, 173, 226, 0.05) 100%);
}

.menu-icon.settings {
	background: linear-gradient(135deg, rgba(102, 102, 102, 0.1) 0%, rgba(149, 165, 166, 0.05) 100%);
}

.menu-icon.about {
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(93, 173, 226, 0.05) 100%);
}

.menu-icon .icon-svg {
	transition: transform 0.3s ease;
}

.menu-item:active .menu-icon .icon-svg {
	transform: scale(1.1);
}

.menu-text {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	transition: color 0.3s ease;
	position: relative;
	z-index: 1;
}

.menu-item:active .menu-text {
	color: #27ae60;
}

.menu-arrow {
	display: flex;
	align-items: center;
	justify-content: center;
	transition: transform 0.3s ease;
	position: relative;
	z-index: 1;
}

.menu-item:active .menu-arrow {
	transform: translateX(4rpx);
}

.menu-arrow .icon-svg {
	color: #ccc !important;
	transition: color 0.3s ease;
}

.menu-item:active .menu-arrow .icon-svg {
	color: #27ae60 !important;
}

/* 退出登录 */
.logout-section {
	padding: 0 30rpx;
	margin-bottom: 40rpx;
}

.logout-item {
	display: flex;
	align-items: center;
	padding: 30rpx 40rpx;
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.08) 0%, rgba(231, 76, 60, 0.03) 100%);
	border-radius: 20rpx;
	border: 2rpx solid rgba(231, 76, 60, 0.15);
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	position: relative;
	overflow: hidden;
	cursor: pointer;
}

.logout-item::before {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.12) 0%, rgba(231, 76, 60, 0.06) 100%);
	opacity: 0;
	transition: opacity 0.3s ease;
	z-index: 0;
}

.logout-item:active {
	transform: translateY(-2rpx);
	border-color: rgba(231, 76, 60, 0.3);
	box-shadow: 0 4rpx 16rpx rgba(231, 76, 60, 0.15);
}

.logout-item:active::before {
	opacity: 1;
}

.logout-icon-wrapper {
	width: 60rpx;
	height: 60rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.15) 0%, rgba(231, 76, 60, 0.1) 100%);
	margin-right: 24rpx;
	position: relative;
	z-index: 1;
	transition: all 0.3s ease;
	flex-shrink: 0;
}

.logout-item:active .logout-icon-wrapper {
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.25) 0%, rgba(231, 76, 60, 0.15) 100%);
	transform: scale(1.1);
}

.logout-icon-wrapper .icon-svg {
	transition: transform 0.3s ease;
}

.logout-item:active .logout-icon-wrapper .icon-svg {
	transform: rotate(180deg);
}

.logout-text {
	font-size: 30rpx;
	font-weight: 600;
	color: #e74c3c;
	position: relative;
	z-index: 1;
	transition: color 0.3s ease;
}

.logout-item:active .logout-text {
	color: #c0392b;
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
</style>
