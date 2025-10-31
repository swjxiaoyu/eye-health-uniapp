import http from './httpReal'

export function listHealthArchives(params) {
  // 对应后端：GET /api/admin/health/archives?type=
  return http.get('/api/admin/health/archives', { params })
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

