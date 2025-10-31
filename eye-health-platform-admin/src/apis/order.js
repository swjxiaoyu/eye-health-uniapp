import http from './httpReal'

export function listOrders(params) {
  // 对应后端：GET /api/admin/orders?page=&size=&status=
  return http.get('/api/admin/orders', { params })
}

