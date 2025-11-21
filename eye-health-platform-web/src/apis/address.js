import http from './http'

const addressApi = {
  // 获取地址列表
  getAddressList() {
    return http.get('/address/list')
  },

  // 获取默认地址
  getDefaultAddress() {
    return http.get('/address/default')
  },

  // 获取地址详情
  getAddressById(id) {
    return http.get(`/address/${id}`)
  },

  // 添加地址
  addAddress(data) {
    return http.post('/address/add', data)
  },

  // 更新地址
  updateAddress(data) {
    return http.put('/address/update', data)
  },

  // 删除地址
  deleteAddress(id) {
    return http.delete(`/address/delete/${id}`)
  },

  // 设置默认地址
  setDefaultAddress(id) {
    return http.put(`/address/set-default/${id}`)
  },
}

export default addressApi














