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
      // uni-app中JSON导入可能直接返回对象或包装在default中
      const jsonData = module.default || module
      AutoRefundABI = jsonData.abi || jsonData
      
      // 验证ABI格式
      if (!Array.isArray(AutoRefundABI)) {
        console.error('AutoRefund ABI 格式错误，不是数组:', AutoRefundABI)
        throw new Error('AutoRefund ABI 格式错误')
      }
      
      console.log(`✅ 成功加载 AutoRefund ABI，共 ${AutoRefundABI.length} 个条目`)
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
    
    // 验证ABI格式
    if (!Array.isArray(contractABI)) {
      console.error(`合约 ${contractName} 的 ABI 格式错误:`, contractABI)
      throw new Error(`合约 ${contractName} 的 ABI 格式错误，应该是数组`)
    }
    
    console.log(`✅ 成功加载合约 ${contractName} 的 ABI，共 ${contractABI.length} 个条目`)
    
    // 验证requestRefund方法是否存在（仅用于调试）
    if (contractName === 'AutoRefund') {
      const requestRefundMethod = contractABI.find(
        item => item.type === 'function' && item.name === 'requestRefund'
      )
      if (!requestRefundMethod) {
        console.error('未找到 requestRefund 方法，ABI内容:', contractABI)
        throw new Error('AutoRefund 合约中未找到 requestRefund 方法')
      }
      console.log('✅ requestRefund 方法已找到:', requestRefundMethod)
    }
    
    const address = CONTRACT_ADDRESSES[contractName]
    if (!address) {
      throw new Error(`未找到合约 ${contractName} 的地址`)
    }
    
    let contract
    
    if (needSigner) {
      const signer = await getSigner()
      contract = new ethers.Contract(address, contractABI, signer)
      console.log(`✅ 创建合约实例 ${contractName} (带签名)`)
    } else {
      const provider = await getProvider()
      contract = new ethers.Contract(address, contractABI, provider)
      console.log(`✅ 创建合约实例 ${contractName} (只读)`)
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
      
      // 在ethers v6中，从方法对象直接调用estimateGas
      // 参考eye-front的实现：contract.requestRefund.estimateGas(...args)
      if (method && typeof method.estimateGas === 'function') {
        gasEstimate = await method.estimateGas(...args)
        console.log(`Gas估算成功 for ${methodName}:`, gasEstimate.toString())
      } else {
        // 如果方法没有estimateGas，尝试从合约实例估算
        console.warn(`方法 ${methodName} 没有 estimateGas 方法，跳过Gas估算`)
      }
    } catch (estimateError) {
      console.error('Gas估算失败:', estimateError)
      // 如果是执行回退错误，说明参数有问题，直接抛出
      if (String(estimateError.message || '').includes('execution reverted')) {
        throw new Error('合约执行回退：' + (estimateError.message || '请检查参数是否正确'))
      }
      // 其他情况继续，使用默认Gas
      console.warn('Gas估算失败，将使用默认 Gas:', estimateError.message || estimateError)
    }
    
    // 发送交易
    console.log(`准备发送交易 ${methodName}...`)
    let tx
    
    // 设置最小 Gas 限制
    // requestRefund方法需要存储多个字符串，需要更多Gas
    // revokeAccess操作简单，只需要较少的Gas
    let minGasLimit = 200000
    if (methodName === 'requestRefund') {
      minGasLimit = 300000  // requestRefund需要至少300,000 Gas
    } else if (methodName === 'revokeAccess') {
      minGasLimit = 50000  // revokeAccess操作简单，50,000 Gas足够
    }
    const maxGasLimit = 1000000  // 最大1,000,000 Gas上限
    
    if (gasEstimate) {
      // 如果估算成功，添加 Gas 限制（至少增加100%的缓冲，因为字符串存储需要更多Gas）
      // 在ethers v6中，gasEstimate是BigNumber类型，需要使用BigInt操作
      const gasEstimateBigInt = BigInt(gasEstimate.toString())
      const gasWithBuffer = gasEstimateBigInt * BigInt(200) / BigInt(100)  // 增加100%的缓冲
      let finalGas = gasWithBuffer > BigInt(minGasLimit) ? gasWithBuffer : BigInt(minGasLimit)
      
      // 如果估算的 Gas 超过上限，使用上限值
      if (finalGas > BigInt(maxGasLimit)) {
        finalGas = BigInt(maxGasLimit)
      }
      
      console.log(`使用 Gas 限制: ${finalGas.toString()} (估算: ${gasEstimate.toString()}, 最小: ${minGasLimit})`)
      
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
    
    // 检查交易状态
    if (receipt.status === 0) {
      // 交易失败
      console.error('交易失败，receipt:', receipt)
      
      // 尝试从receipt中获取更多错误信息
      let errorMessage = '交易执行失败'
      if (receipt.reason) {
        errorMessage = receipt.reason
      } else if (receipt.revertReason) {
        errorMessage = receipt.revertReason
      }
      
      throw new Error(errorMessage)
    }
    
    return receipt
  } catch (error) {
    console.error('等待交易确认失败:', error)
    
    // 如果是交易失败，提供更详细的错误信息
    if (error.receipt && error.receipt.status === 0) {
      throw new Error('区块链交易失败，请检查订单号是否已使用或参数是否正确')
    }
    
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
    const { ethers } = await import('ethers')
    
    // 验证参数
    if (!granteeAddress || typeof granteeAddress !== 'string' || !granteeAddress.startsWith('0x')) {
      throw new Error('无效的授权地址')
    }
    
    if (!durationSeconds || durationSeconds <= 0) {
      throw new Error('授权时长必须大于0')
    }
    
    // 获取当前用户地址
    const signer = await getSigner()
    const ownerAddress = await signer.getAddress()
    
    console.log('准备授权，所有者:', ownerAddress, '被授权者:', granteeAddress, '时长:', durationSeconds, '秒')
    
    // 参考eye-front的实现：直接调用合约方法
    const contract = await getContract('EyeHealthData', true)
    
    // 1. 先估算Gas
    let gasEstimate = null
    try {
      gasEstimate = await contract.grantAccess.estimateGas(granteeAddress, durationSeconds)
      console.log('Gas估算成功:', gasEstimate.toString())
    } catch (e) {
      console.warn('Gas估算失败:', e)
      // 如果Gas估算失败，可能是参数错误，直接抛出
      if (String(e.message || '').includes('execution reverted')) {
        throw new Error('合约执行回退：' + (e.message || '可能地址已授权或参数不合法'))
      }
    }
    
    // 2. 发送交易
    const tx = await contract.grantAccess(
      granteeAddress,
      durationSeconds,
      gasEstimate ? {
        gasLimit: gasEstimate * 120n / 100n // 增加20%的Gas限制
      } : {}
    )
    
    console.log('交易已发送:', tx.hash)
    
    // 3. 等待交易确认
    const receipt = await tx.wait()
    
    if (receipt.status === 0) {
      throw new Error('交易执行失败')
    }
    
    console.log('交易确认成功:', receipt.hash)
    
    // 4. 保存授权地址到本地存储
    saveAuthorizedAddress(ownerAddress, granteeAddress)
    
    // 5. 保存授权记录到数据库（区块链成功后）
    // 注意：这里不在blockchain.js中直接导入api，而是在调用处处理
    // 因为blockchain.js是通用工具，不应该依赖具体的API实现
    // 数据库保存操作将在页面层面处理
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt,
      blockNumber: receipt.blockNumber ? Number(receipt.blockNumber) : null,
      expiryTimestamp: Math.floor(Date.now() / 1000) + durationSeconds // 返回过期时间戳（秒）
    }
  } catch (error) {
    console.error('授权失败:', error)
    throw error
  }
}

