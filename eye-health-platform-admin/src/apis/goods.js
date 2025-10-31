import http from './httpReal'

export function listGoods(params) {
  // 对应后端：GET /api/admin/goods?page=&size=&keyword=&category=
  return http.get('/api/admin/goods', { params })
}

export function getGoodsDetail(id) {
  return http.get(`/api/admin/goods/${id}`)
}

export function createGoods(data) {
  return http.post('/api/admin/goods', data)
}

export function updateGoods(id, data) {
  return http.put(`/api/admin/goods/${id}`, data)
}

export function deleteGoods(id) {
  return http.delete(`/api/admin/goods/${id}`)
}

