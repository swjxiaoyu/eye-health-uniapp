<template>
	<view class="container">
		<!-- 返回按钮 -->
		<view class="back-button" @click="handleBack">
			<component :is="renderIcon(ArrowLeft, 24, '#333')" class="back-icon" />
		</view>
		
		<!-- 登录表单 -->
		<view class="login-form">
			<view class="form-header">
				<view class="logo-wrapper">
					<component :is="renderIcon(InfoFilled, 80, '#3498db')" class="logo-icon" />
				</view>
				<text class="app-name">EyeHealth</text>
				<text class="form-title">欢迎登录</text>
			</view>
			
			<!-- 登录方式切换标签 -->
			<view class="login-tabs">
				<view 
					class="tab-item" 
					:class="{ active: loginMode === 'normal' }"
					@click="switchLoginMode('normal')"
				>
					<text>账号登录</text>
				</view>
				<view 
					class="tab-item" 
					:class="{ active: loginMode === 'wallet' }"
					@click="switchLoginMode('wallet')"
				>
					<text>钱包登录</text>
				</view>
			</view>
			
			<!-- 普通登录 -->
			<view v-if="loginMode === 'normal'" class="normal-login">
				<view class="input-group">
				<view class="input-item">
					<view class="input-icon-wrapper">
						<component :is="renderIcon(User, 24, '#999')" />
					</view>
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
					<view class="input-icon-wrapper">
						<component :is="renderIcon(Lock, 24, '#999')" />
					</view>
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
					<view :class="['checkbox', { checked: loginForm.rememberMe }]">
						<component v-if="loginForm.rememberMe" :is="renderIcon(Check, 16, '#ffffff')" />
					</view>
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
			</view>

			<!-- 钱包登录 -->
			<view v-if="loginMode === 'wallet'" class="wallet-login">
				<view class="wallet-login-options">
					<!-- 手机钱包登录 -->
					<button class="wallet-option-btn wallet-btn" @click="handleWalletLogin" :disabled="walletLoading">
						<view class="wallet-btn-content">
							<view class="wallet-icon-wrapper">
								<component v-if="!walletLoading" :is="renderIcon(Connection, 28, '#667eea')" class="wallet-icon" />
							</view>
							<view class="wallet-btn-text">
								<text class="wallet-btn-title">WalletConnect登录</text>
								<text class="wallet-btn-desc">使用 WalletConnect 连接</text>
							</view>
						</view>
					</button>
					
					<!-- 嵌入式钱包 -->
					<!-- 如果已有嵌入式钱包 -->
					<view v-if="hasEmbeddedWallet" class="embedded-wallet-section">
						<button class="wallet-option-btn embedded-btn" @click="showUnlockDialog = true" :disabled="walletLoading">
							<view class="wallet-btn-content">
								<view class="wallet-icon-wrapper">
									<component v-if="!walletLoading" :is="renderIcon(Unlock, 28, '#4facfe')" class="wallet-icon" />
								</view>
								<view class="wallet-btn-text">
									<text class="wallet-btn-title">嵌入式钱包</text>
									<text class="wallet-btn-desc">使用本地钱包登录</text>
								</view>
							</view>
						</button>
						<view class="wallet-address-info">
							<text class="wallet-address-label">钱包地址</text>
							<text class="wallet-address-value">{{ embeddedWalletAddress }}</text>
						</view>
					</view>
					<!-- 如果没有嵌入式钱包 -->
					<view v-else class="embedded-wallet-section">
						<view class="wallet-buttons-row">
							<button class="wallet-option-btn create-btn wallet-btn-half" @click="showCreateDialog = true" :disabled="walletLoading">
								<view class="wallet-btn-content">
								<view class="wallet-icon-wrapper">
									<component v-if="!walletLoading" :is="renderIcon(Plus, 28, '#43e97b')" class="wallet-icon" />
								</view>
									<view class="wallet-btn-text">
										<text class="wallet-btn-title">创建新钱包</text>
										<text class="wallet-btn-desc">生成本地钱包</text>
									</view>
								</view>
							</button>
							<button class="wallet-option-btn import-btn wallet-btn-half" @click="showImportDialog = true">
								<view class="wallet-btn-content">
								<view class="wallet-icon-wrapper">
									<component :is="renderIcon(Download, 28, '#fa709a')" class="wallet-icon" />
								</view>
									<view class="wallet-btn-text">
										<text class="wallet-btn-title">导入钱包</text>
										<text class="wallet-btn-desc">通过助记词恢复</text>
									</view>
								</view>
							</button>
						</view>
					</view>
				</view>
			</view>
			
			<!-- 解锁对话框 -->
			<view v-if="showUnlockDialog" class="dialog-overlay" @click="showUnlockDialog = false">
				<view class="dialog" @click.stop>
					<text class="dialog-title">解锁嵌入式钱包</text>
					<view class="form-group">
						<text class="form-label">密码</text>
						<input v-model="unlockPassword" type="password" placeholder="请输入钱包密码" class="form-input" />
					</view>
					<view class="dialog-actions">
						<button @click="showUnlockDialog = false" class="btn-cancel">取消</button>
						<button @click="handleUnlockWallet" class="btn-confirm" :disabled="walletLoading">
							{{ walletLoading ? '解锁中...' : '解锁' }}
						</button>
					</view>
				</view>
			</view>
			
			<!-- 创建钱包对话框 -->
			<view v-if="showCreateDialog" class="dialog-overlay" @click="showCreateDialog = false">
				<view class="dialog" @click.stop>
					<text class="dialog-title">创建嵌入式钱包</text>
					<view class="form-group">
						<text class="form-label">设置密码</text>
						<input v-model="createPassword" type="password" placeholder="请输入密码（至少8位）" class="form-input" />
					</view>
					<view class="form-group">
						<text class="form-label">确认密码</text>
						<input v-model="confirmPassword" type="password" placeholder="请再次输入密码" class="form-input" />
					</view>
					<!-- 显示助记词 -->
					<view v-if="mnemonic" class="mnemonic-box">
						<text class="warning">⚠️ 请妥善保管您的助记词！</text>
						<text class="mnemonic-text">{{ mnemonic }}</text>
						<button @click="copyMnemonic" class="btn-copy">
							<view class="btn-content">
								<component :is="renderIcon(Check, 24, '#34495e')" class="btn-icon" />
								<text>复制助记词</text>
							</view>
						</button>
					</view>
					<view class="dialog-actions">
						<button @click="handleCancelCreate" class="btn-cancel">取消</button>
						<button
							v-if="!mnemonic"
							@click="handleCreateWallet"
							class="btn-confirm"
							:disabled="walletLoading || !isPasswordValid"
						>
							{{ walletLoading ? '创建中...' : '创建钱包' }}
						</button>
						<button
							v-else
							@click="handleConfirmMnemonic"
							class="btn-confirm"
						>
							我已保存助记词
						</button>
					</view>
				</view>
			</view>
			
			<!-- 导入钱包对话框 -->
			<view v-if="showImportDialog" class="dialog-overlay" @click="showImportDialog = false">
				<view class="dialog import-dialog" @click.stop>
					<view class="dialog-header">
						<text class="dialog-title">导入钱包</text>
						<view class="word-count-selector">
							<button
								:class="['word-count-btn', { active: mnemonicWordCount === 12 }]"
								@click="setMnemonicWordCount(12)"
							>
								12词
							</button>
							<button
								:class="['word-count-btn', { active: mnemonicWordCount === 24 }]"
								@click="setMnemonicWordCount(24)"
							>
								24词
							</button>
						</view>
					</view>
					<view class="form-group">
						<text class="form-label">助记词</text>
						<textarea
							v-model="importMnemonic"
							placeholder="请输入助记词（用空格分隔）"
							class="form-textarea"
							:maxlength="200"
						/>
					</view>
					<view class="form-group">
						<text class="form-label">设置密码</text>
						<input v-model="importPassword" type="password" placeholder="请输入密码（用于加密钱包）" class="form-input" />
					</view>
					<view class="dialog-actions">
						<button @click="handleCancelImport" class="btn-cancel">取消</button>
						<button
							@click="handleImportWallet"
							class="btn-confirm"
							:disabled="walletLoading || !isMnemonicValid || !importPassword"
						>
							{{ walletLoading ? '导入中...' : '导入钱包' }}
						</button>
					</view>
				</view>
			</view>
			
			<!-- 注册链接和协议同意（仅普通登录显示） -->
			<view v-if="loginMode === 'normal'">
				<!-- 注册链接 -->
				<view class="register-link">
					<text class="register-text">还没有账号？</text>
					<text class="register-btn" @click="goToRegister">立即注册</text>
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
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, h } from 'vue'
import { navigation } from '../../utils/navigation.js'
import { api } from '../../utils/api.js'
import { loginWithWallet } from '../../utils/wallet-auth.js'
import { walletStore } from '../../utils/wallet-store.js'
// ElementPlus 图标
import { User, Lock, Check, InfoFilled, Connection, Unlock, Plus, Download, ArrowLeft } from '@element-plus/icons-vue'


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
const walletLoading = ref(false)
const loginMode = ref('wallet') // 'normal' | 'wallet' - 默认显示钱包登录

