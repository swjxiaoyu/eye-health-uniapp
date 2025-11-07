<template>
  <view class="container">
    <!-- 对话区域 -->
    <scroll-view class="chat-container" scroll-y="true" :scroll-top="scrollTop" scroll-with-animation="true"
                 show-scrollbar="true">
      <view class="chat-messages">
        <!-- 欢迎界面 -->
        <view v-if="messages.length === 0" class="welcome-container">
          <view class="welcome-content">
            <view class="welcome-icon">
              <component :is="renderIcon(ChatDotRound, 80, '#3498db')" />
            </view>
            <text class="welcome-title">欢迎使用AI眼健康助手</text>
            <text class="welcome-subtitle">我是您的专属眼健康顾问，可以为您提供专业的眼部护理建议</text>

            <view class="welcome-features">
              <view class="feature-item">
                <view class="feature-icon-wrapper">
                  <component :is="renderIcon(View, 48, '#3498db')" />
                </view>
                <text class="feature-text">眼部症状分析</text>
              </view>
              <view class="feature-item">
                <view class="feature-icon-wrapper">
                  <component :is="renderIcon(MagicStick, 48, '#f39c12')" />
                </view>
                <text class="feature-text">护眼产品推荐</text>
              </view>
              <view class="feature-item">
                <view class="feature-icon-wrapper">
                  <component :is="renderIcon(DataLine, 48, '#27ae60')" />
                </view>
                <text class="feature-text">健康数据解读</text>
              </view>
              <view class="feature-item">
                <view class="feature-icon-wrapper">
                  <component :is="renderIcon(Lock, 48, '#e74c3c')" />
                </view>
                <text class="feature-text">预防保健指导</text>
              </view>
            </view>

            <view class="welcome-tips">
              <view class="tips-title-wrapper">
                <component :is="renderIcon(ChatRound, 32, '#27ae60')" />
                <text class="tips-title">您可以这样问我：</text>
              </view>
              <view class="tips-list">
                <text class="tip-item">• 我的眼睛经常疲劳，有什么缓解方法？</text>
                <text class="tip-item">• 推荐一些适合我的护眼产品</text>
                <text class="tip-item">• 如何预防近视加深？</text>
                <text class="tip-item">• 分析一下我的眼健康数据</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 消息列表 -->
        <view v-for="message in messages" :key="message.id" :class="['message', message.type]">
          <!-- 用户消息 -->
          <view v-if="message.type === 'user'" class="message-content user">
            <!-- 纵向堆叠：消息在上、文件卡片在下 -->
            <view class="message-stack user-stack">
              <view class="message-bubble" v-if="message.content && message.content.trim()">
                <text class="message-text">{{ message.content }}</text>
                <text class="message-time">{{ formatTime(message.timestamp) }}</text>
              </view>
              <view class="file-card-list" v-if="message.files && message.files.length > 0">
                <view class="file-card" v-for="file in message.files" :key="file.id" @click="openFile(file)">
                  <image :src="getFileTypeIcon(file.type)" class="file-card-icon" mode="widthFix"></image>
                  <view class="file-card-meta">
                    <text class="file-card-name">{{ file.name }}</text>
                    <text class="file-card-size">{{ formatFileSize(file.size) }}</text>
                  </view>
                  <view class="file-card-action">↗</view>
                </view>
              </view>
            </view>
            <view class="message-avatar user-avatar">
              <component :is="renderIcon(User, 28, '#ffffff')" />
            </view>
          </view>
          <!-- AI 消息 -->
          <view v-else class="message-content bot">
            <view class="message-avatar bot-avatar">
              <image src="/static/icons/ai.jpg" class="avatar-image" mode="aspectFill"></image>
            </view>
            <view class="message-bubble" @longpress.stop="handleLongPress(message, $event)">
              <!-- 如果内容为空，显示占位符 -->
              <view v-if="!message.content || !message.content.trim()" class="empty-content">
                <text class="empty-text">AI正在思考中...</text>
              </view>
              <!-- 如果有内容，使用 mp-html 渲染（支持 Markdown） -->
              <view v-else class="message-content-wrapper">
                <mp-html :content="message.content" :tag-style="tagStyle"></mp-html>
              </view>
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

    <!-- 快捷回复标签 -->
    <view class="quick-replies">
      <scroll-view class="quick-scroll" scroll-x="true" show-scrollbar="false">
        <view class="quick-list">
          <view v-for="reply in quickReplies" :key="reply" class="quick-item" @click="sendQuickReply(reply)">
            <text class="quick-text">{{ reply }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 功能按钮区域 -->
    <!-- <view class="feature-buttons">
      <view class="feature-btn" @click="handleDeepThinking">
        <view class="feature-icon deep-thinking">
          <text class="icon-text">∞</text>
        </view>
        <text class="feature-text">深度思考</text>
      </view>
      <view class="feature-btn" @click="handleAIEdit">
        <view class="feature-icon ai-edit">
          <text class="icon-text">✨</text>
        </view>
        <text class="feature-text">AI 修图</text>
      </view>
      <view class="feature-btn" @click="handleTranslate">
        <view class="feature-icon translate">
          <text class="icon-text">🔄</text>
        </view>
        <text class="feature-text">翻译</text>
      </view>
      <view class="feature-btn" @click="handleAnalyze">
        <view class="feature-icon analyze">
          <text class="icon-text">🔗</text>
        </view>
        <text class="feature-text">分析研</text>
      </view>
    </view> -->

    <!-- 文件预览区域 -->
    <view v-if="selectedFiles.length > 0" class="file-preview-area">
      <view class="preview-header">
        <text class="preview-title">已选择 {{ selectedFiles.length }} 个文件</text>
        <view class="preview-actions">
          <text class="clear-btn" @click="clearSelectedFiles">清空</text>
        </view>
      </view>
      <scroll-view class="file-list" scroll-x="true" show-scrollbar="false">
        <view class="file-items">
          <view v-for="file in selectedFiles" :key="file.id" class="selected-file-item">
            <view class="file-icon">
              <image :src="getFileTypeIcon(file.type)" class="file-type-image" mode="widthFix"></image>
            </view>
            <view class="file-info">
              <text class="file-name">{{ file.name }}</text>
              <text class="file-size">{{ formatFileSize(file.size) }}</text>
            </view>
            <view class="file-remove" @click="removeFile(file.id)">
              <text class="remove-icon">×</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 输入区域 -->
    <view class="input-area">
      <!-- 主输入框 -->
      <view class="main-input-container" :class="{ 'recording': isRecording }">
        <!-- 左侧功能图标（键盘/录音，使用ElementPlus图标） -->
        <view class="input-icon left-icon" @click="toggleInputMode">
          <component :is="renderIcon(inputMode === 'keyboard' ? VideoCamera : Edit, 24, '#3498db')" />
        </view>

        <!-- 中间输入区域 -->
        <view class="input-content" @click="focusInput">
          <!-- 键盘模式：显示输入框 -->
          <view v-if="inputMode === 'keyboard'" class="keyboard-input">
            <input v-model="inputText" placeholder="发消息" class="text-input" @confirm="sendMessage"
                   :disabled="isTyping" :focus="inputFocus" @focus="onInputFocus" @blur="onInputBlur"
                   confirm-type="send" :auto-focus="true"/>
          </view>

          <!-- 录音模式：显示按住说话 -->
          <view v-else class="voice-input" @touchstart.stop="startVoiceInput" @touchmove.stop="handleTouchMove"
                @touchend.stop="endVoiceInput" @touchcancel.stop="endVoiceInput">
            <view v-if="isRecording" class="recording-indicator" :class="{ 'canceling': isCanceling }">
              <view class="recording-dot"></view>
              <text class="recording-text">{{ isCanceling ? '松开 取消' : `正在录音 ${recordingDuration}s` }}</text>
            </view>
            <text v-else class="voice-text">按住 说话</text>
          </view>
        </view>

        <!-- 右侧加号/减号按钮（使用ElementPlus图标） -->
        <view class="input-icon right-icon" :class="{ 'active': showFunctionPanel }" @click="toggleFunctionPanel">
          <component :is="renderIcon(showFunctionPanel ? Close : Plus, 24, '#3498db')" />
        </view>
      </view>

      <!-- 功能按钮面板 -->
      <view v-if="showFunctionPanel" class="function-panel">
        <view class="function-buttons">
          <view class="function-btn" @click="handleTakePhoto">
            <view class="function-icon">
              <component :is="renderIcon(Camera, 28, '#3498db')" />
            </view>
            <text class="function-label">拍摄</text>
          </view>
          <view class="function-btn" @click="handleChooseAlbum">
            <view class="function-icon">
              <component :is="renderIcon(PictureFilled, 28, '#3498db')" />
            </view>
            <text class="function-label">相册</text>
          </view>
          <view class="function-btn" @click="handleDocument">
            <view class="function-icon">
              <component :is="renderIcon(Paperclip, 28, '#3498db')" />
            </view>
            <text class="function-label">文档</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 拍照确认弹窗 -->
    <uni-popup v-if="showImagePopup" ref="imagePopup" type="bottom" :mask-click="false" :safe-area="false"
               :animation="true">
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

    <!-- 上下文菜单遮罩 -->
    <view v-if="showContextMenu" class="context-menu-mask" @click="closeContextMenu"></view>
    
    <!-- 上下文菜单 -->
    <view v-if="showContextMenu" class="context-menu" :style="contextMenuStyle">
      <view class="context-menu-item" @click="handleCopyMessage">
        <text class="menu-icon">📋</text>
        <text class="menu-text">复制</text>
      </view>
      <view class="context-menu-item" @click="handleSelectText">
        <text class="menu-icon">✏️</text>
        <text class="menu-text">选取文字</text>
      </view>
      <view class="context-menu-item" @click="handleReadAloud">
        <text class="menu-icon">🔊</text>
        <text class="menu-text">{{ isReading ? '停止朗读' : '朗读' }}</text>
      </view>
      <view class="context-menu-item" @click="handleShareMessage">
        <text class="menu-icon">📤</text>
        <text class="menu-text">分享</text>
      </view>
      <view class="context-menu-item" @click="handleFavoriteMessage">
        <text class="menu-icon">{{ currentMessage?.isFavorited ? '⭐' : '☆' }}</text>
        <text class="menu-text">{{ currentMessage?.isFavorited ? '取消收藏' : '收藏' }}</text>
      </view>
      <view class="context-menu-item" @click="handleMoreOptions">
        <text class="menu-icon">⋯</text>
        <text class="menu-text">更多</text>
      </view>
    </view>

    <!-- 右侧会话侧滑菜单触发按钮（悬浮） -->
    <view class="session-fab" @click="openSessionDrawer">≡</view>

    <!-- 半透明遮罩 -->
    <view v-if="showSessionDrawer" class="drawer-mask" @click="closeSessionDrawer"></view>

    <!-- 右侧侧滑菜单 -->
    <view class="drawer" :class="{ show: showSessionDrawer }">
      <view class="drawer-header">
        <text class="drawer-title">会话</text>
        <text class="drawer-close" @click="closeSessionDrawer">×</text>
      </view>
      <scroll-view class="drawer-body" scroll-y>
        <view class="drawer-actions">
          <button class="new-session-btn" @click="createNewSession">🗨️ 新对话</button>
        </view>
        <view v-if="sessionGroups.length === 0" class="session-empty">
          <text class="empty-tip">暂无会话，发送第一条消息或点击新建会话</text>
        </view>
        <view v-else v-for="group in sessionGroups" :key="group.label" class="session-group">
          <text class="group-label">{{ group.label }}</text>
          <view class="session-item" :class="{ active: s.id === activeSessionId }" v-for="s in group.items" :key="s.id"
                @click="switchSession(s)">
            <text class="session-time">{{ formatSessionTime(s.lastMessageTime) }}</text>
            <text class="session-title">{{ s.title || '新聊天' }}</text>
          </view>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
import {
  ref,
  reactive,
  onMounted,
  onUnmounted,
  nextTick,
  h
} from 'vue'
import { onShow } from '@dcloudio/uni-app'
import {
  api
} from '@/utils/api.js'
import MarkdownIt from 'markdown-it'
// ElementPlus 图标
import { VideoCamera, Edit, Plus, Close, Camera, PictureFilled, Paperclip, User, ChatDotRound, View, MagicStick, DataLine, Lock, ChatRound } from '@element-plus/icons-vue'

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

const md = new MarkdownIt({
  breaks: true, // ✅ 自动换行
  html: true, // ✅ 支持 <br>、<b> 等标签
  linkify: true // ✅ 自动识别链接
})

const tagStyle = {
  p: 'line-height: 1.7em; margin: 0.4em 0;',
  pre: 'background-color: #f6f8fa; padding: 8px; border-radius: 6px; overflow-x: auto;',
  code: 'background-color: #f6f8fa; padding: 2px 5px; border-radius: 4px;',
  h1: 'font-size: 1.4em; font-weight: bold;',
  h2: 'font-size: 1.2em; font-weight: bold;',
  h3: 'font-size: 1em; font-weight: bold;'
}

// 响应式数据
const messages = ref([])
const activeSessionId = ref(null)
const activeSessionTitle = ref('')

const inputText = ref('')
const isTyping = ref(false)
const isRecording = ref(false)
const scrollTop = ref(0)
const inputMode = ref('voice') // 'voice' 或 'keyboard'
const showImagePopup = ref(false) // 控制拍照弹窗显示
const inputFocus = ref(false) // 控制输入框聚焦状态
const selectedFiles = ref([]) // 已选择的文件列表（会在选择后立即上传，注入 fileId）
const showFunctionPanel = ref(false) // 控制功能面板显示

// 侧滑菜单 & 会话列表
const showSessionDrawer = ref(false)
const sessionGroups = ref([])

// 上下文菜单相关
const showContextMenu = ref(false)
const currentMessage = ref(null)
const contextMenuStyle = ref({})
let innerAudioContext = null // 朗读音频上下文
const isReading = ref(false)

// 录音管理器
let recorderManager = null
const recordingDuration = ref(0) // 录音时长（秒）
let recordingTimer = null

// H5平台录音相关
let mediaRecorder = null // H5平台的MediaRecorder
let audioChunks = [] // H5平台录音数据块
let audioStream = null // H5平台音频流

// 上滑取消录音相关
const isCanceling = ref(false)
let touchStartY = 0
const cancelThreshold = 80 // 向上滑动超过该阈值则进入取消态（单位：px）
let discardRecording = false // 结束后是否丢弃录音结果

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
  if ((!inputText.value.trim() && selectedFiles.value.length === 0) || isTyping.value) return

  const userMessage = {
    id: Date.now(),
    type: 'user',
    content: inputText.value || (selectedFiles.value.length > 0 ? `发送了 ${selectedFiles.value.length} 个文件` : ''),
    timestamp: new Date(),
    avatar: '/static/images/user-avatar.jpg',
    files: selectedFiles.value.length > 0 ? [...selectedFiles.value] : undefined
  }

  messages.value.push(userMessage)
  const messageText = inputText.value
  const filesSnapshot = [...selectedFiles.value]
  inputText.value = ''
  selectedFiles.value = []

  // 滚动到底部
  nextTick(() => {
    scrollToBottom()
  })

  // 显示输入状态
  isTyping.value = true

  try {
    // 获取用户信息
    const userInfo = uni.getStorageSync('userInfo')
    const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
    if (!userInfo || !userId) {
      uni.showModal({
        title: '提示',
        content: '请先登录后再使用AI聊天功能',
        showCancel: true,
        confirmText: '去登录',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            uni.navigateTo({url: '/pages/login/login'})
          }
        }
      })
      messages.value.pop()
      return
    }

    // 组装 fileIds（仅已成功上传且有 fileId 的）
    const fileIds = filesSnapshot.map(f => f.fileId).filter(Boolean)
    // 调用后端AI流式聊天接口（SSE）
    await callStreamChat(userId, messageText, fileIds)
  } catch (error) {
    console.error('AI聊天失败:', error)
    if (error.message !== '用户未登录') {
      const errorMessage = {
        id: Date.now() + 1,
        type: 'bot',
        content: error.message || '抱歉，AI服务暂时不可用，请稍后重试。',
        timestamp: new Date(),
        avatar: '/static/images/bot-avatar.jpg'
      }
      messages.value.push(errorMessage)
    }
  } finally {
    isTyping.value = false
    nextTick(() => {
      scrollToBottom()
    })
    // 发送消息后刷新会话列表，确保显示最新会话信息（但不重新加载消息，避免覆盖当前消息）
    refreshSessionListOnly().catch(err => {
      console.error('刷新会话列表失败:', err)
    })
    if (inputMode.value === 'keyboard') {
      setTimeout(() => {
        inputFocus.value = true
      }, 500)
    }
  }
}

