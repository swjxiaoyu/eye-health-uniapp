<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="header-left">
					<text class="header-title">AI聊天</text>
				</view>
				<view class="header-right"></view>
			</view>
		</view>

		<!-- 对话区域 -->
		<scroll-view class="chat-container" scroll-y="true" :scroll-top="scrollTop" scroll-with-animation="true" show-scrollbar="true">
			<view class="chat-messages">
				<view v-for="message in messages" :key="message.id" :class="['message', message.type]">
					<!-- 用户消息 -->
					<view v-if="message.type === 'user'" class="message-content user">
						<view class="message-bubble">
							<text class="message-text">{{ message.content }}</text>
							<text class="message-time">{{ formatTime(message.timestamp) }}</text>
						</view>
						<view class="message-avatar">
							<component :is="renderIcon(User, 32, '#ffffff')" />
						</view>
					</view>
					<!-- AI 消息 -->
					<view v-else class="message-content bot">
						<view class="message-avatar">
							<component :is="renderIcon(ChatDotRound, 32, '#3498db')" />
						</view>
						<view class="message-bubble">
							<view class="message-text" v-html="message.content"></view>
							<view v-if="message.isStreaming" class="streaming-indicator">
								<view class="streaming-dot"></view>
								<view class="streaming-dot"></view>
								<view class="streaming-dot"></view>
							</view>
							<text class="message-time">{{ formatTime(message.timestamp) }}</text>
						</view>
					</view>
				</view>
				
				<!-- 输入状态指示器 -->
				<!-- <view v-if="isTyping" class="typing-indicator">
					<image src="/static/images/bot-avatar.jpg" class="message-avatar"></image>
					<view class="typing-bubble">
						<view class="typing-dots">
							<view class="dot"></view>
							<view class="dot"></view>
							<view class="dot"></view>
						</view>
					</view>
				</view> -->
			</view>
		</scroll-view>

		<!-- 输入区域 -->
		<view class="input-area">
			<view class="input-container" :class="{ 'recording': isRecording }">
				<!-- 键盘/录音切换图标 -->
				<view class="input-icon" @click="toggleInputMode">
					<component :is="renderIcon(inputMode === 'keyboard' ? VideoCamera : Edit, 24, '#3498db')" />
				</view>
				
				<!-- 键盘模式：显示输入框 -->
				<view v-if="inputMode === 'keyboard'" class="keyboard-input" @click="focusInput">
					<input 
						v-model="inputText" 
						placeholder="发消息" 
						class="text-input"
						@confirm="sendMessage"
						:disabled="isTyping"
						:focus="inputFocus"
						@focus="onInputFocus"
						@blur="onInputBlur"
						confirm-type="send"
						:auto-focus="true"
					/>
				</view>
				
				<!-- 录音模式：显示按住说话 -->
				<view v-else class="voice-input" @touchstart="startVoiceInput" @touchend="endVoiceInput">
					<view v-if="isRecording" class="recording-indicator">
						<view class="recording-dot"></view>
						<text class="recording-text">正在录音...</text>
					</view>
					<text v-else class="voice-text">按住 说话</text>
				</view>
				
				<view class="input-icon" @click="toggleImageInput">
					<component :is="renderIcon(Camera, 24, '#3498db')" />
				</view>
				<view class="input-icon" @click="showMoreOptions">
					<component :is="renderIcon(Plus, 24, '#3498db')" />
				</view>
			</view>
		</view>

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
		
		<!-- 拍照确认弹窗 -->
		<uni-popup v-if="showImagePopup" ref="imagePopup" type="bottom" :mask-click="false" :safe-area="false" :animation="true">
			<view class="camera-popup">
				<view class="camera-content">
					<text class="camera-title">拍照上传</text>
					<text class="camera-desc">点击确认开始拍照</text>
				</view>
				<view class="camera-actions">
					<button class="camera-btn cancel" @click="closeImagePopup">取消</button>
					<button class="camera-btn confirm" @click="takePhoto">拍照</button>
				</view>
			</view>
		</uni-popup>
		
		<!-- 自定义底部导航栏 -->
		<custom-tabbar />
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, h } from 'vue'
import { api } from '@/utils/api.js'
import MarkdownIt from 'markdown-it'
// ElementPlus 图标
import { User, ChatDotRound, VideoCamera, Edit, Camera, Plus } from '@element-plus/icons-vue'

