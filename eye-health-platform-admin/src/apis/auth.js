import http from './http'

export function loginAdmin(data) {
  // 假设后端提供 /admin/auth/login → { token }
  return http.post('/admin/auth/login', data)
}

