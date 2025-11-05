<template>
	<view class="custom-tabbar">
		<view 
			v-for="(item, index) in tabList" 
			:key="index"
			class="tab-item"
			:class="{ active: currentPath === item.pagePath }"
			@click="switchTab(item.pagePath)"
		>
			<view class="tab-icon">
				<component :is="renderIcon(getIconComponent(item.pagePath))" />
			</view>
			<text class="tab-text">{{ item.text }}</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { onShow } from '@dcloudio/uni-app'
// ElementPlus 图标
import { HomeFilled, ShoppingCart, Folder, User, ChatDotRound } from '@element-plus/icons-vue'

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
		text: 'AI聊天'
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

// 根据路径获取对应的图标组件
const getIconComponent = (pagePath) => {
	const iconMap = {
		'pages/index/index': HomeFilled,
		'pages/mall/mall': ShoppingCart,
		'pages/multimodal-chat/multimodal-chat': ChatDotRound,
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

// 切换 Tab
const switchTab = (pagePath) => {
	if (currentPath.value === pagePath) {
		return
	}
	uni.switchTab({
		url: `/${pagePath}`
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
	currentPath.value = getCurrentPath()
}

onMounted(() => {
	updateCurrentPath()
})

onShow(() => {
	updateCurrentPath()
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
}

.tab-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	flex: 1;
	padding: 10rpx 0;
	transition: all 0.3s ease;
}

.tab-icon {
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 6rpx;
	transition: all 0.3s ease;
}

.icon-svg {
	transition: all 0.3s ease;
	fill: currentColor;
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
	transition: color 0.3s ease;
	font-weight: 400;
}

.tab-item.active .tab-text {
	color: #3498db;
	font-weight: 600;
}

.tab-item:active {
	opacity: 0.7;
	transform: scale(0.95);
}
</style>
