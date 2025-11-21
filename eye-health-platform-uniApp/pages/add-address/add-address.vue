<template>
	<view class="container">
		<view class="form-container">
			<view class="form-item">
				<text class="label">收货人</text>
				<input class="input" v-model="formData.name" placeholder="请输入收货人姓名" />
			</view>
			
			<view class="form-item">
				<text class="label">手机号</text>
				<input class="input" type="number" v-model="formData.phone" placeholder="请输入手机号" />
			</view>
			
			<view class="form-item">
				<text class="label">所在地区</text>
				<picker mode="region" @change="onRegionChange">
					<view class="picker">{{ formData.region || '请选择省市区' }}</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="label">详细地址</text>
				<textarea class="textarea" v-model="formData.detail" placeholder="请输入详细地址" />
			</view>
			
			<view class="form-item">
				<text class="label">设为默认地址</text>
				<switch :checked="formData.isDefault" @change="onDefaultChange" />
			</view>
			
			<button class="btn btn-primary" @click="handleSave">保存</button>
		</view>
	</view>
</template>

<script>
import { ref } from 'vue'

export default {
	setup() {
		const formData = ref({
			name: '',
			phone: '',
			region: '',
			detail: '',
			isDefault: false
		})
		
		const onRegionChange = (e) => {
			formData.value.region = e.detail.value.join(' ')
		}
		
		const onDefaultChange = (e) => {
			formData.value.isDefault = e.detail.value
		}
		
		const handleSave = async () => {
			try {
				// TODO: 调用API保存地址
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
		
		return {
			formData,
			onRegionChange,
			onDefaultChange,
			handleSave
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

.input, .textarea {
	width: 100%;
	padding: 20rpx;
	border: 1px solid #e0e0e0;
	border-radius: 8rpx;
	font-size: 28rpx;
	background-color: #fafafa;
}

.textarea {
	min-height: 200rpx;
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






