import http from './httpReal'

export function listGoods(params) {
  // 对应后端：GET /api/admin/goods?page=&size=&keyword=&category=
  return http.get('/api/admin/goods', { params })
}

export function getGoodsDetail(id) {
  return http.get(`/api/admin/goods/${id}`)
}

export function createGoods(data) {
  return http.post('/api/admin/goods', data)
}

export function updateGoods(id, data) {
  return http.put(`/api/admin/goods/${id}`, data)
}

export function deleteGoods(id) {
  return http.delete(`/api/admin/goods/${id}`)
}

// 区块链相关接口
export function registerProductToBlockchain(data) {
  return http.post('/api/admin/goods/blockchain/register', data)
}

export function addSupplyChainStep(data) {
  return http.post('/api/admin/goods/blockchain/supply-chain', data)
}

export function getProductTraceInfo(productId) {
  return http.get(`/api/admin/goods/blockchain/trace/${productId}`)
}

export function createGoodsWithBlockchain(data, walletAddress) {
  return http.post(`/api/admin/goods/create-with-blockchain?walletAddress=${walletAddress || ''}`, data)
}

// 供应链环节相关接口
export function addSupplyChainStepData(data) {
  return http.post('/api/admin/goods/blockchain/supply-chain', data)
}

export function updateSupplyChainStepBlockchain(stepId, blockchainData) {
  return http.put(`/api/admin/goods/blockchain/supply-chain/${stepId}`, blockchainData)
}

export function getSupplyChainSteps(productId) {
  return http.get(`/api/admin/goods/blockchain/supply-chain/${productId}`)
}

export function getSupplyChainStepsByGoodsId(goodsId) {
  return http.get(`/api/admin/goods/blockchain/supply-chain/goods/${goodsId}`)
}

// 获取所有已注册到区块链的商品列表（用于下拉选择）
export function getBlockchainGoodsList() {
  return http.get('/api/admin/goods/blockchain/list')
}