// 图标渲染函数
const renderIcon = (IconComponent, size = 28, color = '#333') => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: size + 'rpx', 
			height: size + 'rpx',
			color: color
		} 
	})
}

const md = new MarkdownIt()

// 响应式数据
const messages = ref([])

const inputText = ref('')
const isTyping = ref(false)
const isRecording = ref(false)
const scrollTop = ref(0)
const inputMode = ref('voice') // 'voice' 或 'keyboard'
const showImagePopup = ref(false) // 控制拍照弹窗显示
const inputFocus = ref(false) // 控制输入框聚焦状态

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
		timestamp: new Date()
	}
	
	messages.value.push(userMessage)
	const messageText = inputText.value
	inputText.value = ''
	
	// 滚动到底部
	nextTick(() => {
		scrollToBottom()
	})
	
	// 显示输入状态
	isTyping.value = true
	
	try {
		 // 获取用户信息
		 const userInfo = uni.getStorageSync('userInfo')
		 console.log('=== 调试：userInfo 内容 ===', userInfo)
		 
		 // 尝试从不同可能的键名获取用户ID
		 const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
		 console.log('=== 调试：userId ===', userId)
		 
		 if (!userInfo || !userId) {
		 	console.log('=== 调试：用户未登录或ID无效 ===')
		 	// 用户未登录，引导到登录页面
		 	uni.showModal({
		 		title: '提示',
		 		content: '请先登录后再使用AI聊天功能',
		 		showCancel: true,
		 		confirmText: '去登录',
		 		cancelText: '取消',
		 		success: (res) => {
		 			if (res.confirm) {
		 				uni.navigateTo({
		 					url: '/pages/login/login'
		 				})
		 			}
		 		}
		 	})
		 	// 移除刚添加的用户消息
		 	messages.value.pop()
		 	return
		 }
		
		// 调用后端AI流式聊天接口
		await callStreamChat(userId, messageText)
	} catch (error) {
		console.error('AI聊天失败:', error)
		
		// 如果后端调用失败，显示错误消息
		if (error.message !== '用户未登录') {
			const errorMessage = {
				id: Date.now() + 1,
				type: 'bot',
				content: error.message || '抱歉，AI服务暂时不可用，请稍后重试。',
				timestamp: new Date()
			}
			
			messages.value.push(errorMessage)
		}
	} finally {
		isTyping.value = false
		
		// 滚动到底部
		nextTick(() => {
			scrollToBottom()
		})
		
		// AI回复完成后，如果当前是键盘模式，自动弹出键盘
		if (inputMode.value === 'keyboard') {
			setTimeout(() => {
				inputFocus.value = true
			}, 500) // 延迟500ms确保UI更新完成
		}
	}
}

// 调用流式聊天接口
const callStreamChat = async (userId, message) => {
  return new Promise((resolve, reject) => {
    const botMessageId = Date.now() + 1
    const botMessage = {
      id: botMessageId,
      type: 'bot',
      content: '',
      timestamp: new Date(),
      isStreaming: true
    }

    messages.value.push(botMessage)

    const eventSource = api.ai.createStreamConnection(userId, message)
    let closed = false
    let buffer = ''
    let flushTimer = null

     // 接收AI消息
     eventSource.addEventListener("message", (event) => {
       const data = event.data
       buffer += data

       if (!flushTimer) {
         flushTimer = setTimeout(() => {
           const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
           if (messageIndex !== -1) {
             // 将 Markdown 渲染为 HTML
             messages.value[messageIndex].content = md.render(buffer)
             nextTick(scrollToBottom)
           }
           //buffer = ''
           flushTimer = null
         }, 80) // 每 80ms 刷新一次
       }
     })

     // 监听流式完成事件
     eventSource.addEventListener("complete", () => {
       console.log('流式响应完成')
       if (!closed) {
         closed = true
         eventSource.close()
         
         // 处理最后的buffer内容
         if (buffer.trim()) {
           const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
           if (messageIndex !== -1) {
             messages.value[messageIndex].content = md.render(buffer)
           }
         }
         
         // 标记流式完成
         const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
         if (messageIndex !== -1) {
           messages.value[messageIndex].isStreaming = false
         }
         
         resolve()
       }
     })

     // 错误事件
     eventSource.addEventListener("error", (event) => {
       if (!closed) {
         closed = true
         eventSource.close()
         
         // 标记流式完成并显示错误
         const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
         if (messageIndex !== -1) {
           messages.value[messageIndex].isStreaming = false
           messages.value[messageIndex].content = '抱歉，AI回复失败，请稍后重试。'
         }
       }
       console.error("SSE error:", event)
    //    reject(new Error(event.data || 'AI流式错误'))
     })

     // SSE 关闭检测（onerror 或后端断流）
     eventSource.onopen = () => console.log('SSE 连接已建立')
     eventSource.onerror = () => {
       if (!closed) {
         closed = true
         eventSource.close()
         
         // 标记流式完成
         const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
         if (messageIndex !== -1) {
           messages.value[messageIndex].isStreaming = false
         }
       }
       resolve()
     }

     // 超时保护
     setTimeout(() => {
       if (!closed) {
         closed = true
         eventSource.close()
         
         // 标记流式完成
         const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
         if (messageIndex !== -1) {
           messages.value[messageIndex].isStreaming = false
           messages.value[messageIndex].content = '请求超时，请稍后重试。'
         }
         
         reject(new Error('请求超时'))
       }
     }, 100000)
  })
}


