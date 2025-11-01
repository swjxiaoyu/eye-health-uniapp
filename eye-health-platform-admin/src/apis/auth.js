import http from './httpReal'

export function loginAdmin(data) {
  return http.post('/api/admin/auth/login', data)
}

export function registerAdmin(data) {
  return http.post('/api/admin/auth/register', data)
}

export function getAdminInfo() {
  return http.get('/api/admin/auth/info')
}

export function updateAdminInfo(data) {
  return http.put('/api/admin/auth/info', data)
}

export function logoutAdmin() {
  return http.post('/api/admin/auth/logout')
}

// 钱包登录
export function walletLoginAdmin(data) {
  return http.post('/api/admin/auth/wallet-login', data)
}

