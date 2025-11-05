<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">账户设置</text>
			<view class="header-right"></view>
		</view>

		<!-- 用户信息 -->
		<view class="user-section">
			<view class="user-info">
				<image :src="userInfo.avatar" class="user-avatar" mode="aspectFill"></image>
				<view class="user-details">
					<text class="user-name">{{ userInfo.nickname }}</text>
					<text class="user-id">ID: {{ userInfo.id }}</text>
				</view>
			</view>
		</view>

		<!-- 设置列表 -->
		<view class="settings-list">
			<view class="setting-group">
				<text class="group-title">个人信息</text>
				<view class="setting-items">
					<view class="setting-item">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(User, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">昵称</text>
						</view>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.nickname }}</text>
						</view>
					</view>
					<view class="setting-item">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Phone, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">手机号</text>
						</view>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.phone }}</text>
						</view>
					</view>
					<view class="setting-item">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Message, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">邮箱</text>
						</view>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.email || '未绑定' }}</text>
						</view>
					</view>
				</view>
			</view>

			<view class="setting-group">
				<text class="group-title">安全设置</text>
				<view class="setting-items">
					<view class="setting-item">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Lock, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">修改密码</text>
						</view>
						<view class="setting-value">
							<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="arrow" style="transform: rotate(180deg);" />
						</view>
					</view>
					<view class="setting-item">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Phone, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">绑定手机</text>
						</view>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.phone ? '已绑定' : '未绑定' }}</text>
						</view>
					</view>
					<view class="setting-item" @click="securitySettings">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Setting, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">安全设置</text>
						</view>
						<view class="setting-value">
							<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="arrow" style="transform: rotate(180deg);" />
						</view>
					</view>
				</view>
			</view>

			<view class="setting-group">
				<text class="group-title">账户管理</text>
				<view class="setting-items">
					<view class="setting-item" @click="accountStatus">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(InfoFilled, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">账户状态</text>
						</view>
						<view class="setting-value">
							<text class="status-text active">正常</text>
							<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="arrow" style="transform: rotate(180deg);" />
						</view>
					</view>
					<view class="setting-item" @click="dataExport">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Download, 28, '#3498db')" class="setting-icon" />
							<text class="setting-label">数据导出</text>
						</view>
						<view class="setting-value">
							<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="arrow" style="transform: rotate(180deg);" />
						</view>
					</view>
					<view class="setting-item" @click="deleteAccount">
						<view class="setting-label-wrapper">
							<component :is="renderIcon(Delete, 28, '#e74c3c')" class="setting-icon" />
							<text class="setting-label">注销账户</text>
						</view>
						<view class="setting-value">
							<text class="danger-text">注销</text>
							<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="arrow" style="transform: rotate(180deg);" />
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { reactive, onMounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { ArrowLeft, User, Phone, Message, Lock, Setting, InfoFilled, Download, Delete } from '@element-plus/icons-vue'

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
const userInfo = reactive({
	id: '',
	nickname: '',
	phone: '',
	email: '',
	avatar: '/static/images/default-avatar.png'
})

// 方法
const loadUserInfo = async () => {
	try {
		console.log('开始加载用户信息...')
		
		const response = await api.user.getUserInfo()
		console.log('用户信息API响应:', response)
		
		if (response && response.data) {
			Object.assign(userInfo, {
				id: response.data.id || '',
				nickname: response.data.nickname || '用户昵称',
				phone: response.data.phone || '',
				email: response.data.email || '',
				avatar: response.data.avatar || '/static/images/default-avatar.png'
			})
		}
		
		console.log('用户信息加载完成:', userInfo)
		
	} catch (error) {
		console.error('加载用户信息失败:', error)
		// 使用本地存储的用户信息作为备选
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			Object.assign(userInfo, storedUserInfo)
		}
	}
}

const securitySettings = () => {
	navigation.navigateTo('/pages/security-settings/security-settings')
}

const accountStatus = () => {
	uni.showModal({
		title: '账户状态',
		content: '您的账户状态正常，可以正常使用所有功能。',
		showCancel: false,
		confirmText: '我知道了'
	})
}

const dataExport = () => {
	uni.showModal({
		title: '数据导出',
		content: '是否要导出您的个人数据？导出过程可能需要几分钟时间。',
		success: async (res) => {
			if (res.confirm) {
				try {
					uni.showLoading({
						title: '正在导出...'
					})
					
					// 模拟数据导出
					await new Promise(resolve => setTimeout(resolve, 2000))
					
					uni.hideLoading()
					uni.showToast({
						title: '数据导出成功',
						icon: 'success'
					})
				} catch (error) {
					uni.hideLoading()
					uni.showToast({
						title: '导出失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

const deleteAccount = () => {
	uni.showModal({
		title: '确认注销',
		content: '注销账户后将无法恢复，确定要继续吗？',
		confirmColor: '#e74c3c',
		success: async (res) => {
			if (res.confirm) {
				try {
					uni.showLoading({
						title: '正在注销...'
					})
					
					await api.user.deleteAccount()
					
					uni.hideLoading()
					
					// 清除本地数据
					uni.removeStorageSync('userInfo')
					uni.removeStorageSync('token')
					
					// 清除钱包相关数据
					uni.removeStorageSync('walletAddress')
					uni.removeStorageSync('loginType')
					
					console.log('✅ 已清除所有账户数据和钱包数据')
					
					uni.showToast({
						title: '账户注销成功',
						icon: 'success'
					})
					
					// 跳转到登录页面
					setTimeout(() => {
						uni.reLaunch({
							url: '/pages/login/login'
						})
					}, 1500)
					
				} catch (error) {
					uni.hideLoading()
					console.error('注销账户失败:', error)
					uni.showToast({
						title: error.message || '注销失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

// 生命周期
onMounted(() => {
	loadUserInfo()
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
}

/* 用户信息 */
.user-section {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 40rpx 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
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
	background-color: #f8f9fa;
	margin-right: 30rpx;
}

.user-details {
	flex: 1;
}

.user-name {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.user-id {
	font-size: 24rpx;
	color: #999;
}

/* 设置列表 */
.settings-list {
	padding: 0 30rpx;
}

.setting-group {
	margin-bottom: 30rpx;
}

.group-title {
	font-size: 28rpx;
	color: #999;
	margin-bottom: 20rpx;
	padding-left: 10rpx;
}

.setting-items {
	background-color: white;
	border-radius: 20rpx;
	overflow: hidden;
}

.setting-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.setting-item:last-child {
	border-bottom: none;
}

.setting-label-wrapper {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.setting-icon {
	flex-shrink: 0;
}

.setting-label {
	font-size: 28rpx;
	color: #333;
	font-weight: 500;
}

.setting-value {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.value-text {
	font-size: 26rpx;
	color: #666;
}

.status-text {
	font-size: 24rpx;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.status-text.active {
	background-color: #EBF5FB;
	color: #3498db;
}

.danger-text {
	font-size: 26rpx;
	color: #e74c3c;
	font-weight: 500;
}

.arrow {
	flex-shrink: 0;
}
</style>