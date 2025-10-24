<template>
	<view class="container">
		<!-- 对话区域 -->
		<scroll-view class="chat-container" scroll-y="true" :scroll-top="scrollTop" scroll-with-animation="true">
			<view class="chat-messages">
				<view v-for="message in messages" :key="message.id" :class="['message', message.type]">
					<view v-if="message.type === 'user'" class="message-content user">
						<view class="message-bubble">
							<text class="message-text">{{ message.content }}</text>
							<text class="message-time">{{ formatTime(message.timestamp) }}</text>
						</view>
						<image :src="message.avatar" class="message-avatar"></image>
					</view>
					
					<view v-else class="message-content bot">
						<image :src="message.avatar" class="message-avatar"></image>
						<view class="message-bubble">
							<text class="message-text">{{ message.content }}</text>
							<text class="message-time">{{ formatTime(message.timestamp) }}</text>
						</view>
					</view>
				</view>
				
				<!-- 输入状态指示器 -->
				<view v-if="isTyping" class="typing-indicator">
					<image src="/static/images/bot-avatar.jpg" class="message-avatar"></image>
					<view class="typing-bubble">
						<view class="typing-dots">
							<view class="dot"></view>
							<view class="dot"></view>
							<view class="dot"></view>
						</view>
					</view>
				</view>
			</view>
		</scroll-view>

		<!-- 快捷回复标签 -->
		<view class="quick-replies">
			<scroll-view class="quick-scroll" scroll-x="true" show-scrollbar="false">
				<view class="quick-list">
					<view 
						v-for="reply in quickReplies" 
						:key="reply"
						class="quick-item"
						@click="sendQuickReply(reply)"
					>
						<text class="quick-text">{{ reply }}</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 输入区域 -->
		<view class="input-area">
			<view class="input-tools">
				<view class="tool-btn" @click="toggleVoiceInput">
					<text class="tool-icon">🎤</text>
				</view>
				<view class="tool-btn" @click="toggleImageInput">
					<text class="tool-icon">📷</text>
				</view>
			</view>
			
			<view class="input-container">
				<input 
					v-model="inputText" 
					placeholder="输入您的问题..." 
					class="text-input"
					@confirm="sendMessage"
					:disabled="isTyping"
				/>
				<button class="send-btn" @click="sendMessage" :disabled="!inputText.trim() || isTyping">
					<text class="send-icon">📤</text>
				</button>
			</view>
		</view>

		<!-- 语音录制弹窗 -->
		<uni-popup ref="voicePopup" type="center" :mask-click="false">
			<view class="voice-popup">
				<view class="voice-content">
					<view class="voice-animation" :class="{ recording: isRecording }">
						<text class="voice-icon">🎤</text>
					</view>
					<text class="voice-text">{{ isRecording ? '正在录音...' : '点击开始录音' }}</text>
					<text class="voice-tip">松开结束录音</text>
				</view>
				<view class="voice-actions">
					<button class="voice-btn cancel" @click="cancelVoice">取消</button>
					<button class="voice-btn confirm" @click="confirmVoice" v-if="isRecording">完成</button>
				</view>
			</view>
		</uni-popup>

		<!-- 图片选择弹窗 -->
		<uni-popup ref="imagePopup" type="bottom">
			<view class="image-popup">
				<view class="image-options">
					<button class="image-btn" @click="chooseFromAlbum">从相册选择</button>
					<button class="image-btn" @click="takePhoto">拍照</button>
				</view>
				<button class="cancel-btn" @click="closeImagePopup">取消</button>
			</view>
		</uni-popup>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'

// 响应式数据
const messages = ref([
	{
		id: 1,
		type: 'bot',
		content: '您好！我是您的眼健康AI助手，有什么可以帮助您的吗？',
		timestamp: new Date(),
		avatar: '/static/images/bot-avatar.jpg'
	}
])

const inputText = ref('')
const isTyping = ref(false)
const isRecording = ref(false)
const scrollTop = ref(0)

const quickReplies = ref([
	'眼部疲劳怎么办？',
	'推荐护眼产品',
	'如何预防近视？',
	'眼压正常值是多少？',
	'叶黄素的作用',
	'蓝光对眼睛的危害'
])

// 方法
const sendMessage = async () => {
	if (!inputText.value.trim() || isTyping.value) return
	
	const userMessage = {
		id: Date.now(),
		type: 'user',
		content: inputText.value,
		timestamp: new Date(),
		avatar: '/static/images/user-avatar.jpg'
	}
	
	messages.value.push(userMessage)
	const messageText = inputText.value
	inputText.value = ''
	
	// 滚动到底部
	await nextTick()
	scrollToBottom()
	
	// 显示输入状态
	isTyping.value = true
	
	// 模拟AI回复
	setTimeout(() => {
		const botMessage = {
			id: Date.now() + 1,
			type: 'bot',
			content: generateAIResponse(messageText),
			timestamp: new Date(),
			avatar: '/static/images/bot-avatar.jpg'
		}
		
		messages.value.push(botMessage)
		isTyping.value = false
		
		// 滚动到底部
		nextTick(() => {
			scrollToBottom()
		})
	}, 1500)
}

