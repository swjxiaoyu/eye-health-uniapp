import http from './httpReal'

export function listHealthArchives(params) {
  // 对应后端：GET /api/admin/health/archives?type=&keyword=
  return http.get('/api/admin/health/archives', { params })
}

export function getHealthArchiveDetail(id) {
  return http.get(`/api/admin/health/archives/${id}`)
}

export function deleteHealthArchive(id) {
  return http.delete(`/api/admin/health/archives/${id}`)
}

// 数据概况
export function dashboardOverview() {
  return http.get('/api/admin/dashboard/overview')
}

export function dashboardOrderStats(params) {
  return http.get('/api/admin/dashboard/order-stats', { params })
}

export function dashboardStatusDistribution() {
  return http.get('/api/admin/dashboard/status-distribution')
}

export function dashboardUserGrowth() {
  return http.get('/api/admin/dashboard/user-growth')
}

export function dashboardCategorySales() {
  return http.get('/api/admin/dashboard/category-sales')
}

