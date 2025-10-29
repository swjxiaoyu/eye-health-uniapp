<template>
	<view class="container">
	<!-- 头部Logo -->
	<view class="header">
		<view class="logo">
			<text class="logo-icon">👁️</text>
		</view>
		<text class="app-name">全球去中心化眼健康平台</text>
		<text class="app-desc">守护您的眼部健康</text>
	</view>

		<!-- 登录表单 -->
		<view class="login-form">
			<view class="form-title">欢迎登录</view>
			
			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">👤</text>
					<input 
						v-model="loginForm.username" 
						placeholder="请输入用户名/手机号" 
						class="input-field"
						:class="{ error: errors.username }"
					/>
				</view>
				<text v-if="errors.username" class="error-text">{{ errors.username }}</text>
			</view>

			<view class="input-group">
				<view class="input-item">
					<text class="input-icon">🔒</text>
					<input 
						v-model="loginForm.password" 
						placeholder="请输入密码" 
						password
						class="input-field"
						:class="{ error: errors.password }"
					/>
				</view>
				<text v-if="errors.password" class="error-text">{{ errors.password }}</text>
			</view>

			<view class="form-options">
				<view class="remember-me" @click="toggleRemember">
					<text :class="['checkbox', { checked: loginForm.rememberMe }]">
						{{ loginForm.rememberMe ? '✓' : '' }}
					</text>
					<text class="option-text">记住我</text>
				</view>
				<text class="forgot-password" @click="forgotPassword">忘记密码？</text>
			</view>

			<button 
				class="login-btn" 
				:class="{ disabled: !canLogin }"
				@click="handleLogin"
				:loading="isLoading"
			>
				{{ isLoading ? '登录中...' : '登录' }}
			</button>

			<!-- 第三方登录 -->
			<view class="third-party-login">
				<view class="divider">
					<text class="divider-text">或使用以下方式登录</text>
				</view>
				<view class="third-party-buttons">
					<!-- MetaMask 登录 -->
					<button class="third-party-btn metamask" @click="loginWithMetaMask" :disabled="isConnecting">
						<text class="btn-icon">🦊</text>
						<text class="btn-text">{{ isConnecting ? '连接中...' : 'MetaMask' }}</text>
						<text class="btn-desc">浏览器钱包</text>
					</button>
					<!-- WalletConnect 登录 -->
					<button class="third-party-btn walletconnect" @click="loginWithWalletConnect" :disabled="isConnecting">
						<text class="btn-icon">🔗</text>
						<text class="btn-text">{{ isConnecting ? '连接中...' : 'WalletConnect' }}</text>
						<text class="btn-desc">扫码连接</text>
					</button>
					<button class="third-party-btn phone" @click="loginWithPhone">
						<text class="btn-icon">📱</text>
						<text class="btn-text">手机号</text>
						<text class="btn-desc">验证码</text>
					</button>
				</view>
			</view>
		</view>

		<!-- 注册链接 -->
		<view class="register-link">
			<text class="register-text">还没有账号？</text>
			<text class="register-btn" @click="goToRegister">立即注册</text>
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
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { navigation } from '../../utils/navigation.js'
import { api } from '../../utils/api.js'
import { connectWallet as connectMetaMask } from '../../utils/blockchain.js'
import { connectWalletConnect, isWalletConnectConnected, getWalletConnectAccount } from '../../utils/walletConnect.js'

// 响应式数据
const loginForm = reactive({
	username: '',
	password: '',
	rememberMe: false
})

const errors = reactive({
	username: '',
	password: ''
})

const agreements = reactive({
	privacy: false,
	terms: false
})

const isLoading = ref(false)
const isConnecting = ref(false)

// 计算属性
const canLogin = computed(() => {
	return loginForm.username.trim() && 
		   loginForm.password.trim() && 
		   agreements.privacy && 
		   agreements.terms &&
		   !isLoading.value
})

// 方法
const toggleRemember = () => {
	loginForm.rememberMe = !loginForm.rememberMe
}

