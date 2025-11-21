<template>
	<view class="container">
		<view class="form-container">
			<view class="form-item">
				<text class="label">退款原因</text>
				<picker mode="selector" :range="reasonOptions" :value="reasonIndex" @change="onReasonChange">
					<view class="picker">{{ formData.reason || '请选择退款原因' }}</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="label">退款说明</text>
				<textarea class="textarea" v-model="formData.description" placeholder="请输入退款说明" />
			</view>
			
			<view class="form-item">
				<text class="label">上传凭证</text>
				<view class="upload-area">
					<view class="upload-item" v-for="(img, index) in formData.images" :key="index">
						<image :src="img" mode="aspectFill" class="upload-image" />
						<view class="delete-btn" @click="deleteImage(index)">×</view>
					</view>
					<view class="upload-btn" @click="chooseImage" v-if="formData.images.length < 3">
						<text>+</text>
					</view>
				</view>
			</view>
			
			<button class="btn btn-primary" @click="handleSubmit">提交申请</button>
		</view>
	</view>
</template>

<script>
import { ref } from 'vue'

export default {
	setup() {
		const formData = ref({
			reason: '',
			description: '',
			images: []
		})
		
		const reasonOptions = ['商品质量问题', '商品与描述不符', '不想要了', '其他']
		const reasonIndex = ref(0)
		
		const onReasonChange = (e) => {
			reasonIndex.value = e.detail.value
			formData.value.reason = reasonOptions[e.detail.value]
		}
		
		const chooseImage = () => {
			uni.chooseImage({
				count: 3 - formData.value.images.length,
				success: (res) => {
					formData.value.images = [...formData.value.images, ...res.tempFilePaths]
				}
			})
		}
		
		const deleteImage = (index) => {
			formData.value.images.splice(index, 1)
		}
		
		const handleSubmit = async () => {
			if (!formData.value.reason) {
				uni.showToast({
					title: '请选择退款原因',
					icon: 'none'
				})
				return
			}
			
			try {
				// TODO: 调用API提交退款申请
				uni.showToast({
					title: '提交成功',
					icon: 'success'
				})
				setTimeout(() => {
					uni.navigateBack()
				}, 1500)
			} catch (error) {
				uni.showToast({
					title: '提交失败',
					icon: 'none'
				})
			}
		}
		
		return {
			formData,
			reasonOptions,
			reasonIndex,
			onReasonChange,
			chooseImage,
			deleteImage,
			handleSubmit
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

.form-item {
	margin-bottom: 30rpx;
}

.label {
	font-size: 28rpx;
	color: #666;
	margin-bottom: 10rpx;
	display: block;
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

.textarea {
	width: 100%;
	min-height: 200rpx;
	padding: 20rpx;
	border: 1px solid #e0e0e0;
	border-radius: 8rpx;
	font-size: 28rpx;
	background-color: #fafafa;
}

.upload-area {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.upload-item {
	position: relative;
	width: 200rpx;
	height: 200rpx;
}

.upload-image {
	width: 100%;
	height: 100%;
	border-radius: 8rpx;
}

.delete-btn {
	position: absolute;
	top: -10rpx;
	right: -10rpx;
	width: 40rpx;
	height: 40rpx;
	line-height: 40rpx;
	text-align: center;
	background-color: #ff4444;
	color: #ffffff;
	border-radius: 50%;
	font-size: 32rpx;
}

.upload-btn {
	width: 200rpx;
	height: 200rpx;
	border: 2px dashed #e0e0e0;
	border-radius: 8rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 60rpx;
	color: #999;
}

.btn {
	width: 100%;
	height: 88rpx;
	line-height: 88rpx;
	border-radius: 8rpx;
	font-size: 32rpx;
	text-align: center;
	margin-top: 40rpx;
}

.btn-primary {
	background-color: #27ae60;
	color: #ffffff;
}
</style>






