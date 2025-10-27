/**
 * 区块链工具函数
 * 用于与智能合约交互
 */

// 合约地址配置（Polygon Amoy测试网）
const CONTRACT_ADDRESSES = {
  EyeHealthData: '0x8175B8900bf906DC8499dc7c5c504C3ef4c2c9C4',
  ProductTraceability: '0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4',
  AutoRefund: '0x6cC4cA7C4902A8e5afeF4da6Fc4eA3De598A70c0'
}

// 网络配置
const NETWORK_CONFIG = {
  chainId: '0x13882', // 80002 的十六进制
  chainName: 'Polygon Amoy Testnet',
  nativeCurrency: {
    name: 'MATIC',
    symbol: 'MATIC',
    decimals: 18
  },
  rpcUrls: ['https://rpc-amoy.polygon.technology/'],
  blockExplorerUrls: ['https://amoy.polygonscan.com/']
}

// 检查是否支持Web3
export const isWeb3Supported = () => {
  return typeof window !== 'undefined' && typeof window.ethereum !== 'undefined'
}

// 连接钱包 - 强制每次都重新授权
export const connectWallet = async (forceReconnect = false) => {
  if (!isWeb3Supported()) {
    throw new Error('请安装MetaMask钱包')
  }
  
  try {
    // 1. 如果需要强制重连，先撤销权限
    if (forceReconnect) {
      try {
        await window.ethereum.request({
          method: 'wallet_revokePermissions',
          params: [{ eth_accounts: {} }]
        })
        console.log('已清除之前的授权')
      } catch (revokeError) {
        console.log('清除授权失败（可能之前未授权）:', revokeError)
      }
    }
    
    // 2. 切换到正确的网络
    await switchNetwork()
    
    // 3. 请求用户授权连接钱包
    const accounts = await window.ethereum.request({ 
      method: 'eth_requestAccounts' 
    })
    
    if (!accounts || accounts.length === 0) {
      throw new Error('用户拒绝连接钱包')
    }
    
    // 4. 返回钱包地址（每次都重新获取，不缓存）
    const address = accounts[0]
    
    // 5. 监听账户切换事件
    window.ethereum.on('accountsChanged', (accounts) => {
      console.log('账户已切换:', accounts)
    })
    
    return address
  } catch (error) {
    console.error('连接钱包失败:', error)
    
    // 提供更友好的错误提示
    if (error.code === 4001) {
      throw new Error('用户拒绝连接钱包')
    } else if (error.code === -32002) {
      throw new Error('连接请求已提交，请检查MetaMask')
    } else {
      throw error
    }
  }
}

// 切换网络
export const switchNetwork = async () => {
  if (!isWeb3Supported()) {
    return
  }
  
  try {
    await window.ethereum.request({
      method: 'wallet_switchEthereumChain',
      params: [{ chainId: NETWORK_CONFIG.chainId }],
    })
  } catch (switchError) {
    // 如果网络不存在，添加网络
    if (switchError.code === 4902) {
      try {
        await window.ethereum.request({
          method: 'wallet_addEthereumChain',
          params: [NETWORK_CONFIG],
        })
      } catch (addError) {
        console.error('添加网络失败:', addError)
        throw new Error('请手动添加Polygon Amoy测试网')
      }
    } else {
      throw switchError
    }
  }
}

// 断开钱包连接 - 撤销权限
export const disconnectWallet = async () => {
  try {
    // 移除事件监听器
    if (window.ethereum) {
      window.ethereum.removeAllListeners('accountsChanged')
    }
    
    // 撤销MetaMask授权权限
    try {
      if (isWeb3Supported()) {
        await window.ethereum.request({
          method: 'wallet_revokePermissions',
          params: [{ eth_accounts: {} }]
        })
        console.log('已撤销MetaMask授权权限')
      }
    } catch (revokeError) {
      console.log('撤销权限失败（可能未授权或不受支持）:', revokeError)
      // 即使撤销失败也继续，因为某些版本可能不支持
    }
    
    console.log('钱包已断开')
  } catch (error) {
    console.error('断开钱包失败:', error)
  }
}

// 检查是否已连接MetaMask（不读取地址）
export const isWalletConnected = async () => {
  if (!isWeb3Supported()) {
    return false
  }
  
  try {
    // 只检查是否有账户，不返回地址
    const accounts = await window.ethereum.request({ 
      method: 'eth_accounts' 
    })
    return accounts && accounts.length > 0
  } catch (error) {
    return false
  }
}

// 格式化地址
export const formatAddress = (address) => {
  // 安全检查：确保address是有效的字符串
  if (!address || typeof address !== 'string') {
    return ''
  }
  
  // 确保地址至少有10个字符
  if (address.length < 10) {
    return address
  }
  
  return `${address.slice(0, 6)}...${address.slice(-4)}`
}

// 格式化时间戳
export const formatTimestamp = (timestamp) => {
  const date = new Date(Number(timestamp) * 1000)
  return date.toLocaleString('zh-CN')
}

// 获取区块浏览器链接
export const getExplorerUrl = (address) => {
  return `https://amoy.polygonscan.com/address/${address}`
}

