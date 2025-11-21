import http from './http'

const cartApi = {
  // 添加到购物车
  addToCart(data) {
    // 后端接口使用 RequestParam，需要转换为查询参数或表单数据
    if (data.goodsId && data.quantity !== undefined) {
      return http.post('/cart/add', null, {
        params: {
          goodsId: data.goodsId,
          quantity: data.quantity
        }
      })
    }
    return http.post('/cart/add', data)
  },

  // 获取购物车列表
  getCartList() {
    return http.get('/cart/list')
  },

  // 更新购物车商品数量
  updateCartItem(goodsId, quantity) {
    // 后端使用 RequestParam
    return http.put('/cart/update', null, {
      params: {
        goodsId,
        quantity
      }
    })
  },

  // 删除购物车商品
  deleteCartItem(goodsId) {
    // 后端使用路径参数
    return http.delete(`/cart/remove/${goodsId}`)
  },

  // 清空购物车
  clearCart() {
    return http.delete('/cart/clear')
  },
}

export default cartApi







