<template>
	<view class="container">
		<view style="background: red; color: white; padding: 100rpx; text-align: center; font-size: 48rpx;">
			<text>测试页面 - 如果看到这个，说明页面渲染正常</text>
		</view>
		<view style="padding: 40rpx; background: white; margin: 20rpx; border-radius: 20rpx;">
			<text style="font-size: 32rpx; color: #333;">这是一个简单的测试页面</text>
		</view>
		<view style="padding: 40rpx; background: #f0f0f0; margin: 20rpx; border-radius: 20rpx;">
			<text style="font-size: 28rpx; color: #666;">页面内容应该显示在这里</text>
		</view>
	</view>
</template>

<script setup>
console.log('[SimpleIndex] 页面脚本开始执行')
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 20rpx;
}
</style>




