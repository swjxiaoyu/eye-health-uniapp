/**
 * 区块链工具函数
 * 用于与智能合约交互
 */

// 动态导入合约 ABI
let EyeHealthDataABI = null
let ProductTraceabilityABI = null
let AutoRefundABI = null

// 合约地址配置（Polygon Amoy测试网）
const CONTRACT_ADDRESSES = {
  EyeHealthData: '0x8175B8900bf906DC8499dc7c5c504C3ef4c2c9C4',
  ProductTraceability: '0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4',
  AutoRefund: '0x6cC4cA7C4902A8e5afeF4da6Fc4eA3De598A70c0'
}

// 获取合约 ABI（延迟加载）
const getContractABI = async (contractName) => {
  try {
    if (contractName === 'EyeHealthData' && !EyeHealthDataABI) {
      const module = await import('./contracts/EyeHealthData.json')
      EyeHealthDataABI = module.default?.abi || module.default
      return EyeHealthDataABI
    }
    
    if (contractName === 'ProductTraceability' && !ProductTraceabilityABI) {
      const module = await import('./contracts/ProductTraceability.json')
      ProductTraceabilityABI = module.default?.abi || module.default
      return ProductTraceabilityABI
    }
    
    if (contractName === 'AutoRefund' && !AutoRefundABI) {
      const module = await import('./contracts/AutoRefund.json')
      AutoRefundABI = module.default?.abi || module.default
      return AutoRefundABI
    }
    
    // 返回已加载的 ABI
    if (contractName === 'EyeHealthData') return EyeHealthDataABI
    if (contractName === 'ProductTraceability') return ProductTraceabilityABI
    if (contractName === 'AutoRefund') return AutoRefundABI
    
    return null
  } catch (error) {
    console.error(`加载 ${contractName} ABI 失败:`, error)
    throw new Error(`无法加载合约 ${contractName} 的 ABI`)
  }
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
const getProvider = async () => {
  if (!isWeb3Supported()) {
    throw new Error('请安装MetaMask钱包')
  }
  
  const { ethers } = await import('ethers')
  return new ethers.BrowserProvider(window.ethereum)
}

// 获取Signer
export const getSigner = async () => {
  const provider = await getProvider()
  return await provider.getSigner()
}

// 获取合约实例
export const getContract = async (contractName, needSigner = false) => {
  const { ethers } = await import('ethers')
  
  try {
    // 加载合约 ABI
    const contractABI = await getContractABI(contractName)
    
    if (!contractABI) {
      throw new Error(`无法加载合约 ${contractName} 的 ABI`)
    }
    
    console.log(`✅ 成功加载合约 ${contractName} 的 ABI`)
    
    const address = CONTRACT_ADDRESSES[contractName]
    if (!address) {
      throw new Error(`未找到合约 ${contractName} 的地址`)
    }
    
    let contract
    
    if (needSigner) {
      const signer = await getSigner()
      contract = new ethers.Contract(address, contractABI, signer)
    } else {
      const provider = await getProvider()
      contract = new ethers.Contract(address, contractABI, provider)
    }
    
    return contract
  } catch (error) {
    console.error(`获取合约 ${contractName} 失败:`, error)
    throw error
  }
}

// 发送交易
export const sendTransaction = async (contract, methodName, ...args) => {
  try {
    // 检查合约和方法是否存在
    if (!contract) {
      throw new Error('合约未初始化')
    }
    
    // 检查方法是否存在
    const method = contract[methodName]
    if (!method) {
      throw new Error(`合约方法 ${methodName} 不存在`)
    }
    
    // 验证参数（检查是否有null值）
    console.log(`准备调用方法 ${methodName}，参数:`, args)
    args.forEach((arg, index) => {
      if (arg === null || arg === undefined) {
        throw new Error(`参数 ${index} 为 ${arg}，不能为null或undefined`)
      }
      console.log(`参数 ${index}:`, arg)
    })
    
    // 先估算 Gas
    let gasEstimate = null
    try {
      console.log(`开始估算 Gas for ${methodName}...`)
      gasEstimate = await contract.estimateGas[methodName](...args)
      console.log(`Gas估算成功 for ${methodName}:`, gasEstimate.toString())
    } catch (estimateError) {
      console.warn('Gas估算失败，将使用默认 Gas:', estimateError)
    }
    
    // 发送交易
    console.log(`准备发送交易 ${methodName}...`)
    let tx
    
    // 设置最小 Gas 限制（针对storeHealthData等需要存储大量字符串的方法）
    const minGasLimit = 200000  // 最小200,000 Gas（用于存储字符串数组）
    const maxGasLimit = 1000000  // 最大1,000,000 Gas上限
    
    if (gasEstimate) {
      // 如果估算成功，添加 Gas 限制（至少增加50%的缓冲）
      const gasWithBuffer = gasEstimate.mul(150).div(100)
      let finalGas = gasWithBuffer > minGasLimit ? gasWithBuffer : minGasLimit
      
      // 如果估算的 Gas 超过上限，使用上限值
      if (finalGas > maxGasLimit) {
        finalGas = maxGasLimit
      }
      
      console.log(`使用 Gas 限制: ${finalGas.toString()} (估算: ${gasEstimate.toString()})`)
      
      tx = await method(...args, {
        gasLimit: finalGas
      })
    } else {
      // 如果估算失败，使用一个安全的默认 Gas 值
      console.log(`Gas估算失败，使用默认 Gas 限制: ${minGasLimit}`)
      
      tx = await method(...args, {
        gasLimit: minGasLimit
      })
    }
    
    console.log(`交易 ${methodName} 已发送:`, tx.hash)
    return tx
  } catch (error) {
    console.error('发送交易失败:', error)
    console.error('错误类型:', error.name)
    console.error('错误消息:', error.message)
    console.error('错误代码:', error.code)
    if (error.argument) {
      console.error('错误参数:', error.argument)
    }
    if (error.value !== undefined) {
      console.error('错误值:', error.value)
    }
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
    // 1. 参数验证
    if (!granteeAddress) {
      throw new Error('授权地址不能为空')
    }
    
    if (typeof granteeAddress !== 'string') {
      granteeAddress = String(granteeAddress)
    }
    
    if (!granteeAddress.startsWith('0x') || granteeAddress.length !== 42) {
      throw new Error('无效的以太坊地址格式')
    }
    
    console.log('撤销授权参数验证通过:', granteeAddress)
    
    // 2. 获取合约
    console.log('正在获取合约实例...')
    const contract = await getContract('EyeHealthData', true)
    
    if (!contract) {
      throw new Error('合约实例获取失败')
    }
    
    console.log('合约实例获取成功')
    
    // 3. 验证合约方法是否存在
    if (!contract.revokeAccess) {
      throw new Error('合约方法 revokeAccess 不存在')
    }
    
    console.log('准备调用 revokeAccess 方法')
    
    // 4. 发送交易
    const tx = await sendTransaction(
      contract,
      'revokeAccess',
      granteeAddress
    )
    
    console.log('交易已发送:', tx.hash)
    
    const receipt = await waitForTransaction(tx)
    
    console.log('交易已确认:', receipt.blockNumber)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('撤销授权失败:', error)
    console.error('错误详情:', {
      message: error.message,
      code: error.code,
      argument: error.argument,
      value: error.value
    })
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
    const { ethers } = await import('ethers')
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

