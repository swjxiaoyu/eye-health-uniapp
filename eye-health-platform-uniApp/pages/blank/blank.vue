<template>
	<view class="container">
		<view style="background: #4CAF50; color: white; padding: 100rpx; text-align: center; font-size: 48rpx;">
			<text>✅ 空白测试页面</text>
		</view>
		<view style="padding: 40rpx; background: white; margin: 20rpx;">
			<text style="font-size: 32rpx;">如果看到这个，说明应用已成功启动</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {}
	},
	onLoad() {
		console.log('[Blank] 页面 onLoad')
		// #ifdef APP-PLUS
		setTimeout(() => {
			try {
				if (typeof plus !== 'undefined' && plus.navigator) {
					plus.navigator.closeSplashscreen()
					console.log('[Blank] 已关闭启动屏')
				}
			} catch (e) {
				console.error('[Blank] 关闭启动屏失败:', e)
			}
		}, 100)
		// #endif
	},
	onReady() {
		console.log('[Blank] 页面 onReady')
	},
	onShow() {
		console.log('[Blank] 页面 onShow')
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