const toggleAgreement = (type) => {
	agreements[type] = !agreements[type]
}

const validateForm = () => {
	errors.username = ''
	errors.password = ''
	
	let isValid = true
	
	if (!loginForm.username.trim()) {
		errors.username = '请输入用户名或手机号'
		isValid = false
	} else if (loginForm.username.length < 3) {
		errors.username = '用户名至少3个字符'
		isValid = false
	}
	
	if (!loginForm.password.trim()) {
		errors.password = '请输入密码'
		isValid = false
	} else if (loginForm.password.length < 6) {
		errors.password = '密码至少6个字符'
		isValid = false
	}
	
	return isValid
}

const handleLogin = async () => {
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
		// 调用后端登录API
		const response = await api.user.login({
			username: loginForm.username.trim(),
			password: loginForm.password.trim(),
			rememberMe: loginForm.rememberMe
		})
		
		// 保存token
		const token = response.data
		uni.setStorageSync('token', token)
		
		// 获取用户信息
		const userInfoResponse = await api.user.getUserInfo()
		const userInfo = userInfoResponse.data
		
		// 保存用户信息
		uni.setStorageSync('userInfo', userInfo)
		
		if (loginForm.rememberMe) {
			uni.setStorageSync('rememberMe', true)
		}
		
		uni.showToast({
			title: '登录成功',
			icon: 'success'
		})
		
		// 跳转到首页
		setTimeout(() => {
			navigation.switchTab('/pages/index/index')
		}, 1500)
		
	} catch (error) {
		console.error('登录失败:', error)
		
		// 显示错误信息
		const errorMessage = error.message || '登录失败，请重试'
		uni.showToast({
			title: errorMessage,
			icon: 'none',
			duration: 3000
		})
		
		// 如果是用户名或密码错误，清空密码
		if (errorMessage.includes('用户不存在') || errorMessage.includes('密码错误')) {
			loginForm.password = ''
		}
		
	} finally {
		isLoading.value = false
	}
}

const forgotPassword = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const loginWithWalletConnect = async () => {
	if (isConnecting.value) {
		return
	}

	isConnecting.value = true

	try {
		uni.showLoading({
			title: '等待扫码连接...',
			mask: true
		})

		// 1. 连接WalletConnect钱包（会显示二维码）
		const result = await connectWalletConnect()
		
		uni.showLoading({
			title: '正在登录...',
			mask: true
		})

		// 2. 调用后端钱包登录API
		const response = await api.walletLogin({
			walletAddress: result.address,
			loginType: 2, // 2-WalletConnect
			nickname: ''
		})

		uni.hideLoading()

		// 3. 保存Token
		const token = response.data
		uni.setStorageSync('token', token)
		
		// 4. 保存钱包地址
		uni.setStorageSync('walletAddress', result.address)
		uni.setStorageSync('loginType', 'walletconnect')

		uni.showToast({
			title: '登录成功',
			icon: 'success'
		})

		// 5. 跳转首页
		setTimeout(() => {
			navigation.switchTab('/pages/index/index')
		}, 1500)

	} catch (error) {
		uni.hideLoading()
		console.error('WalletConnect登录失败:', error)
		
		uni.showToast({
			title: error.message || '登录失败，请重试',
			icon: 'none',
			duration: 3000
		})
	} finally {
		isConnecting.value = false
	}
}

const loginWithMetaMask = async () => {
	if (isConnecting.value) {
		return
	}

	isConnecting.value = true

	try {
		uni.showLoading({
			title: '正在连接MetaMask...',
			mask: true
		})

		// 1. 连接MetaMask钱包
		const address = await connectMetaMask(true)
		
		uni.showLoading({
			title: '正在登录...',
			mask: true
		})

		// 2. 调用后端钱包登录API
		const response = await api.walletLogin({
			walletAddress: address,
			loginType: 1, // 1-MetaMask
			nickname: ''
		})

		uni.hideLoading()

		// 3. 保存Token
		const token = response.data
		uni.setStorageSync('token', token)
		
		// 4. 保存钱包地址
		uni.setStorageSync('walletAddress', address)
		uni.setStorageSync('loginType', 'metamask')

		uni.showToast({
			title: '登录成功',
			icon: 'success'
		})

		// 5. 跳转首页
		setTimeout(() => {
			navigation.switchTab('/pages/index/index')
		}, 1500)

	} catch (error) {
		uni.hideLoading()
		console.error('MetaMask登录失败:', error)
		
		uni.showToast({
			title: error.message || '登录失败，请重试',
			icon: 'none',
			duration: 3000
		})
	} finally {
		isConnecting.value = false
	}
}