export const getTransactionUrl = (txHash) => {
  return `https://amoy.polygonscan.com/tx/${txHash}`
}

// 获取Provider
const getProvider = () => {
  if (!isWeb3Supported()) {
    throw new Error('请安装MetaMask钱包')
  }
  
  const { ethers } = require('ethers')
  return new ethers.BrowserProvider(window.ethereum)
}

// 获取Signer
export const getSigner = async () => {
  const provider = getProvider()
  return await provider.getSigner()
}

// 获取合约实例
export const getContract = async (contractName, needSigner = false) => {
  const { ethers } = require('ethers')
  
  // 根据环境加载ABI
  let contractABI
  
  // 这里应该动态加载ABI，为了简化先返回null
  // 实际使用时需要从 eye-health-blockchain/blockchain/artifacts 加载ABI
  console.warn(`需要加载 ${contractName} 合约的ABI`)
  
  const address = CONTRACT_ADDRESSES[contractName]
  if (!address) {
    throw new Error(`未找到合约 ${contractName} 的地址`)
  }
  
  let contract
  
  if (needSigner) {
    const signer = await getSigner()
    contract = new ethers.Contract(address, contractABI, signer)
  } else {
    const provider = getProvider()
    contract = new ethers.Contract(address, contractABI, provider)
  }
  
  return contract
}

// 发送交易
export const sendTransaction = async (contract, methodName, ...args) => {
  try {
    const tx = await contract[methodName](...args)
    return tx
  } catch (error) {
    console.error('发送交易失败:', error)
    throw error
  }
}

// 等待交易确认
export const waitForTransaction = async (tx) => {
  try {
    const receipt = await tx.wait()
    return receipt
  } catch (error) {
    console.error('等待交易确认失败:', error)
    throw error
  }
}

// 存储眼健康数据到区块链
export const storeHealthDataOnChain = async (eyeExamData, dailyHabits, medicationRecord) => {
  try {
    const contract = await getContract('EyeHealthData', true)
    
    const tx = await sendTransaction(
      contract,
      'storeHealthData',
      eyeExamData,
      dailyHabits,
      medicationRecord
    )
    
    const receipt = await waitForTransaction(tx)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('存储眼健康数据失败:', error)
    throw error
  }
}

// 获取用户的健康记录
export const getHealthRecordsFromChain = async (userAddress) => {
  try {
    const contract = await getContract('EyeHealthData', false)
    
    const records = await contract.getUserHealthRecords(userAddress)
    
    return records.map((record, index) => ({
      index,
      eyeExamData: record.eyeExamData,
      dailyHabits: record.dailyHabits,
      medicationRecord: record.medicationRecord,
      timestamp: record.timestamp,
      owner: record.owner
    }))
  } catch (error) {
    console.error('获取健康记录失败:', error)
    throw error
  }
}

// 授权数据访问
export const grantHealthDataAccess = async (granteeAddress, durationSeconds) => {
  try {
    const contract = await getContract('EyeHealthData', true)
    
    const tx = await sendTransaction(
      contract,
      'grantAccess',
      granteeAddress,
      durationSeconds
    )
    
    const receipt = await waitForTransaction(tx)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('授权失败:', error)
    throw error
  }
}

// 撤销数据访问
export const revokeHealthDataAccess = async (granteeAddress) => {
  try {
    const contract = await getContract('EyeHealthData', true)
    
    const tx = await sendTransaction(
      contract,
      'revokeAccess',
      granteeAddress
    )
    
    const receipt = await waitForTransaction(tx)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('撤销授权失败:', error)
    throw error
  }
}

// 检查访问权限
export const checkAccessPermission = async (ownerAddress, requesterAddress) => {
  try {
    const contract = await getContract('EyeHealthData', false)
    
    const hasAccess = await contract.hasAccess(ownerAddress, requesterAddress)
    
    return hasAccess
  } catch (error) {
    console.error('检查权限失败:', error)
    throw error
  }
}

// 发起退款请求
export const requestRefund = async (orderId, productId, amount, reason) => {
  try {
    const { ethers } = require('ethers')
    const contract = await getContract('AutoRefund', true)
    
    const tx = await sendTransaction(
      contract,
      'requestRefund',
      orderId,
      productId,
      ethers.parseEther(String(amount)),
      reason
    )
    
    const receipt = await waitForTransaction(tx)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('发起退款失败:', error)
    throw error
  }
}

// 查询退款状态
export const getRefundStatus = async (orderId) => {
  try {
    const contract = await getContract('AutoRefund', false)
    
    const status = await contract.getRefundStatus(orderId)
    
    const statusMap = {
      0: '无状态',
      1: '已请求',
      2: '已批准',
      3: '已拒绝',
      4: '已完成'
    }
    
    return {
      status: Number(status),
      statusText: statusMap[Number(status)] || '未知'
    }
  } catch (error) {
    console.error('查询退款状态失败:', error)
    throw error
  }
}

// 导出常量
export { CONTRACT_ADDRESSES, NETWORK_CONFIG }

