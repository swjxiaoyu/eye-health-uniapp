<template>
	<view class="container">
		<view class="form-container">
			<view class="form-section">
				<text class="section-title">基本信息</text>
				
				<view class="form-item">
					<text class="label">档案名称</text>
					<input class="input" v-model="formData.name" placeholder="请输入档案名称" />
				</view>
				
				<view class="form-item">
					<text class="label">年龄</text>
					<input class="input" type="number" v-model="formData.age" placeholder="请输入年龄" />
				</view>
				
				<view class="form-item">
					<text class="label">性别</text>
					<picker mode="selector" :range="genderOptions" :value="genderIndex" @change="onGenderChange">
						<view class="picker">{{ formData.gender || '请选择性别' }}</view>
					</picker>
				</view>
				
				<view class="form-item">
					<text class="label">身高 (cm)</text>
					<input class="input" type="number" v-model="formData.height" placeholder="请输入身高" />
				</view>
				
				<view class="form-item">
					<text class="label">体重 (kg)</text>
					<input class="input" type="number" v-model="formData.weight" placeholder="请输入体重" />
				</view>
			</view>
			
			<view class="form-section">
				<text class="section-title">眼部健康</text>
				
				<view class="form-item">
					<text class="label">左眼视力</text>
					<input class="input" type="number" v-model="formData.leftEyeVision" placeholder="请输入左眼视力" />
				</view>
				
				<view class="form-item">
					<text class="label">右眼视力</text>
					<input class="input" type="number" v-model="formData.rightEyeVision" placeholder="请输入右眼视力" />
				</view>
			</view>
			
			<view class="button-group">
				<button class="btn btn-primary" @click="handleSave">保存</button>
				<button class="btn btn-secondary" @click="handleCancel">取消</button>
			</view>
		</view>
	</view>
</template>

<script>
import { ref, onMounted } from 'vue'

export default {
	setup() {
		const formData = ref({
			name: '',
			age: '',
			gender: '',
			height: '',
			weight: '',
			leftEyeVision: '',
			rightEyeVision: ''
		})
		
		const genderOptions = ['男', '女', '其他']
		const genderIndex = ref(0)
		
		onMounted(() => {
			// 获取路由参数
			const pages = getCurrentPages()
			const currentPage = pages[pages.length - 1]
			const options = currentPage.options || {}
			
			// 如果有ID，加载数据
			if (options.id) {
				loadData(options.id)
			}
		})
		
		const loadData = async (id) => {
			try {
				// TODO: 调用API加载数据
				// const response = await api.getHealthRecord(id)
				// formData.value = response.data
			} catch (error) {
				uni.showToast({
					title: '加载失败',
					icon: 'none'
				})
			}
		}
		
		const onGenderChange = (e) => {
			genderIndex.value = e.detail.value
			formData.value.gender = genderOptions[e.detail.value]
		}
		
		const handleSave = async () => {
			try {
				// TODO: 调用API保存数据
				// await api.updateHealthRecord(formData.value)
				uni.showToast({
					title: '保存成功',
					icon: 'success'
				})
				setTimeout(() => {
					uni.navigateBack()
				}, 1500)
			} catch (error) {
				uni.showToast({
					title: '保存失败',
					icon: 'none'
				})
			}
		}
		
		const handleCancel = () => {
			uni.navigateBack()
		}
		
		return {
			formData,
			genderOptions,
			genderIndex,
			onGenderChange,
			handleSave,
			handleCancel
		}
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 20rpx;
}

.form-container {
	background-color: #ffffff;
	border-radius: 16rpx;
	padding: 30rpx;
}

.form-section {
	margin-bottom: 40rpx;
}

.section-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.form-item {
	margin-bottom: 30rpx;
}

.label {
	font-size: 28rpx;
	color: #666;
	margin-bottom: 10rpx;
	display: block;
}

.input {
	width: 100%;
	height: 80rpx;
	line-height: 80rpx;
	padding: 0 20rpx;
	border: 1px solid #e0e0e0;
	border-radius: 8rpx;
	font-size: 28rpx;
	background-color: #fafafa;
}

.picker {
	width: 100%;
	height: 80rpx;
	line-height: 80rpx;
	padding: 0 20rpx;
	border: 1px solid #e0e0e0;
	border-radius: 8rpx;
	font-size: 28rpx;
	background-color: #fafafa;
}

.button-group {
	margin-top: 40rpx;
	display: flex;
	gap: 20rpx;
}

.btn {
	flex: 1;
	height: 88rpx;
	line-height: 88rpx;
	border-radius: 8rpx;
	font-size: 32rpx;
	text-align: center;
}

.btn-primary {
	background-color: #27ae60;
	color: #ffffff;
}

.btn-secondary {
	background-color: #e0e0e0;
	color: #666;
}
</style>