const sendQuickReply = (reply) => {
	inputText.value = reply
	sendMessage()
}

const generateAIResponse = (userInput) => {
	// 简单的关键词匹配回复
	const responses = {
		'疲劳': '眼部疲劳是很常见的问题，建议您：\n1. 每20分钟休息一次，看远处20秒\n2. 使用护眼产品如叶黄素\n3. 保持充足的睡眠\n4. 减少长时间用眼',
		'推荐': '根据您的需求，我推荐以下护眼产品：\n1. 护眼叶黄素软胶囊 - 保护视网膜\n2. 蓝光护目镜 - 减少蓝光伤害\n3. 眼部按摩仪 - 缓解疲劳',
		'近视': '预防近视的方法：\n1. 保持正确的用眼姿势\n2. 控制用眼时间\n3. 多进行户外活动\n4. 定期检查视力',
		'眼压': '正常眼压范围是10-21mmHg，如果眼压异常请及时就医检查。',
		'叶黄素': '叶黄素是重要的护眼营养素，主要作用：\n1. 保护视网膜\n2. 过滤蓝光\n3. 抗氧化\n4. 预防黄斑变性',
		'蓝光': '蓝光对眼睛的危害：\n1. 导致眼部疲劳\n2. 影响睡眠质量\n3. 可能损伤视网膜\n4. 建议使用防蓝光产品'
	}
	
	// 查找匹配的关键词
	for (const [keyword, response] of Object.entries(responses)) {
		if (userInput.includes(keyword)) {
			return response
		}
	}
	
	// 默认回复
	return '感谢您的提问！我是专业的眼健康AI助手，可以为您提供护眼建议、产品推荐等服务。如果您有具体的眼部问题，请详细描述，我会尽力帮助您。'
}

const toggleVoiceInput = () => {
	uni.$refs.voicePopup.open()
}

const toggleImageInput = () => {
	uni.$refs.imagePopup.open()
}

const cancelVoice = () => {
	isRecording.value = false
	uni.$refs.voicePopup.close()
}

const confirmVoice = () => {
	isRecording.value = false
	uni.$refs.voicePopup.close()
	
	// 模拟语音识别结果
	const voiceText = '我想了解护眼产品'
	inputText.value = voiceText
	sendMessage()
}

const chooseFromAlbum = () => {
	uni.chooseImage({
		count: 1,
		sourceType: ['album'],
		success: (res) => {
			// 处理选择的图片
			handleImageUpload(res.tempFilePaths[0])
			uni.$refs.imagePopup.close()
		}
	})
}

const takePhoto = () => {
	uni.chooseImage({
		count: 1,
		sourceType: ['camera'],
		success: (res) => {
			// 处理拍摄的图片
			handleImageUpload(res.tempFilePaths[0])
			uni.$refs.imagePopup.close()
		}
	})
}

const closeImagePopup = () => {
	uni.$refs.imagePopup.close()
}

const handleImageUpload = (imagePath) => {
	// 模拟图片分析
	const imageMessage = {
		id: Date.now(),
		type: 'user',
		content: '[图片]',
		timestamp: new Date(),
		avatar: '/static/images/user-avatar.jpg',
		image: imagePath
	}
	
	messages.value.push(imageMessage)
	
	// AI分析图片
	setTimeout(() => {
		const analysisMessage = {
			id: Date.now() + 1,
			type: 'bot',
			content: '我已经分析了您上传的图片，看起来是眼部相关的检查报告。建议您咨询专业医生进行详细解读。',
			timestamp: new Date(),
			avatar: '/static/images/bot-avatar.jpg'
		}
		
		messages.value.push(analysisMessage)
	}, 2000)
}

const scrollToBottom = () => {
	scrollTop.value = 99999
}

const formatTime = (timestamp) => {
	const date = new Date(timestamp)
	const hours = date.getHours().toString().padStart(2, '0')
	const minutes = date.getMinutes().toString().padStart(2, '0')
	return `${hours}:${minutes}`
}

// 生命周期
onMounted(() => {
	// 初始化对话
	initializeChat()
})

const initializeChat = () => {
	// 模拟加载历史消息
	console.log('初始化对话')
}
</script>

<style scoped>
.container {
	height: 100vh;
	display: flex;
	flex-direction: column;
	background-color: #f5f5f5;
}

/* 对话区域 */
.chat-container {
	flex: 1;
	padding: 20rpx;
}

.chat-messages {
	padding-bottom: 20rpx;
}

.message {
	margin-bottom: 30rpx;
}

.message-content {
	display: flex;
	align-items: flex-end;
}

