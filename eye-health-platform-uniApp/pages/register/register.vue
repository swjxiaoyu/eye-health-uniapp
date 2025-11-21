<template>
	<view class="container">
		<!-- 注册表单 -->
		<view class="register-form">
			<view class="form-header">
				<view class="logo-wrapper">
					<component :is="renderIcon(InfoFilled, 80, '#3498db')" class="logo-icon" />
				</view>
				<text class="app-name">EyeHealth</text>
				<text class="form-title">创建新账号</text>
			</view>
			
			<view class="input-group">
				<view class="input-item">
					<view class="input-icon-wrapper">
						<component :is="renderIcon(User, 24, '#999')" />
					</view>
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
					<view class="input-icon-wrapper">
						<component :is="renderIcon(Message, 24, '#999')" />
					</view>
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
					<view class="input-icon-wrapper">
						<component :is="renderIcon(Phone, 24, '#999')" />
					</view>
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
					<view class="input-icon-wrapper">
						<component :is="renderIcon(User, 24, '#999')" />
					</view>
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
					<view class="input-icon-wrapper">
						<component :is="renderIcon(Lock, 24, '#999')" />
					</view>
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
					<view class="input-icon-wrapper">
						<component :is="renderIcon(Lock, 24, '#999')" />
					</view>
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
				<view class="input-item captcha-item">
					<view class="input-icon-wrapper">
						<component :is="renderIcon(Key, 24, '#999')" />
					</view>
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
					<view :class="['checkbox', { checked: agreements.privacy }]">
						<component v-if="agreements.privacy" :is="renderIcon(Check, 14, '#ffffff')" />
					</view>
					<text class="agreement-text">我已阅读并同意</text>
					<text class="agreement-link" @click.stop="viewPrivacyPolicy">《隐私政策》</text>
				</view>
				<view class="agreement-item" @click="toggleAgreement('terms')">
					<view :class="['checkbox', { checked: agreements.terms }]">
						<component v-if="agreements.terms" :is="renderIcon(Check, 14, '#ffffff')" />
					</view>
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
			<text class="login-btn-link" @click="goToLogin">立即登录</text>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { User, Lock, Check, Phone, Message, InfoFilled, Key } from '@element-plus/icons-vue'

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
		   agreements.privacy && 
		   agreements.terms &&
		   !isLoading.value
})

