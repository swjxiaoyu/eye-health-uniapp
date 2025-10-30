<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<text class="back-icon">‹</text>
			</view>
			<text class="title">编辑资料</text>
			<view class="header-right" @click="saveProfile">
				<text class="save-text">保存</text>
			</view>
		</view>
		
		<!-- 用户头像 -->
		<view class="avatar-section">
			<view class="avatar-container" @click="chooseAvatar">
				<image v-if="form.avatar" :src="form.avatar" class="avatar-image" mode="aspectFill"></image>
				<view v-else class="avatar-placeholder">
					<text class="avatar-text">{{ form.nickname ? form.nickname[0] : '用' }}</text>
				</view>
				<view class="avatar-overlay">
					<text class="camera-icon">📷</text>
				</view>
			</view>
			<text class="avatar-tip">点击更换头像</text>
		</view>
		
		<!-- 编辑表单 -->
		<view class="form-section">
			<view class="form-item">
				<text class="form-label">昵称</text>
				<input 
					v-model="form.nickname" 
					class="form-input" 
					placeholder="请输入昵称"
					maxlength="20"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">手机号</text>
				<input 
					v-model="form.phone" 
					class="form-input" 
					placeholder="请输入手机号"
					type="number"
					maxlength="11"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">邮箱</text>
				<input 
					v-model="form.email" 
					class="form-input" 
					placeholder="请输入邮箱"
					type="email"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">性别</text>
				<picker 
					mode="selector" 
					:value="genderIndex" 
					:range="genderOptions"
					@change="onGenderChange"
				>
					<view class="picker-wrapper">
						<text class="picker-text">{{ form.gender || '请选择性别' }}</text>
						<text class="picker-arrow">></text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">生日</text>
				<picker 
					mode="date" 
					:value="form.birthday" 
					:start="startDate"
					:end="endDate"
					@change="onBirthdayChange"
				>
					<view class="picker-wrapper">
						<text class="picker-text">{{ formatBirthday(form.birthday) || '请选择生日' }}</text>
						<text class="picker-arrow">></text>
					</view>
				</picker>
			</view>
			
			<!-- 密码修改区域 -->
			<view class="password-section">
				<view class="section-title">
					<text class="title-text">密码设置</text>
				</view>
				
				<view class="form-item">
					<text class="form-label">原密码</text>
					<input 
						v-model="passwordForm.oldPassword" 
						class="form-input" 
						placeholder="请输入原密码"
						type="password"
					/>
				</view>
				
				<view class="form-item">
					<text class="form-label">新密码</text>
					<input 
						v-model="passwordForm.newPassword" 
						class="form-input" 
						placeholder="请输入新密码"
						type="password"
					/>
				</view>
				
				<view class="form-item">
					<text class="form-label">确认密码</text>
					<input 
						v-model="passwordForm.confirmPassword" 
						class="form-input" 
						placeholder="请再次输入新密码"
						type="password"
					/>
				</view>
				
				<view class="password-tips">
					<text class="tips-text">• 密码长度至少6位</text>
					<text class="tips-text">• 建议包含字母、数字和特殊字符</text>
				</view>
			</view>
		</view>
		
		<!-- 保存按钮 -->
		<view class="save-section">
			<button class="save-btn" @click="saveProfile" :disabled="isSaving">
				{{ isSaving ? '保存中...' : '保存' }}
			</button>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const form = reactive({
	nickname: '',
	phone: '',
	email: '',
	gender: '',
	birthday: '',
	avatar: ''
})

const passwordForm = reactive({
	oldPassword: '',
	newPassword: '',
	confirmPassword: ''
})

const genderIndex = ref(0)
const genderOptions = ['男', '女', '保密']
const isSaving = ref(false)

// 日期选择器范围（当前日期往前100年，往后0年）
const endDate = new Date().toISOString().split('T')[0]
const startDate = new Date(new Date().setFullYear(new Date().getFullYear() - 100)).toISOString().split('T')[0]

// 方法
const goBack = () => {
	navigation.goBack()
}

const chooseAvatar = () => {
	uni.chooseImage({
		count: 1,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success: (res) => {
			const tempFilePath = res.tempFilePaths[0]
			console.log('选择的头像:', tempFilePath)
			
			// 这里可以上传头像到服务器
			// 暂时直接使用本地路径
			form.avatar = tempFilePath
			
			uni.showToast({
				title: '头像选择成功',
				icon: 'success'
			})
		},
		fail: (error) => {
			console.error('选择头像失败:', error)
			uni.showToast({
				title: '选择头像失败',
				icon: 'none'
			})
		}
	})
}