.message-content.user {
	justify-content: flex-end;
}

.message-content.bot {
	justify-content: flex-start;
}

.message-avatar {
	width: 60rpx;
	height: 60rpx;
	border-radius: 50%;
	background-color: #e9ecef;
}

.message-content.user .message-avatar {
	margin-left: 20rpx;
}

.message-content.bot .message-avatar {
	margin-right: 20rpx;
}

.message-bubble {
	max-width: 500rpx;
	padding: 20rpx 30rpx;
	border-radius: 30rpx;
	position: relative;
}

.message-content.user .message-bubble {
	background-color: #27ae60;
	color: white;
	border-bottom-right-radius: 10rpx;
}

.message-content.bot .message-bubble {
	background-color: white;
	color: #333;
	border-bottom-left-radius: 10rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.message-text {
	font-size: 28rpx;
	line-height: 1.5;
	word-wrap: break-word;
}

.message-time {
	font-size: 20rpx;
	opacity: 0.7;
	margin-top: 10rpx;
	display: block;
}

/* 输入状态指示器 */
.typing-indicator {
	display: flex;
	align-items: flex-end;
	margin-bottom: 30rpx;
}

.typing-bubble {
	background-color: white;
	padding: 20rpx 30rpx;
	border-radius: 30rpx;
	border-bottom-left-radius: 10rpx;
	margin-left: 20rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.typing-dots {
	display: flex;
	gap: 8rpx;
}

.dot {
	width: 12rpx;
	height: 12rpx;
	background-color: #999;
	border-radius: 50%;
	animation: typing 1.4s infinite;
}

.dot:nth-child(2) {
	animation-delay: 0.2s;
}

.dot:nth-child(3) {
	animation-delay: 0.4s;
}

@keyframes typing {
	0%, 60%, 100% {
		transform: translateY(0);
	}
	30% {
		transform: translateY(-10rpx);
	}
}

/* 快捷回复 */
.quick-replies {
	padding: 20rpx;
	background-color: white;
	border-top: 1rpx solid #eee;
}

.quick-scroll {
	white-space: nowrap;
}

.quick-list {
	display: flex;
	gap: 20rpx;
}

.quick-item {
	padding: 16rpx 24rpx;
	background-color: #f8f9fa;
	border-radius: 25rpx;
	flex-shrink: 0;
}

.quick-text {
	font-size: 24rpx;
	color: #666;
}

/* 输入区域 */
.input-area {
	background-color: white;
	padding: 20rpx;
	border-top: 1rpx solid #eee;
}

.input-tools {
	display: flex;
	gap: 20rpx;
	margin-bottom: 20rpx;
}

.tool-btn {
	width: 60rpx;
	height: 60rpx;
	background-color: #f8f9fa;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.tool-icon {
	font-size: 28rpx;
}

.input-container {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.text-input {
	flex: 1;
	padding: 20rpx 30rpx;
	background-color: #f8f9fa;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.send-btn {
	width: 60rpx;
	height: 60rpx;
	background-color: #27ae60;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	border: none;
}

.send-btn:disabled {
	background-color: #ccc;
}

.send-icon {
	font-size: 28rpx;
	color: white;
}

/* 语音录制弹窗 */
.voice-popup {
	background-color: white;
	border-radius: 20rpx;
	padding: 60rpx 40rpx;
	width: 500rpx;
	text-align: center;
}

.voice-content {
	margin-bottom: 40rpx;
}

.voice-animation {
	width: 120rpx;
	height: 120rpx;
	background-color: #f8f9fa;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	margin: 0 auto 30rpx;
}

.voice-animation.recording {
	background-color: #e8f5e8;
	animation: pulse 1s infinite;
}

@keyframes pulse {
	0% {
		transform: scale(1);
	}
	50% {
		transform: scale(1.1);
	}
	100% {
		transform: scale(1);
	}
}

.voice-icon {
	font-size: 48rpx;
}

.voice-text {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.voice-tip {
	font-size: 22rpx;
	color: #999;
}

.voice-actions {
	display: flex;
	gap: 20rpx;
}

.voice-btn {
	flex: 1;
	padding: 20rpx;
	border-radius: 50rpx;
	font-size: 26rpx;
	border: none;
}

.voice-btn.cancel {
	background-color: #f8f9fa;
	color: #666;
}

.voice-btn.confirm {
	background-color: #27ae60;
	color: white;
}

/* 图片选择弹窗 */
.image-popup {
	background-color: white;
	border-radius: 20rpx 20rpx 0 0;
	padding: 40rpx;
}

.image-options {
	display: flex;
	gap: 20rpx;
	margin-bottom: 30rpx;
}

.image-btn {
	flex: 1;
	padding: 24rpx;
	background-color: #27ae60;
	color: white;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.cancel-btn {
	width: 100%;
	padding: 24rpx;
	background-color: #f8f9fa;
	color: #666;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}
</style>