// 方法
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
	
	// 验证码暂时不强制要求（后端可能没有验证码功能）
	// if (!registerForm.captcha.trim()) {
	// 	errors.captcha = '请输入验证码'
	// 	isValid = false
	// }
	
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
		// 构建注册数据（验证码暂时不发送到后端，因为后端可能没有验证码功能）
		const registerData = {
			username: registerForm.username.trim(),
			password: registerForm.password.trim(),
			confirmPassword: registerForm.confirmPassword.trim()
		}
		
		// 可选字段
		if (registerForm.email.trim()) {
			registerData.email = registerForm.email.trim()
		}
		if (registerForm.phone.trim()) {
			registerData.phone = registerForm.phone.trim()
		}
		if (registerForm.nickname.trim()) {
			registerData.nickname = registerForm.nickname.trim()
		}
		
		// 调用后端注册API
		const response = await api.user.register(registerData)
		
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
		if (errorMessage.includes('用户名已存在') || errorMessage.includes('用户名不能为空')) {
			registerForm.username = ''
			errors.username = errorMessage
		} else if (errorMessage.includes('邮箱已被注册') || errorMessage.includes('邮箱格式不正确')) {
			registerForm.email = ''
			errors.email = errorMessage
		} else if (errorMessage.includes('手机号已被注册') || errorMessage.includes('手机号格式不正确')) {
			registerForm.phone = ''
			errors.phone = errorMessage
		} else if (errorMessage.includes('密码') || errorMessage.includes('确认密码')) {
			errors.password = errorMessage.includes('密码') ? errorMessage : ''
			errors.confirmPassword = errorMessage.includes('确认密码') ? errorMessage : ''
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
	background: linear-gradient(180deg, #f5f7fa 0%, #ffffff 100%);
	padding-top: 0;
	padding-bottom: 40rpx;
	position: relative;
}

.container::before {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	height: 200rpx;
	background: linear-gradient(180deg, #f5f7fa 0%, rgba(245, 247, 250, 0.5) 100%);
	z-index: 0;
}

/* 注册表单 */
.register-form {
	background-color: white;
	border-radius: 30rpx 30rpx 0 0;
	padding: 60rpx 40rpx;
	margin-top: 0;
	position: relative;
	z-index: 1;
}

.form-header {
	text-align: center;
	margin-bottom: 60rpx;
}

.logo-wrapper {
	display: flex;
	justify-content: center;
	align-items: center;
	margin-bottom: 30rpx;
}

.logo-icon {
	opacity: 0.8;
}

.app-name {
	font-size: 28rpx;
	color: #666;
	margin-bottom: 20rpx;
	display: block;
}

.form-title {
	font-size: 40rpx;
	font-weight: 600;
	color: #333;
	display: block;
}

.input-group {
	margin-bottom: 40rpx;
}

.input-item {
	display: flex;
	align-items: center;
	padding: 28rpx 30rpx;
	background-color: #f8f9fa;
	border-radius: 24rpx;
	border: 2rpx solid #e9ecef;
	transition: all 0.3s ease;
}

.input-item:focus-within {
	border-color: #3498db;
	background-color: #ffffff;
	box-shadow: 0 0 0 4rpx rgba(52, 152, 219, 0.1);
}

.input-item.error {
	border-color: #e74c3c;
	background-color: #fff5f5;
}

.input-item.captcha-item {
	padding-right: 20rpx;
}

.input-icon-wrapper {
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.input-field {
	flex: 1;
	font-size: 28rpx;
	border: none;
	background: transparent;
	color: #333;
}

.input-field::placeholder {
	color: #999;
}

.captcha-input {
	flex: 1;
	margin-right: 20rpx;
}

.captcha-btn {
	padding: 18rpx 30rpx;
	background-color: #3498db;
	color: white;
	border: none;
	border-radius: 20rpx;
	font-size: 24rpx;
	font-weight: 500;
	flex-shrink: 0;
	transition: all 0.3s ease;
}

.captcha-btn:active {
	background-color: #2980b9;
	transform: scale(0.98);
}

.captcha-btn:disabled {
	background-color: #e0e0e0;
	color: #999;
}

.error-text {
	font-size: 22rpx;
	color: #e74c3c;
	margin-top: 12rpx;
	margin-left: 30rpx;
	display: block;
}

/* 协议同意 */
.agreement {
	margin-bottom: 50rpx;
}

.agreement-item {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
	gap: 12rpx;
}

.checkbox {
	width: 32rpx;
	height: 32rpx;
	border: 2rpx solid #ddd;
	border-radius: 6rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #ffffff;
	transition: all 0.3s ease;
	flex-shrink: 0;
}

.checkbox.checked {
	background-color: #3498db;
	border-color: #3498db;
}

.agreement-text {
	font-size: 24rpx;
	color: #666;
}

.agreement-link {
	font-size: 24rpx;
	color: #3498db;
	text-decoration: underline;
}

.register-btn {
	width: 100%;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	padding: 30rpx;
	border-radius: 24rpx;
	font-size: 32rpx;
	font-weight: 600;
	border: none;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s ease;
}

.register-btn:active {
	transform: translateY(1rpx);
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
}

.register-btn.disabled {
	background: #e0e0e0;
	color: #999;
	box-shadow: none;
}

/* 登录链接 */
.login-link {
	text-align: center;
	margin: 40rpx 0;
	padding: 0 40rpx;
}

.login-text {
	font-size: 26rpx;
	color: #666;
}

.login-btn-link {
	font-size: 26rpx;
	color: #3498db;
	font-weight: 600;
	margin-left: 10rpx;
}
</style>