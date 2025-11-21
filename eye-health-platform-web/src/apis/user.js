import http from './http'

const userApi = {
  // 用户登录
  login(data) {
    return http.post('/user/login', data)
  },

  // 用户注册
  register(data) {
    return http.post('/user/register', data)
  },

  // 钱包登录
  walletLogin(data) {
    return http.post('/user/wallet-login', data)
  },

  // 获取用户信息
  getUserInfo() {
    return http.get('/user/info')
  },

  // 更新用户信息
  updateUserInfo(data) {
    return http.put('/user/info', data)
  },

  // 获取用户统计数据
  getUserStats() {
    return http.get('/user/stats')
  },

  // 修改密码
  changePassword(data) {
    return http.put('/user/password', data)
  },
}

export default userApi










