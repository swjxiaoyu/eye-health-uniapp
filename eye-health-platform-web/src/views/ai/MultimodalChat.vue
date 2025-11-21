<template>
  <div class="multimodal-chat-container">
    <el-row :gutter="20">
      <!-- 左侧：聊天历史 -->
      <el-col :xs="24" :sm="24" :md="6" :lg="5">
        <el-card shadow="never" class="history-card">
          <template #header>
            <div class="history-header">
              <h3>聊天历史</h3>
              <el-button
                type="danger"
                link
                size="small"
                @click="handleClearHistory"
                :loading="clearing"
              >
                清空
              </el-button>
            </div>
          </template>
          <el-scrollbar height="600px">
            <div
              v-for="session in chatSessions"
              :key="session.id"
              :class="['session-item', { active: currentSessionId === session.id }]"
              @click="handleSelectSession(session.id)"
            >
              <div class="session-title">{{ session.title || '新聊天' }}</div>
              <div class="session-time">{{ formatDate(session.lastMessageTime || session.createdTime) }}</div>
            </div>
            <el-empty v-if="chatSessions.length === 0" description="暂无聊天记录" :image-size="80" />
          </el-scrollbar>
        </el-card>
      </el-col>

      <!-- 右侧：聊天区域 -->
      <el-col :xs="24" :sm="24" :md="18" :lg="19">
        <el-card shadow="never" class="chat-card">
          <template #header>
            <div class="chat-header">
              <h2>AI眼健康助手</h2>
              <div class="chat-actions">
                <el-button type="info" link size="small" @click="handleNewChat">
                  新对话
                </el-button>
              </div>
            </div>
          </template>

          <!-- 消息列表 -->
          <div class="messages-container" ref="messagesContainerRef">
            <div
              v-for="message in messages"
              :key="message.id"
              :class="['message-item', message.role === 'user' ? 'user-message' : 'ai-message']"
            >
              <div class="message-avatar">
                <el-avatar v-if="message.role === 'user'">
                  {{ authStore.userInfo?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <el-avatar v-else style="background: #27ae60;">
                  <el-icon><ChatDotRound /></el-icon>
                </el-avatar>
              </div>
              <div class="message-content">
                <div class="message-text" v-html="formatMessage(message.content)"></div>
                <div class="message-time">{{ formatDateTime(message.createdTime) }}</div>
              </div>
            </div>

            <!-- 加载中 -->
            <div v-if="streaming" class="message-item ai-message">
              <div class="message-avatar">
                <el-avatar style="background: #27ae60;">
                  <el-icon><ChatDotRound /></el-icon>
                </el-avatar>
              </div>
              <div class="message-content">
                <div class="message-text">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  AI正在思考...
                </div>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="input-area">
            <div class="input-tools">
              <el-upload
                :show-file-list="false"
                :before-upload="handleImageUpload"
                accept="image/*"
                action="#"
              >
                <el-button type="info" circle size="small">
                  <el-icon><Picture /></el-icon>
                </el-button>
              </el-upload>
            </div>
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="请输入您的问题，例如：如何缓解眼疲劳？"
              @keydown.enter.exact.prevent="handleSendMessage"
              @keydown.enter.shift.exact="inputMessage += '\n'"
              :disabled="streaming"
            />
            <div class="input-actions">
              <span class="input-tip">按Enter发送，Shift+Enter换行</span>
              <el-button
                type="primary"
                @click="handleSendMessage"
                :loading="streaming"
                :disabled="!inputMessage.trim()"
              >
                发送
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Picture, Loading } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import aiApi from '@/apis/ai'

const router = useRouter()
const authStore = useAuthStore()

const inputMessage = ref('')
const messages = ref([])
const chatSessions = ref([])
const currentSessionId = ref(null)
const streaming = ref(false)
const clearing = ref(false)
const messagesContainerRef = ref(null)
const eventSource = ref(null)

const formatMessage = (content) => {
  if (!content) return ''
  // 简单的Markdown格式转换
  return content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.+?)\*/g, '<em>$1</em>')
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainerRef.value) {
      messagesContainerRef.value.scrollTop = messagesContainerRef.value.scrollHeight
    }
  })
}

