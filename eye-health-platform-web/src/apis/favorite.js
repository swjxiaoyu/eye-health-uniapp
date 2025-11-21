import http from './http'

const favoriteApi = {
  // 获取用户收藏列表
  getFavorites() {
    return http.get('/goods/favorites')
  },

  // 添加到收藏
  addToFavorites(goodsId) {
    return http.post(`/goods/favorites/${goodsId}`)
  },

  // 从收藏中移除
  removeFromFavorites(goodsId) {
    return http.delete(`/goods/favorites/${goodsId}`)
  },

  // 检查是否已收藏
  isFavorite(goodsId) {
    return http.get(`/goods/favorites/${goodsId}/status`)
  },
}

export default favoriteApi