// 撤销数据访问（参考eye-front的实现）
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
    
    // 2. 获取当前用户地址
    const signer = await getSigner()
    const ownerAddress = await signer.getAddress()
    
    // 3. 先检查授权是否存在（可选，但有助于提前发现问题）
    try {
      const readContract = await getContract('EyeHealthData', false)
      const expiry = await readContract.getAccessExpiry(ownerAddress, granteeAddress)
      const expiryTimestamp = Number(expiry)
      
      if (expiryTimestamp === 0) {
        throw new Error('该地址没有授权记录或授权已过期')
      }
      
      const now = Math.floor(Date.now() / 1000)
      if (expiryTimestamp < now) {
        console.warn('授权已过期，但仍尝试撤销')
      }
    } catch (checkError) {
      // 如果检查失败，可能是授权不存在，给出提示
      if (checkError.message?.includes('没有授权记录')) {
        throw checkError
      }
      console.warn('检查授权状态失败，继续执行:', checkError)
      // 不阻止继续执行，因为合约revokeAccess方法不要求授权必须存在
    }
    
    // 4. 获取可写合约实例
    const contract = await getContract('EyeHealthData', true)
    
    if (!contract || !contract.revokeAccess) {
      throw new Error('合约方法 revokeAccess 不存在')
    }
    
    // 5. 参考eye-front：直接调用合约方法，使用估算Gas或默认Gas
    let tx
    
    try {
      // 先尝试估算Gas
      const gasEstimate = await contract.revokeAccess.estimateGas(granteeAddress)
      console.log('Gas估算成功:', gasEstimate.toString())
      
      // 使用估算的Gas，增加20%的缓冲
      tx = await contract.revokeAccess(granteeAddress, {
        gasLimit: gasEstimate * 120n / 100n
      })
    } catch (estimateError) {
      console.warn('Gas估算失败，使用默认Gas:', estimateError)
      
      // 如果估算失败，使用较小的默认Gas（revokeAccess操作简单，不需要太多Gas）
      tx = await contract.revokeAccess(granteeAddress, {
        gasLimit: 50000 // revokeAccess操作简单，50,000 Gas应该足够
      })
    }
    
    console.log('交易已发送:', tx.hash)
    
    // 6. 等待交易确认
    const receipt = await tx.wait()
    
    if (receipt.status === 0) {
      throw new Error('交易执行失败')
    }
    
    console.log('交易确认成功:', receipt.hash)
    
    // 7. 从本地存储移除授权地址
    removeAuthorizedAddress(ownerAddress, granteeAddress)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('撤销授权失败:', error)
    
    // 提供更详细的错误信息
    if (error.message?.includes('没有授权记录')) {
      throw new Error('该地址没有授权记录，无法撤销')
    }
    
    if (error.code === -32603 || error.message?.includes('Internal JSON-RPC error')) {
      throw new Error('网络错误，请检查MetaMask连接或稍后重试。如果问题持续，可能是该地址没有授权记录。')
    }
    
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

