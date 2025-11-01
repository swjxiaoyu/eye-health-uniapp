import httpReal from './httpReal'

export function listGoodsCategories(params) {
  return httpReal.get('/api/admin/goods/categories', { params })
}

export function getGoodsCategoryDetail(id) {
  return httpReal.get(`/api/admin/goods/categories/${id}`)
}

export function createGoodsCategory(data) {
  return httpReal.post('/api/admin/goods/categories', data)
}

export function updateGoodsCategory(id, data) {
  return httpReal.put(`/api/admin/goods/categories/${id}`, data)
}

export function deleteGoodsCategory(id) {
  return httpReal.delete(`/api/admin/goods/categories/${id}`)
}

