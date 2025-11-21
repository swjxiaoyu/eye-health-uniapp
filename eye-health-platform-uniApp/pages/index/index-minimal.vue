<template>
	<view class="container">
		<view style="background: red; color: white; padding: 100rpx; text-align: center; font-size: 48rpx; position: fixed; top: 0; left: 0; right: 0; z-index: 9999;">
			<text>✅ 最简测试页面 - 如果看到这个，说明页面可以渲染</text>
		</view>
		<view style="margin-top: 200rpx; padding: 40rpx; background: white; margin: 20rpx; border: 2px solid blue;">
			<text style="font-size: 32rpx; color: black;">测试内容区域 1</text>
		</view>
		<view style="padding: 40rpx; background: #f0f0f0; margin: 20rpx; border: 2px solid green;">
			<text style="font-size: 28rpx; color: black;">当前时间: {{ currentTime }}</text>
		</view>
		<view style="padding: 40rpx; background: yellow; margin: 20rpx;">
			<text style="font-size: 28rpx; color: black;">测试内容区域 2</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			currentTime: '加载中...'
		}
	},
	onLoad() {
		console.log('[MinimalIndex] 页面 onLoad')
		this.currentTime = new Date().toLocaleString('zh-CN')
	},
	onReady() {
		console.log('[MinimalIndex] 页面 onReady')
	},
	onShow() {
		console.log('[MinimalIndex] 页面 onShow')
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 20rpx;
}
</style>

