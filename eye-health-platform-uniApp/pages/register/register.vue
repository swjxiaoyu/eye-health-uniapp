<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<text class="back-btn" @click="goBack">‹</text>
			<text class="header-title">用户注册</text>
		</view>

		<!-- 注册表单 -->
		<view class="register-form">
			<view class="form-title">创建新账号</view>
			
			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">👤</text>
					<input 
						v-model="registerForm.username" 
						placeholder="请输入用户名（4-20位字母数字下划线）" 
						class="input-field"
						:class="{ error: errors.username }"
					/>
				</view>
				<text v-if="errors.username" class="error-text">{{ errors.username }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">📧</text>
					<input 
						v-model="registerForm.email" 
						placeholder="请输入邮箱（可选）" 
						class="input-field"
						:class="{ error: errors.email }"
					/>
				</view>
				<text v-if="errors.email" class="error-text">{{ errors.email }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">📱</text>
					<input 
						v-model="registerForm.phone" 
						placeholder="请输入手机号（可选）" 
						class="input-field"
						:class="{ error: errors.phone }"
					/>
				</view>
				<text v-if="errors.phone" class="error-text">{{ errors.phone }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">🏷️</text>
					<input 
						v-model="registerForm.nickname" 
						placeholder="请输入昵称（可选）" 
						class="input-field"
						:class="{ error: errors.nickname }"
					/>
				</view>
				<text v-if="errors.nickname" class="error-text">{{ errors.nickname }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">🔒</text>
					<input 
						v-model="registerForm.password" 
						placeholder="请输入密码（6-20位）" 
						password
						class="input-field"
						:class="{ error: errors.password }"
					/>
				</view>
				<text v-if="errors.password" class="error-text">{{ errors.password }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">🔒</text>
					<input 
						v-model="registerForm.confirmPassword" 
						placeholder="请确认密码" 
						password
						class="input-field"
						:class="{ error: errors.confirmPassword }"
					/>
				</view>
				<text v-if="errors.confirmPassword" class="error-text">{{ errors.confirmPassword }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">🔢</text>
					<input 
						v-model="registerForm.captcha" 
						placeholder="请输入验证码" 
						class="input-field captcha-input"
						:class="{ error: errors.captcha }"
					/>
					<button class="captcha-btn" @click="getCaptcha" :disabled="captchaCountdown > 0">
						{{ captchaCountdown > 0 ? `${captchaCountdown}s` : '获取验证码' }}
					</button>
				</view>
				<text v-if="errors.captcha" class="error-text">{{ errors.captcha }}</text>
			</view>

			<!-- 协议同意 -->
			<view class="agreement">
				<view class="agreement-item" @click="toggleAgreement('privacy')">
					<text :class="['checkbox', { checked: agreements.privacy }]">
						{{ agreements.privacy ? '✓' : '' }}
					</text>
					<text class="agreement-text">我已阅读并同意</text>
					<text class="agreement-link" @click.stop="viewPrivacyPolicy">《隐私政策》</text>
				</view>
				<view class="agreement-item" @click="toggleAgreement('terms')">
					<text :class="['checkbox', { checked: agreements.terms }]">
						{{ agreements.terms ? '✓' : '' }}
					</text>
					<text class="agreement-text">我已阅读并同意</text>
					<text class="agreement-link" @click.stop="viewTermsOfService">《用户协议》</text>
				</view>
			</view>

			<button 
				class="register-btn" 
				:class="{ disabled: !canRegister }"
				@click="handleRegister"
				:loading="isLoading"
			>
				{{ isLoading ? '注册中...' : '立即注册' }}
			</button>
		</view>

		<!-- 登录链接 -->
		<view class="login-link">
			<text class="login-text">已有账号？</text>
			<text class="login-btn" @click="goToLogin">立即登录</text>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const registerForm = reactive({
	username: '',
	email: '',
	phone: '',
	nickname: '',
	password: '',
	confirmPassword: '',
	captcha: ''
})

const errors = reactive({
	username: '',
	email: '',
	phone: '',
	nickname: '',
	password: '',
	confirmPassword: '',
	captcha: ''
})

const agreements = reactive({
	privacy: false,
	terms: false
})

const isLoading = ref(false)
const captchaCountdown = ref(0)

// 计算属性
const canRegister = computed(() => {
	return registerForm.username.trim() && 
		   registerForm.password.trim() && 
		   registerForm.confirmPassword.trim() &&
		   registerForm.captcha.trim() &&
		   agreements.privacy && 
		   agreements.terms &&
		   !isLoading.value
})

// 方法
const goBack = () => {
	navigation.goBack()
}

const toggleAgreement = (type) => {
	agreements[type] = !agreements[type]
}

const validateForm = () => {
	// 清空错误信息
	Object.keys(errors).forEach(key => {
		errors[key] = ''
	})
	
	let isValid = true
	
	// 验证用户名
	if (!registerForm.username.trim()) {
		errors.username = '请输入用户名'
		isValid = false
	} else if (!/^[a-zA-Z0-9_]{4,20}$/.test(registerForm.username)) {
		errors.username = '用户名只能包含字母、数字、下划线，长度4-20位'
		isValid = false
	}
	
	// 验证邮箱
	if (registerForm.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(registerForm.email)) {
		errors.email = '邮箱格式不正确'
		isValid = false
	}
	
	// 验证手机号
	if (registerForm.phone.trim() && !/^1[3-9]\d{9}$/.test(registerForm.phone)) {
		errors.phone = '手机号格式不正确'
		isValid = false
	}
	
	// 验证密码
	if (!registerForm.password.trim()) {
		errors.password = '请输入密码'
		isValid = false
	} else if (registerForm.password.length < 6 || registerForm.password.length > 20) {
		errors.password = '密码长度6-20位'
		isValid = false
	}
	
	// 验证确认密码
	if (!registerForm.confirmPassword.trim()) {
		errors.confirmPassword = '请确认密码'
		isValid = false
	} else if (registerForm.password !== registerForm.confirmPassword) {
		errors.confirmPassword = '两次输入的密码不一致'
		isValid = false
	}
	
	// 验证验证码
	if (!registerForm.captcha.trim()) {
		errors.captcha = '请输入验证码'
		isValid = false
	}
	
	return isValid
}

const getCaptcha = () => {
	if (captchaCountdown.value > 0) return
	
	// 模拟获取验证码
	captchaCountdown.value = 60
	const timer = setInterval(() => {
		captchaCountdown.value--
		if (captchaCountdown.value <= 0) {
			clearInterval(timer)
		}
	}, 1000)
	
	uni.showToast({
		title: '验证码已发送',
		icon: 'success'
	})
}

const handleRegister = async () => {
	if (!validateForm()) {
		return
	}
	
	if (!agreements.privacy || !agreements.terms) {
		uni.showToast({
			title: '请先同意用户协议和隐私政策',
			icon: 'none'
		})
		return
	}
	
	isLoading.value = true
	
	try {
		// 调用后端注册API
		const response = await api.user.register({
			username: registerForm.username.trim(),
			email: registerForm.email.trim() || null,
			phone: registerForm.phone.trim() || null,
			nickname: registerForm.nickname.trim() || null,
			password: registerForm.password.trim(),
			confirmPassword: registerForm.confirmPassword.trim(),
			captcha: registerForm.captcha.trim()
		})
		
		uni.showToast({
			title: '注册成功',
			icon: 'success'
		})
		
		// 跳转到登录页面
		setTimeout(() => {
			navigation.navigate('/pages/login/login')
		}, 1500)
		
	} catch (error) {
		console.error('注册失败:', error)
		
		// 显示错误信息
		const errorMessage = error.message || '注册失败，请重试'
		uni.showToast({
			title: errorMessage,
			icon: 'none',
			duration: 3000
		})
		
		// 如果是用户名已存在等错误，清空相关字段
		if (errorMessage.includes('用户名已存在')) {
			registerForm.username = ''
		} else if (errorMessage.includes('邮箱已被注册')) {
			registerForm.email = ''
		} else if (errorMessage.includes('手机号已被注册')) {
			registerForm.phone = ''
		}
		
	} finally {
		isLoading.value = false
	}
}

const goToLogin = () => {
	navigation.navigate('/pages/login/login')
}

const viewPrivacyPolicy = () => {
	uni.showModal({
		title: '隐私政策',
		content: '这里是隐私政策的内容...',
		showCancel: false
	})
}

const viewTermsOfService = () => {
	uni.showModal({
		title: '用户协议',
		content: '这里是用户协议的内容...',
		showCancel: false
	})
}

// 生命周期
onMounted(() => {
	console.log('注册页面初始化')
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	padding: 40rpx;
}

/* 头部 */
.header {
	display: flex;
	align-items: center;
	margin-bottom: 40rpx;
}

.back-btn {
	font-size: 40rpx;
	color: white;
	padding: 10rpx;
	margin-right: 20rpx;
}

.header-title {
	font-size: 36rpx;
	font-weight: bold;
	color: white;
}

/* 注册表单 */
.register-form {
	background-color: white;
	border-radius: 30rpx;
	padding: 60rpx 40rpx;
	margin-bottom: 40rpx;
	box-shadow: 0 20rpx 40rpx rgba(0, 0, 0, 0.1);
}

.form-title {
	font-size: 40rpx;
	font-weight: bold;
	color: #333;
	text-align: center;
	margin-bottom: 60rpx;
}

.input-group {
	margin-bottom: 40rpx;
}

.input-item {
	display: flex;
	align-items: center;
	padding: 25rpx 30rpx;
	background-color: #f8f9fa;
	border-radius: 50rpx;
	border: 2rpx solid #e9ecef;
}

.input-item.error {
	border-color: #e74c3c;
}

.input-icon {
	font-size: 32rpx;
	margin-right: 20rpx;
	color: #6c757d;
}

.input-field {
	flex: 1;
	font-size: 28rpx;
	border: none;
	background: transparent;
}

.captcha-input {
	flex: 1;
	margin-right: 20rpx;
}

.captcha-btn {
	padding: 15rpx 30rpx;
	background-color: #27ae60;
	color: white;
	border: none;
	border-radius: 25rpx;
	font-size: 24rpx;
}

.captcha-btn:disabled {
	background-color: #ccc;
	color: #999;
}

.error-text {
	font-size: 22rpx;
	color: #e74c3c;
	margin-top: 10rpx;
	margin-left: 30rpx;
}

/* 协议同意 */
.agreement {
	margin-bottom: 50rpx;
}

.agreement-item {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
	gap: 15rpx;
}

.checkbox {
	width: 30rpx;
	height: 30rpx;
	border: 2rpx solid #ddd;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 20rpx;
	color: white;
}

.checkbox.checked {
	background-color: #27ae60;
	border-color: #27ae60;
}

.agreement-text {
	font-size: 24rpx;
	color: #666;
}

.agreement-link {
	font-size: 24rpx;
	color: #27ae60;
	text-decoration: underline;
}

.register-btn {
	width: 100%;
	background-color: #27ae60;
	color: white;
	padding: 30rpx;
	border-radius: 50rpx;
	font-size: 32rpx;
	font-weight: bold;
	border: none;
}

.register-btn.disabled {
	background-color: #ccc;
	color: #999;
}

/* 登录链接 */
.login-link {
	text-align: center;
}

.login-text {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.8);
}

.login-btn {
	font-size: 26rpx;
	color: white;
	font-weight: bold;
	margin-left: 10rpx;
}
</style>