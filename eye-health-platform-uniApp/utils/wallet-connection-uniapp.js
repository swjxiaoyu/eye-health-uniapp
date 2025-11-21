/**
 * 钱包连接工具（适配 uniApp）
 * 暂时完全禁用，避免在 App 环境中导入区块链相关包导致 "unable to locate global object" 错误
 * 这些包（ethers, viem, @wagmi/core 等）在导入时会访问全局对象（如 window），
 * 在 uniApp 的 App 环境中会导致错误
 */

// 暂时禁用所有功能，返回空实现
export const walletConnection = {
  mode: null,
  currentAddress: null,
  connect: async () => { 
    throw new Error('区块链功能暂时禁用') 
  },
  disconnect: () => {},
  signMessage: async () => { 
    throw new Error('区块链功能暂时禁用') 
  },
  isWalletConnectConnected: () => false
}

export const getWalletConnectAccount = async () => {
  return null
}

export const isWalletConnectConnected = () => {
  return false
}

// 原始代码已暂时注释，避免导入区块链相关包
// 如果需要恢复，请取消注释并确保只在 H5 环境中使用