// 调用流式聊天接口（支持 fileIds、sessionId）
const callStreamChat = async (userId, message, fileIds) => {
  return new Promise((resolve, reject) => {
    const botMessageId = Date.now() + 1
    const botMessage = {
      id: botMessageId,
      type: 'bot',
      content: '',
      timestamp: new Date(),
      avatar: '/static/images/bot-avatar.jpg',
      isStreaming: true
    }

    messages.value.push(botMessage)

    const eventSource = api.ai.createStreamConnection(userId, message, fileIds, activeSessionId.value)
    let closed = false
    let buffer = ''
    let flushTimer = null

    // 接收AI消息
    eventSource.addEventListener("message", (event) => {
      const data = event.data
      if (data) {
        buffer += data
        console.log('收到SSE数据:', data, '当前buffer长度:', buffer.length)
        
        // 清除之前的定时器
        if (flushTimer) {
          clearTimeout(flushTimer)
        }
        
        // 设置新的定时器，防抖更新（80ms内多次更新只执行最后一次）
        flushTimer = setTimeout(() => {
          const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
          if (messageIndex !== -1) {
            const renderedContent = md.render(buffer)
            messages.value[messageIndex].content = renderedContent
            console.log('更新消息内容，buffer长度:', buffer.length, '渲染后内容长度:', renderedContent.length)
            nextTick(scrollToBottom)
          }
          flushTimer = null
        }, 80)
      }
    })

    // 超时保护（60秒）
    const timeoutTimer = setTimeout(() => {
      if (!closed) {
        closed = true
        eventSource.close()
        const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
        if (messageIndex !== -1) {
          messages.value[messageIndex].isStreaming = false
          // 如果还没有内容，显示超时消息
          if (!messages.value[messageIndex].content || !messages.value[messageIndex].content.trim()) {
            messages.value[messageIndex].content = '请求超时，请稍后重试。'
          }
        }
        nextTick(scrollToBottom)
        reject(new Error('请求超时'))
      }
    }, 60000)

    // 监听流式完成事件
    eventSource.addEventListener("complete", (event) => {
      clearTimeout(timeoutTimer) // 清理超时定时器
      if (flushTimer) {
        clearTimeout(flushTimer) // 清理防抖定时器
        flushTimer = null
      }
      if (!closed) {
        closed = true
        eventSource.close()
        const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
        if (messageIndex !== -1) {
          // 确保最后一次更新内容
          if (buffer.trim()) {
            messages.value[messageIndex].content = md.render(buffer)
          } else {
            // 如果buffer为空，显示提示消息
            messages.value[messageIndex].content = '抱歉，AI暂时无法回复，请稍后重试。'
          }
          messages.value[messageIndex].isStreaming = false
        }
        // 检查是否有新创建的会话ID（后端可能自动创建了会话）
        // 如果当前没有activeSessionId，尝试从响应中获取
        if (!activeSessionId.value && event.data) {
          try {
            const data = JSON.parse(event.data)
            if (data.sessionId) {
              activeSessionId.value = data.sessionId
              uni.setStorageSync('activeSessionId', data.sessionId)
            }
          } catch (e) {
            // 忽略解析错误
          }
        }
        nextTick(scrollToBottom)
        resolve()
      }
    })

    // 错误事件（部分环境正常完成也可能触发）
    eventSource.addEventListener("error", (event) => {
      clearTimeout(timeoutTimer) // 清理超时定时器
      if (flushTimer) {
        clearTimeout(flushTimer) // 清理防抖定时器
        flushTimer = null
      }
      console.warn("SSE error:", event)
      if (!closed) {
        closed = true
        eventSource.close()
        const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
        if (messageIndex !== -1) {
          messages.value[messageIndex].isStreaming = false
          // 如果还没有内容，显示错误消息
          if (!messages.value[messageIndex].content || !messages.value[messageIndex].content.trim()) {
            messages.value[messageIndex].content = '抱歉，AI服务连接失败，请检查网络后重试。'
          }
        }
        nextTick(scrollToBottom)
      }
      resolve()
    })

    eventSource.onopen = () => {
      console.log('SSE 连接已建立')
    }
    
    eventSource.onerror = (error) => {
      clearTimeout(timeoutTimer) // 清理超时定时器
      if (flushTimer) {
        clearTimeout(flushTimer) // 清理防抖定时器
        flushTimer = null
      }
      console.error('SSE 连接错误:', error)
      if (!closed) {
        closed = true
        eventSource.close()
        const messageIndex = messages.value.findIndex(msg => msg.id === botMessageId)
        if (messageIndex !== -1) {
          messages.value[messageIndex].isStreaming = false
          // 如果还没有内容，显示错误消息
          if (!messages.value[messageIndex].content || !messages.value[messageIndex].content.trim()) {
            messages.value[messageIndex].content = '抱歉，AI服务连接失败，请检查网络后重试。'
          }
        }
        nextTick(scrollToBottom)
      }
      resolve()
    }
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
      addFileToSelection(res.tempFilePaths[0], 'image', `拍照${Date.now()}.jpg`)
    },
    fail: (err) => {
      console.log('拍照失败:', err)
      uni.showToast({title: '拍照失败', icon: 'none'})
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
  // 保留原有单图分析入口（不影响本次多模态SSE流程）
  try {
    const imageMessage = {
      id: Date.now(),
      type: 'user',
      content: '[图片]',
      timestamp: new Date(),
      avatar: '/static/images/user-avatar.jpg',
      image: imagePath
    }
    messages.value.push(imageMessage)
    await nextTick();
    scrollToBottom();
    isTyping.value = true
    const userInfo = uni.getStorageSync('userInfo')
    if (!userInfo || !userInfo.id) throw new Error('用户未登录')
    const uploadResult = await api.upload.uploadImage(imagePath)
    const response = await api.ai.multimodalChat({
      userId: userInfo.id,
      message: '请分析这张图片',
      imageUrl: uploadResult.url,
      timestamp: new Date().toISOString()
    })
    if (response && response.data) {
      messages.value.push({
        id: Date.now() + 1,
        type: 'bot',
        content: md.render(response.data.reply || response.data.content || response.data),
        timestamp: new Date(),
        avatar: '/static/images/bot-avatar.jpg'
      })
    } else {
      messages.value.push({
        id: Date.now() + 1,
        type: 'bot',
        content: '抱歉，图片分析服务暂时不可用，请稍后重试。',
        timestamp: new Date(),
        avatar: '/static/images/bot-avatar.jpg'
      })
    }
  } catch (error) {
    console.error('图片分析失败:', error)
    messages.value.push({
      id: Date.now() + 1,
      type: 'bot',
      content: '抱歉，图片分析失败，请稍后重试。',
      timestamp: new Date(),
      avatar: '/static/images/bot-avatar.jpg'
    })
  } finally {
    isTyping.value = false
    nextTick(() => {
      scrollToBottom()
    })
  }
}

const scrollToBottom = () => {
  // 使用递增的大值强制触发 scroll-view 的滚动位置更新
  // 避免多次设置同一值（如999999）不触发滚动的问题
  scrollTop.value = Date.now()
}

const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

// 生命周期
onMounted(() => {
  // 先加载会话列表，然后根据活动会话加载消息，避免重复加载
  loadSessions().then(() => {
    // loadSessions 内部会加载活动会话的消息，所以不需要再调用 initializeChat
    // 如果没有活动会话，messages 保持为空（显示欢迎界面）
  }).catch(err => {
    console.error('初始化会话失败:', err)
    // 如果加载会话失败，尝试使用旧方式加载聊天历史
    initializeChat()
  })
  // #ifndef H5
  // 非H5平台初始化录音管理器
  initRecorderManager()
  // #endif
  if (inputMode.value === 'keyboard') {
    setTimeout(() => {
      inputFocus.value = true
    }, 1000)
  }
})

// 页面显示时，如果有活动会话，重新加载消息（确保数据最新）
onShow(() => {
  if (activeSessionId.value) {
    console.log('页面显示，重新加载会话消息，sessionId:', activeSessionId.value)
    loadSessionMessages(activeSessionId.value).catch(err => {
      console.error('重新加载会话消息失败:', err)
    })
  }
})

const openSessionDrawer = () => {
  showSessionDrawer.value = true
  // 每次打开时刷新一次，确保显示最新会话
  loadSessions()
}

const closeSessionDrawer = () => {
  showSessionDrawer.value = false
}

// 仅刷新会话列表，不重新加载消息（用于发送消息后更新会话列表）
const refreshSessionListOnly = async () => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
    if (!userId) {
      return
    }
    const res = await api.ai.getChatSessions({userId, limit: 100})
    if (res && (res.code === 200 || res.success === true)) {
      const list = res.data || res.sessions || []
      sessionGroups.value = groupSessionsByTime(list)
      // 更新当前会话的标题（如果有变化）
      const storedId = uni.getStorageSync('activeSessionId')
      const match = storedId ? list.find(s => String(s.id) === String(storedId)) : null
      if (match && activeSessionId.value === match.id) {
        activeSessionTitle.value = match.title || '新聊天'
      }
    }
  } catch (e) {
    console.error('刷新会话列表失败', e)
  }
}

