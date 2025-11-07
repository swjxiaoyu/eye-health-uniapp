<template>
	<view class="container">
		<!-- AI功能列表 -->
		<scroll-view class="content" scroll-y="true">
			<view class="ai-list">
				<!-- AI聊天 -->
				<view class="ai-item" @click="navigateToChat">
					<view class="ai-avatar">
						<component :is="renderIcon(ChatDotRound, 48, '#3498db')" />
					</view>
					<view class="ai-info">
						<view class="ai-title-row">
							<text class="ai-title">AI眼健康助手</text>
							<view class="ai-tag">eyehealth.com</view>
						</view>
						<text class="ai-description">聊聊新话题，获取专业的眼健康建议和护理指导</text>
					</view>
				</view>

				<!-- AI推荐 -->
				<view class="ai-item" @click="navigateToRecommend">
					<view class="ai-avatar">
						<component :is="renderIcon(MagicStick, 48, '#f39c12')" />
					</view>
					<view class="ai-info">
						<view class="ai-title-row">
							<text class="ai-title">AI智能推荐</text>
							<view class="ai-tag">推荐</view>
						</view>
						<text class="ai-description">基于您的健康档案，为您推荐个性化的护眼产品和护理方案</text>
					</view>
				</view>

				<!-- 眼部症状分析 -->
				<view class="ai-item" @click="navigateToSymptomAnalysis">
					<view class="ai-avatar">
						<component :is="renderIcon(View, 48, '#9b59b6')" />
					</view>
					<view class="ai-info">
						<view class="ai-title-row">
							<text class="ai-title">眼部症状分析</text>
						</view>
						<text class="ai-description">上传眼部照片或描述症状，AI将为您进行专业的症状分析和建议</text>
					</view>
				</view>
			</view>
		</scroll-view>
		
		<!-- 自定义底部导航栏 -->
		<custom-tabbar />
	</view>
</template>

<script setup>
import { h } from 'vue'
// ElementPlus 图标
import { ChatDotRound, MagicStick, View } from '@element-plus/icons-vue'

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

// 跳转到AI聊天
const navigateToChat = (type = 'general') => {
	let url = '/pages/multimodal-chat/multimodal-chat';
	uni.navigateTo({
		url: url
	});
}

// 跳转到AI推荐
const navigateToRecommend = () => {
	uni.navigateTo({
		url: '/pages/ai-recommend/ai-recommend'
	});
}

// 跳转到眼部症状分析
const navigateToSymptomAnalysis = () => {
	uni.navigateTo({
		url: '/pages/eye-scan/eye-scan'
	});
}
</script>

<style scoped>
.container {
	width: 100%;
	min-height: 100vh;
	background-color: #f5f5f5;
	display: flex;
	flex-direction: column;
	padding-bottom: 100rpx;
}

.content {
	flex: 1;
	width: 100%;
}

.ai-list {
	padding: 32rpx;
}

.ai-item {
	display: flex;
	align-items: center;
	padding: 32rpx;
	margin-bottom: 24rpx;
	background-color: #ffffff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
	transition: transform 0.2s, box-shadow 0.2s;
}

.ai-item:active {
	transform: scale(0.98);
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
}

.ai-item:last-child {
	margin-bottom: 0;
}

.ai-avatar {
	width: 96rpx;
	height: 96rpx;
	border-radius: 48rpx;
	background-color: #EBF5FB;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 24rpx;
	flex-shrink: 0;
}

.avatar-image {
	width: 96rpx;
	height: 96rpx;
	border-radius: 48rpx;
}

.icon-svg {
	display: flex;
	align-items: center;
	justify-content: center;
}

.ai-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	min-width: 0;
}

.ai-title-row {
	display: flex;
	align-items: center;
	margin-bottom: 6px;
}

.ai-title {
	font-size: 16px;
	font-weight: 600;
	color: #333333;
	margin-right: 8px;
}

.ai-tag {
	font-size: 11px;
	color: #27ae60;
	background-color: #e8f5e9;
	padding: 2px 8px;
	border-radius: 10px;
}

.ai-description {
	font-size: 13px;
	color: #666666;
	line-height: 1.5;
	overflow: hidden;
	text-overflow: ellipsis;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	line-clamp: 2;
	-webkit-box-orient: vertical;
}
</style>

