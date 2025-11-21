import http from './http'
import { useAuthStore } from '@/stores/auth'

const aiApi = {
  // AI聊天流式接口（使用EventSource）
  chatStream(userId, message, sessionId = null) {
    const params = new URLSearchParams()
    params.append('userId', userId)
    params.append('message', message)
    if (sessionId) {
      params.append('sessionId', sessionId)
    }
    // EventSource需要完整URL，且不能使用相对路径
    // EventSource不支持自定义headers，需要在URL中传递token或在服务端通过Cookie获取
    const baseURL = http.defaults.baseURL || 'http://localhost:8080/api'
    // 构建完整的URL：baseURL已经是 http://localhost:8080/api，直接拼接路径
    const fullUrl = `${baseURL}/ai/chat-stream?${params.toString()}`
    console.log('EventSource URL:', fullUrl)
    const eventSource = new EventSource(fullUrl)
    return eventSource
  },

  // 获取AI推荐产品
  getRecommendProducts(userId) {
    return http.get('/ai/recommend-products', {
      params: { userId }
    })
  },

  // 智能推荐（基于症状）- 后端使用RequestParam
  smartRecommend(userId, symptoms = null, fatigueLevel = null) {
    const params = new URLSearchParams()
    params.append('userId', userId)
    if (symptoms) params.append('symptoms', symptoms)
    if (fatigueLevel !== null) params.append('fatigueLevel', fatigueLevel)
    return http.post('/ai/smart-recommend', null, {
      params: Object.fromEntries(params)
    })
  },

  // 眼健康分析 - 后端使用RequestParam
  eyeHealthAnalysis(userId, analysisType = 'general') {
    return http.post('/ai/eye-health-analysis', null, {
      params: {
        userId,
        analysisType
      }
    })
  },

  // 获取推荐历史
  getRecommendationHistory(userId, type = null) {
    const params = { userId }
    if (type) params.type = type
    return http.get('/ai/recommendation-history', { params })
  },

  // 标记已查看 - 后端使用RequestParam
  markViewed(recommendationId) {
    return http.post('/ai/mark-viewed', null, {
      params: { recommendationId }
    })
  },

  // 标记已采用 - 后端使用RequestParam
  markAdopted(recommendationId) {
    return http.post('/ai/mark-adopted', null, {
      params: { recommendationId }
    })
  },

  // 眼健康建议 - 后端使用RequestParam
  getEyeHealthAdvice(userId, symptoms = null) {
    const params = { userId }
    if (symptoms) params.symptoms = symptoms
    return http.post('/ai/eye-health-advice', null, { params })
  },

  // 多模态聊天 - 后端使用RequestParam
  multimodalChat(userId, message, imageBase64 = null, audioBase64 = null) {
    const params = { userId, message }
    if (imageBase64) params.imageBase64 = imageBase64
    if (audioBase64) params.audioBase64 = audioBase64
    return http.post('/ai/multimodal-chat', null, { params })
  },

  // 获取聊天历史 - 后端使用RequestParam
  getChatHistory(userId, sessionId = null, limit = 50) {
    const params = { userId, limit }
    if (sessionId) params.sessionId = sessionId
    return http.get('/ai/chat-history', { params })
  },

  // 删除聊天历史 - 后端使用RequestParam
  deleteChatHistory(userId) {
    return http.delete('/ai/chat-history', {
      params: { userId }
    })
  },

  // 记录眼健康数据 - 后端使用RequestParam
  recordEyeHealth(userId, recordType, options = {}) {
    const params = {
      userId,
      recordType,
      ...options
    }
    return http.post('/ai/record-eye-health', null, { params })
  },

  // 获取用户聊天会话列表
  getChatSessions(userId, limit = 50) {
    return http.get('/ai/chat-sessions', {
      params: { userId, limit }
    })
  },

  // 删除聊天会话
  deleteChatSession(sessionId) {
    return http.delete(`/ai/chat-sessions/${sessionId}`)
  },

  // 获取会话统计信息
  getSessionStatistics(userId) {
    return http.get('/ai/chat-sessions/statistics', {
      params: { userId }
    })
  },

  // 搜索会话
  searchChatSessions(userId, title) {
    return http.get('/ai/chat-sessions/search', {
      params: { userId, title }
    })
  },

  // 获取活跃会话
  getActiveChatSessions(userId, days = 7) {
    return http.get('/ai/chat-sessions/active', {
      params: { userId, days }
    })
  },
}

export default aiApi