const loadChatHistory = async () => {
  if (!authStore.isAuthenticated || !authStore.userInfo) return

  try {
    const response = await aiApi.getChatHistory(authStore.userInfo.id, currentSessionId.value)
    if (response.code === 200 && response.data) {
      messages.value = Array.isArray(response.data) ? response.data : []
      scrollToBottom()
    }
  } catch (error) {
    console.error('加载聊天历史失败:', error)
  }
}

const loadChatSessions = async () => {
  if (!authStore.isAuthenticated || !authStore.userInfo) return

  try {
    const response = await aiApi.getChatSessions(authStore.userInfo.id, 50)
    if (response.code === 200 && response.data) {
      chatSessions.value = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('加载聊天会话列表失败:', error)
  }
}

const handleSendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message) return

  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  // 添加用户消息
  messages.value.push({
    id: Date.now(),
    role: 'user',
    content: message,
    createdTime: new Date().toISOString()
  })

  inputMessage.value = ''
  scrollToBottom()

  // 创建AI消息占位符
  const aiMessageId = Date.now() + 1
  let aiMessageContent = ''
  messages.value.push({
    id: aiMessageId,
    role: 'assistant',
    content: '',
    createdTime: new Date().toISOString()
  })

  streaming.value = true

  try {
    // 使用EventSource进行流式响应
    const userId = authStore.userInfo.id
    eventSource.value = aiApi.chatStream(userId, message, currentSessionId.value)
    
    const aiMessageIndex = messages.value.findIndex(m => m.id === aiMessageId)
    let isCompleted = false
    let timeoutId = null // 超时保护定时器

    // 设置超时保护：30秒后自动停止
    timeoutId = setTimeout(() => {
      if (!isCompleted) {
        console.warn('流式响应超时，自动停止')
        streaming.value = false
        isCompleted = true
        if (messages.value[aiMessageIndex]) {
          messages.value[aiMessageIndex].content = aiMessageContent || '响应超时，请重试'
        }
        eventSource.value?.close()
        ElMessage.warning('响应超时，已停止')
        scrollToBottom()
      }
    }, 30000) // 30秒超时

    // 处理message事件（默认事件）
    eventSource.value.onmessage = (event) => {
      if (isCompleted) {
        return // 如果已完成，忽略后续消息
      }
      
      // 检查是否是完成信号
      if (event.data === '[DONE]' || event.data === 'DONE') {
        console.log('收到完成信号，停止流式响应')
        if (timeoutId) {
          clearTimeout(timeoutId)
          timeoutId = null
        }
        streaming.value = false
        isCompleted = true
        if (messages.value[aiMessageIndex]) {
          messages.value[aiMessageIndex].content = aiMessageContent
          messages.value[aiMessageIndex].createdTime = new Date().toISOString()
        }
        eventSource.value?.close()
        scrollToBottom()
        return
      }
      
      // 正常消息内容
      if (event.data && event.data.trim()) {
        aiMessageContent += event.data
        if (messages.value[aiMessageIndex]) {
          messages.value[aiMessageIndex].content = aiMessageContent
        }
        scrollToBottom()
      }
    }

    // 处理完成事件（done事件） - 备用方案
    eventSource.value.addEventListener('done', () => {
      console.log('收到done事件，停止流式响应')
      if (timeoutId) {
        clearTimeout(timeoutId)
        timeoutId = null
      }
      if (!isCompleted) {
        streaming.value = false
        isCompleted = true
        if (messages.value[aiMessageIndex]) {
          messages.value[aiMessageIndex].content = aiMessageContent
          messages.value[aiMessageIndex].createdTime = new Date().toISOString()
        }
        eventSource.value?.close()
        scrollToBottom()
        // 刷新会话列表（会话标题可能已更新）
        loadChatSessions()
      }
    })

    // 处理error事件（自定义事件）
    eventSource.value.addEventListener('error', (event) => {
      if (event.data && !isCompleted) {
        console.error('AI错误事件:', event.data)
        if (timeoutId) {
          clearTimeout(timeoutId)
          timeoutId = null
        }
        streaming.value = false
        isCompleted = true
        
        // 根据错误类型提供更友好的提示
        let errorMessage = event.data
        if (event.data.includes('网络连接不稳定') || event.data.includes('Connection reset')) {
          errorMessage = '网络连接不稳定，请稍后重试'
          ElMessage.warning('网络连接不稳定，请稍后重试')
        } else if (event.data.includes('超时') || event.data.includes('timeout')) {
          errorMessage = '请求超时，请稍后重试'
          ElMessage.warning('请求超时，请稍后重试')
        } else if (event.data.includes('繁忙') || event.data.includes('502') || event.data.includes('503')) {
          errorMessage = 'AI服务暂时繁忙，请稍后重试'
          ElMessage.warning('AI服务暂时繁忙，请稍后重试')
        } else {
          ElMessage.warning(event.data || 'AI响应异常')
        }
        
        if (messages.value[aiMessageIndex]) {
          messages.value[aiMessageIndex].content = aiMessageContent || errorMessage || 'AI响应异常'
        }
        eventSource.value?.close()
        scrollToBottom()
      }
    })

    // 处理连接错误
    eventSource.value.onerror = (error) => {
      // EventSource的onerror在连接关闭时也会触发
      // 检查readyState来判断是否真的是错误
      if (eventSource.value && eventSource.value.readyState === EventSource.CLOSED) {
        // 连接已关闭，检查是否正常完成
        if (!isCompleted) {
          if (timeoutId) {
            clearTimeout(timeoutId)
            timeoutId = null
          }
          streaming.value = false
          isCompleted = true
          if (messages.value[aiMessageIndex]) {
            // 如果已有内容，说明是正常完成
            if (aiMessageContent && aiMessageContent.trim().length > 0) {
              messages.value[aiMessageIndex].content = aiMessageContent
              messages.value[aiMessageIndex].createdTime = new Date().toISOString()
            } else {
              messages.value[aiMessageIndex].content = 'AI响应中断，请稍后重试'
              ElMessage.warning('连接中断，请重试')
            }
          }
          eventSource.value?.close()
          scrollToBottom()
        }
      } else if (eventSource.value && eventSource.value.readyState === EventSource.CONNECTING) {
        // 连接中，可能是网络问题
        console.warn('EventSource连接中...')
      }
    }

    // 监听连接打开
    eventSource.value.onopen = () => {
      console.log('EventSource连接已打开')
      // 连接打开后刷新会话列表（可能创建了新会话）
      loadChatSessions()
    }

  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败，请稍后重试')
    streaming.value = false
    if (messages.value[aiMessageIndex]) {
      messages.value[aiMessageIndex].content = '发送失败，请稍后重试'
    }
    eventSource.value?.close()
  }
}