// 获取授权过期时间
export const getAccessExpiry = async (ownerAddress, granteeAddress) => {
  try {
    const contract = await getContract('EyeHealthData', false)
    
    // 合约中有 getAccessExpiry 方法：getAccessExpiry(owner, grantee)
    const expiry = await contract.getAccessExpiry(ownerAddress, granteeAddress)
    
    return Number(expiry)
  } catch (error) {
    console.error('获取授权过期时间失败:', error)
    throw error
  }
}

// 获取授权列表（从区块链事件或已知地址列表）
export const getAuthorizedAddresses = async (ownerAddress) => {
  try {
    // 由于合约没有直接获取所有授权地址的方法
    // 我们需要：
    // 1. 从本地存储获取已知的授权地址列表
    // 2. 然后对每个地址查询过期时间
    
    if (!ownerAddress) {
      console.warn('所有者地址为空')
      return []
    }
    
    const contract = await getContract('EyeHealthData', false)
    const authorizedList = []
    
    // 从本地存储获取已知的授权地址列表
    let knownAddresses = []
    try {
      // 检查uni是否存在
      if (typeof uni !== 'undefined' && uni.getStorageSync) {
        const storedList = uni.getStorageSync('authorizedAddresses_' + ownerAddress.toLowerCase())
        knownAddresses = storedList ? JSON.parse(storedList) : []
      } else {
        // 如果不是uni-app环境，尝试使用localStorage
        const key = 'authorizedAddresses_' + ownerAddress.toLowerCase()
        const storedList = typeof window !== 'undefined' && window.localStorage ? window.localStorage.getItem(key) : null
        knownAddresses = storedList ? JSON.parse(storedList) : []
      }
    } catch (error) {
      console.warn('读取本地存储失败:', error)
      knownAddresses = []
    }
    
    console.log('已知授权地址:', knownAddresses)
    
    // 对每个已知地址查询过期时间
    for (const granteeAddress of knownAddresses) {
      try {
        const expiry = await contract.getAccessExpiry(ownerAddress, granteeAddress)
        const expiryTimestamp = Number(expiry)
        
        // 检查是否过期（过期时间为0表示未授权或已过期）
        if (expiryTimestamp > 0) {
          const now = Math.floor(Date.now() / 1000)
          const isExpired = expiryTimestamp < now
          
          authorizedList.push({
            address: granteeAddress,
            expiry: expiryTimestamp,
            expiryTime: new Date(expiryTimestamp * 1000).toISOString(),
            isExpired: isExpired
          })
        }
      } catch (error) {
        // 如果查询失败，可能是地址未授权，跳过
        console.warn(`查询地址 ${granteeAddress} 的授权信息失败:`, error)
      }
    }
    
    return authorizedList
  } catch (error) {
    console.error('获取授权列表失败:', error)
    throw error
  }
}

