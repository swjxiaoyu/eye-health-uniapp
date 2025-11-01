import httpReal from './httpReal'

// 会话管理
export function listChatSessions(params) {
  return httpReal.get('/api/admin/ai/chat/sessions', { params })
}

export function getChatSessionDetail(id) {
  return httpReal.get(`/api/admin/ai/chat/sessions/${id}`)
}

export function deleteChatSession(id) {
  return httpReal.delete(`/api/admin/ai/chat/sessions/${id}`)
}

// 聊天记录管理
export function listChatHistories(params) {
  return httpReal.get('/api/admin/ai/chat/histories', { params })
}

export function getChatHistoryDetail(id) {
  return httpReal.get(`/api/admin/ai/chat/histories/${id}`)
}

export function getHistoriesBySession(sessionId, params) {
  return httpReal.get(`/api/admin/ai/chat/sessions/${sessionId}/histories`, { params })
}