const loginWithPhone = () => {
	uni.showToast({
		title: '手机号登录功能开发中',
		icon: 'none'
	})
}

const goToRegister = () => {
	navigation.navigate('/pages/register/register')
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
	// 检查是否记住登录状态
	const rememberMe = uni.getStorageSync('rememberMe')
	if (rememberMe) {
		loginForm.rememberMe = true
	}
	
	// 检查是否已登录
	const token = uni.getStorageSync('token')
	if (token) {
		navigation.switchTab('/pages/index/index')
	}
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	padding: 60rpx 40rpx 40rpx;
}

/* 头部Logo */
.header {
	text-align: center;
	margin-bottom: 80rpx;
}

.logo {
	display: flex;
	justify-content: center;
	align-items: center;
	margin-bottom: 30rpx;
}

.logo-icon {
	font-size: 120rpx;
	display: block;
}

.app-name {
	font-size: 36rpx;
	font-weight: bold;
	color: white;
	margin-bottom: 15rpx;
	display: block;
}

.app-desc {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.8);
}

/* 登录表单 */
.login-form {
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

.error-text {
	font-size: 22rpx;
	color: #e74c3c;
	margin-top: 10rpx;
	margin-left: 30rpx;
}

.form-options {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 50rpx;
}

.remember-me {
	display: flex;
	align-items: center;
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

.option-text {
	font-size: 24rpx;
	color: #666;
}

.forgot-password {
	font-size: 24rpx;
	color: #27ae60;
}

.login-btn {
	width: 100%;
	background-color: #27ae60;
	color: white;
	padding: 30rpx;
	border-radius: 50rpx;
	font-size: 32rpx;
	font-weight: bold;
	border: none;
	margin-bottom: 50rpx;
}

.login-btn.disabled {
	background-color: #ccc;
	color: #999;
}

/* 第三方登录 */
.third-party-login {
	margin-top: 50rpx;
}

.divider {
	text-align: center;
	margin-bottom: 40rpx;
	position: relative;
}

.divider::before {
	content: '';
	position: absolute;
	top: 50%;
	left: 0;
	right: 0;
	height: 1rpx;
	background-color: #e9ecef;
}

.divider-text {
	background-color: white;
	padding: 0 30rpx;
	font-size: 24rpx;
	color: #999;
}

.third-party-buttons {
	display: flex;
	gap: 20rpx;
}

.third-party-btn {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 30rpx 20rpx;
	background-color: #f8f9fa;
	border-radius: 20rpx;
	border: none;
}

.btn-icon {
	font-size: 40rpx;
	margin-bottom: 10rpx;
}

.btn-text {
	font-size: 22rpx;
	color: #666;
}

.btn-desc {
	font-size: 20rpx;
	color: #999;
	margin-top: 5rpx;
}

.third-party-btn:disabled {
	opacity: 0.5;
}

/* 注册链接 */
.register-link {
	text-align: center;
	margin-bottom: 40rpx;
}

.register-text {
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.8);
}

.register-btn {
	font-size: 26rpx;
	color: white;
	font-weight: bold;
	margin-left: 10rpx;
}

/* 协议同意 */
.agreement {
	margin-top: 40rpx;
}

.agreement-item {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
	gap: 15rpx;
}

.agreement-text {
	font-size: 22rpx;
	color: rgba(255, 255, 255, 0.8);
}

.agreement-link {
	font-size: 22rpx;
	color: white;
	text-decoration: underline;
}
</style>