// 嵌入式钱包相关
const showUnlockDialog = ref(false)
const showCreateDialog = ref(false)
const showImportDialog = ref(false)
const unlockPassword = ref('')
const createPassword = ref('')
const confirmPassword = ref('')
const importMnemonic = ref('')
const importPassword = ref('')
const mnemonic = ref('')
const mnemonicWordCount = ref(12)

// 计算属性
const hasEmbeddedWallet = computed(() => walletStore.hasEncrypted)
const embeddedWalletAddress = computed(() => {
  const addr = walletStore.walletAddress
  return addr ? `${addr.slice(0, 6)}...${addr.slice(-4)}` : ''
})

const isPasswordValid = computed(() => {
  return createPassword.value.length >= 8 && createPassword.value === confirmPassword.value
})

const isMnemonicValid = computed(() => {
  if (!importMnemonic.value) return false
  const words = importMnemonic.value.trim().split(/\s+/).filter(w => w.length > 0)
  return words.length === mnemonicWordCount.value
})

// 计算属性
const canLogin = computed(() => {
	return loginForm.username.trim() && 
		   loginForm.password.trim() && 
		   agreements.privacy && 
		   agreements.terms &&
		   !isLoading.value
})

// 切换登录方式
const switchLoginMode = (mode) => {
	loginMode.value = mode
	// 切换时清空错误信息
	errors.username = ''
	errors.password = ''
}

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
			password: loginForm.password.trim()
		})
		
		// 保存token
		const token = response.data
		if (!token) {
			throw new Error('登录失败：未获取到token')
		}
		
		uni.setStorageSync('token', token)
		
		// 获取用户信息
		try {
			const userInfoResponse = await api.user.getUserInfo()
			if (userInfoResponse && userInfoResponse.data) {
				const userInfo = userInfoResponse.data
				// 保存用户信息
				uni.setStorageSync('userInfo', userInfo)
			}
		} catch (userInfoError) {
			console.warn('获取用户信息失败，但登录成功:', userInfoError)
			// 即使获取用户信息失败，也认为登录成功
		}
		
		if (loginForm.rememberMe) {
			uni.setStorageSync('rememberMe', true)
		} else {
			uni.removeStorageSync('rememberMe')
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
		let errorMessage = error.message || '登录失败，请重试'
		
		// 处理常见的错误信息
		if (errorMessage.includes('用户不存在')) {
			errors.username = '用户不存在'
			loginForm.password = ''
		} else if (errorMessage.includes('密码错误')) {
			errors.password = '密码错误'
			loginForm.password = ''
		} else if (errorMessage.includes('已被禁用')) {
			errorMessage = '账户已被禁用，请联系管理员'
		}
		
		uni.showToast({
			title: errorMessage,
			icon: 'none',
			duration: 3000
		})
		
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

// 手机钱包登录
const handleWalletLogin = async () => {
	if (walletLoading.value) return
	
	walletLoading.value = true
	
	try {
		// 不显示 loading 遮罩层，让用户可以选择网络和钱包
		// uni.showLoading 的遮罩层会阻止 WalletConnect Modal 的交互
		
		// 使用挑战-签名机制登录
		await loginWithWallet('walletconnect')
		
		// 登录成功后显示成功提示
		uni.showToast({ title: '登录成功', icon: 'success' })
		
		setTimeout(() => {
			navigation.switchTab('/pages/index/index')
		}, 1500)
	} catch (error) {
		console.error('手机钱包登录失败:', error)
		
		// 处理 WebSocket 连接错误，提供更友好的提示
		let errorMessage = error.message || '登录失败，请重试'
		if (errorMessage.includes('WebSocket') || errorMessage.includes('Socket stalled')) {
			errorMessage = '网络连接失败：无法连接到 WalletConnect 服务器。建议：1. 检查网络 2. 关闭 VPN 3. 使用浏览器钱包登录'
		}
		// 连接超时（用户未完成连接）
		else if (errorMessage.includes('连接超时') && errorMessage.includes('请在手机上')) {
			errorMessage = '请在手机上完成连接：1. 打开钱包应用 2. 扫描二维码 3. 确认连接'
		}
		
		uni.showToast({
			title: errorMessage.length > 50 ? errorMessage.substring(0, 50) + '...' : errorMessage,
			icon: 'none',
			duration: 5000
		})
		
		// 如果是 WebSocket 错误，延迟显示更详细的提示
		if (errorMessage.includes('WebSocket') || errorMessage.includes('Socket stalled')) {
			setTimeout(() => {
				uni.showModal({
					title: '连接失败',
					content: '无法连接到 WalletConnect 服务器。这通常是由于网络限制导致的。\n\n建议：\n1. 检查网络连接\n2. 尝试关闭 VPN 或代理\n3. 切换到其他网络（如手机热点）\n4. 或使用浏览器钱包（MetaMask）登录',
					showCancel: false,
					confirmText: '我知道了'
				})
			}, 1000)
		}
		// 如果是用户未完成连接的错误，给出操作提示
		else if (errorMessage.includes('请在手机上')) {
			setTimeout(() => {
				uni.showModal({
					title: '连接步骤',
					content: '请按照以下步骤完成连接：\n\n1. 在手机上打开钱包应用（如 MetaMask、Trust Wallet 等）\n2. 使用钱包应用扫描页面上的二维码\n3. 在手机上确认连接\n\n如果已经完成但仍无法连接，请尝试刷新页面重试。',
					showCancel: false,
					confirmText: '我知道了'
				})
			}, 1500)
		}
	} finally {
		walletLoading.value = false
	}
}

// 解锁嵌入式钱包
const handleUnlockWallet = async () => {
	if (!unlockPassword.value) {
		uni.showToast({ title: '请输入密码', icon: 'none' })
		return
	}
	
	walletLoading.value = true
	
	try {
		uni.showLoading({ title: '解锁钱包中...', mask: true })
		
		// 使用挑战-签名机制登录
		await loginWithWallet('embedded', unlockPassword.value)
		
		uni.hideLoading()
		showUnlockDialog.value = false
		unlockPassword.value = ''
		
		uni.showToast({ title: '登录成功', icon: 'success' })
		
		setTimeout(() => {
			navigation.switchTab('/pages/index/index')
		}, 1500)
	} catch (error) {
		uni.hideLoading()
		console.error('解锁失败:', error)
		uni.showToast({
			title: error.message || '解锁失败，密码错误',
			icon: 'none',
			duration: 3000
		})
	} finally {
		walletLoading.value = false
	}
}

// 创建钱包
const handleCreateWallet = async () => {
	if (!isPasswordValid.value) {
		uni.showToast({ title: '密码至少8位且两次输入必须一致', icon: 'none' })
		return
	}
	
	walletLoading.value = true
	
	try {
		const address = await walletStore.createAndEncrypt(createPassword.value, { withMnemonic: true })
		mnemonic.value = walletStore.tempMnemonic
		
		uni.showToast({ title: '钱包创建成功！请保存助记词', icon: 'success' })
	} catch (error) {
		console.error('创建钱包失败:', error)
		uni.showToast({ title: error.message || '创建钱包失败', icon: 'none' })
		walletLoading.value = false
	}
}

// 确认助记词已保存
const handleConfirmMnemonic = () => {
	mnemonic.value = ''
	showCreateDialog.value = false
	createPassword.value = ''
	confirmPassword.value = ''
	walletLoading.value = false
	uni.showToast({ title: '钱包已创建，现在可以使用嵌入式钱包登录', icon: 'success' })
}

// 取消创建
const handleCancelCreate = () => {
	if (mnemonic.value) {
		walletStore.clearAll()
	}
	mnemonic.value = ''
	showCreateDialog.value = false
	createPassword.value = ''
	confirmPassword.value = ''
	walletLoading.value = false
}

// 设置助记词数量
const setMnemonicWordCount = (count) => {
	mnemonicWordCount.value = count
}

// 导入钱包
const handleImportWallet = async () => {
	if (!isMnemonicValid.value || !importPassword.value) {
		uni.showToast({ title: '请填写完整的助记词和密码', icon: 'none' })
		return
	}
	
	walletLoading.value = true
	
	try {
		await walletStore.restoreFromMnemonic(importMnemonic.value.trim(), importPassword.value, { overwrite: true })
		
		uni.showToast({ title: '钱包导入成功！', icon: 'success' })
		handleCancelImport()
	} catch (error) {
		console.error('导入钱包失败:', error)
		uni.showToast({ title: error.message || '导入钱包失败', icon: 'none' })
	} finally {
		walletLoading.value = false
	}
}

// 取消导入
const handleCancelImport = () => {
	showImportDialog.value = false
	importMnemonic.value = ''
	importPassword.value = ''
	mnemonicWordCount.value = 12
}

// 复制助记词
const copyMnemonic = () => {
	// #ifdef H5
	navigator.clipboard.writeText(mnemonic.value).then(() => {
		uni.showToast({ title: '助记词已复制到剪贴板', icon: 'success' })
	}).catch(() => {
		uni.showToast({ title: '复制失败，请手动复制', icon: 'none' })
	})
	// #endif
	// #ifndef H5
	uni.setClipboardData({
		data: mnemonic.value,
		success: () => {
			uni.showToast({ title: '助记词已复制', icon: 'success' })
		}
	})
	// #endif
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

// 返回处理
const handleBack = () => {
	const pages = getCurrentPages()
	// 如果页面栈中有多个页面，返回上一页
	if (pages.length > 1) {
		uni.navigateBack({
			delta: 1,
			success: () => {
				console.log('返回上一页成功')
			},
			fail: (err) => {
				console.error('返回上一页失败:', err)
				// 如果返回失败，跳转到首页
				navigation.switchTab('/pages/index/index')
			}
		})
	} else {
		// 如果没有上一页，跳转到首页
		navigation.switchTab('/pages/index/index')
	}
}

// 注意：H5环境不支持onBackPress，用户可以通过点击返回按钮返回
// 在App和MP环境中，物理返回键会触发浏览器的返回行为，用户可以通过返回按钮手动返回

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
	background: linear-gradient(180deg, #f5f7fa 0%, #ffffff 100%);
	padding-top: 0;
	padding-bottom: 40rpx;
	position: relative;
}

/* 返回按钮 */
.back-button {
	position: fixed;
	top: 60rpx;
	left: 30rpx;
	width: 64rpx;
	height: 64rpx;
	background-color: rgba(255, 255, 255, 0.9);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
	z-index: 1000;
	cursor: pointer;
	transition: all 0.3s ease;
}

.back-button:active {
	transform: scale(0.95);
	background-color: rgba(255, 255, 255, 1);
}

.back-icon {
	display: flex;
	align-items: center;
	justify-content: center;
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

/* 登录表单 */
.login-form {
	background-color: white;
	border-radius: 30rpx 30rpx 0 0;
	padding: 60rpx 40rpx 80rpx;
	margin-top: 0;
	min-height: calc(100vh - 0rpx);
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
	margin-bottom: 40rpx;
}

/* 登录方式切换标签 */
.login-tabs {
	display: flex;
	background-color: #f8f9fa;
	border-radius: 16rpx;
	padding: 6rpx;
	margin-bottom: 40rpx;
	gap: 6rpx;
}

.tab-item {
	flex: 1;
	padding: 20rpx 0;
	text-align: center;
	border-radius: 12rpx;
	transition: all 0.3s ease;
	cursor: pointer;
}

.tab-item text {
	font-size: 28rpx;
	font-weight: 500;
	color: #7f8c8d;
	transition: all 0.3s ease;
}

.tab-item.active {
	background-color: #ffffff;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
}

.tab-item.active text {
	color: #3498db;
	font-weight: 600;
}

/* 普通登录区域 */
.normal-login {
	animation: fadeIn 0.3s ease;
}

/* 钱包登录区域 */
.wallet-login {
	animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
	from {
		opacity: 0;
		transform: translateY(10rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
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

.error-text {
	font-size: 22rpx;
	color: #e74c3c;
	margin-top: 12rpx;
	margin-left: 30rpx;
	display: block;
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

.option-text {
	font-size: 26rpx;
	color: #666;
}

.forgot-password {
	font-size: 26rpx;
	color: #3498db;
	font-weight: 500;
}

.login-btn {
	width: 100%;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	padding: 30rpx;
	border-radius: 24rpx;
	font-size: 32rpx;
	font-weight: 600;
	border: none;
	margin-bottom: 50rpx;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s ease;
}

.login-btn:active {
	transform: translateY(1rpx);
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
}

.login-btn.disabled {
	background: #e0e0e0;
	color: #999;
	box-shadow: none;
}

/* 第三方登录 */
.third-party-login {
	margin-top: 50rpx;
}

.divider {
	text-align: center;
	margin-bottom: 48rpx;
	position: relative;
}

.divider::before {
	content: '';
	position: absolute;
	top: 50%;
	left: 0;
	right: 0;
	height: 1rpx;
	background: linear-gradient(to right, transparent, #e9ecef 20%, #e9ecef 80%, transparent);
}

.divider-text {
	background-color: #f5f5f5;
	padding: 0 32rpx;
	font-size: 24rpx;
	color: #95a5a6;
	position: relative;
	z-index: 1;
	font-weight: 500;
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
	border: 2rpx solid #e9ecef;
	transition: all 0.3s ease;
}

.third-party-btn:active {
	background-color: #ffffff;
	border-color: #3498db;
	transform: translateY(-2rpx);
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.btn-icon-wrapper {
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 12rpx;
}

.btn-text {
	font-size: 24rpx;
	color: #333;
	font-weight: 500;
	margin-bottom: 8rpx;
}

.btn-desc {
	font-size: 20rpx;
	color: #999;
}

.third-party-btn:disabled {
	opacity: 0.5;
}

/* 注册链接 */
.register-link {
	text-align: center;
	margin: 40rpx 0;
	padding: 0 40rpx;
}

.register-text {
	font-size: 26rpx;
	color: #666;
}

.register-btn {
	font-size: 26rpx;
	color: #3498db;
	font-weight: 600;
	margin-left: 10rpx;
}

/* 协议同意 */
.agreement {
	padding: 0 40rpx 40rpx;
}

.agreement-item {
	display: flex;
	align-items: center;
	margin-bottom: 20rpx;
	gap: 12rpx;
}

.agreement-text {
	font-size: 22rpx;
	color: #999;
}

.agreement-link {
	font-size: 22rpx;
	color: #3498db;
	text-decoration: underline;
}

/* 钱包登录样式 */
.wallet-login {
	margin-top: 0;
}

.wallet-login-options {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.wallet-option-btn {
	width: 100%;
	padding: 36rpx 32rpx;
	border-radius: 20rpx;
	transition: all 0.3s ease;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
	position: relative;
	overflow: hidden;
}

.wallet-option-btn:active:not(:disabled) {
	transform: translateY(1rpx);
	box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.1);
	border-color: #3498db;
}

.wallet-option-btn:disabled {
	opacity: 0.6;
	cursor: not-allowed;
}

.wallet-btn-content {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.wallet-icon-wrapper {
	width: 64rpx;
	height: 64rpx;
	border-radius: 14rpx;
	background-color: #f8f9fa;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	border: 1rpx solid #e9ecef;
}

.wallet-icon {
	display: flex;
	align-items: center;
	justify-content: center;
}

.wallet-btn-text {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: flex-start;
	gap: 8rpx;
	text-align: left;
}

.wallet-btn-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #2c3e50;
	line-height: 1.2;
	display: block;
}

.wallet-btn-desc {
	font-size: 24rpx;
	color: #7f8c8d;
	line-height: 1.3;
	display: block;
}

.wallet-btn {
	background-color: #ffffff;
	border: 2rpx solid #e9ecef;
	color: #2c3e50;
}

.embedded-btn {
	background-color: #ffffff;
	border: 2rpx solid #e9ecef;
	color: #2c3e50;
}

.create-btn {
	background-color: #ffffff;
	border: 2rpx solid #e9ecef;
	color: #2c3e50;
}

.import-btn {
	background-color: #ffffff;
	border: 2rpx solid #e9ecef;
	color: #2c3e50;
}

.embedded-wallet-section {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.wallet-buttons-row {
	display: flex;
	gap: 20rpx;
	width: 100%;
}

.wallet-btn-half {
	flex: 1;
	min-width: 0;
}

.wallet-address-info {
	margin-top: 8rpx;
	padding: 24rpx;
	background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
	border-radius: 16rpx;
	border: 1rpx solid #dee2e6;
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.wallet-address-label {
	font-size: 22rpx;
	color: #95a5a6;
	font-weight: 500;
	display: block;
}

.wallet-address-value {
	font-size: 24rpx;
	color: #2c3e50;
	font-family: 'SF Mono', 'Monaco', 'Consolas', monospace;
	word-break: break-all;
	display: block;
}

/* 对话框样式 */
.dialog-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.6);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1000;
	padding: 40rpx;
}

.dialog {
	background-color: white;
	border-radius: 24rpx;
	padding: 40rpx;
	max-width: 600rpx;
	width: 100%;
	max-height: 80vh;
	overflow-y: auto;
}

.dialog-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 30rpx;
	display: block;
}

.dialog-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.word-count-selector {
	display: flex;
	gap: 16rpx;
}

.word-count-btn {
	padding: 12rpx 24rpx;
	border: 2rpx solid #e9ecef;
	border-radius: 12rpx;
	background-color: white;
	color: #666;
	font-size: 24rpx;
	font-weight: 600;
}

.word-count-btn.active {
	background-color: #34495e;
	color: white;
	border-color: #34495e;
}

.form-group {
	margin-bottom: 30rpx;
}

.form-label {
	display: block;
	margin-bottom: 16rpx;
	color: #333;
	font-weight: 600;
	font-size: 26rpx;
}

.form-input, .form-textarea {
	width: 100%;
	padding: 24rpx;
	border: 2rpx solid #e9ecef;
	border-radius: 16rpx;
	font-size: 28rpx;
	background-color: #f8f9fa;
	box-sizing: border-box;
}

.form-textarea {
	min-height: 200rpx;
	resize: vertical;
}

.form-input:focus, .form-textarea:focus {
	border-color: #3498db;
	background-color: white;
}

.dialog-actions {
	display: flex;
	gap: 20rpx;
	margin-top: 40rpx;
}

.btn-cancel, .btn-confirm {
	flex: 1;
	padding: 24rpx;
	border-radius: 16rpx;
	font-size: 28rpx;
	font-weight: 600;
	border: none;
}

.btn-cancel {
	background-color: #f5f5f5;
	color: #666;
}

.btn-confirm {
	background-color: #34495e;
	color: white;
}

.btn-confirm:disabled {
	opacity: 0.6;
}

.mnemonic-box {
	margin: 30rpx 0;
	padding: 30rpx;
	background-color: #fff3cd;
	border-radius: 16rpx;
	border: 2rpx solid #ffc107;
}

.warning {
	color: #856404;
	font-weight: 700;
	margin-bottom: 20rpx;
	font-size: 26rpx;
	display: block;
}

.mnemonic-text {
	background-color: white;
	padding: 24rpx;
	border-radius: 12rpx;
	font-size: 24rpx;
	margin-bottom: 20rpx;
	color: #333;
	word-break: break-all;
	display: block;
	line-height: 1.6;
}

.btn-copy {
	width: 100%;
	padding: 20rpx;
	background-color: #f8f9fa;
	border: 2rpx solid #e9ecef;
	border-radius: 12rpx;
	cursor: pointer;
	font-size: 26rpx;
	font-weight: 600;
	color: #34495e;
	display: flex;
	align-items: center;
	justify-content: center;
}

.import-dialog {
	max-width: 700rpx;
}
</style>
