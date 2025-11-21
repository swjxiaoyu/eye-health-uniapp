<template>
	<view class="container">
		<view style="background: red; color: white; padding: 100rpx; text-align: center; font-size: 48rpx;">
			<text>测试页面</text>
		</view>
		<view style="padding: 40rpx; background: white; margin: 20rpx;">
			<text style="font-size: 32rpx;">如果看到这个，说明页面可以渲染</text>
		</view>
		<view style="padding: 40rpx; background: #e8f5e9; margin: 20rpx; border: 2px solid #4caf50;">
			<text style="font-size: 28rpx; color: #2e7d32;">状态: {{ message }}</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			message: '页面已加载'
		}
	},
	onLoad() {
		console.log('[Test] 页面 onLoad')
		// 强制关闭启动屏
		// #ifdef APP-PLUS
		setTimeout(() => {
			try {
				plus.navigator.closeSplashscreen()
				console.log('[Test] 已关闭启动屏')
			} catch (e) {
				console.error('[Test] 关闭启动屏失败:', e)
			}
		}, 500)
		// #endif
	},
	onReady() {
		console.log('[Test] 页面 onReady')
	},
	onShow() {
		console.log('[Test] 页面 onShow')
	}
}
</script>

<style>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 20rpx;
}
</style>

