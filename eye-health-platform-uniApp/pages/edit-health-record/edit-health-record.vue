<template>
	<view class="container">
		<view class="header">
			<text class="title">编辑健康档案</text>
		</view>
		
		<view class="content">
			<text class="debug-text">页面已加载</text>
			<text class="debug-text">档案ID: {{ profileId || '未获取到' }}</text>
			
			<view class="form-container">
				<view class="form-item">
					<text class="form-label">档案名称 *</text>
					<textarea 
						v-model="form.name" 
						placeholder="请输入档案名称" 
						class="form-textarea"
						maxlength="50"
					/>
				</view>
				
				<view class="form-item">
					<text class="form-label">年龄 *</text>
					<input 
						v-model="form.age" 
						placeholder="请输入年龄" 
						class="form-input"
						type="number"
						maxlength="3"
					/>
				</view>
				
				<view class="form-item">
					<text class="form-label">性别 *</text>
					<view class="gender-selector">
						<view 
							:class="['gender-option', { active: form.gender === 1 }]"
							@click="form.gender = 1"
						>
							<text class="gender-text">男</text>
						</view>
						<view 
							:class="['gender-option', { active: form.gender === 2 }]"
							@click="form.gender = 2"
						>
							<text class="gender-text">女</text>
						</view>
					</view>
				</view>
			</view>
			
			<view class="save-btn" @click="updateProfile">
				<text class="save-btn-text">更新档案</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 页面参数
const profileId = ref(null)

// 响应式数据
const form = reactive({
	id: null,
	name: '',
	age: '',
	gender: 0
})

// 表单验证
const validateForm = () => {
	if (!form.name.trim()) {
		uni.showToast({
			title: '请输入档案名称',
			icon: 'none'
		})
		return false
	}
	
	if (!form.age || form.age < 1 || form.age > 120) {
		uni.showToast({
			title: '请输入正确的年龄',
			icon: 'none'
		})
		return false
	}
	
	if (form.gender === 0) {
		uni.showToast({
			title: '请选择性别',
			icon: 'none'
		})
		return false
	}
	
	return true
}

// 更新档案
const updateProfile = async () => {
	if (!validateForm()) {
		return
	}
	
	try {
		const profileData = {
			name: form.name.trim(),
			age: parseInt(form.age),
			gender: form.gender
		}
		
		await api.health.updateHealthProfile(form.id, profileData)
		
		uni.showToast({
			title: '更新成功',
			icon: 'success'
		})
		
		setTimeout(() => {
			navigation.goBack()
		}, 1500)
		
	} catch (error) {
		console.error('更新健康档案失败:', error)
		uni.showToast({
			title: error.message || '更新失败，请重试',
			icon: 'none'
		})
	}
}

// 加载档案数据
const loadProfile = async () => {
	try {
		if (!profileId.value) {
			console.log('loadProfile: 档案ID不存在')
			uni.showToast({
				title: '档案ID不存在',
				icon: 'none'
			})
			return
		}
		
		console.log('loadProfile: 开始调用API获取档案详情，ID:', profileId.value)
		const response = await api.health.getHealthProfileDetail(profileId.value)
		console.log('loadProfile: API响应:', response)
		
		if (response.data) {
			const profile = response.data
			form.id = profile.id
			form.name = profile.name || ''
			form.age = profile.age ? profile.age.toString() : ''
			form.gender = profile.gender || 0
		}
		
	} catch (error) {
		console.error('加载档案详情失败:', error)
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	}
}

// 生命周期
onMounted(() => {
	console.log('编辑健康档案页面已挂载')
	
	// 获取页面参数
	const pages = getCurrentPages()
	const currentPage = pages[pages.length - 1]
	const options = currentPage.options
	
	console.log('编辑健康档案页面加载，参数:', options)
	console.log('页面路径:', currentPage.route)
	
	profileId.value = options.id
	console.log('获取到的档案ID:', profileId.value)
	
	if (profileId.value) {
		console.log('开始加载档案数据...')
		loadProfile()
	} else {
		console.log('档案ID不存在')
		uni.showToast({
			title: '档案ID不存在',
			icon: 'none'
		})
	}
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

.header {
	background-color: #27ae60;
	padding: 30rpx;
	text-align: center;
}

.title {
	font-size: 32rpx;
	color: white;
	font-weight: bold;
}

.content {
	padding: 30rpx;
}

.debug-text {
	display: block;
	font-size: 24rpx;
	color: #666;
	margin-bottom: 20rpx;
	padding: 20rpx;
	background-color: #f0f0f0;
	border-radius: 10rpx;
}

.form-container {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 30rpx;
}

.form-item {
	margin-bottom: 40rpx;
}

.form-item:last-child {
	margin-bottom: 0;
}

.form-label {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
	font-weight: 500;
}

.form-input {
	width: 100%;
	padding: 24rpx 30rpx;
	background-color: #ffffff;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}

.form-textarea {
	width: 100%;
	padding: 24rpx 30rpx;
	background-color: #ffffff;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	font-size: 28rpx;
	color: #333;
	min-height: 80rpx;
	box-sizing: border-box;
}

.gender-selector {
	display: flex;
	gap: 20rpx;
}

.gender-option {
	flex: 1;
	padding: 24rpx;
	background-color: #f8f9fa;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	text-align: center;
}

.gender-option.active {
	background-color: #27ae60;
	border-color: #27ae60;
}

.gender-text {
	font-size: 28rpx;
	color: #666;
}

.gender-option.active .gender-text {
	color: white;
}

.save-btn {
	background-color: #27ae60;
	border-radius: 50rpx;
	padding: 30rpx;
	text-align: center;
}

.save-btn-text {
	font-size: 32rpx;
	color: white;
	font-weight: bold;
}
</style>