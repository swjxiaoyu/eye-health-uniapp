import http from './httpReal'

export function listCoupons(params) {
  // 对应后端：GET /api/admin/coupons?page=&size=&type=&status=
  return http.get('/api/admin/coupons', { params })
}

export function getCouponDetail(id) {
  return http.get(`/api/admin/coupons/${id}`)
}

export function createCoupon(data) {
  return http.post('/api/admin/coupons', data)
}

export function updateCoupon(id, data) {
  return http.put(`/api/admin/coupons/${id}`, data)
}

export function deleteCoupon(id) {
  return http.delete(`/api/admin/coupons/${id}`)
}