const handleImageUpload = (file) => {
  // TODO: 实现图片上传并发送
  ElMessage.info('图片上传功能开发中')
  return false
}

const handleSelectSession = (sessionId) => {
  currentSessionId.value = sessionId
  loadChatHistory()
}

const handleNewChat = () => {
  currentSessionId.value = null
  messages.value = []
  inputMessage.value = ''
}

const handleClearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有聊天记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    clearing.value = true
    const response = await aiApi.deleteChatHistory(authStore.userInfo.id)
    if (response.code === 200) {
      ElMessage.success('已清空聊天记录')
      messages.value = []
      chatSessions.value = []
      currentSessionId.value = null
    } else {
      ElMessage.error(response.message || '清空失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空失败，请稍后重试')
    }
  } finally {
    clearing.value = false
  }
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  loadChatSessions()
  loadChatHistory()
})

onUnmounted(() => {
  if (eventSource.value) {
    eventSource.value.close()
  }
})
</script>

<style scoped>
.multimodal-chat-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  min-height: calc(100vh - 100px);
}

.history-card,
.chat-card {
  margin-bottom: 20px;
  background: rgba(20, 25, 35, 0.8) !important;
  border: 1px solid rgba(100, 150, 200, 0.2) !important;
  backdrop-filter: blur(10px);
}

.history-card :deep(.el-card__header),
.chat-card :deep(.el-card__header) {
  background: rgba(20, 25, 35, 0.6) !important;
  border-bottom: 1px solid rgba(100, 150, 200, 0.2) !important;
  padding: 16px 20px;
}