const onGenderChange = (e) => {
	genderIndex.value = e.detail.value
	form.gender = genderOptions[e.detail.value]
}

const onBirthdayChange = (e) => {
	// 确保日期格式为 YYYY-MM-DD
	const dateValue = e.detail.value
	if (dateValue) {
		form.birthday = dateValue
		console.log('选择的生日:', dateValue)
	}
}

// 格式化生日显示
const formatBirthday = (birthday) => {
	if (!birthday) return ''
	
	// 如果是数组格式 [2025, 10, 28]，转换为日期字符串
	if (Array.isArray(birthday)) {
		const [year, month, day] = birthday
		if (year && month && day) {
			// 确保月份和日期是两位数
			const monthStr = String(month).padStart(2, '0')
			const dayStr = String(day).padStart(2, '0')
			return `${year}-${monthStr}-${dayStr}`
		}
		return ''
	}
	
	// 如果是字符串，检查格式
	if (typeof birthday === 'string') {
		// 如果已经是 YYYY-MM-DD 格式，直接返回
		if (/^\d{4}-\d{2}-\d{2}$/.test(birthday)) {
			return birthday
		}
		
		// 尝试解析其他格式
		const date = new Date(birthday)
		if (!isNaN(date.getTime())) {
			const year = date.getFullYear()
			const month = String(date.getMonth() + 1).padStart(2, '0')
			const day = String(date.getDate()).padStart(2, '0')
			return `${year}-${month}-${day}`
		}
	}
	
	return birthday
}

const saveProfile = async () => {
	try {
		// 表单验证
		if (!form.nickname.trim()) {
			uni.showToast({
				title: '请输入昵称',
				icon: 'none'
			})
			return
		}
		
		if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone)) {
			uni.showToast({
				title: '请输入正确的手机号',
				icon: 'none'
			})
			return
		}
		
		if (form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
			uni.showToast({
				title: '请输入正确的邮箱',
				icon: 'none'
			})
			return
		}
		
		// 密码修改验证
		const hasPasswordChange = passwordForm.oldPassword || passwordForm.newPassword || passwordForm.confirmPassword
		if (hasPasswordChange) {
			if (!passwordForm.oldPassword) {
				uni.showToast({
					title: '请输入原密码',
					icon: 'none'
				})
				return
			}
			
			if (!passwordForm.newPassword) {
				uni.showToast({
					title: '请输入新密码',
					icon: 'none'
				})
				return
			}
			
			if (passwordForm.newPassword.length < 6) {
				uni.showToast({
					title: '新密码长度不能少于6位',
					icon: 'none'
				})
				return
			}
			
			if (passwordForm.newPassword !== passwordForm.confirmPassword) {
				uni.showToast({
					title: '两次输入的新密码不一致',
					icon: 'none'
				})
				return
			}
		}
		
		isSaving.value = true
		console.log('保存用户信息:', form)
		console.log('密码修改信息:', passwordForm)
		
		// 转换数据格式以匹配后端API
		const userData = {
			nickname: form.nickname,
			phone: form.phone,
			email: form.email,
			gender: form.gender === '男' ? 1 : form.gender === '女' ? 2 : 0,
			birthday: form.birthday,
			avatar: form.avatar
		}
		
		console.log('发送给后端的数据:', userData)
		
		// 调用API保存用户信息
		const response = await api.user.updateUserInfo(userData)
		console.log('保存用户信息API响应:', response)
		
		// 如果有密码修改，调用密码修改API
		if (hasPasswordChange) {
			try {
				await api.user.changePassword({
					oldPassword: passwordForm.oldPassword,
					newPassword: passwordForm.newPassword
				})
				console.log('密码修改成功')
			} catch (passwordError) {
				console.error('密码修改失败:', passwordError)
				uni.showToast({
					title: passwordError.message || '密码修改失败',
					icon: 'none'
				})
				return
			}
		}
		
	// 保存到本地存储 - 保留原有的id等重要字段
	const currentUserInfo = uni.getStorageSync('userInfo') || {}
	const userInfo = {
		...currentUserInfo,  // 保留原有信息，包括id
		nickname: form.nickname,
		phone: form.phone,
		email: form.email,
		gender: form.gender,
		birthday: form.birthday,
		avatar: form.avatar,
		updateTime: Date.now()
	}
	uni.setStorageSync('userInfo', userInfo)
		
		uni.showToast({
			title: '保存成功',
			icon: 'success'
		})
		
		// 延迟返回，让用户看到成功提示
		setTimeout(() => {
			navigation.goBack()
		}, 1500)
		
	} catch (error) {
		console.error('保存用户信息失败:', error)
		uni.showToast({
			title: error.message || '保存失败',
			icon: 'none'
		})
	} finally {
		isSaving.value = false
	}
}

