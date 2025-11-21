<template>
	<view class="container">
		<view class="header">
			<text class="title">API 配置</text>
			<text class="subtitle">配置后端服务地址（用于测试）</text>
		</view>
		
		<view class="form-container">
			<view class="form-item">
				<text class="label">API 地址</text>
				<input 
					v-model="apiUrl" 
					placeholder="请输入 API 地址，如：https://frp-ski.com:63635/api"
					class="input"
					type="text"
				/>
				<text class="hint">当前配置的地址将用于所有 API 请求</text>
			</view>
			
			<view class="form-item">
				<text class="label">当前配置</text>
				<text class="current-url">{{ currentConfigUrl }}</text>
			</view>
		</view>
		
		<view class="button-group">
			<button @click="saveConfig" class="save-btn">保存配置</button>
			<button @click="testConnection" class="test-btn">测试连接</button>
			<button @click="resetConfig" class="reset-btn">重置为默认</button>
		</view>
		
		<view class="tips">
			<text class="tips-title">💡 使用提示：</text>
			<text class="tips-item">1. 使用 ngrok 时，URL 格式：https://xxx.ngrok-free.app/api</text>
			<text class="tips-item">2. 使用 Sakura Frp 时，必须使用 HTTPS：https://xxx.frp-ski.com:端口/api</text>
			<text class="tips-item">3. 使用手机热点时，URL 格式：http://192.168.43.100:8080/api</text>
			<text class="tips-item">4. 保存后需要重启应用才能生效</text>
			<text class="tips-item">5. 测试连接会发送一个测试请求到配置的地址</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getConfig } from '@/utils/config.js'
import { api } from '@/utils/api.js'

const apiUrl = ref('')
const currentConfigUrl = ref('')

onMounted(() => {
	loadCurrentConfig()
})

const loadCurrentConfig = () => {
	try {
		const savedUrl = uni.getStorageSync('API_BASE_URL')
		if (savedUrl) {
			apiUrl.value = savedUrl
			currentConfigUrl.value = savedUrl
		} else {
			const config = getConfig()
			apiUrl.value = config.baseUrl
			currentConfigUrl.value = config.baseUrl
		}
	} catch (e) {
		console.error('加载配置失败:', e)
		const config = getConfig()
		apiUrl.value = config.baseUrl
		currentConfigUrl.value = config.baseUrl
	}
}

const saveConfig = () => {
	if (!apiUrl.value || !apiUrl.value.trim()) {
		uni.showToast({
			title: '请输入 API 地址',
			icon: 'none',
			duration: 2000
		})
		return
	}
	
	// 验证 URL 格式
	const urlPattern = /^https?:\/\/.+/i
	if (!urlPattern.test(apiUrl.value.trim())) {
		uni.showToast({
			title: 'URL 格式不正确，应以 http:// 或 https:// 开头',
			icon: 'none',
			duration: 3000
		})
		return
	}
	
	try {
		const url = apiUrl.value.trim()
		// 确保 URL 以 /api 结尾（如果没有）
		const finalUrl = url.endsWith('/api') ? url : (url.endsWith('/') ? url + 'api' : url + '/api')
		
		uni.setStorageSync('API_BASE_URL', finalUrl)
		currentConfigUrl.value = finalUrl
		
		uni.showToast({
			title: '保存成功，请重启应用',
			icon: 'success',
			duration: 2000
		})
		
		// 3秒后提示重启
		setTimeout(() => {
			uni.showModal({
				title: '提示',
				content: '配置已保存，是否立即重启应用？',
				success: (res) => {
					if (res.confirm) {
						// #ifdef APP-PLUS
						plus.runtime.restart()
						// #endif
						// #ifdef H5
						location.reload()
						// #endif
					}
				}
			})
		}, 2000)
	} catch (e) {
		console.error('保存配置失败:', e)
		uni.showToast({
			title: '保存失败：' + e.message,
			icon: 'none',
			duration: 3000
		})
	}
}

