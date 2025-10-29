<template>
	<view class="countdown-wrapper" v-if="countdown > 0">
		<view class="countdown-box">
			<text class="countdown-icon">⏰</text>
			<text class="countdown-text">剩余 {{ formatTime(countdown) }}</text>
		</view>
	</view>
	<view class="timeout-box" v-else-if="!orderCancelled">
		<text class="timeout-icon">⚠️</text>
		<text class="timeout-text">订单已超时</text>
	</view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const props = defineProps({
	createdTime: {
		type: String,
		required: true
	}
})

const countdown = ref(0)
const orderCancelled = ref(false)
let countdownTimer = null

// 格式化时间显示
const formatTime = (seconds) => {
	const minutes = Math.floor(seconds / 60)
	const secs = seconds % 60
	return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 计算剩余时间
const calculateRemainingTime = () => {
	try {
		const createdTime = new Date(props.createdTime).getTime()
		const now = new Date().getTime()
		const elapsed = Math.floor((now - createdTime) / 1000) // 已过时间（秒）
		const remaining = 30 * 60 - elapsed // 剩余时间（30分钟）
		
		return remaining > 0 ? remaining : 0
	} catch (error) {
		console.error('计算剩余时间失败:', error)
		return 0
	}
}

// 开始倒计时
const startCountdown = () => {
	const remaining = calculateRemainingTime()
	countdown.value = remaining
	
	if (remaining <= 0) {
		orderCancelled.value = true
		return
	}
	
	countdownTimer = setInterval(() => {
		countdown.value--
		
		if (countdown.value <= 0) {
			clearInterval(countdownTimer)
			orderCancelled.value = true
			// 触发超时事件
			emit('timeout')
		}
	}, 1000)
}

// 停止倒计时
const stopCountdown = () => {
	if (countdownTimer) {
		clearInterval(countdownTimer)
		countdownTimer = null
	}
}

const emit = defineEmits(['timeout'])

onMounted(() => {
	startCountdown()
})

onUnmounted(() => {
	stopCountdown()
})
</script>

<style scoped>
.countdown-wrapper {
	margin-bottom: 10rpx;
}

.countdown-box {
	background: linear-gradient(135deg, #ff6b6b 0%, #ee5a6f 100%);
	border-radius: 10rpx;
	padding: 15rpx 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.countdown-icon {
	font-size: 28rpx;
	margin-right: 10rpx;
}

.countdown-text {
	color: white;
	font-size: 26rpx;
	font-weight: bold;
}

.timeout-box {
	background-color: #ff3b30;
	border-radius: 10rpx;
	padding: 15rpx 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.timeout-icon {
	font-size: 28rpx;
	margin-right: 10rpx;
}

.timeout-text {
	color: white;
	font-size: 26rpx;
	font-weight: bold;
}
</style>