const sendQuickReply = (reply) => {
	inputText.value = reply
	sendMessage()
}


const toggleImageInput = () => {
	showImagePopup.value = true
	nextTick(() => {
		if (uni.$refs.imagePopup) {
			uni.$refs.imagePopup.open()
		}
	})
}


const takePhoto = () => {
	// 先关闭弹窗
	showImagePopup.value = false
	if (uni.$refs.imagePopup) {
		uni.$refs.imagePopup.close()
	}
	
	// 然后打开相机
	uni.chooseImage({
		count: 1,
		sourceType: ['camera'],
		success: (res) => {
			// 处理拍摄的图片
			handleImageUpload(res.tempFilePaths[0])
		},
		fail: (err) => {
			console.log('拍照失败:', err)
			uni.showToast({
				title: '拍照失败',
				icon: 'none'
			})
		}
	})
}

const closeImagePopup = () => {
	showImagePopup.value = false
	if (uni.$refs.imagePopup) {
		uni.$refs.imagePopup.close()
	}
}

const handleImageUpload = async (imagePath) => {
	try {
		// 显示用户上传的图片消息
		const imageMessage = {
			id: Date.now(),
			type: 'user',
			content: '[图片]',
			timestamp: new Date(),
			image: imagePath
		}
		
		messages.value.push(imageMessage)
		
		// 滚动到底部
		await nextTick()
		scrollToBottom()
		
		// 显示AI分析状态
		isTyping.value = true
		
		// 获取用户信息
		const userInfo = uni.getStorageSync('userInfo')
		if (!userInfo || !userInfo.id) {
			throw new Error('用户未登录')
		}
		
		// 上传图片到后端进行AI分析
		const uploadResult = await api.upload.uploadImage(imagePath)
		
		// 调用多模态AI分析接口
		const response = await api.ai.multimodalChat({
			userId: userInfo.id,
			message: '请分析这张图片',
			imageUrl: uploadResult.url,
			timestamp: new Date().toISOString()
		})
		
		if (response && response.data) {
			const analysisMessage = {
				id: Date.now() + 1,
				type: 'bot',
				content: md.render(response.data.reply || response.data.content || response.data),
				timestamp: new Date()
			}
			
			messages.value.push(analysisMessage)
		} else {
			// 如果后端调用失败，显示错误消息
			const errorMessage = {
				id: Date.now() + 1,
				type: 'bot',
				content: '抱歉，图片分析服务暂时不可用，请稍后重试。',
				timestamp: new Date()
			}
			
			messages.value.push(errorMessage)
		}
		
	} catch (error) {
		console.error('图片分析失败:', error)
		
		// 如果分析失败，显示错误消息
		const errorMessage = {
			id: Date.now() + 1,
			type: 'bot',
			content: '抱歉，图片分析失败，请稍后重试。',
			timestamp: new Date()
		}
		
		messages.value.push(errorMessage)
	} finally {
		isTyping.value = false
		
		// 滚动到底部
		nextTick(() => {
			scrollToBottom()
		})
	}
}


const scrollToBottom = () => {
	// 使用更大的值确保滚动到底部
	scrollTop.value = 999999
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
	
	// 如果默认是键盘模式，延迟弹出键盘
	if (inputMode.value === 'keyboard') {
		setTimeout(() => {
			inputFocus.value = true
		}, 1000) // 延迟1秒确保页面完全加载
	}
	
	// 页面完全加载后再次确保滚动到底部
	// setTimeout(() => {
	// 	scrollToBottom()
	// }, 1500)
})

