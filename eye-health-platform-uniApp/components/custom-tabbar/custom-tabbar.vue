<template>
	<view class="custom-tabbar">
		<view 
			v-for="(item, index) in tabList" 
			:key="index"
			class="tab-item"
			:class="{ active: currentPath === item.pagePath }"
			@click="handleTabClick(item.pagePath)"
		>
			<view class="tab-icon">
				<component :is="renderIcon(getIconComponent(item.pagePath))" />
			</view>
			<text class="tab-text">{{ item.text }}</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, h, nextTick } from 'vue'
import { onShow } from '@dcloudio/uni-app'
// ElementPlus 图标
import { HomeFilled, ShoppingCart, Folder, User, Service } from '@element-plus/icons-vue'

// Tab 列表配置
const tabList = [
	{
		pagePath: 'pages/index/index',
		text: '首页'
	},
	{
		pagePath: 'pages/mall/mall',
		text: '商城'
	},
	{
		pagePath: 'pages/multimodal-chat/multimodal-chat',
		text: '智能助手'
	},
	{
		pagePath: 'pages/health-record/health-record',
		text: '档案'
	},
	{
		pagePath: 'pages/profile/profile',
		text: '我的'
	}
]

const currentPath = ref('')
const isSwitching = ref(false) // 防止重复点击

// 根据路径获取对应的图标组件
const getIconComponent = (pagePath) => {
	const iconMap = {
		'pages/index/index': HomeFilled,
		'pages/mall/mall': ShoppingCart,
		'pages/multimodal-chat/multimodal-chat': Service,
		'pages/health-record/health-record': Folder,
		'pages/profile/profile': User
	}
	return iconMap[pagePath] || HomeFilled
}

// 图标渲染函数
const renderIcon = (IconComponent) => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: '44rpx', 
			height: '44rpx',
			fill: 'currentColor'
		} 
	})
}

// 处理 Tab 点击
const handleTabClick = (pagePath) => {
	// 如果已经是当前页面，不执行任何操作
	if (currentPath.value === pagePath) {
		return
	}
	
	// 如果正在切换中，忽略点击
	if (isSwitching.value) {
		return
	}
	
	// 立即更新当前路径，避免闪烁
	currentPath.value = pagePath
	isSwitching.value = true
	
	// 执行页面切换
	uni.switchTab({
		url: `/${pagePath}`,
		success: () => {
			// 切换成功后，延迟重置状态
			setTimeout(() => {
				isSwitching.value = false
				// 确保路径正确
				updateCurrentPath()
			}, 100)
		},
		fail: () => {
			// 切换失败，恢复原路径
			isSwitching.value = false
			updateCurrentPath()
		}
	})
}

// 获取当前页面路径
const getCurrentPath = () => {
	const pages = getCurrentPages()
	const currentPage = pages[pages.length - 1]
	if (currentPage) {
		const route = currentPage.route || ''
		// 移除开头的斜杠（如果存在）
		return route.startsWith('/') ? route.substring(1) : route
	}
	return ''
}

// 更新当前路径
const updateCurrentPath = () => {
	const path = getCurrentPath()
	if (path) {
		currentPath.value = path
	}
}

onMounted(() => {
	// 延迟初始化，确保页面已完全加载
	nextTick(() => {
		updateCurrentPath()
	})
})

onShow(() => {
	// 使用 nextTick 确保页面状态已更新
	nextTick(() => {
		updateCurrentPath()
	})
})
</script>

<style scoped>
.custom-tabbar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	display: flex;
	align-items: center;
	justify-content: space-around;
	height: 100rpx;
	background-color: #ffffff;
	border-top: 1rpx solid #e5e5e5;
	padding-bottom: env(safe-area-inset-bottom);
	z-index: 9999;
	box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
	/* 防止点击穿透 */
	-webkit-tap-highlight-color: transparent;
}

.tab-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	flex: 1;
	padding: 10rpx 0;
	cursor: pointer;
	/* 优化过渡效果 */
	transition: opacity 0.15s ease;
	/* 防止点击时的闪烁 */
	-webkit-tap-highlight-color: transparent;
	user-select: none;
}

.tab-icon {
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 6rpx;
	/* 移除过渡，避免闪烁 */
	transition: none;
}

.icon-svg {
	/* 移除过渡，避免闪烁 */
	transition: none;
	fill: currentColor;
	/* 优化渲染性能 */
	will-change: auto;
}

.tab-item .icon-svg {
	color: #999;
	fill: #999;
}

.tab-item.active .icon-svg {
	color: #3498db;
	fill: #3498db;
}

.tab-text {
	font-size: 22rpx;
	color: #999;
	/* 移除过渡，避免闪烁 */
	transition: none;
	font-weight: 400;
}

.tab-item.active .tab-text {
	color: #3498db;
	font-weight: 600;
}

/* 优化点击效果 */
.tab-item:active {
	opacity: 0.6;
	/* 移除缩放，避免闪烁 */
}

/* 禁用状态 */
.tab-item[disabled] {
	opacity: 0.5;
	pointer-events: none;
}
</style>
