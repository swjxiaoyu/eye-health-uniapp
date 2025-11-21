<template>
	<view class="countdown-container">
		<view class="countdown-content">
			<view class="countdown-icon">
				<text class="icon">⏰</text>
			</view>
			<view class="countdown-info">
				<text class="countdown-title">订单即将超时</text>
				<text class="countdown-text">请在 {{ displayTime }} 内完成支付</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const props = defineProps({
	// 订单创建时间（时间戳，毫秒或秒）
	createdTime: {
		type: [Number, String],
		required: true
	},
	// 超时时间（分钟），默认30分钟
	timeoutMinutes: {
		type: Number,
		default: 30
	}
})

const emit = defineEmits(['timeout'])

const displayTime = ref('00:00:00')
let timer = null

// 格式化时间
const formatTime = (seconds) => {
	if (seconds <= 0) {
		return '00:00:00'
	}
	
	const hours = Math.floor(seconds / 3600)
	const minutes = Math.floor((seconds % 3600) / 60)
	const secs = seconds % 60
	
	return `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

// 计算剩余时间
const calculateRemainingTime = () => {
	try {
		// 获取订单创建时间
		let createdTimestamp = props.createdTime
		
		// 如果是字符串，转换为数字
		if (typeof createdTimestamp === 'string') {
			createdTimestamp = parseInt(createdTimestamp)
		}
		
		// 如果是秒级时间戳，转换为毫秒
		if (createdTimestamp < 10000000000) {
			createdTimestamp = createdTimestamp * 1000
		}
		
		const createdTime = new Date(createdTimestamp)
		const now = new Date()
		
		// 计算超时时间（创建时间 + 超时分钟数）
		const timeoutTime = new Date(createdTime.getTime() + props.timeoutMinutes * 60 * 1000)
		
		// 计算剩余时间（秒）
		const remainingSeconds = Math.floor((timeoutTime - now) / 1000)
		
		if (remainingSeconds <= 0) {
			// 已超时
			displayTime.value = '00:00:00'
			emit('timeout')
			if (timer) {
				clearInterval(timer)
				timer = null
			}
			return
		}
		
		// 更新显示时间
		displayTime.value = formatTime(remainingSeconds)
	} catch (error) {
		console.error('计算剩余时间失败:', error)
		displayTime.value = '00:00:00'
	}
}

// 启动倒计时
const startCountdown = () => {
	// 立即计算一次
	calculateRemainingTime()
	
	// 每秒更新一次
	timer = setInterval(() => {
		calculateRemainingTime()
	}, 1000)
}

// 停止倒计时
const stopCountdown = () => {
	if (timer) {
		clearInterval(timer)
		timer = null
	}
}

onMounted(() => {
	startCountdown()
})

onUnmounted(() => {
	stopCountdown()
})
</script>

<style scoped>
.countdown-container {
	background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
	border-radius: 16rpx;
	padding: 30rpx;
	margin: 20rpx 0;
	box-shadow: 0 4rpx 12rpx rgba(255, 107, 107, 0.3);
}

.countdown-content {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.countdown-icon {
	width: 80rpx;
	height: 80rpx;
	background-color: rgba(255, 255, 255, 0.2);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.countdown-icon .icon {
	font-size: 48rpx;
}

.countdown-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.countdown-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #ffffff;
}

.countdown-text {
	font-size: 28rpx;
	color: rgba(255, 255, 255, 0.9);
}

.countdown-text .time {
	font-weight: bold;
	font-size: 32rpx;
	color: #ffffff;
}
</style>