const loadSessions = async () => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
    if (!userId) {
      console.log('用户未登录，跳过加载会话列表')
      messages.value = [] // 未登录时清空消息，显示欢迎界面
      return
    }
    const res = await api.ai.getChatSessions({userId, limit: 100})
    console.log('会话列表响应:', res)
    if (res && (res.code === 200 || res.success === true)) {
      const list = res.data || res.sessions || []
      sessionGroups.value = groupSessionsByTime(list)
      // 优先使用本地已保存的激活会话ID
      const storedId = uni.getStorageSync('activeSessionId')
      const match = storedId ? list.find(s => String(s.id) === String(storedId)) : null
      if (match) {
        activeSessionId.value = match.id
        activeSessionTitle.value = match.title || '新聊天'
        // 只有在没有消息时才加载消息，避免覆盖当前正在显示的消息
        if (messages.value.length === 0) {
          await loadSessionMessages(match.id)
        }
      } else if (!activeSessionId.value && list.length > 0) {
        // 无本地记录时默认选中最近会话
        const latest = list[0]
        activeSessionId.value = latest.id
        activeSessionTitle.value = latest.title || '新聊天'
        uni.setStorageSync('activeSessionId', latest.id)
        // 只有在没有消息时才加载消息
        if (messages.value.length === 0) {
          await loadSessionMessages(latest.id)
        }
      } else {
        // 没有会话时，清空消息显示欢迎界面
        messages.value = []
      }
    } else {
      console.warn('获取会话列表失败:', res?.message || '未知错误')
      sessionGroups.value = []
      // 如果获取失败，尝试使用旧方式加载聊天历史
      if (messages.value.length === 0) {
        await initializeChat()
      }
    }
  } catch (e) {
    console.error('加载会话列表失败', e)
    sessionGroups.value = []
    // 如果加载失败，尝试使用旧方式加载聊天历史
    if (messages.value.length === 0) {
      await initializeChat()
    }
  }
}

const loadSessionMessages = async (sessionId) => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
    if (!userId) {
      console.warn('用户未登录，无法加载会话消息')
      return
    }
    console.log('开始加载会话消息，sessionId:', sessionId, 'userId:', userId)
    const res = await api.ai.getChatHistory({userId, sessionId, limit: 100})
    console.log('获取历史消息响应:', res)
    if (res && res.code === 200) {
      const arr = res.data || []
      console.log('历史消息数据:', arr, '消息数量:', arr.length)
      
      if (arr.length === 0) {
        console.log('没有历史消息，清空消息列表')
        messages.value = []
        return
      }
      
      // 加载收藏列表
      const favoritesKey = `chat_favorites_${userId}`
      const favorites = uni.getStorageSync(favoritesKey) || []
      const favoriteIds = new Set(favorites.map(f => f.id))
      
      const formattedMessages = arr.map((item, index) => {
        const type = item.messageType === 'user' ? 'user' : 'bot'
        let content = item.content || item.message || ''
        // AI消息需要渲染Markdown
        if (type === 'bot' && content) {
          content = md.render(content)
        }
        const messageId = item.id || Date.now() + index
        const timestamp = item.createdTime ? new Date(item.createdTime) : (item.createdAt ? new Date(item.createdAt) : (item.timestamp ? new Date(item.timestamp) : new Date()))
        console.log(`消息 ${index}: type=${type}, content长度=${content.length}, timestamp=${timestamp}`)
        return {
          id: messageId,
          type,
          content,
          timestamp,
          avatar: type === 'user' ? '/static/images/user-avatar.jpg' : '/static/images/bot-avatar.jpg',
          files: item.attachments || [],
          isFavorited: favoriteIds.has(messageId) || false
        }
      })
      
      console.log('格式化后的消息:', formattedMessages)
      messages.value = formattedMessages
      
      // 滚动到底部
      nextTick(() => {
        scrollToBottom()
        console.log('消息已加载，当前消息数量:', messages.value.length)
      })
    } else {
      console.warn('获取历史消息失败，响应:', res)
      messages.value = []
    }
  } catch (e) {
    console.error('加载会话消息失败', e)
    messages.value = []
  }
}

const switchSession = async (s) => {
  if (!s || s.id === activeSessionId.value) return
  activeSessionId.value = s.id
  activeSessionTitle.value = s.title || '新聊天'
  uni.setStorageSync('activeSessionId', s.id)
  await loadSessionMessages(s.id)
  closeSessionDrawer()
}

const createNewSession = async () => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
    if (!userId) {
      uni.showToast({title: '请先登录', icon: 'none'})
      return
    }

    // 1) 判断当前会话是否已有消息
    const hasMessages = Array.isArray(messages.value) && messages.value.length > 0

    // 2) 刷新会话列表并计算最新会话
    await loadSessions()
    const allSessionsFlat = []
    if (Array.isArray(sessionGroups.value)) {
      sessionGroups.value.forEach(g => {
        if (g && Array.isArray(g.items)) allSessionsFlat.push(...g.items)
      })
    }
    allSessionsFlat.sort((a, b) => {
      const ta = new Date(a?.lastMessageTime || a?.updatedTime || a?.createdTime || 0).getTime()
      const tb = new Date(b?.lastMessageTime || b?.updatedTime || b?.createdTime || 0).getTime()
      return tb - ta
    })
    const latest = allSessionsFlat[0]

    // 3) 若当前会话为空且已经是最新会话，则禁止重复创建
    if (!hasMessages && activeSessionId.value && latest && String(activeSessionId.value) === String(latest.id)) {
      uni.showModal({
        title: '提示',
        content: '当前已在最新聊天中，无法重复创建。',
        showCancel: false,
        confirmText: '知道了'
      })
      return
    }

    // 4) 创建新会话
    const res = await api.ai.createChatSession({userId, title: '新聊天'})
    const body = res || {}
    const data = body.data || body.session || {}
    const createdId = data.id ?? data.sessionId
    const ok = (body.code === 200 || body.success === true) || !!createdId
    if (ok) {
      const sessionId = createdId
      const title = data.title || '新聊天'
      if (sessionId) {
        activeSessionId.value = sessionId
        activeSessionTitle.value = title
        uni.setStorageSync('activeSessionId', sessionId)
      }
      messages.value = [] // 新会话保持为空

      // 刷新列表（不加载消息）
      try {
        const ls = await api.ai.getChatSessions({userId, limit: 100})
        if (ls && (ls.code === 200 || ls.success === true)) {
          const list = ls.data || ls.sessions || []
          sessionGroups.value = groupSessionsByTime(list)
        }
      } catch (e) {
        console.error('刷新会话列表失败:', e)
      }

      closeSessionDrawer()
      uni.showToast({title: '已创建', icon: 'success', duration: 800})
    } else {
      uni.showToast({title: body?.message || '创建失败', icon: 'none'})
    }
  } catch (e) {
    console.error('创建会话失败', e)
    uni.showToast({title: '创建失败', icon: 'none'})
  }
}