const testConnection = async () => {
	if (!apiUrl.value || !apiUrl.value.trim()) {
		uni.showToast({
			title: '请先输入 API 地址',
			icon: 'none'
		})
		return
	}
	
	uni.showLoading({
		title: '测试连接中...',
		mask: true
	})
	
	try {
		// 临时设置 API 地址进行测试
		const testUrl = apiUrl.value.trim()
		const finalUrl = testUrl.endsWith('/api') ? testUrl : (testUrl.endsWith('/') ? testUrl + 'api' : testUrl + '/api')
		
		// 发送测试请求（使用完整的 URL）
		const response = await uni.request({
			url: finalUrl.replace('/api', '') + '/user/info', // 测试用户信息接口
			method: 'GET',
			header: {
				'Content-Type': 'application/json',
				'ngrok-skip-browser-warning': 'true'
			},
			timeout: 10000
		})
		
		uni.hideLoading()
		
		if (response.statusCode === 200 || response.statusCode === 401) {
			// 200 或 401 都表示服务器可访问（401 是未授权，但说明服务器正常）
			uni.showToast({
				title: '连接成功！',
				icon: 'success',
				duration: 2000
			})
		} else {
			uni.showToast({
				title: `连接异常：${response.statusCode}`,
				icon: 'none',
				duration: 3000
			})
		}
	} catch (error) {
		uni.hideLoading()
		console.error('测试连接失败:', error)
		
		let errorMsg = '连接失败'
		if (error.errMsg) {
			if (error.errMsg.includes('timeout')) {
				errorMsg = '连接超时，请检查网络或地址是否正确'
			} else if (error.errMsg.includes('fail')) {
				errorMsg = '无法连接到服务器，请检查地址是否正确'
			} else {
				errorMsg = error.errMsg
			}
		}
		
		uni.showToast({
			title: errorMsg,
			icon: 'none',
			duration: 3000
		})
	}
}

const resetConfig = () => {
	uni.showModal({
		title: '确认重置',
		content: '确定要重置为默认配置吗？',
		success: (res) => {
			if (res.confirm) {
				try {
					uni.removeStorageSync('API_BASE_URL')
					const config = getConfig()
					apiUrl.value = config.baseUrl
					currentConfigUrl.value = config.baseUrl
					
					uni.showToast({
						title: '已重置为默认配置',
						icon: 'success',
						duration: 2000
					})
				} catch (e) {
					console.error('重置配置失败:', e)
					uni.showToast({
						title: '重置失败',
						icon: 'none'
					})
				}
			}
		}
	})
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 40rpx;
}

.header {
	margin-bottom: 40rpx;
}

.title {
	font-size: 48rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 20rpx;
}

.subtitle {
	font-size: 28rpx;
	color: #666;
	display: block;
}

.form-container {
	background-color: #fff;
	border-radius: 16rpx;
	padding: 40rpx;
	margin-bottom: 40rpx;
}

.form-item {
	margin-bottom: 40rpx;
}

.form-item:last-child {
	margin-bottom: 0;
}

.label {
	font-size: 32rpx;
	color: #333;
	font-weight: 500;
	display: block;
	margin-bottom: 20rpx;
}

.input {
	width: 100%;
	height: 80rpx;
	line-height: 80rpx;
	padding: 0 20rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 8rpx;
	font-size: 28rpx;
	background-color: #fafafa;
	box-sizing: border-box;
}

.input:focus {
	border-color: #007aff;
	background-color: #fff;
}

.hint {
	font-size: 24rpx;
	color: #999;
	display: block;
	margin-top: 10rpx;
}

.current-url {
	font-size: 28rpx;
	color: #007aff;
	display: block;
	padding: 20rpx;
	background-color: #f0f7ff;
	border-radius: 8rpx;
	word-break: break-all;
}

.button-group {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
	margin-bottom: 40rpx;
}

.save-btn, .test-btn, .reset-btn {
	width: 100%;
	height: 88rpx;
	line-height: 88rpx;
	border-radius: 8rpx;
	font-size: 32rpx;
	border: none;
}

.save-btn {
	background: linear-gradient(135deg, #007aff 0%, #0051d5 100%);
	color: #fff;
}

.test-btn {
	background-color: #34c759;
	color: #fff;
}

.reset-btn {
	background-color: #ff9500;
	color: #fff;
}

.tips {
	background-color: #fff;
	border-radius: 16rpx;
	padding: 30rpx;
}

.tips-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	display: block;
	margin-bottom: 20rpx;
}

.tips-item {
	font-size: 26rpx;
	color: #666;
	line-height: 1.8;
	display: block;
	margin-bottom: 10rpx;
}
</style>


