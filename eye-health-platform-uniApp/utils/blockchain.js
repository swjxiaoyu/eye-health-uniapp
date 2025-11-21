/**
 * 区块链工具函数（暂时禁用）
 * 为了避免打包时的代码分割问题，暂时禁用区块链功能
 * 后续可以重新启用
 */

// 检查是否支持 Web3
export const isWeb3Supported = () => {
  return false // 暂时禁用
}

// 连接钱包
export const connectWallet = async () => {
  throw new Error('区块链功能暂时禁用')
}

// 断开钱包连接
export const disconnectWallet = () => {
  // 空实现
}

// 格式化地址
export const formatAddress = (address) => {
  if (!address) return ''
  return address.length > 10 ? `${address.slice(0, 6)}...${address.slice(-4)}` : address
}

// 格式化时间戳
export const formatTimestamp = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

// 获取合约实例
export const getContract = async (contractName, needSigner = false) => {
  throw new Error('区块链功能暂时禁用')
}

// 获取签名者
export const getSigner = async () => {
  throw new Error('区块链功能暂时禁用')
}

// 发送交易
export const sendTransaction = async (tx) => {
  throw new Error('区块链功能暂时禁用')
}

// 等待交易确认
export const waitForTransaction = async (txHash) => {
  throw new Error('区块链功能暂时禁用')
}

// 检查网络
export const checkNetwork = async () => {
  return false // 暂时禁用
}

// 存储健康记录到区块链
export const storeHealthRecord = async (recordData) => {
  throw new Error('区块链功能暂时禁用')
}

// 从区块链获取健康记录
export const getHealthRecord = async (recordId) => {
  throw new Error('区块链功能暂时禁用')
}

// 验证产品
export const verifyProduct = async (productId) => {
  throw new Error('区块链功能暂时禁用')
}

// 请求退款
export const requestRefund = async (orderId, reason) => {
  throw new Error('区块链功能暂时禁用')
}