const initializeChat = async () => {
	try {
		console.log('开始初始化对话...')
		
		// 获取用户信息
		const userInfo = uni.getStorageSync('userInfo')
		if (!userInfo || !userInfo.id) {
			console.log('用户未登录，显示空消息列表')
			// 如果用户未登录，显示空消息列表
			messages.value = []
			return
		}
		
		// 从后端获取聊天记录
		const response = await api.ai.getChatHistory({
			userId: userInfo.id,
			limit: 20
		})
		
		if (response && response.data && response.data.length > 0) {
			// 转换后端数据格式为前端格式，并反转顺序（后端返回降序，前端需要升序显示）
			messages.value = response.data.reverse().map((item, index) => {
				const messageType = item.messageType === 'user' ? 'user' : 'bot'
				let content = item.content || item.message
				
				// 如果是AI消息，需要解析Markdown格式
				if (messageType === 'bot' && content) {
					content = md.render(content)
				}
				
				return {
					id: item.id || Date.now() + index,
					type: messageType,
					content: content,
					timestamp: new Date(item.createdTime || item.createdAt || item.timestamp || Date.now())
				}
			})
			
			console.log('成功加载聊天记录:', messages.value.length, '条')
		} else {
			// 如果没有历史记录，显示空消息列表
			messages.value = []
			console.log('没有历史聊天记录，显示空消息列表')
		}
		
		// 滚动到底部
		nextTick(() => {
			scrollToBottom()
		})
		
	} catch (error) {
		console.error('加载聊天记录失败:', error)
		
		// 如果加载失败，显示空消息列表
		messages.value = []
	}
}

// 新增功能按钮处理方法
const handleDeepThinking = () => {
	uni.showToast({
		title: '深度思考功能开发中',
		icon: 'none'
	})
}

const handleAIEdit = () => {
	uni.showToast({
		title: 'AI修图功能开发中',
		icon: 'none'
	})
}

const handleTranslate = () => {
	uni.showToast({
		title: '翻译功能开发中',
		icon: 'none'
	})
}

const handleAnalyze = () => {
	uni.showToast({
		title: '分析研究功能开发中',
		icon: 'none'
	})
}

const toggleInputMode = () => {
	// 切换输入模式
	inputMode.value = inputMode.value === 'keyboard' ? 'voice' : 'keyboard'
	
	// 如果切换到键盘模式，清空输入文本并自动聚焦
	if (inputMode.value === 'keyboard') {
		inputText.value = ''
		// 延迟聚焦，确保DOM更新完成
		nextTick(() => {
			inputFocus.value = true
		})
	} else {
		// 切换到录音模式时，取消聚焦
		inputFocus.value = false
	}
}

// 输入框聚焦事件
const onInputFocus = () => {
	inputFocus.value = true
	console.log('输入框已聚焦，键盘弹出')
}

// 输入框失焦事件
const onInputBlur = () => {
	inputFocus.value = false
	console.log('输入框失焦，键盘收起')
}

// 手动聚焦输入框
const focusInput = () => {
	if (inputMode.value === 'keyboard') {
		inputFocus.value = true
		console.log('手动触发键盘弹出')
	}
}

const startVoiceInput = () => {
	isRecording.value = true
	// 开始录音逻辑
	console.log('开始录音')
}

const endVoiceInput = async () => {
	if (isRecording.value) {
		isRecording.value = false
		// 结束录音并处理结果
		console.log('结束录音')
		
		try {
			// 这里应该调用语音识别接口
			// 暂时使用模拟结果
			const voiceText = await performVoiceRecognition()
			inputText.value = voiceText
			sendMessage()
		} catch (error) {
			console.error('语音识别失败:', error)
			uni.showToast({
				title: '语音识别失败，请重试',
				icon: 'none'
			})
		}
	}
}

// 语音识别功能
const performVoiceRecognition = async () => {
	// 这里应该调用后端语音识别接口
	// 暂时返回模拟结果
	return new Promise((resolve) => {
		setTimeout(() => {
			resolve('我想了解护眼产品')
		}, 1000)
	})
}

const showMoreOptions = () => {
	uni.showActionSheet({
		itemList: ['发送位置', '发送文件', '更多功能'],
		success: (res) => {
			uni.showToast({
				title: `选择了：${res.tapIndex + 1}`,
				icon: 'none'
			})
		}
	})
}
</script>