// 保存授权地址到本地存储
export const saveAuthorizedAddress = (ownerAddress, granteeAddress) => {
  try {
    if (!ownerAddress || !granteeAddress) {
      return
    }
    
    const key = 'authorizedAddresses_' + ownerAddress.toLowerCase()
    let addressList = []
    
    try {
      // 检查uni是否存在
      if (typeof uni !== 'undefined' && uni.getStorageSync) {
        const storedList = uni.getStorageSync(key)
        addressList = storedList ? JSON.parse(storedList) : []
      } else if (typeof window !== 'undefined' && window.localStorage) {
        // 如果不是uni-app环境，使用localStorage
        const storedList = window.localStorage.getItem(key)
        addressList = storedList ? JSON.parse(storedList) : []
      }
    } catch (error) {
      console.warn('读取本地存储失败:', error)
      addressList = []
    }
    
    // 如果地址不在列表中，添加
    const granteeLower = granteeAddress.toLowerCase()
    if (!addressList.includes(granteeLower)) {
      addressList.push(granteeLower)
      
      // 保存到存储
      try {
        if (typeof uni !== 'undefined' && uni.setStorageSync) {
          uni.setStorageSync(key, JSON.stringify(addressList))
        } else if (typeof window !== 'undefined' && window.localStorage) {
          window.localStorage.setItem(key, JSON.stringify(addressList))
        }
        console.log('保存授权地址成功:', granteeLower)
      } catch (saveError) {
        console.error('保存到本地存储失败:', saveError)
      }
    }
  } catch (error) {
    console.error('保存授权地址失败:', error)
  }
}

// 从本地存储移除授权地址
export const removeAuthorizedAddress = (ownerAddress, granteeAddress) => {
  try {
    if (!ownerAddress || !granteeAddress) {
      return
    }
    
    const key = 'authorizedAddresses_' + ownerAddress.toLowerCase()
    let addressList = []
    
    try {
      // 检查uni是否存在
      if (typeof uni !== 'undefined' && uni.getStorageSync) {
        const storedList = uni.getStorageSync(key)
        addressList = storedList ? JSON.parse(storedList) : []
      } else if (typeof window !== 'undefined' && window.localStorage) {
        // 如果不是uni-app环境，使用localStorage
        const storedList = window.localStorage.getItem(key)
        addressList = storedList ? JSON.parse(storedList) : []
      }
    } catch (error) {
      console.warn('读取本地存储失败:', error)
      addressList = []
    }
    
    // 从列表中移除
    const granteeLower = granteeAddress.toLowerCase()
    addressList = addressList.filter(addr => addr.toLowerCase() !== granteeLower)
    
    // 保存到存储
    try {
      if (typeof uni !== 'undefined' && uni.setStorageSync) {
        uni.setStorageSync(key, JSON.stringify(addressList))
      } else if (typeof window !== 'undefined' && window.localStorage) {
        window.localStorage.setItem(key, JSON.stringify(addressList))
      }
      console.log('移除授权地址成功:', granteeLower)
    } catch (saveError) {
      console.error('保存到本地存储失败:', saveError)
    }
  } catch (error) {
    console.error('移除授权地址失败:', error)
  }
}

