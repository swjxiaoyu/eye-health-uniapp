import http from './http'

const healthApi = {
  // 获取用户健康档案列表（使用区块链记录接口）
  getHealthRecords() {
    return http.get('/health/blockchain/records')
  },

  // 添加区块链健康记录
  addHealthRecord(data) {
    return http.post('/health/blockchain/record', data)
  },

  // 获取视力检测记录列表
  getVisionTestRecords() {
    return http.get('/health/vision-test/list')
  },

  // 根据健康档案ID获取视力检测记录
  getVisionTestRecordsByProfile(profileId) {
    return http.get(`/health/vision-test/profile/${profileId}`)
  },

  // 获取健康档案详情（通过记录ID）
  getHealthRecordDetail(recordId) {
    return http.get(`/health/blockchain/record/${recordId}`)
  },

  // 添加健康档案记录
  addHealthRecord(data) {
    return http.post('/health/blockchain/record', data)
  },

  // 更新健康档案记录（注意：后端暂不支持更新，只能删除后重新添加）
  updateHealthRecord(recordId, data) {
    // TODO: 后端暂不支持更新接口，这里保留接口定义，实际调用会失败
    // 建议前端提示用户：需要删除旧记录后重新添加
    return http.put(`/health/blockchain/record/${recordId}`, data)
  },

  // 删除健康档案记录
  deleteHealthRecord(recordId) {
    return http.delete(`/health/blockchain/record/${recordId}`)
  },

  // 添加视力检测记录
  addVisionTestRecord(data) {
    return http.post('/health/vision-test', data)
  },

  // 更新视力检测记录
  updateVisionTestRecord(id, data) {
    return http.put(`/health/vision-test/${id}`, data)
  },

  // 删除视力检测记录
  deleteVisionTestRecord(id) {
    return http.delete(`/health/vision-test/${id}`)
  },

  // 获取视力检测记录数量
  getVisionTestRecordCount() {
    return http.get('/health/vision-test/count')
  },

  // 获取数据授权列表
  getDataAuthorizations() {
    return http.get('/health/blockchain/authorizations')
  },

  // 创建数据授权
  createDataAuthorization(data) {
    return http.post('/health/blockchain/authorization', data)
  },

  // 撤销数据授权
  revokeDataAuthorization(authorizedAddress, transactionHash) {
    return http.post('/health/blockchain/authorization/revoke', {
      authorizedAddress,
      transactionHash
    })
  },

  // 根据交易哈希查询健康记录
  getHealthRecordByTransactionHash(transactionHash) {
    return http.get(`/health/blockchain/record/transaction/${transactionHash}`)
  },

  // 根据被授权地址查询授权记录
  getAuthorizationsByAddress(authorizedAddress) {
    return http.get(`/health/blockchain/authorizations/by-address/${authorizedAddress}`)
  },

  // 获取健康统计数据（用于首页）
  getHealthStats() {
    return http.get('/health/blockchain/records')
  },
}

export default healthApi