<style scoped>
/* 全局滚动禁用 */
page {
	overflow: hidden;
	height: 100vh;
}

.container {
	height: 100vh;
	display: flex;
	flex-direction: column;
	background-color: #f5f5f5;
	position: relative;
	overflow: hidden;
	padding-bottom: calc(100rpx + env(safe-area-inset-bottom));
}

/* 自定义头部 */
.header {
	background-color: white;
	padding: 50rpx 30rpx 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	position: relative;
	z-index: 100;
}

.header-content {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.header-left {
	flex: 1;
}

.header-title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
}

.header-right {
	width: 60rpx;
}

/* 对话区域 */
.chat-container {
	flex: 1;
	padding: 20rpx;
	padding-bottom: calc(260rpx + env(safe-area-inset-bottom));
	min-height: 0;
	overflow: hidden;
	position: relative;
	z-index: 1;
	width: 100%;
	box-sizing: border-box;
}

.chat-messages {
	padding-bottom: 20rpx;
	width: 100%;
	box-sizing: border-box;
}

.message {
	margin-bottom: 30rpx;
	width: 100%;
	box-sizing: border-box;
}

.message-content {
	display: flex;
	align-items: flex-start;
	width: 100%;
	max-width: 100%;
	box-sizing: border-box;
}

.message-content.user {
	justify-content: flex-end;
}

.message-content.bot {
	justify-content: flex-start;
	align-items: flex-start;
}

.message-avatar {
	width: 60rpx;
	height: 60rpx;
	border-radius: 50%;
	background-color: #f0f0f0;
	flex-shrink: 0;
	display: flex;
	justify-content: center;
	align-items: center;
	overflow: hidden;
}

.avatar-text {
	font-size: 40rpx;
}

.message-content.user .message-avatar {
	margin-left: 20rpx;
	order: 2;
	background-color: #3498db;
}

.message-content.bot .message-avatar {
	margin-right: 20rpx;
	order: 1;
	align-self: flex-start;
	background-color: #EBF5FB;
}

.message-bubble {
	max-width: calc(100% - 100rpx);
	min-width: 0;
	padding: 20rpx 30rpx;
	border-radius: 30rpx;
	position: relative;
	flex: 0 1 auto;
	box-sizing: border-box;
	overflow: hidden;
}

.message-content.user .message-bubble {
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	border-bottom-right-radius: 10rpx;
	order: 1;
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
}

.message-content.bot .message-bubble {
	background-color: white;
	color: #333;
	border-bottom-left-radius: 10rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.08);
	order: 2;
	align-self: flex-start;
}

.message-text {
	font-size: 28rpx;
	line-height: 1.5;
	word-wrap: break-word;
	word-break: break-word;
	overflow-wrap: break-word;
	max-width: 100%;
	overflow: hidden;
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
	flex-shrink: 0;
	overflow: hidden;
	min-height: 100rpx;
	max-height: 120rpx;
	position: fixed;
	bottom: calc(240rpx + env(safe-area-inset-bottom));
	left: 0;
	right: 0;
	z-index: 10;
}

.quick-scroll {
	white-space: nowrap;
	overflow-x: auto; /* 只允许水平滚动 */
	overflow-y: hidden; /* 禁止垂直滚动 */
	-webkit-overflow-scrolling: touch; /* iOS平滑滚动 */
}

.quick-list {
	display: flex;
	gap: 20rpx;
}

.quick-item {
	padding: 16rpx 24rpx;
	background-color: #f8f9fa;
	border-radius: 24rpx;
	flex-shrink: 0;
	min-height: 60rpx;
	display: flex;
	align-items: center;
	border: 2rpx solid #e9ecef;
	transition: all 0.3s ease;
}

.quick-item:active {
	background-color: #EBF5FB;
	border-color: #3498db;
	transform: scale(0.98);
}

.quick-text {
	font-size: 24rpx;
	color: #666;
}

/* 功能按钮区域 */
.feature-buttons {
	display: flex;
	justify-content: space-around;
	padding: 30rpx 20rpx;
	background-color: white;
	border-top: 1rpx solid #eee;
}

.feature-btn {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 10rpx;
}