const groupSessionsByTime = (sessions) => {
  const now = Date.now()
  const THIRTY_DAYS = 30 * 24 * 60 * 60 * 1000
  const recent = []
  const byMonth = {}
  const safeParseTime = (v) => {
    if (!v) return Date.now()
    // 数值毫秒
    if (typeof v === 'number') return v
    // 字符串：兼容 "YYYY-MM-DD HH:mm:ss" -> 替换为空间为T
    if (typeof v === 'string') {
      const s = v.includes(' ') && !v.includes('T') ? v.replace(' ', 'T') : v
      const ts = Date.parse(s)
      if (!Number.isNaN(ts)) return ts
    }
    // 对象或其他可被Date解析的
    const ts2 = new Date(v).getTime()
    return Number.isNaN(ts2) ? Date.now() : ts2
  }
  sessions.forEach(s => {
    const t = safeParseTime(s.lastMessageTime || s.updatedTime || s.createdTime)
    if (now - t <= THIRTY_DAYS) {
      recent.push(s)
    } else {
      const d = new Date(t)
      const key = `${d.getFullYear()}年${d.getMonth() + 1}月`
      if (!byMonth[key]) byMonth[key] = []
      byMonth[key].push(s)
    }
  })
  const groups = []
  if (recent.length) groups.push({label: '30天内', items: recent})
  Object.keys(byMonth).sort((a, b) => {
    const pa = a.replace('年', '-').replace('月', '')
    const pb = b.replace('年', '-').replace('月', '')
    return pb.localeCompare(pa)
  }).forEach(k => groups.push({label: k, items: byMonth[k]}))
  return groups
}

const formatSessionTime = (v) => {
  if (!v) return ''
  const d = new Date(v)
  const y = d.getFullYear()
  const m = (d.getMonth() + 1).toString().padStart(2, '0')
  const day = d.getDate().toString().padStart(2, '0')
  const hh = d.getHours().toString().padStart(2, '0')
  const mm = d.getMinutes().toString().padStart(2, '0')
  return `${y}-${m}-${day} ${hh}:${mm}`
}

// 组件卸载时清理
onUnmounted(() => {
  // #ifdef H5
  // H5平台清理
  if (mediaRecorder && mediaRecorder.state !== 'inactive') {
    mediaRecorder.stop()
  }
  if (audioStream) {
    audioStream.getTracks().forEach(track => track.stop())
    audioStream = null
  }
  // 停止朗读
  if ('speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
  // #endif

  // #ifndef H5
  // 非H5平台清理
  if (recorderManager) {
    recorderManager.stop()
    recorderManager = null
  }
  // #endif

  if (recordingTimer) {
    clearInterval(recordingTimer)
    recordingTimer = null
  }
  
  // 清理朗读状态
  isReading.value = false
})

const initializeChat = async () => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    if (!userInfo || !userInfo.id) {
      messages.value = []
      return
    }
    const response = await api.ai.getChatHistory({userId: userInfo.id, limit: 20})
    if (response && response.data && response.data.length > 0) {
      // 加载收藏列表
      const favoritesKey = `chat_favorites_${userInfo.id}`
      const favorites = uni.getStorageSync(favoritesKey) || []
      const favoriteIds = new Set(favorites.map(f => f.id))
      
      messages.value = response.data.reverse().map((item, index) => {
        const messageType = item.messageType === 'user' ? 'user' : 'bot'
        let content = item.content || item.message
        if (messageType === 'bot' && content) {
          content = md.render(content)
        }
        const messageId = item.id || Date.now() + index
        return {
          id: messageId,
          type: messageType,
          content: content,
          timestamp: new Date(item.createdTime || item.createdAt || item.timestamp || Date.now()),
          avatar: messageType === 'user' ? '/static/images/user-avatar.jpg' : '/static/images/bot-avatar.jpg',
          files: item.attachments || [],
          isFavorited: favoriteIds.has(messageId) || false
        }
      })
    } else {
      messages.value = []
    }
    nextTick(() => {
      scrollToBottom()
    })
  } catch (error) {
    console.error('加载聊天记录失败:', error)
    messages.value = []
  }
}

const handleDeepThinking = () => {
  uni.showToast({title: '深度思考功能开发中', icon: 'none'})
}
const handleAIEdit = () => {
  uni.showToast({title: 'AI修图功能开发中', icon: 'none'})
}
const handleTranslate = () => {
  uni.showToast({title: '翻译功能开发中', icon: 'none'})
}
const handleAnalyze = () => {
  uni.showToast({title: '分析研究功能开发中', icon: 'none'})
}

const toggleInputMode = () => {
  inputMode.value = inputMode.value === 'keyboard' ? 'voice' : 'keyboard'
  if (inputMode.value === 'keyboard') {
    inputText.value = ''
    nextTick(() => {
      inputFocus.value = true
    })
  } else {
    inputFocus.value = false
  }
}

const onInputFocus = () => {
  inputFocus.value = true
}
const onInputBlur = () => {
  inputFocus.value = false
}
const focusInput = () => {
  if (inputMode.value === 'keyboard') {
    inputFocus.value = true
  }
}

// 初始化录音管理器
const initRecorderManager = () => {
  // #ifdef H5
  // H5平台不需要初始化uni的录音管理器，使用浏览器API
  console.log('H5平台，使用浏览器MediaRecorder API')
  return true
  // #endif

  // #ifndef H5
  // 非H5平台使用uni-app的录音管理器
  if (!recorderManager) {
    try {
      recorderManager = uni.getRecorderManager()

      if (!recorderManager) {
        console.error('录音管理器创建失败')
        return false
      }

      // 监听录音开始
      recorderManager.onStart(() => {
        console.log('录音开始')
        isRecording.value = true
        recordingDuration.value = 0
        // 开始计时
        recordingTimer = setInterval(() => {
          recordingDuration.value++
          // 最长录音60秒
          if (recordingDuration.value >= 60) {
            endVoiceInput()
          }
        }, 1000)
      })

      // 监听录音结束
      recorderManager.onStop((res) => {
        console.log('录音结束', res)
        console.log('录音文件路径:', res.tempFilePath)
        console.log('录音时长:', res.duration, 'ms')
        console.log('录音文件大小:', res.fileSize || '未知')
        
        isRecording.value = false
        if (recordingTimer) {
          clearInterval(recordingTimer)
          recordingTimer = null
        }
        // 处理录音结果
        if (res.tempFilePath) {
          // 使用实际录音时长（毫秒），如果没有则使用估算值
          const actualDuration = res.duration || (recordingDuration.value * 1000)
          handleRecordResult(res.tempFilePath, actualDuration)
        } else {
          console.error('录音结束但未返回文件路径')
          uni.showToast({
            title: '录音失败：未获取到录音文件',
            icon: 'none',
            duration: 2000
          })
        }
      })

      // 监听录音错误
      recorderManager.onError((err) => {
        console.error('录音错误:', err)
        isRecording.value = false
        if (recordingTimer) {
          clearInterval(recordingTimer)
          recordingTimer = null
        }
        uni.showToast({
          title: '录音失败：' + (err.errMsg || '未知错误'),
          icon: 'none',
          duration: 2000
        })
      })

      return true
    } catch (error) {
      console.error('初始化录音管理器失败:', error)
      return false
    }
  }
  return true
  // #endif
}

// H5平台：使用浏览器MediaRecorder API开始录音
const startH5Recording = async () => {
  try {
    // 请求麦克风权限，设置音频参数约束（16k采样率、单声道）
    const audioConstraints = {
      audio: {
        sampleRate: 16000,  // 采样率16k
        channelCount: 1,     // 单声道
        echoCancellation: true,
        noiseSuppression: true,
        autoGainControl: true
      }
    }
    audioStream = await navigator.mediaDevices.getUserMedia(audioConstraints)

    // 创建MediaRecorder，尽量使用WAV格式
    audioChunks = []
    let mimeType = 'audio/webm' // 默认
    // 尝试使用WAV格式（如果浏览器支持）
    if (MediaRecorder.isTypeSupported('audio/wav')) {
      mimeType = 'audio/wav'
    } else if (MediaRecorder.isTypeSupported('audio/webm')) {
      mimeType = 'audio/webm'
    }
    mediaRecorder = new MediaRecorder(audioStream, {
      mimeType: mimeType,
      audioBitsPerSecond: 16000 // 16k比特率
    })
    console.log('H5录音使用格式:', mimeType)

    // 监听数据可用
    mediaRecorder.ondataavailable = (event) => {
      if (event.data.size > 0) {
        audioChunks.push(event.data)
      }
    }

    // 监听录音停止
    mediaRecorder.onstop = async () => {
      console.log('H5录音停止')
      isRecording.value = false
      if (recordingTimer) {
        clearInterval(recordingTimer)
        recordingTimer = null
      }

      // 停止音频流
      if (audioStream) {
        audioStream.getTracks().forEach(track => track.stop())
        audioStream = null
      }

      // 创建Blob并转换为文件
      const audioBlob = new Blob(audioChunks, {type: 'audio/wav'})
      const audioUrl = URL.createObjectURL(audioBlob)

      // 将Blob转换为File对象（模拟临时文件路径）
      const file = new File([audioBlob], `voice_${Date.now()}.wav`, {type: 'audio/wav'})

      // 计算录音时长
      const duration = recordingDuration.value * 1000 // 转换为毫秒

      // 处理录音结果
      // 对于H5平台，我们需要将File转换为可用的路径
      // 由于uni-app的uploadFile需要文件路径，我们需要先转换
      const reader = new FileReader()
      reader.onload = (e) => {
        // 创建一个临时文件URL
        const tempFilePath = e.target.result
        handleRecordResult(audioUrl, duration) // 使用blob URL
      }
      reader.readAsDataURL(file)
    }

    // 监听录音错误
    mediaRecorder.onerror = (event) => {
      console.error('H5录音错误:', event)
      isRecording.value = false
      if (recordingTimer) {
        clearInterval(recordingTimer)
        recordingTimer = null
      }
      if (audioStream) {
        audioStream.getTracks().forEach(track => track.stop())
        audioStream = null
      }
      uni.showToast({
        title: '录音失败',
        icon: 'none',
        duration: 2000
      })
    }

    // 开始录音
    mediaRecorder.start()
    isRecording.value = true
    recordingDuration.value = 0

    // 开始计时
    recordingTimer = setInterval(() => {
      recordingDuration.value++
      // 最长录音60秒
      if (recordingDuration.value >= 60) {
        endVoiceInput()
      }
    }, 1000)

    console.log('H5录音开始')
  } catch (error) {
    console.error('H5录音启动失败:', error)
    isRecording.value = false
    uni.showToast({
      title: '无法访问麦克风，请检查权限设置',
      icon: 'none',
      duration: 2000
    })
  }
}

