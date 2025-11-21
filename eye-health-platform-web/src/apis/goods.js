import http from './http'

const goodsApi = {
  // 获取商品列表
  getGoodsList(params) {
    return http.get('/goods/list', { params })
  },

  // 获取商品详情
  getGoodsDetail(id) {
    return http.get(`/goods/${id}`)
  },

  // 获取推荐商品
  getRecommendGoods(limit = 6) {
    return http.get('/goods/recommend', {
      params: { limit }
    })
  },

  // 搜索商品
  searchGoods(keyword, params) {
    return http.get('/goods/search', {
      params: { keyword, ...params }
    })
  },

  // 根据分类获取商品
  getGoodsByCategory(categoryId, params) {
    return http.get(`/goods/category/${categoryId}`, { params })
  },

  // 获取商品分类
  getCategories() {
    return http.get('/goods/categories/list')
  },

  // 获取一级分类
  getParentCategories() {
    return http.get('/goods/categories/parent')
  },

  // 根据父分类获取子分类
  getChildrenCategories(parentId) {
    return http.get(`/goods/categories/children/${parentId}`)
  },

  // 收藏商品
  addToFavorites(goodsId) {
    return http.post(`/goods/favorites/${goodsId}`)
  },

  // 取消收藏商品
  removeFromFavorites(goodsId) {
    return http.delete(`/goods/favorites/${goodsId}`)
  },

  // 获取用户收藏商品列表
  getUserFavorites() {
    return http.get('/goods/favorites')
  },

  // 检查商品是否已收藏
  checkFavoriteStatus(goodsId) {
    return http.get(`/goods/favorites/${goodsId}/status`)
  },

  // 提交商品评价
  submitReview(data) {
    return http.post('/goods/review/submit', data)
  },

  // 获取订单的评价列表
  getReviewsByOrder(orderId) {
    return http.get(`/goods/review/order/${orderId}`)
  },

  // 获取商品的评价列表
  getReviewsByGoods(goodsId, params) {
    return http.get(`/goods/review/goods/${goodsId}`, { params })
  },

  // 获取用户的评价列表
  getMyReviews() {
    return http.get('/goods/review/my')
  },

  // 获取评价详情
  getReviewDetail(reviewId) {
    return http.get(`/goods/review/${reviewId}`)
  },

  // 删除评价
  deleteReview(reviewId) {
    return http.delete(`/goods/review/${reviewId}`)
  },
}

export default goodsApi