.history-card :deep(.el-card__body),
.chat-card :deep(.el-card__body) {
  background: transparent !important;
  padding: 20px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-header h3 {
  margin: 0;
  font-size: 16px;
  color: var(--text-primary) !important;
  font-weight: 600;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header h2 {
  margin: 0;
  font-size: 18px;
  color: var(--text-primary) !important;
  font-weight: 600;
  background: linear-gradient(135deg, #4ade80, #22c55e);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.messages-container {
  height: 500px;
  overflow-y: auto;
  padding: 20px;
  background: rgba(15, 20, 30, 0.6) !important;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid rgba(100, 150, 200, 0.15);
}

.messages-container::-webkit-scrollbar {
  width: 8px;
}

.messages-container::-webkit-scrollbar-track {
  background: rgba(20, 25, 35, 0.5);
  border-radius: 4px;
}

.messages-container::-webkit-scrollbar-thumb {
  background: rgba(100, 150, 200, 0.3);
  border-radius: 4px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: rgba(100, 150, 200, 0.5);
}

.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  max-width: 70%;
}

.user-message .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.ai-message .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.user-message .message-text {
  background: linear-gradient(135deg, #4ade80, #22c55e);
  color: #ffffff !important;
  border-top-right-radius: 4px;
  box-shadow: 0 4px 12px rgba(74, 222, 128, 0.3);
}

.ai-message .message-text {
  background: rgba(30, 40, 55, 0.9) !important;
  color: var(--text-primary) !important;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(100, 150, 200, 0.2);
}

.ai-message .message-text :deep(strong) {
  color: #4ade80 !important;
}

.ai-message .message-text :deep(em) {
  color: #93c5fd !important;
}

.message-time {
  font-size: 12px;
  color: var(--text-secondary) !important;
  margin-top: 4px;
  opacity: 0.7;
}

.input-area {
  border-top: 1px solid rgba(100, 150, 200, 0.2) !important;
  padding-top: 16px;
}

.input-tools {
  margin-bottom: 12px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.input-tip {
  font-size: 12px;
  color: var(--text-secondary) !important;
  opacity: 0.7;
}

.session-item {
  padding: 12px;
  border-bottom: 1px solid rgba(100, 150, 200, 0.1) !important;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  margin-bottom: 8px;
}

.session-item:hover {
  background: rgba(40, 55, 75, 0.5) !important;
  transform: translateX(4px);
}

.session-item.active {
  background: rgba(74, 222, 128, 0.15) !important;
  border-left: 3px solid #4ade80;
  border-bottom-color: transparent;
}

.session-title {
  font-size: 14px;
  color: var(--text-primary) !important;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}

.session-item.active .session-title {
  color: #4ade80 !important;
}

.session-time {
  font-size: 12px;
  color: var(--text-secondary) !important;
  opacity: 0.7;
}

/* 输入框暗色主题 */
:deep(.el-textarea__inner) {
  background: rgba(20, 25, 35, 0.8) !important;
  border: 1px solid rgba(100, 150, 200, 0.2) !important;
  color: var(--text-primary) !important;
}

:deep(.el-textarea__inner):focus {
  border-color: #4ade80 !important;
  box-shadow: 0 0 0 2px rgba(74, 222, 128, 0.2) !important;
}

:deep(.el-textarea__inner)::placeholder {
  color: var(--text-secondary) !important;
  opacity: 0.6;
}

/* 按钮样式 */
:deep(.el-button--primary) {
  background: linear-gradient(135deg, #4ade80, #22c55e) !important;
  border: none !important;
  color: #ffffff !important;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #22c55e, #16a34a) !important;
  box-shadow: 0 4px 12px rgba(74, 222, 128, 0.4) !important;
}

:deep(.el-button--info) {
  background: rgba(40, 55, 75, 0.6) !important;
  border: 1px solid rgba(100, 150, 200, 0.2) !important;
  color: var(--text-primary) !important;
}

:deep(.el-button--info:hover) {
  background: rgba(50, 65, 85, 0.8) !important;
  border-color: #4ade80 !important;
}

:deep(.el-button--danger) {
  background: rgba(239, 68, 68, 0.2) !important;
  border: 1px solid rgba(239, 68, 68, 0.3) !important;
  color: #ef4444 !important;
}

:deep(.el-button--danger:hover) {
  background: rgba(239, 68, 68, 0.3) !important;
}

/* 滚动条样式 */
:deep(.el-scrollbar__bar) {
  opacity: 0.7;
}

:deep(.el-scrollbar__thumb) {
  background: rgba(100, 150, 200, 0.3) !important;
}

:deep(.el-scrollbar__thumb:hover) {
  background: rgba(100, 150, 200, 0.5) !important;
}

/* 空状态 */
:deep(.el-empty__description) {
  color: var(--text-secondary) !important;
}

@media (max-width: 768px) {
  .multimodal-chat-container {
    padding: 10px;
  }

  .messages-container {
    height: 400px;
  }

  .message-content {
    max-width: 85%;
  }
}
</style>
