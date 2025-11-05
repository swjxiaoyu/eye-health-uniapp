import http from './httpReal'

/**
 * 获取轮播图列表（后台管理）
 */
export function listBanners(params) {
  return http.get('/api/banner/admin/list', { params })
}

/**
 * 获取轮播图详情
 */
export function getBannerDetail(id) {
  return http.get(`/api/banner/${id}`)
}

/**
 * 创建轮播图
 */
export function createBanner(data) {
  return http.post('/api/banner/admin/create', data)
}

/**
 * 更新轮播图
 */
export function updateBanner(id, data) {
  return http.put(`/api/banner/admin/update/${id}`, data)
}

/**
 * 删除轮播图
 */
export function deleteBanner(id) {
  return http.delete(`/api/banner/admin/delete/${id}`)
}

