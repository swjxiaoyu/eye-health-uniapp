<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<text class="title">账户设置</text>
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
			<text class="edit-btn" @click="editAvatar">编辑</text>
		</view>

		<!-- 设置列表 -->
		<view class="settings-list">
			<view class="setting-group">
				<text class="group-title">个人信息</text>
				<view class="setting-items">
					<view class="setting-item" @click="editNickname">
						<text class="setting-label">昵称</text>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.nickname }}</text>
							<text class="arrow">></text>
						</view>
					</view>
					<view class="setting-item" @click="editPhone">
						<text class="setting-label">手机号</text>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.phone }}</text>
							<text class="arrow">></text>
						</view>
					</view>
					<view class="setting-item" @click="editEmail">
						<text class="setting-label">邮箱</text>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.email || '未绑定' }}</text>
							<text class="arrow">></text>
						</view>
					</view>
				</view>
			</view>

			<view class="setting-group">
				<text class="group-title">安全设置</text>
				<view class="setting-items">
					<view class="setting-item" @click="changePassword">
						<text class="setting-label">修改密码</text>
						<view class="setting-value">
							<text class="arrow">></text>
						</view>
					</view>
					<view class="setting-item" @click="bindPhone">
						<text class="setting-label">绑定手机</text>
						<view class="setting-value">
							<text class="value-text">{{ userInfo.phone ? '已绑定' : '未绑定' }}</text>
							<text class="arrow">></text>
						</view>
					</view>
					<view class="setting-item" @click="securitySettings">
						<text class="setting-label">安全设置</text>
						<view class="setting-value">
							<text class="arrow">></text>
						</view>
					</view>
				</view>
			</view>

			<view class="setting-group">
				<text class="group-title">账户管理</text>
				<view class="setting-items">
					<view class="setting-item" @click="accountStatus">
						<text class="setting-label">账户状态</text>
						<view class="setting-value">
							<text class="status-text active">正常</text>
							<text class="arrow">></text>
						</view>
					</view>
					<view class="setting-item" @click="dataExport">
						<text class="setting-label">数据导出</text>
						<view class="setting-value">
							<text class="arrow">></text>
						</view>
					</view>
					<view class="setting-item" @click="deleteAccount">
						<text class="setting-label">注销账户</text>
						<view class="setting-value">
							<text class="danger-text">注销</text>
							<text class="arrow">></text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 编辑昵称弹窗 -->
		<uni-popup ref="nicknamePopup" type="center">
			<view class="edit-popup">
				<view class="popup-header">
					<text class="popup-title">修改昵称</text>
					<text class="close-btn" @click="closeNicknamePopup">✕</text>
				</view>
				<view class="popup-content">
					<input 
						v-model="editForm.nickname" 
						placeholder="请输入新昵称" 
						class="edit-input"
						:maxlength="20"
					/>
					<text class="char-count">{{ editForm.nickname.length }}/20</text>
				</view>
				<view class="popup-actions">
					<button class="cancel-btn" @click="closeNicknamePopup">取消</button>
					<button class="confirm-btn" @click="saveNickname">确定</button>
				</view>
			</view>
		</uni-popup>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'

// 响应式数据
const userInfo = reactive({
	id: '123456789',
	nickname: '用户昵称',
	phone: '138****8000',
	email: '',
	avatar: '/static/images/avatar.jpg'
})

const editForm = reactive({
	nickname: ''
})

// 方法
const editAvatar = () => {
	uni.chooseImage({
		count: 1,
		sourceType: ['album', 'camera'],
		success: (res) => {
			userInfo.avatar = res.tempFilePaths[0]
			uni.showToast({
				title: '头像更新成功',
				icon: 'success'
			})
		}
	})
}

const editNickname = () => {
	editForm.nickname = userInfo.nickname
	uni.$refs.nicknamePopup.open()
}

const closeNicknamePopup = () => {
	uni.$refs.nicknamePopup.close()
}

const saveNickname = () => {
	if (!editForm.nickname.trim()) {
		uni.showToast({
			title: '请输入昵称',
			icon: 'none'
		})
		return
	}
	
	userInfo.nickname = editForm.nickname
	uni.$refs.nicknamePopup.close()
	
	uni.showToast({
		title: '昵称修改成功',
		icon: 'success'
	})
}

const editPhone = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const editEmail = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const changePassword = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const bindPhone = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const securitySettings = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const accountStatus = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const dataExport = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const deleteAccount = () => {
	uni.showModal({
		title: '确认注销',
		content: '注销账户后将无法恢复，确定要继续吗？',
		confirmColor: '#e74c3c',
		success: (res) => {
			if (res.confirm) {
				uni.showToast({
					title: '功能开发中',
					icon: 'none'
				})
			}
		}
	})
}

// 生命周期
onMounted(() => {
	// 加载用户信息
	loadUserInfo()
})

const loadUserInfo = () => {
	// 模拟加载用户信息
	console.log('加载用户信息')
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

/* 头部 */
.header {
	padding: 30rpx;
	background-color: white;
	text-align: center;
	border-bottom: 1rpx solid #eee;
}

.title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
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

.edit-btn {
	font-size: 26rpx;
	color: #27ae60;
	padding: 16rpx 32rpx;
	border: 2rpx solid #27ae60;
	border-radius: 50rpx;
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

.setting-label {
	font-size: 28rpx;
	color: #333;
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
	background-color: #e8f5e8;
	color: #27ae60;
}

.danger-text {
	font-size: 26rpx;
	color: #e74c3c;
}

.arrow {
	font-size: 24rpx;
	color: #ccc;
}

/* 编辑弹窗 */
.edit-popup {
	background-color: white;
	border-radius: 20rpx;
	padding: 40rpx;
	width: 600rpx;
}

.popup-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 40rpx;
}

.popup-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.close-btn {
	font-size: 32rpx;
	color: #999;
	padding: 10rpx;
}

.popup-content {
	margin-bottom: 40rpx;
}

.edit-input {
	width: 100%;
	padding: 24rpx;
	border: 2rpx solid #e9ecef;
	border-radius: 10rpx;
	font-size: 28rpx;
	background-color: #f8f9fa;
}

.char-count {
	font-size: 22rpx;
	color: #999;
	margin-top: 10rpx;
	text-align: right;
	display: block;
}

.popup-actions {
	display: flex;
	gap: 20rpx;
}

.cancel-btn {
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
</style>
