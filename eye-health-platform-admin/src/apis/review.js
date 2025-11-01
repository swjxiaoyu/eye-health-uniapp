import httpReal from './httpReal'

export function listGoodsReviews(params) {
  return httpReal.get('/api/admin/goods/reviews', { params })
}

export function getGoodsReviewDetail(id) {
  return httpReal.get(`/api/admin/goods/reviews/${id}`)
}

export function deleteGoodsReview(id) {
  return httpReal.delete(`/api/admin/goods/reviews/${id}`)
}

