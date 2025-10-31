// 用户管理接入真实后端
import http from './httpReal'

// GET /api/admin/users?page=&size=&keyword=
export function listUsers(params) {
  return http.get('/api/admin/users', { params })
}

// GET /api/admin/users/{id}
export function getUserDetail(id) {
  return http.get(`/api/admin/users/${id}`)
}

// POST /api/admin/users/{id}/disable
export function disableUser(id) {
  return http.post(`/api/admin/users/${id}/disable`)
}

// POST /api/admin/users/{id}/enable
export function enableUser(id) {
  return http.post(`/api/admin/users/${id}/enable`)
}