.feature-icon {
	width: 80rpx;
	height: 80rpx;
	border-radius: 20rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 10rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.feature-icon.deep-thinking {
	background: linear-gradient(135deg, #20c997, #17a2b8);
}

.feature-icon.ai-edit {
	background: linear-gradient(135deg, #6f42c1, #e83e8c);
}

.feature-icon.translate {
	background: linear-gradient(135deg, #20c997, #17a2b8);
}

.feature-icon.analyze {
	background: linear-gradient(135deg, #007bff, #17a2b8);
}

.icon-text {
	font-size: 32rpx;
	color: white;
	font-weight: bold;
}

.feature-text {
	font-size: 24rpx;
	color: #333;
	text-align: center;
}

/* 输入区域 */
.input-area {
	background-color: white;
	padding: 20rpx;
	padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
	border-top: 1rpx solid #eee;
	flex-shrink: 0;
	overflow: hidden;
	min-height: 120rpx;
	max-height: 140rpx;
	position: fixed;
	bottom: calc(100rpx + env(safe-area-inset-bottom));
	left: 0;
	right: 0;
	z-index: 10;
}

.input-container {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 16rpx 24rpx;
	background-color: #f8f9fa;
	border-radius: 50rpx;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
	min-height: 80rpx;
	overflow: hidden;
	border: 2rpx solid #e9ecef;
	transition: all 0.3s ease;
}

.input-container:focus-within {
	border-color: #3498db;
	background-color: #ffffff;
	box-shadow: 0 0 0 4rpx rgba(52, 152, 219, 0.1);
}

.input-icon {
	width: 56rpx;
	height: 56rpx;
	background-color: #EBF5FB;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	transition: all 0.3s ease;
}

.input-icon:active {
	background-color: #3498db;
	transform: scale(0.95);
}

.input-icon .icon-text {
	font-size: 24rpx;
	color: white;
	font-weight: bold;
}

.keyboard-input {
	flex: 1;
	padding: 0 20rpx;
}

.keyboard-input .text-input {
	width: 100%;
	padding: 16rpx 20rpx;
	background-color: transparent;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	outline: none;
	color: #333;
}

.keyboard-input .text-input::placeholder {
	color: #999;
}

.voice-input {
	flex: 1;
	text-align: center;
	padding: 20rpx;
	background-color: transparent;
}

.voice-text {
	font-size: 28rpx;
	color: #3498db;
	font-weight: 500;
}

/* 录音状态样式 */
.input-container.recording {
	background-color: #EBF5FB;
	border-color: #3498db;
}

.recording-indicator {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 10rpx;
}

.recording-dot {
	width: 12rpx;
	height: 12rpx;
	background-color: #3498db;
	border-radius: 50%;
	animation: pulse 1s infinite;
}

.recording-text {
	font-size: 28rpx;
	color: #3498db;
	font-weight: 500;
}

@keyframes pulse {
	0% {
		opacity: 1;
		transform: scale(1);
	}
	50% {
		opacity: 0.5;
		transform: scale(1.2);
	}
	100% {
		opacity: 1;
		transform: scale(1);
	}
}

/* 流式指示器样式 */
.streaming-indicator {
	display: flex;
	align-items: center;
	gap: 4rpx;
	margin-top: 10rpx;
}

.streaming-dot {
	width: 8rpx;
	height: 8rpx;
	background-color: #999;
	border-radius: 50%;
	animation: streaming 1.4s infinite;
}

.streaming-dot:nth-child(2) {
	animation-delay: 0.2s;
}

.streaming-dot:nth-child(3) {
	animation-delay: 0.4s;
}

@keyframes streaming {
	0%, 60%, 100% {
		opacity: 0.3;
		transform: scale(0.8);
	}
	30% {
		opacity: 1;
		transform: scale(1.2);
	}
}


/* 拍照确认弹窗 */
.camera-popup {
	background-color: white;
	border-radius: 20rpx 20rpx 0 0;
	padding: 40rpx;
	text-align: center;
}

.camera-content {
	margin-bottom: 40rpx;
}

.camera-title {
	font-size: 32rpx;
	color: #333;
	font-weight: bold;
	margin-bottom: 20rpx;
	display: block;
}

.camera-desc {
	font-size: 26rpx;
	color: #666;
	display: block;
}

.camera-actions {
	display: flex;
	gap: 20rpx;
}

.camera-btn {
	flex: 1;
	padding: 20rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.camera-btn.cancel {
	background-color: #f8f9fa;
	color: #666;
}

.camera-btn.confirm {
	background-color: #007bff;
	color: white;
}
</style>