// 生命周期
onMounted(() => {
	loadUserInfo()
})

const loadUserInfo = () => {
	try {
		// 从本地存储获取用户信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			form.nickname = storedUserInfo.nickname || ''
			form.phone = storedUserInfo.phone || ''
			form.email = storedUserInfo.email || ''
			form.gender = storedUserInfo.gender || ''
			
			// 处理生日格式，确保是 YYYY-MM-DD 格式
			let birthday = storedUserInfo.birthday || ''
			if (birthday) {
				birthday = formatBirthday(birthday)
			}
			form.birthday = birthday
			
			form.avatar = storedUserInfo.avatar || ''
			
			// 设置性别选择器索引
			const genderIdx = genderOptions.indexOf(form.gender)
			if (genderIdx !== -1) {
				genderIndex.value = genderIdx
			}
		}
		
		console.log('加载用户信息:', form)
	} catch (error) {
		console.error('加载用户信息失败:', error)
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

.header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 20rpx 30rpx;
	background-color: #4CAF50;
	color: white;
}

.header-left {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.back-icon {
	font-size: 40rpx;
	color: white;
	font-weight: bold;
}

.title {
	font-size: 32rpx;
	font-weight: bold;
	color: white;
}

.header-right {
	padding: 10rpx 20rpx;
}

.save-text {
	font-size: 28rpx;
	color: white;
	font-weight: bold;
}

.avatar-section {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 40rpx 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.avatar-container {
	position: relative;
	width: 160rpx;
	height: 160rpx;
	border-radius: 80rpx;
	overflow: hidden;
	margin-bottom: 20rpx;
}

.avatar-image {
	width: 100%;
	height: 100%;
}

.avatar-placeholder {
	width: 100%;
	height: 100%;
	background-color: #e0e0e0;
	display: flex;
	align-items: center;
	justify-content: center;
}

.avatar-text {
	font-size: 60rpx;
	color: #999;
	font-weight: bold;
}

.avatar-overlay {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	height: 50rpx;
	background-color: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
}

.camera-icon {
	font-size: 24rpx;
	color: white;
}

.avatar-tip {
	font-size: 24rpx;
	color: #999;
}

.form-section {
	background-color: white;
	margin-bottom: 20rpx;
}

.form-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.form-item:last-child {
	border-bottom: none;
}

.form-label {
	width: 160rpx;
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
}

.form-input {
	flex: 1;
	font-size: 28rpx;
	color: #333;
}

.form-textarea {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	min-height: 120rpx;
	padding: 20rpx 0;
}

.picker-wrapper {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 20rpx 0;
}

.picker-text {
	font-size: 28rpx;
	color: #333;
}

.picker-arrow {
	font-size: 24rpx;
	color: #999;
}

.save-section {
	padding: 40rpx 30rpx;
}

.save-btn {
	width: 100%;
	padding: 24rpx 0;
	background-color: #4CAF50;
	color: white;
	border-radius: 30rpx;
	font-size: 32rpx;
	font-weight: bold;
	border: none;
}

.save-btn:disabled {
	background-color: #ccc;
	color: #999;
}

/* 密码设置区域 */
.password-section {
	margin-top: 20rpx;
	padding-top: 20rpx;
	border-top: 2rpx solid #f0f0f0;
}

.section-title {
	padding: 0 30rpx 20rpx 30rpx;
}

.title-text {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
}

.password-tips {
	padding: 20rpx 30rpx;
	background-color: #f8f9fa;
	margin-top: 10rpx;
}

.tips-text {
	display: block;
	font-size: 24rpx;
	color: #666;
	line-height: 1.5;
	margin-bottom: 8rpx;
}

.tips-text:last-child {
	margin-bottom: 0;
}
</style>