// H5平台：停止录音
const stopH5Recording = () => {
  if (mediaRecorder && mediaRecorder.state !== 'inactive') {
    mediaRecorder.stop()
  }
}

// 开始语音输入
const startVoiceInput = (e) => {
  // 阻止事件冒泡和默认行为
  if (e) {
    e.stopPropagation()
    e.preventDefault()
  }

  // 记录起始触点Y坐标
  try {
    const touch = e?.touches?.[0] || e?.changedTouches?.[0]
    touchStartY = touch ? (touch.clientY || touch.pageY || 0) : 0
  } catch (_) {
    touchStartY = 0
  }
  isCanceling.value = false
  discardRecording = false

  console.log('开始语音输入，事件:', e)
  console.log('当前inputMode:', inputMode.value)
  console.log('当前isRecording:', isRecording.value)

  // 防止重复触发
  if (isRecording.value) {
    console.log('已在录音中，忽略')
    return
  }

  // #ifdef H5
  // H5平台使用浏览器API
  startH5Recording()
  return
  // #endif

  // #ifndef H5
  // 非H5平台使用uni-app录音管理器
  // 确保录音管理器已初始化
  const initResult = initRecorderManager()
  if (!initResult || !recorderManager) {
    console.error('录音管理器初始化失败')
    uni.showToast({
      title: '录音功能初始化失败',
      icon: 'none',
      duration: 2000
    })
    return
  }

  // 请求录音权限
  // #ifdef MP-WEIXIN
  // 微信小程序需要授权
  uni.authorize({
    scope: 'scope.record',
    success: () => {
      console.log('录音权限已授权，开始录音')
      try {
        recorderManager.start({
          duration: 60000, // 最长60秒
          sampleRate: 16000, // 采样率16k
          numberOfChannels: 1, // 单声道
          encodeBitRate: 96000, // 编码码率
          format: 'wav', // 音频格式：WAV（百度ASR要求）
          frameSize: 50 // 指定帧大小
        })
      } catch (error) {
        console.error('开始录音失败:', error)
        uni.showToast({
          title: '开始录音失败：' + error.message,
          icon: 'none'
        })
      }
    },
    fail: (err) => {
      console.log('录音权限授权失败:', err)
      uni.showModal({
        title: '需要录音权限',
        content: '请在设置中开启录音权限',
        showCancel: true,
        confirmText: '去设置',
        success: (res) => {
          if (res.confirm) {
            uni.openSetting()
          }
        }
      })
    }
  })
  // #endif

  // #ifndef MP-WEIXIN
  // 其他平台（包括Android APP）直接开始录音
  console.log('非微信平台，直接开始录音')
  
  // #ifdef APP-PLUS
  // Android/iOS平台需要先检查录音权限
  // 注意：uni-app在Android上会自动申请权限，但最好先检查
  // #endif
  
  try {
    // App和其他平台使用WAV格式（百度ASR要求：16k采样率、单声道、PCM WAV）
    // 注意：Android平台可能返回的WAV格式不一定是PCM，后端会统一转换
    const recorderOptions = {
      duration: 60000, // 最长60秒
      sampleRate: 16000, // 采样率16k（百度ASR要求）
      numberOfChannels: 1, // 单声道（百度ASR要求）
      encodeBitRate: 96000, // 编码码率
      format: 'wav' // 音频格式：WAV（后端会转换为PCM WAV）
    }

    console.log('开始录音，配置:', recorderOptions)
    recorderManager.start(recorderOptions)
  } catch (error) {
    console.error('开始录音失败:', error)
    uni.showToast({
      title: '开始录音失败：' + (error.message || '请检查录音权限'),
      icon: 'none',
      duration: 2000
    })
  }
  // #endif
  // #endif (非H5平台)
}

// 触摸移动：检测是否上滑取消
const handleTouchMove = (e) => {
  if (!isRecording.value) return
  try {
    const touch = e?.touches?.[0] || e?.changedTouches?.[0]
    const currentY = touch ? (touch.clientY || touch.pageY || 0) : 0
    const delta = (touchStartY || 0) - currentY
    isCanceling.value = delta > cancelThreshold
  } catch (_) {
    isCanceling.value = false
  }
}

// 结束语音输入
const endVoiceInput = (e) => {
  // 阻止事件冒泡和默认行为
  if (e) {
    e.stopPropagation()
    e.preventDefault()
  }

  console.log('结束语音输入，事件:', e)
  console.log('当前isRecording:', isRecording.value)

  // 如处于取消态，标记丢弃
  if (isRecording.value && isCanceling.value) {
    discardRecording = true
  }

  // #ifdef H5
  // H5平台使用浏览器API
  if (isRecording.value) {
    stopH5Recording()
  }
  // 取消时直接提示并重置
  if (discardRecording) {
    isCanceling.value = false
    discardRecording = false
    uni.showToast({title: '已取消', icon: 'none'})
  }
  return
  // #endif

  // #ifndef H5
  // 非H5平台使用uni-app录音管理器
  if (isRecording.value && recorderManager) {
    try {
      recorderManager.stop()
      console.log('已调用停止录音')
    } catch (error) {
      console.error('停止录音失败:', error)
      // 即使停止失败，也重置状态
      isRecording.value = false
      if (recordingTimer) {
        clearInterval(recordingTimer)
        recordingTimer = null
      }
    }
  } else {
    console.log('未在录音状态或录音管理器不存在，isRecording:', isRecording.value, 'recorderManager:', !!recorderManager)
  }
  // 取消时提示
  if (discardRecording) {
    isCanceling.value = false
    discardRecording = false
    uni.showToast({title: '已取消', icon: 'none'})
  }
  // #endif
}

