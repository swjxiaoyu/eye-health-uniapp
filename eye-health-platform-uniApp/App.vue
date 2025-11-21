<template>
	<view id="app">
		<!-- 最简化的 App，不包含任何组件 -->
	</view>
</template>

<script>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'

export default {
	data() {
		return {}
	},
	onLaunch() {
		console.log('App Launch - 开始')
		// 立即尝试关闭启动屏
		// #ifdef APP-PLUS
		setTimeout(() => {
			try {
				if (typeof plus !== 'undefined' && plus.navigator) {
					plus.navigator.closeSplashscreen()
					console.log('App: 已关闭启动屏')
				} else {
					console.warn('App: plus 对象未就绪')
				}
			} catch (e) {
				console.error('App: 关闭启动屏失败', e)
			}
		}, 200)
		// #endif
		console.log('App Launch - 完成')
	},
	onShow() {
		console.log('App Show')
	},
	onHide() {
		console.log('App Hide')
	}
}
</script>

<style>
/* 全局样式 - 暂时注释掉，测试是否是 CSS 导致的问题 */
/* @import './static/css/common.css'; */

page {
	background-color: #f5f5f5;
	font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen', 'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue', sans-serif;
	-webkit-font-smoothing: antialiased;
	-moz-osx-font-smoothing: grayscale;
}

/* 全局重置 */
* {
	box-sizing: border-box;
	margin: 0;
	padding: 0;
}

/* 清除默认样式 */
button {
	border: none;
	background: none;
	padding: 0;
}

input, textarea {
	border: none;
	outline: none;
}

/* 通用工具类 */
.flex {
	display: flex;
}

.flex-center {
	display: flex;
	align-items: center;
	justify-content: center;
}

.flex-between {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.flex-column {
	display: flex;
	flex-direction: column;
}

.text-center {
	text-align: center;
}

.text-left {
	text-align: left;
}

.text-right {
	text-align: right;
}
</style>



