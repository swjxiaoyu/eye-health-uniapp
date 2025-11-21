import http from './http'

const feedbackApi = {
  // 提交反馈
  submitFeedback(data) {
    return http.post('/feedback/submit', data)
  },

  // 获取用户反馈列表
  getFeedbackList() {
    return http.get('/feedback/list')
  },

  // 获取反馈详情
  getFeedbackDetail(id) {
    return http.get(`/feedback/${id}`)
  },
}

export default feedbackApi











