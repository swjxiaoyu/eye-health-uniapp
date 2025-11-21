import http from './http'

const couponApi = {
  // 获取可领取的优惠券列表
  getAvailableCoupons() {
    return http.get('/coupon/list')
  },

  // 获取用户优惠券列表
  getUserCoupons(status) {
    return http.get('/coupon/my', {
      params: status ? { status } : {}
    })
  },

  // 获取用户可用的优惠券（用于订单）
  getAvailableUserCoupons(amount) {
    return http.get('/coupon/available', {
      params: { amount }
    })
  },

  // 领取优惠券
  receiveCoupon(id) {
    return http.post(`/coupon/receive/${id}`)
  },
}

export default couponApi