// 发起退款请求（参考eye-front的实现）
export const requestRefund = async (orderId, productId, amount, reason) => {
  try {
    const { ethers } = await import('ethers')
    
    // 验证参数
    if (!orderId || typeof orderId !== 'string' || orderId.trim() === '') {
      throw new Error('订单ID不能为空')
    }
    if (!productId || typeof productId !== 'string' || productId.trim() === '') {
      throw new Error('产品ID不能为空')
    }
    if (!amount || isNaN(Number(amount)) || Number(amount) <= 0) {
      throw new Error('退款金额必须大于0')
    }
    if (!reason || typeof reason !== 'string' || reason.trim() === '') {
      throw new Error('退款原因不能为空')
    }
    
    console.log('准备调用 requestRefund，参数:', {
      orderId,
      productId,
      amount: String(amount),
      amountInWei: ethers.parseEther(String(amount)).toString(),
      reason
    })
    
    // 先检查是否已存在退款请求（参考eye-front）
    const readContract = await getContract('AutoRefund', false)
    if (readContract && typeof readContract.getRefundStatus === 'function') {
      try {
        const existingStatus = await readContract.getRefundStatus(orderId)
        if (Number(existingStatus) !== 0) {
          throw new Error('该订单已提交过退款请求，请更换订单号或查看退款记录')
        }
      } catch (checkError) {
        // 如果检查失败，可能是方法不存在或其他原因，继续执行
        console.warn('检查退款状态失败，继续执行:', checkError.message)
      }
    }
    
    // 获取可写合约实例
    const contract = await getContract('AutoRefund', true)
    
    // 检查方法是否存在
    if (!contract || !contract.requestRefund) {
      console.error('合约方法不存在，合约对象:', contract)
      throw new Error('合约中未找到 requestRefund 方法')
    }
    
    // 1) 预估 gas 并提前捕获潜在 revert 原因（参考eye-front）
    let gasEstimate
    try {
      gasEstimate = await contract.requestRefund.estimateGas(
        orderId,
        productId,
        ethers.parseEther(String(amount)),
        reason
      )
      console.log('预估Gas成功:', gasEstimate.toString())
    } catch (e) {
      console.error('预估Gas失败:', e)
      // 常见：重复订单、参数不合法等导致的合约回退
      if (String(e.message || '').includes('execution reverted')) {
        throw new Error('合约执行回退：' + (e.message || '该订单可能已存在或参数不合法'))
      }
      throw new Error('无法预估Gas，请检查输入或稍后重试：' + (e.message || ''))
    }
    
    // 2) 检查余额是否足够支付手续费（参考eye-front）
    try {
      const signer = await getSigner()
      const address = await signer.getAddress()
      const provider = await getProvider()
      const balance = await provider.getBalance(address)
      
      // Polygon Amoy 使用传统 Gas 价格，不使用 EIP-1559
      const gasPrice = ethers.parseUnits('30', 'gwei') // 固定 Gas 价格
      const estimatedFee = gasEstimate * gasPrice
      
      console.log('账户余额:', ethers.formatEther(balance), 'MATIC')
      console.log('预计手续费:', ethers.formatEther(estimatedFee), 'MATIC')
      
      if (balance < estimatedFee) {
        throw new Error('账户余额不足：预计需要手续费约 ' + ethers.formatEther(estimatedFee) + ' MATIC')
      }
    } catch (e) {
      // 将余额不足等错误直接抛出
      throw e
    }
    
    // 3) 发送交易（参考eye-front的实现）
    const tx = await contract.requestRefund(
      orderId,
      productId,
      ethers.parseEther(String(amount)),
      reason,
      {
        gasLimit: gasEstimate * 120n / 100n, // 增加20%的Gas限制
        gasPrice: ethers.parseUnits('30', 'gwei') // 使用传统Gas价格
      }
    )
    
    console.log('交易已发送，等待确认:', tx.hash)
    
    // 等待交易确认
    const receipt = await tx.wait()
    
    if (receipt.status === 0) {
      throw new Error('交易执行失败')
    }
    
    console.log('交易确认成功:', receipt.hash)
    
    return {
      success: true,
      transactionHash: receipt.hash,
      receipt
    }
  } catch (error) {
    console.error('发起退款失败:', error)
    
    // 提供更详细的错误信息
    if (error.code === -32603 || error.message?.includes('Internal JSON-RPC error')) {
      throw new Error(`区块链交易失败：可能是Gas不足、订单号已存在或合约方法调用失败。请检查参数是否正确。原始错误: ${error.message}`)
    }
    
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