// 处理录音结果
const handleRecordResult = async (tempFilePath, duration) => {
  // 若标记丢弃，直接重置并返回
  if (discardRecording) {
    isCanceling.value = false
    discardRecording = false
    return
  }
  
  // 验证录音文件
  if (!tempFilePath) {
    console.error('录音文件路径为空')
    uni.showToast({
      title: '录音文件无效',
      icon: 'none'
    })
    return
  }
  
  if (duration < 500) { // 录音时间少于0.5秒，认为无效
    uni.showToast({
      title: '录音时间太短',
      icon: 'none'
    })
    return
  }

  console.log('开始处理录音结果，文件路径:', tempFilePath, '时长:', duration, 'ms')

  // 显示识别中提示
  uni.showLoading({
    title: '正在识别语音...',
    mask: true
  })

  try {
    // 统一走后端识别，避免H5浏览器实时识别导致卡住
    // Android平台上传的WAV文件，后端会自动转换为PCM WAV格式
    const voiceText = await performVoiceRecognitionByBackend(tempFilePath, duration)

    if (voiceText && voiceText.trim()) {
      // 将识别结果填入输入框
      inputText.value = voiceText
      // 自动切换到键盘模式
      inputMode.value = 'keyboard'
      // 自动发送消息（可选，也可以让用户确认后再发送）
      // sendMessage()
      uni.showToast({
        title: '识别成功',
        icon: 'success',
        duration: 1500
      })
    } else {
      uni.showToast({
        title: '未识别到有效内容',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('语音识别失败:', error)
    const detail = extractErrorMessage(error)
    
    // 提供更友好的错误提示
    let errorMsg = String(detail).slice(0, 500)
    if (errorMsg.includes('ffmpeg') || errorMsg.includes('音频转换')) {
      errorMsg = '服务器音频处理失败，请稍后重试或联系客服'
    } else if (errorMsg.includes('3301') || errorMsg.includes('音频质量')) {
      errorMsg = '录音质量不佳，请重新录音（建议在安静环境下，清晰发音）'
    } else if (errorMsg.includes('权限') || errorMsg.includes('permission')) {
      errorMsg = '录音权限被拒绝，请在设置中开启录音权限'
    }
    
    uni.showModal({
      title: '语音识别失败',
      content: errorMsg,
      showCancel: false
    })
  } finally {
    uni.hideLoading()
  }
}

// 通过后端API进行语音识别（所有平台统一使用后端接口，直接上传并识别）
const performVoiceRecognitionByBackend = async (audioPath, duration) => {
  try {
    // 统一使用一步到位接口：上传并识别
    const fileName = audioPath.includes('.') ? audioPath.split('/').pop() : `voice_${Date.now()}.wav`
    const response = await api.ai.voiceRecognitionUpload(audioPath, fileName)

    if (response && response.code === 200 && response.data) {
      return response.data.text || response.data.transcript || ''
    } else {
      throw new Error(response?.message || '识别失败')
    }
  } catch (error) {
    console.error('后端语音识别失败:', error)
    throw error
  }
}

const toggleFunctionPanel = () => {
  showFunctionPanel.value = !showFunctionPanel.value
}

const handleTakePhoto = () => {
  showFunctionPanel.value = false;
  takePhoto()
}
const handleChooseAlbum = () => {
  showFunctionPanel.value = false;
  chooseImageFromAlbum()
}
const handleRecord = () => {
  showFunctionPanel.value = false;
  inputMode.value = 'voice';
  uni.showToast({title: '已切换到录音模式', icon: 'none'})
}
const handleDocument = () => {
  showFunctionPanel.value = false;
  chooseDocument()
}
const handleCall = () => {
  showFunctionPanel.value = false;
  uni.showToast({title: '通话功能开发中', icon: 'none'})
}

const showMoreOptions = () => {
  uni.showActionSheet({
    itemList: ['发送位置', '发送文件', '更多功能'],
    success: (res) => {
      if (res.tapIndex === 1) {
        selectFile()
      } else {
        uni.showToast({title: `选择了：${res.tapIndex + 1}`, icon: 'none'})
      }
    }
  })
}

// 文件选择功能
const selectFile = () => {
  uni.showActionSheet({
    itemList: ['从相册选择', '拍照', '选择文档'],
    success: (res) => {
      switch (res.tapIndex) {
        case 0:
          chooseImageFromAlbum();
          break
        case 1:
          takePhoto();
          break
        case 2:
          chooseDocument();
          break
      }
    }
  })
}

// 从相册选择图片
const chooseImageFromAlbum = () => {
  uni.chooseImage({
    count: 9,
    sourceType: ['album'],
    success: (res) => {
      res.tempFilePaths.forEach((filePath, index) => {
        addFileToSelection(filePath, 'image', `图片${selectedFiles.value.length + index + 1}.jpg`)
      })
    },
    fail: (err) => {
      console.log('选择图片失败:', err)
      uni.showToast({title: '选择图片失败', icon: 'none'})
    }
  })
}

// 选择文档
const chooseDocument = () => {
  // #ifdef H5 || APP-PLUS
  uni.chooseFile({
    count: 9,
    type: 'all',
    success: (res) => {
      if (res && res.tempFiles && res.tempFiles.length > 0) {
        res.tempFiles.forEach((f, index) => {
          const path = f.path || f.tempFilePath || f.name
          const name = f.name || `文档${selectedFiles.value.length + index + 1}`
          const size = typeof f.size === 'number' ? f.size : 0
          addFileToSelection(path, detectFileTypeByName(name), name, size)
        })
      }
    },
    fail: (err) => {
      console.log('选择文档失败:', err)
      uni.showToast({title: '选择文档失败', icon: 'none'})
    }
  })
  // #endif
  // #ifdef MP-WEIXIN
  uni.showToast({title: '小程序端暂不支持文档选择', icon: 'none'})
  // #endif
}

// 添加文件到选择列表（选择后立即上传，保存 fileId）
const addFileToSelection = async (filePath, fileType, fileName, presetSize) => {
  const fileIdLocal = Date.now() + Math.random()
  const fileInfo = {
    id: fileIdLocal,
    path: filePath,
    type: fileType || detectFileTypeByName(fileName || ''),
    name: fileName,
    size: typeof presetSize === 'number' ? presetSize : 0,
    url: filePath,
    fileId: null // 服务器返回的 fileId
  }
  selectedFiles.value.push(fileInfo)

  // 若未给出文件大小，尝试获取
  if (!fileInfo.size) {
    uni.getFileInfo({
      filePath, success: (res) => {
        fileInfo.size = res.size
      }
    })
  }

  // 立即上传，成功后写回 fileId 与 url
  try {
    const uploaded = await api.upload.uploadFile(filePath, fileName)
    fileInfo.url = uploaded.url
    fileInfo.fileId = uploaded.fileId
    if (typeof uploaded.size === 'number') fileInfo.size = uploaded.size
  } catch (e) {
    console.error('文件上传失败:', e)
    uni.showToast({title: `文件 ${fileName || ''} 上传失败`, icon: 'none'})
  }
}

// 根据文件名后缀推断文件类型
const detectFileTypeByName = (name) => {
  if (!name) return 'default'
  const lower = name.toLowerCase()
  if (/(\.png|\.jpg|\.jpeg|\.gif|\.bmp|\.webp)$/.test(lower)) return 'image'
  if (/(\.pdf)$/.test(lower)) return 'pdf'
  if (/(\.doc|\.docx)$/.test(lower)) return 'docx'
  if (/(\.txt|\.md)$/.test(lower)) return 'txt'
  if (/(\.mp4|\.mov|\.avi|\.mkv)$/.test(lower)) return 'video'
  if (/(\.mp3|\.wav|\.m4a|\.aac)$/.test(lower)) return 'audio'
  return 'default'
}

// 移除文件
const removeFile = (fileId) => {
  const index = selectedFiles.value.findIndex(file => file.id === fileId)
  if (index > -1) {
    selectedFiles.value.splice(index, 1)
  }
}

// 清空选择的文件
const clearSelectedFiles = () => {
  selectedFiles.value = []
}

// 获取文件类型图标（返回 /static/icons/doc 下图标路径）
const getFileTypeIcon = (fileType) => {
  const map = {
    'image': '/static/icons/doc/image.svg',
    'pdf': '/static/icons/doc/pdf.svg',
    'doc': '/static/icons/doc/doc.svg',
    'docx': '/static/icons/doc/docx.svg',
    'txt': '/static/icons/doc/txt.svg',
    'video': '/static/icons/doc/video.svg',
    'audio': '/static/icons/doc/audio.svg',
    'default': '/static/icons/doc/file.svg'
  }
  return map[fileType] || map['default']
}

// 判断是否为图片文件
const isImageFile = (fileType) => {
  return fileType === 'image'
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (size === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  const k = 1024
  const i = Math.floor(Math.log(size) / Math.log(k))
  return parseFloat((size / Math.pow(k, i)).toFixed(2)) + ' ' + units[i]
}

const openFile = (file) => {
  if (file && file.url) {
    // H5 直接新开窗口
    // #ifdef H5
    window.open(file.url, '_blank')
    // #endif
    // #ifdef APP-PLUS || MP-WEIXIN
    uni.navigateTo({url: `/pages/webview/webview?src=${encodeURIComponent(file.url)}`})
    // #endif
  }
}

// 提取错误信息（用于手机端弹出详细错误）
const extractErrorMessage = (error) => {
  try {
    // uni.request/uni.uploadFile 错误
    const errMsg = error?.errMsg || error?.message || ''
    const status = error?.statusCode || error?.status || ''
    // 后端Response
    if (typeof error === 'object' && error !== null) {
      if (error.data && typeof error.data === 'object') {
        const code = error.data.code
        const msg = error.data.message || error.data.msg
        return `状态:${status || code || '-'}\n信息:${msg || errMsg || '未知错误'}`
      }
      if (error.response && typeof error.response === 'object') {
        const code = error.response.status || error.response.code
        const msg = error.response.data?.message || error.response.data?.msg || error.response.statusText
        return `状态:${code || '-'}\n信息:${msg || errMsg || '未知错误'}`
      }
    }
    return errMsg || '未知错误'
  } catch (e) {
    return error?.message || '未知错误'
  }
}

// ========== 上下文菜单相关功能 ==========

// 处理长按事件
const handleLongPress = (message, event) => {
  // 只对AI消息生效
  if (message.type !== 'bot') return
  
  currentMessage.value = message
  
  // 计算菜单位置（在长按位置附近显示）
  const touch = event.touches?.[0] || event.changedTouches?.[0]
  if (touch) {
    const x = touch.clientX || touch.pageX || 0
    const y = touch.clientY || touch.pageY || 0
    
    // 获取视口宽高
    const systemInfo = uni.getSystemInfoSync()
    const windowWidth = systemInfo.windowWidth
    const windowHeight = systemInfo.windowHeight
    
    // 菜单宽度约240px，高度约360px（6个选项）
    const menuWidth = 240
    const menuHeight = 360
    
    // 计算位置，避免超出屏幕
    let left = x - menuWidth / 2
    let top = y - 20 // 稍微向上偏移
    
    // 边界检查
    if (left < 10) left = 10
    if (left + menuWidth > windowWidth - 10) left = windowWidth - menuWidth - 10
    if (top < 10) top = 10
    if (top + menuHeight > windowHeight - 10) top = windowHeight - menuHeight - 10
    
    contextMenuStyle.value = {
      left: `${left}px`,
      top: `${top}px`
    }
  } else {
    // 默认位置（屏幕中央）
    contextMenuStyle.value = {
      left: '50%',
      top: '50%',
      transform: 'translate(-50%, -50%)'
    }
  }
  
  showContextMenu.value = true
}

// 关闭上下文菜单
const closeContextMenu = () => {
  showContextMenu.value = false
  currentMessage.value = null
}

// 从HTML内容中提取纯文本
const extractTextFromHtml = (html) => {
  if (!html) return ''
  
  // #ifdef H5
  // H5平台可以使用DOM API
  try {
    const tempDiv = document.createElement('div')
    tempDiv.innerHTML = html
    return (tempDiv.textContent || tempDiv.innerText || '').trim()
  } catch (e) {
    // 降级方案
  }
  // #endif
  
  // 通用方案：移除HTML标签并解码实体
  let text = html.replace(/<[^>]+>/g, '')
  
  // 解码常见HTML实体
  text = text
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&#x27;/g, "'")
    .replace(/&#x2F;/g, '/')
    .replace(/&#x60;/g, '`')
    .replace(/&#x3D;/g, '=')
  
  return text.trim()
}

// 复制消息内容
const handleCopyMessage = async () => {
  if (!currentMessage.value) return
  
  try {
    // 从消息内容中提取纯文本
    const text = extractTextFromHtml(currentMessage.value.content)
    
    // #ifdef H5
    // H5平台使用 Clipboard API
    if (navigator.clipboard && navigator.clipboard.writeText) {
      await navigator.clipboard.writeText(text)
      uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 })
    } else {
      // 降级方案：使用 document.execCommand
      const textArea = document.createElement('textarea')
      textArea.value = text
      textArea.style.position = 'fixed'
      textArea.style.opacity = '0'
      document.body.appendChild(textArea)
      textArea.select()
      document.execCommand('copy')
      document.body.removeChild(textArea)
      uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 })
    }
    // #endif
    
    // #ifndef H5
    // 非H5平台使用uni API
    uni.setClipboardData({
      data: text,
      success: () => {
        uni.showToast({ title: '已复制到剪贴板', icon: 'success', duration: 1500 })
      },
      fail: () => {
        uni.showToast({ title: '复制失败', icon: 'none' })
      }
    })
    // #endif
    
    closeContextMenu()
  } catch (error) {
    console.error('复制失败:', error)
    uni.showToast({ title: '复制失败', icon: 'none' })
  }
}

// 选取文字功能
const handleSelectText = () => {
  if (!currentMessage.value) return
  
  uni.showToast({ 
    title: '请长按文本进行选择', 
    icon: 'none',
    duration: 2000
  })
  
  // 提示用户使用系统文本选择功能
  // 在移动端，用户可以通过长按文本触发系统选择功能
  closeContextMenu()
}

// 朗读消息内容
const handleReadAloud = () => {
  if (!currentMessage.value) return
  
  if (isReading.value) {
    // 停止朗读
    stopReading()
  } else {
    // 开始朗读
    startReading()
  }
}

// 开始朗读
const startReading = () => {
  if (!currentMessage.value) return
  
  const text = extractTextFromHtml(currentMessage.value.content)
  if (!text.trim()) {
    uni.showToast({ title: '没有可朗读的内容', icon: 'none' })
    return
  }
  
  // #ifdef H5
  // H5平台使用Web Speech API
  if ('speechSynthesis' in window) {
    // 停止之前的朗读
    window.speechSynthesis.cancel()
    
    const utterance = new SpeechSynthesisUtterance(text)
    utterance.lang = 'zh-CN' // 设置为中文
    utterance.rate = 1.0 // 语速
    utterance.pitch = 1.0 // 音调
    utterance.volume = 1.0 // 音量
    
    utterance.onstart = () => {
      isReading.value = true
      uni.showToast({ title: '开始朗读', icon: 'none', duration: 1000 })
    }
    
    utterance.onend = () => {
      isReading.value = false
      closeContextMenu()
    }
    
    utterance.onerror = (error) => {
      console.error('朗读错误:', error)
      isReading.value = false
      uni.showToast({ title: '朗读失败', icon: 'none' })
    }
    
    window.speechSynthesis.speak(utterance)
  } else {
    uni.showToast({ title: '当前浏览器不支持语音朗读', icon: 'none' })
  }
  // #endif
  
  // #ifndef H5
  // 非H5平台尝试使用uni的TTS（需要平台支持）
  // 注意：uni-app的TTS支持有限，可能需要使用插件
  uni.showToast({ 
    title: '朗读功能需要平台支持', 
    icon: 'none',
    duration: 2000
  })
  // #endif
}

// 停止朗读
const stopReading = () => {
  // #ifdef H5
  if ('speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
  // #endif
  
  isReading.value = false
  closeContextMenu()
}

// 分享消息
const handleShareMessage = () => {
  if (!currentMessage.value) return
  
  const text = extractTextFromHtml(currentMessage.value.content)
  
  // #ifdef MP-WEIXIN
  // 微信小程序分享
  uni.showShareMenu({
    withShareTicket: true,
    menus: ['shareAppMessage', 'shareTimeline']
  })
  // #endif
  
  // #ifdef APP-PLUS
  // App平台分享
  plus.share.sendWithSystem({
    content: text,
    type: 'text'
  }, () => {
    uni.showToast({ title: '分享成功', icon: 'success' })
  }, (error) => {
    console.error('分享失败:', error)
    uni.showToast({ title: '分享失败', icon: 'none' })
  })
  // #endif
  
  // #ifdef H5
  // H5平台分享（使用Web Share API）
  if (navigator.share) {
    navigator.share({
      title: 'AI回复',
      text: text
    }).then(() => {
      uni.showToast({ title: '分享成功', icon: 'success' })
    }).catch((error) => {
      if (error.name !== 'AbortError') {
        console.error('分享失败:', error)
        uni.showToast({ title: '分享失败', icon: 'none' })
      }
    })
  } else {
    // 降级方案：复制到剪贴板
    uni.setClipboardData({
      data: text,
      success: () => {
        uni.showToast({ title: '内容已复制，可粘贴分享', icon: 'success', duration: 2000 })
      }
    })
  }
  // #endif
  
  closeContextMenu()
}

// 收藏/取消收藏消息
const handleFavoriteMessage = async () => {
  if (!currentMessage.value) return
  
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const userId = userInfo?.id || userInfo?.userId || userInfo?.user_id
    if (!userId) {
      uni.showToast({ title: '请先登录', icon: 'none' })
      closeContextMenu()
      return
    }
    
    // 这里需要调用后端API保存收藏
    // 暂时使用本地存储作为临时方案
    const favoritesKey = `chat_favorites_${userId}`
    let favorites = uni.getStorageSync(favoritesKey) || []
    
    if (currentMessage.value.isFavorited) {
      // 取消收藏
      favorites = favorites.filter(f => f.id !== currentMessage.value.id)
      currentMessage.value.isFavorited = false
      uni.showToast({ title: '已取消收藏', icon: 'success', duration: 1500 })
    } else {
      // 收藏
      const favoriteItem = {
        id: currentMessage.value.id,
        content: currentMessage.value.content,
        timestamp: currentMessage.value.timestamp,
        sessionId: activeSessionId.value
      }
      favorites.push(favoriteItem)
      currentMessage.value.isFavorited = true
      uni.showToast({ title: '已收藏', icon: 'success', duration: 1500 })
    }
    
    uni.setStorageSync(favoritesKey, favorites)
    
    // 更新消息列表中的收藏状态
    const messageIndex = messages.value.findIndex(m => m.id === currentMessage.value.id)
    if (messageIndex !== -1) {
      messages.value[messageIndex].isFavorited = currentMessage.value.isFavorited
    }
    
    closeContextMenu()
  } catch (error) {
    console.error('收藏操作失败:', error)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

// 更多选项
const handleMoreOptions = () => {
  if (!currentMessage.value) return
  
  uni.showActionSheet({
    itemList: ['翻译', '生成摘要', '导出为笔记'],
    success: (res) => {
      switch (res.tapIndex) {
        case 0:
          handleTranslateMessage()
          break
        case 1:
          handleGenerateSummary()
          break
        case 2:
          handleExportAsNote()
          break
      }
    }
  })
  
  closeContextMenu()
}

// 翻译消息
const handleTranslateMessage = () => {
  uni.showToast({ title: '翻译功能开发中', icon: 'none' })
}

// 生成摘要
const handleGenerateSummary = () => {
  uni.showToast({ title: '生成摘要功能开发中', icon: 'none' })
}

// 导出为笔记
const handleExportAsNote = () => {
  uni.showToast({ title: '导出笔记功能开发中', icon: 'none' })
}

</script>

<style scoped>
/* 全局滚动禁用 */
page {
  overflow: hidden;
  height: 100vh;
}

.container {
  height: calc(100vh - env(safe-area-inset-top));
  height: calc(100vh - 44px);
  /* 备用固定值 */
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
  position: relative;
  overflow: hidden;
  /* 防止整体页面滚动 */
  position: fixed;
  /* 固定定位，防止页面滚动 */
  top: env(safe-area-inset-top);
  /* 适配安全区域 */
  top: 44px;
  /* 备用固定值，适配iOS导航栏高度 */
  left: 0;
  right: 0;
  bottom: 0;
}

/* 对话区域 */
.chat-container {
  flex: 1;
  padding: 15rpx;
  min-height: 0;
  /* 确保flex容器能正确计算高度 */
  overflow: hidden;
  /* 防止内容溢出 */
  position: relative;
  z-index: 1;
}

.chat-messages {
  padding: 20rpx;
  padding-bottom: 15rpx;
  background-color: transparent;
  border-radius: 20rpx;
  margin: 0 10rpx;
  margin-right: 22px;
  min-height: calc(100% - 40rpx);
}

/* 欢迎界面样式 */
.welcome-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100% - 40rpx);
  padding: 20rpx 10rpx;
}

.welcome-content {
  text-align: center;
  max-width: 450rpx;
  width: 100%;
  align-items: flex-start;
}

.welcome-icon {
  margin-bottom: 15rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-emoji {
  font-size: 50rpx;
  display: block;
}

.welcome-title {
  font-size: 26rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 12rpx;
  display: block;
}

.welcome-subtitle {
  font-size: 22rpx;
  color: #666;
  line-height: 1.4;
  margin-bottom: 20rpx;
  display: block;
}

.welcome-features {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15rpx 12rpx;
  background-color: #f8f9fa;
  border-radius: 12rpx;
  border: 2rpx solid #e9ecef;
}

.feature-icon-wrapper {
  width: 96rpx;
  height: 96rpx;
  border-radius: 48rpx;
  background-color: #EBF5FB;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
}

.feature-icon {
  font-size: 26rpx;
  margin-bottom: 8rpx;
  display: block;
}

.feature-text {
  font-size: 18rpx;
  color: #333;
  text-align: center;
}

.welcome-tips {
  background-color: #e8f5e8;
  border-radius: 12rpx;
  padding: 15rpx;
  border: 2rpx solid #27ae60;
}

.tips-title-wrapper {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.tips-title {
  font-size: 22rpx;
  color: #27ae60;
  font-weight: bold;
}

.tips-list {
  text-align: left;
}

.tip-item {
  font-size: 18rpx;
  color: #333;
  line-height: 1.5;
  margin-bottom: 6rpx;
  display: block;
}

/* 会话侧滑菜单与遮罩 */
.session-fab {
  position: absolute;
  right: 12px;
  top: 8px;
  width: 34px;
  height: 34px;
  border-radius: 17px;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  text-align: center;
  line-height: 34px;
  font-size: 20px;
  color: #333;
  z-index: 5;
}

.drawer-mask {
  position: fixed;
  left: 0;
  top: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100vh;
  background: rgba(0, 0, 0, 0.35);
  z-index: 9998;
}

.drawer {
  position: fixed;
  top: 0;
  bottom: 0;
  right: -72%;
  width: 72%;
  height: 100vh;
  background: #fff;
  box-shadow: -4px 0 12px rgba(0, 0, 0, 0.08);
  z-index: 9999;
  transition: right 0.2s ease;
  display: flex;
  flex-direction: column;
}

.drawer.show {
  right: 0;
}

.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 12px;
  border-bottom: 1px solid #f0f0f0;
}

.drawer-title {
  font-weight: 600;
  color: #333;
}

.drawer-close {
  font-size: 22px;
  color: #999;
}

.drawer-body {
  flex: 1;
}

.drawer-actions {
  padding: 10px 12px;
}

.new-session-btn {
  width: 100%;
  background: #ffffff;
  border: 1px solid #e8e8e8;
  border-radius: 10px;
  padding: 10px 0;
  color: #1f2937;
  font-size: 14px;
}

.session-group {
  padding: 10px 12px;
}

.group-label {
  font-size: 12px;
  color: #999;
  display: block;
  margin: 6px 0 10px;
}

.session-item {
  padding: 10px 8px;
  border-radius: 8px;
  border: 1px solid #f4f4f4;
  margin-bottom: 8px;
}

.session-item.active {
  background: #f6f6f6;
}

.session-time {
  font-size: 11px;
  color: #9aa0a6;
  display: block;
  margin-bottom: 6px;
}

.session-title {
  font-size: 14px;
  color: #333;
  display: block;
}

.session-empty {
  padding: 20px 16px;
}

.empty-tip {
  color: #9aa0a6;
  font-size: 13px;
}

.message {
  margin-bottom: 30rpx;
}

.message-content {
  display: flex;
  align-items: flex-start;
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
  background-color: #e9ecef;
  flex-shrink: 0;
}

.message-content.user .message-avatar {
  margin-left: 20rpx;
  order: 2;
  background-color: #3498db;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar .icon-svg {
  width: 32rpx;
  height: 32rpx;
  color: #ffffff;
}

.user-avatar .avatar-icon {
  font-size: 32rpx;
  color: white;
  display: block;
}

.message-content.bot .message-avatar {
  margin-right: 20rpx;
  order: 1;
  align-self: flex-start;
  background-color: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.bot-avatar .avatar-image {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  display: block;
}

.bot-avatar .icon-svg {
  width: 32rpx;
  height: 32rpx;
  color: #3498db;
}

.bot-avatar .avatar-icon {
  font-size: 32rpx;
  color: white;
  display: block;
}

.message-bubble {
  max-width: 500rpx;
  padding: 20rpx 30rpx;
  border-radius: 30rpx;
  position: relative;
  flex: 1;
}

.message-content.user .message-bubble {
  background-color: #5dade2;
  color: white;
  border-bottom-right-radius: 10rpx;
  order: 1;
}

.message-content.bot .message-bubble {
  background-color: #f5f5f5;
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
}

.message-time {
  font-size: 18rpx;
  opacity: 0.7;
  margin-top: 8rpx;
  display: block;
}

.message-content.user .message-time {
  color: white;
  opacity: 0.8;
}

.message-content.bot .message-time {
  color: #666;
  opacity: 0.7;
}

.empty-content {
  padding: 10rpx 0;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
  font-style: italic;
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

  0%,
  60%,
  100% {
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
  /* 设置最小高度 */
  max-height: 120rpx;
  /* 设置最大高度 */
  position: relative;
  /* 确保位置固定 */
  z-index: 10;
}

.quick-scroll {
  white-space: nowrap;
  overflow-x: auto;
  /* 只允许水平滚动 */
  overflow-y: hidden;
  /* 禁止垂直滚动 */
  -webkit-overflow-scrolling: touch;
  /* iOS平滑滚动 */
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
  min-height: 60rpx;
  /* 设置最小高度 */
  display: flex;
  align-items: center;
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
  padding: 20rpx;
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
  background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 50%, #e8f0ff 100%);
  padding: 20rpx;
  border-top: 1rpx solid #eee;
  flex-shrink: 0;
  overflow: hidden;
  position: relative;
  z-index: 10;
}

/* 主输入容器 */
.main-input-container {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: white;
  border-radius: 25rpx;
  border: 2rpx solid #e8f0ff;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
  min-height: 80rpx;
  overflow: hidden;
}

.main-input-container.recording {
  background-color: #ffebee;
  border-color: #f44336;
  border-width: 3rpx;
  box-shadow: 0 4rpx 20rpx rgba(244, 67, 54, 0.3);
  animation: recordingPulse 1.5s ease-in-out infinite;
}

.main-input-container.recording .recording-indicator.canceling .recording-text {
  color: #ffffff;
}

.main-input-container.recording .recording-indicator.canceling {
  background: rgba(244, 67, 54, 0.9);
  border-radius: 16rpx;
  padding: 8rpx 12rpx;
}

@keyframes recordingPulse {
  0%, 100% {
    box-shadow: 0 4rpx 20rpx rgba(244, 67, 54, 0.3);
  }
  50% {
    box-shadow: 0 4rpx 30rpx rgba(244, 67, 54, 0.5);
  }
}

/* 输入图标 */
.input-icon {
  width: 60rpx;
  height: 60rpx;
  background-color: #FFFFFF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 8rpx rgba(139, 92, 246, 0.3);
  flex-shrink: 0;
}

.input-icon.left-icon {
  margin-right: 20rpx;
}

.input-icon.right-icon {
  margin-left: 20rpx;
  background-color: #FFFFFF;
  transition: all 0.3s ease;
}

.input-icon.right-icon:active {
  transform: scale(0.9);
  background-color: #7c3aed;
}

/* uni-icons 样式调整 */
.input-icon uni-icons {
  transition: transform 0.3s ease;
}

.input-icon.right-icon.active uni-icons {
  transform: rotate(45deg);
}

/* ElementPlus 图标样式 */
.input-icon .icon-svg {
  width: 24px;
  height: 24px;
  transition: transform 0.3s ease;
}

.input-icon.right-icon.active .icon-svg {
  transform: rotate(45deg);
}

/* 静态图标图片样式（保留兼容性） */
.input-icon .icon-img {
  width: 30px;
  height: 30px;
  transition: transform 0.3s ease;
}

.input-icon.right-icon.active .icon-img {
  transform: rotate(45deg);
}

/* 输入内容区域 */
.input-content {
  flex: 1;
  display: flex;
  align-items: center;
  min-height: 40rpx;
}

.keyboard-input {
  width: 100%;
}

.keyboard-input .text-input {
  width: 100%;
  padding: 15rpx 20rpx;
  background-color: transparent;
  border: none;
  outline: none;
  font-size: 28rpx;
  color: #333;
}

.voice-input {
  width: 100%;
  text-align: center;
  padding: 15rpx 20rpx;
  background-color: transparent;
}

.voice-text {
  font-size: 28rpx;
  color: #8b5cf6;
  font-weight: 500;
}

/* 功能面板 */
.function-panel {
  margin-top: 20rpx;
  animation: slideUp 0.3s ease-out;
}

.function-buttons {
  display: flex;
  justify-content: space-between;
  gap: 15rpx;
  padding: 20rpx;
  background-color: white;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
  border: 2rpx solid #e8f0ff;
}

.function-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  padding: 20rpx 10rpx;
  background-color: white;
  border-radius: 15rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  border: 1rpx solid #f0f0f0;
  transition: all 0.2s ease;
}

.function-btn:active {
  transform: scale(0.95);
  background-color: #f8f9ff;
}

.function-icon {
  width: 60rpx;
  height: 60rpx;
  background-color: #f8f9ff;
  border-radius: 15rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
  border: 2rpx solid #e8f0ff;
}

/* 功能图标样式调整 */
.function-icon uni-icons {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ElementPlus 图标样式 */
.function-icon .icon-svg {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 静态图标图片样式（保留兼容性） */
.function-icon .icon {
  width: 28px;
  height: 28px;
  display: block;
}

.function-label {
  font-size: 22rpx;
  color: #333;
  font-weight: 500;
  text-align: center;
}

/* 动画效果 */
@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.recording-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  width: 100%;
}

.recording-dot {
  width: 16rpx;
  height: 16rpx;
  background-color: #f44336;
  border-radius: 50%;
  animation: pulse 1s infinite;
  box-shadow: 0 0 10rpx rgba(244, 67, 54, 0.8);
}

.recording-text {
  font-size: 30rpx;
  color: #f44336;
  font-weight: 600;
  letter-spacing: 2rpx;
}

@keyframes pulse {
  0% {
    opacity: 1;
    transform: scale(1);
  }

  50% {
    opacity: 0.6;
    transform: scale(1.3);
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

  0%,
  60%,
  100% {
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
  border: none;
}

.voice-btn.cancel {
  background-color: #f8f9fa;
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

/* 文件预览区域样式 */
.file-preview-area {
  background-color: white;
  border-top: 1rpx solid #eee;
  padding: 20rpx;
  flex-shrink: 0;
  max-height: 200rpx;
  overflow: hidden;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
}

.preview-title {
  font-size: 24rpx;
  color: #666;
  font-weight: 500;
}

.clear-btn {
  font-size: 22rpx;
  color: #007bff;
  padding: 8rpx 16rpx;
  background-color: #f0f8ff;
  border-radius: 20rpx;
}

.file-list {
  white-space: nowrap;
  overflow-x: auto;
  overflow-y: hidden;
  -webkit-overflow-scrolling: touch;
}

.file-items {
  display: flex;
  gap: 15rpx;
}

.selected-file-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15rpx;
  background-color: #f8f9fa;
  border-radius: 12rpx;
  border: 2rpx solid #e9ecef;
  min-width: 120rpx;
  position: relative;
  flex-shrink: 0;
}

.file-icon {
  margin-bottom: 8rpx;
}

.file-type-icon {
  font-size: 32rpx;
  display: block;
}

.file-info {
  text-align: center;
  flex: 1;
}

.file-name {
  font-size: 20rpx;
  color: #333;
  display: block;
  margin-bottom: 4rpx;
  word-break: break-all;
  line-height: 1.2;
  max-width: 100rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  font-size: 18rpx;
  color: #999;
  display: block;
}

.file-remove {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  width: 32rpx;
  height: 32rpx;
  background-color: #ff4757;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2rpx 6rpx rgba(255, 71, 87, 0.3);
}

.remove-icon {
  font-size: 20rpx;
  color: white;
  font-weight: bold;
}

/* 消息中的文件预览样式 */
.file-preview {
  margin-top: 15rpx;
  padding-top: 15rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.2);
}

.file-item {
  display: flex;
  align-items: center;
  padding: 12rpx;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 8rpx;
  margin-bottom: 10rpx;
}

.file-item:last-child {
  margin-bottom: 0;
}

.file-item .file-icon {
  margin-right: 12rpx;
  margin-bottom: 0;
}

.file-item .file-info {
  flex: 1;
  text-align: left;
}

.file-item .file-name {
  font-size: 22rpx;
  color: white;
  margin-bottom: 4rpx;
  max-width: none;
  overflow: visible;
  text-overflow: initial;
  white-space: normal;
}

.file-item .file-size {
  font-size: 18rpx;
  color: rgba(255, 255, 255, 0.7);
}

.file-preview-image {
  margin-top: 10rpx;
  max-width: 200rpx;
}

.preview-img {
  width: 100%;
  max-height: 200rpx;
  border-radius: 8rpx;
}

/* 文件图标图片尺寸 */
.file-type-image {
  width: 36rpx;
  height: 36rpx;
  display: block;
}

/* 新增文件卡片样式 */
.file-card-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  margin-top: 12rpx;
}

.file-card {
  display: flex;
  align-items: center;
  gap: 16rpx;
  background: #fff;
  border: 1rpx solid #eef0f4;
  border-radius: 16rpx;
  padding: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.file-card-icon {
  width: 48rpx;
  height: 48rpx;
}

.file-card-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.file-card-name {
  font-size: 26rpx;
  color: #333;
  max-width: 480rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-card-size {
  font-size: 20rpx;
  color: #8b8b8b;
  margin-top: 4rpx;
}

.file-card-action {
  color: #7c3aed;
  font-size: 28rpx;
  padding: 0 8rpx;
}

/* 新增：纵向堆叠容器，右对齐，限制最大宽度 */
.user-stack {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  max-width: 500rpx;
  gap: 12rpx;
}

/* 上下文菜单样式 */
.context-menu-mask {
  position: fixed;
  left: 0;
  top: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 998;
  animation: fadeIn 0.2s ease-out;
}

.context-menu {
  position: fixed;
  background: #ffffff;
  border-radius: 12rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.15);
  z-index: 999;
  min-width: 240px;
  padding: 8px 0;
  animation: slideUp 0.2s ease-out;
  overflow: hidden;
}

.context-menu-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  transition: background-color 0.2s ease;
  user-select: none;
}

.context-menu-item:active {
  background-color: #f5f5f5;
}

.context-menu-item:first-child {
  border-top-left-radius: 12rpx;
  border-top-right-radius: 12rpx;
}

.context-menu-item:last-child {
  border-bottom-left-radius: 12rpx;
  border-bottom-right-radius: 12rpx;
}

.menu-icon {
  font-size: 20px;
  margin-right: 12px;
  min-width: 24px;
  text-align: center;
}

.menu-text {
  font-size: 15px;
  color: #333;
  flex: 1;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
</style>