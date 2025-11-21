/**
 * 嵌入式钱包 Store（暂时禁用）
 * 避免导入 ethers 导致 "unable to locate global object" 错误
 */

// 暂时禁用，返回空实现
export const walletStore = {
  wallet: null,
  isLocked: true,
  createWallet: async () => { throw new Error('区块链功能暂时禁用') },
  unlockWallet: async () => { throw new Error('区块链功能暂时禁用') },
  lockWallet: () => {},
  getAddress: () => null,
  signMessage: async () => { throw new Error('区块链功能暂时禁用') }
}

// 原始代码已暂时注释，避免导入 ethers
// import { Wallet } from 'ethers'  // 这行会导致在 App 环境中访问全局对象出错
