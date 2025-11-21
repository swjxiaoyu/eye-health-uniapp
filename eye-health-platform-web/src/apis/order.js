import http from './http'

const orderApi = {
  // 创建订单
  createOrder(data) {
    return http.post('/order/create', data)
  },

  // 获取订单列表
  getOrderList(params) {
    return http.get('/order/list', { params })
  },

  // 获取订单详情
  getOrderDetail(orderId) {
    return http.get(`/order/${orderId}`)
  },

  // 取消订单
  cancelOrder(orderId, reason) {
    return http.put(`/order/${orderId}/cancel`, null, {
      params: { reason }
    })
  },

  // 确认收货
  confirmOrder(orderId) {
    return http.put(`/order/${orderId}/confirm`)
  },

  // 更新订单支付状态
  updatePaymentStatus(orderId, paymentData) {
    return http.put(`/order/${orderId}/payment-status`, paymentData)
  },

  // 获取物流跟踪信息
  getLogisticsTracking(orderId) {
    return http.get(`/order/${orderId}/logistics`)
  },
}

export default orderApi




