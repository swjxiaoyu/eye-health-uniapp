import http from './httpReal'

export function listOrders(params) {
  // 对应后端：GET /api/admin/orders?page=&size=&status=
  return http.get('/api/admin/orders', { params })
}

export function shipOrder(id) {
  // 对应后端：POST /api/admin/orders/{id}/ship
  return http.post(`/api/admin/orders/${id}/ship`)
}

