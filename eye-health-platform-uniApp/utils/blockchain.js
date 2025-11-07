/**
 * 区块链工具函数
 * 用于与智能合约交互
 * 适配 uniApp，支持 WalletConnect、注入式钱包和嵌入式钱包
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
      const jsonData = module.default || module
      AutoRefundABI = jsonData.abi || jsonData
      
      if (!Array.isArray(AutoRefundABI)) {
        console.error('AutoRefund ABI 格式错误，不是数组:', AutoRefundABI)
        throw new Error('AutoRefund ABI 格式错误')
      }
      
      return AutoRefundABI
    }
    
    if (contractName === 'EyeHealthData') return EyeHealthDataABI
    if (contractName === 'ProductTraceability') return ProductTraceabilityABI
    if (contractName === 'AutoRefund') return AutoRefundABI
    
    throw new Error(`未知的合约名称: ${contractName}`)
  } catch (error) {
    console.error(`加载合约 ${contractName} ABI 失败:`, error)
    throw error
  }
}

// 检查是否支持 Web3
export const isWeb3Supported = () => {
  // #ifdef H5
  return typeof window !== 'undefined' && typeof window.ethereum !== 'undefined'
  // #endif
  // #ifndef H5
  return false
  // #endif
}

// 获取区块浏览器链接
export const getExplorerUrl = (address) => {
  return `https://amoy.polygonscan.com/address/${address}`
}

export const getTransactionUrl = (txHash) => {
  return `https://amoy.polygonscan.com/tx/${txHash}`
}

// 格式化地址
export const formatAddress = (address) => {
  if (!address) return ''
  if (typeof address !== 'string') {
    address = String(address)
  }
  return `${address.slice(0, 6)}...${address.slice(-4)}`
}

// 格式化时间戳
export const formatTimestamp = (timestamp) => {
  if (!timestamp) return '未知时间'
  const date = new Date(Number(timestamp) * 1000)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 检查网络 - 参考 eye-front 的实现
export const checkNetwork = async () => {
  // #ifdef H5
  try {
    const { walletConnection } = await import('./wallet-connection-uniapp.js')
    const { NETWORK_CONFIG } = await import('./wallet-config.js')
    
    if (!walletConnection.mode || !walletConnection.currentAddress) {
      throw new Error('请先连接钱包')
    }
    
    // 获取底层 provider（用于发送请求和检查网络）
    let ethereumProvider = null
    
    if (walletConnection.mode === 'injected' && typeof window !== 'undefined' && window.ethereum) {
      ethereumProvider = window.ethereum
    } else if (walletConnection.mode === 'walletconnect') {
      // 尝试多种方式获取 WalletConnect provider
      try {
        const { getAccount } = await import('@wagmi/core')
        const account = getAccount()
        if (account.connector) {
          const connector = account.connector
          // 方法1: connector.getProvider()
          if (connector && typeof connector.getProvider === 'function') {
            const provider = await Promise.resolve(connector.getProvider())
            if (provider && typeof provider.request === 'function') {
              ethereumProvider = provider
              console.log('[checkNetwork] 从 connector.getProvider() 获取到 provider')
            }
          }
          // 方法2: connector.provider
          if (!ethereumProvider && connector.provider) {
            const provider = connector.provider
            const actualProvider = typeof provider === 'function' 
              ? await Promise.resolve(provider()) 
              : provider
            if (actualProvider && typeof actualProvider.request === 'function') {
              ethereumProvider = actualProvider
              console.log('[checkNetwork] 从 connector.provider 获取到 provider')
            }
          }
        }
      } catch (e) {
        console.warn('[checkNetwork] 从 connector 获取 provider 失败:', e)
      }
    }
    
    if (!ethereumProvider) {
      console.warn('[checkNetwork] 无法获取 provider，跳过网络检查')
      return false
    }
    
    // 检查当前网络
    try {
      const chainId = await ethereumProvider.request({ method: 'eth_chainId' })
      console.log('[checkNetwork] 当前网络ID:', chainId)
      console.log('[checkNetwork] 目标网络ID:', NETWORK_CONFIG.chainId)
      
      if (chainId !== NETWORK_CONFIG.chainId) {
        console.log('[checkNetwork] 网络不匹配，尝试切换...')
        
        try {
          await ethereumProvider.request({
            method: 'wallet_switchEthereumChain',
            params: [{ chainId: NETWORK_CONFIG.chainId }],
          })
          console.log('[checkNetwork] ✅ 网络切换成功')
          // 等待网络切换完成
          await new Promise(resolve => setTimeout(resolve, 1000))
        } catch (switchError) {
          console.log('[checkNetwork] 网络切换失败，尝试添加网络...')
          if (switchError.code === 4902) {
            await ethereumProvider.request({
              method: 'wallet_addEthereumChain',
              params: [NETWORK_CONFIG],
            })
            console.log('[checkNetwork] ✅ 网络添加成功')
            // 等待网络添加完成
            await new Promise(resolve => setTimeout(resolve, 1000))
          } else {
            console.warn('[checkNetwork] 网络切换失败:', switchError.message)
            // 不抛出错误，允许继续执行
          }
        }
      } else {
        console.log('[checkNetwork] ✅ 网络正确')
      }
      
      return true
    } catch (error) {
      console.warn('[checkNetwork] 检查网络失败:', error.message)
      return false
    }
  } catch (error) {
    console.warn('[checkNetwork] 网络检查失败:', error.message)
    // 网络检查失败时不阻塞，但记录警告
    return false
  }
  // #endif
  // #ifndef H5
  return true
  // #endif
}

// 获取Provider - 使用 walletConnection 统一接口
const getProvider = async () => {
  const { ethers } = await import('ethers')
  
  // 动态导入 walletConnection
  const { walletConnection } = await import('./wallet-connection-uniapp.js')
  
  console.log('[blockchain] getProvider 调用, walletConnection.mode:', walletConnection.mode)
  
  // 检查是否已连接
  if (!walletConnection.mode || !walletConnection.currentAddress) {
    throw new Error('请先连接钱包')
  }
  
  // #ifdef H5
  if (walletConnection.mode === 'walletconnect') {
    // WalletConnect 模式：从 Wagmi 获取 provider
    try {
      const { getAccount } = await import('@wagmi/core')
      const account = getAccount()
      
      console.log('[blockchain] getAccount 结果:', {
        isConnected: account.isConnected,
        hasConnector: !!account.connector,
        connectorId: account.connector?.id
      })
      
      if (account.isConnected && account.connector) {
        const connector = account.connector
        
        // 方法1: 从 connector 获取 provider
        if (connector && typeof connector.getProvider === 'function') {
          try {
            const provider = await Promise.resolve(connector.getProvider())
            if (provider && typeof provider.request === 'function') {
              console.log('[blockchain] ✅ 从 connector.getProvider() 获取到 provider')
              return new ethers.BrowserProvider(provider)
            }
          } catch (e1) {
            console.warn('[blockchain] connector.getProvider() 失败:', e1)
          }
        }
        
        // 方法2: 直接使用 connector.provider
        if (connector?.provider) {
          try {
            const provider = connector.provider
            const actualProvider = typeof provider === 'function' 
              ? await Promise.resolve(provider()) 
              : provider
            if (actualProvider && typeof actualProvider.request === 'function') {
              console.log('[blockchain] ✅ 从 connector.provider 获取到 provider')
              return new ethers.BrowserProvider(actualProvider)
            }
          } catch (e2) {
            console.warn('[blockchain] connector.provider 失败:', e2)
          }
        }
        
        throw new Error('无法从 WalletConnect 获取 provider')
      } else {
        throw new Error('WalletConnect 未连接或没有 connector')
      }
    } catch (error) {
      console.error('获取 WalletConnect provider 失败:', error)
      throw new Error('WalletConnect 连接失败，请重新连接')
    }
  } else if (walletConnection.mode === 'injected') {
    // 注入式钱包：使用 window.ethereum
    if (!window.ethereum) {
      throw new Error('请安装MetaMask钱包')
    }
    console.log('[blockchain] ✅ 使用 injected provider')
    return new ethers.BrowserProvider(window.ethereum)
  } else if (walletConnection.mode === 'embedded') {
    // 嵌入式钱包：使用 JSON-RPC provider
    const { NETWORK_CONFIG } = await import('./wallet-config.js')
    const rpcUrl = NETWORK_CONFIG.rpcUrls?.[0] || 'https://rpc-amoy.polygon.technology/'
    console.log('[blockchain] ✅ 使用 embedded provider (RPC)')
    return new ethers.JsonRpcProvider(rpcUrl)
  }
  // #endif
  
  // #ifndef H5
  // 非 H5 环境：使用 JSON-RPC provider
  const { NETWORK_CONFIG } = await import('./wallet-config.js')
  const rpcUrl = NETWORK_CONFIG.rpcUrls?.[0] || 'https://rpc-amoy.polygon.technology/'
  return new ethers.JsonRpcProvider(rpcUrl)
  // #endif
  
  throw new Error('未知的钱包连接模式')
}

// 获取Signer - 使用 walletConnection 统一接口
export const getSigner = async () => {
  const { ethers } = await import('ethers')
  const { walletConnection } = await import('./wallet-connection-uniapp.js')
  
  // 检查是否已连接
  if (!walletConnection.mode || !walletConnection.currentAddress) {
    throw new Error('请先连接钱包')
  }
  
  console.log('[blockchain] getSigner 调用, mode:', walletConnection.mode, 'address:', walletConnection.currentAddress)
  
  // #ifdef H5
  if (walletConnection.mode === 'walletconnect') {
    // WalletConnect 模式：先检查并切换到正确的网络
    try {
      const { getAccount, switchChain } = await import('@wagmi/core')
      const account = getAccount()
      
      if (!account.isConnected || !account.address) {
        throw new Error('WalletConnect 连接已断开，请重新连接钱包')
      }
      
      // 检查网络
      const currentChainId = account?.chain?.id
      const targetChainId = 80002 // Polygon Amoy 测试网
      
      if (currentChainId && currentChainId !== targetChainId) {
        console.log('[blockchain] ⚠️ 获取 Signer 时发现网络不正确，尝试切换...')
        try {
          await switchChain({ chainId: targetChainId })
          console.log('[blockchain] ✅ 网络切换成功')
          // 等待网络切换完成
          await new Promise(resolve => setTimeout(resolve, 1500))
        } catch (switchError) {
          console.error('[blockchain] 网络切换失败:', switchError)
          throw new Error('网络切换失败，请在手机钱包中手动切换到 Polygon Amoy 测试网（链ID: 80002）')
        }
      }
    } catch (networkError) {
      if (networkError.message?.includes('网络切换失败')) {
        throw networkError
      }
      console.warn('[blockchain] 网络检查失败，继续获取 signer:', networkError)
    }
  }
  // #endif
  
  const provider = await getProvider()
  
  // #ifdef H5
  if (walletConnection.mode === 'embedded') {
    // 嵌入式钱包：返回一个 signer，但实际签名通过 walletStore
    const address = walletConnection.currentAddress
    console.log('[blockchain] 使用嵌入式钱包 signer')
    return new ethers.JsonRpcSigner(provider, address)
  }
  
  // WalletConnect 和 Injected 模式：使用标准方式获取 signer
  try {
    console.log('[blockchain] 获取 signer from provider...')
    const signer = await provider.getSigner()
    const signerAddress = await signer.getAddress()
    console.log('[blockchain] ✅ Signer 获取成功，地址:', signerAddress)
    
    // 验证地址是否匹配
    if (signerAddress.toLowerCase() !== walletConnection.currentAddress.toLowerCase()) {
      console.warn('[blockchain] ⚠️ 警告：Signer 地址与连接地址不匹配')
      console.warn('[blockchain] Signer 地址:', signerAddress)
      console.warn('[blockchain] 连接地址:', walletConnection.currentAddress)
    }
    
    return signer
  } catch (signerError) {
    console.error('[blockchain] 获取 signer 失败:', signerError)
    
    // 如果是 WalletConnect 模式，提供更详细的错误信息
    if (walletConnection.mode === 'walletconnect') {
      throw new Error('无法获取 WalletConnect signer，请确保：1. 钱包已连接 2. 网络已切换到测试网 3. 手机钱包应用已打开')
    }
    
    throw signerError
  }
  // #endif
  
  // #ifndef H5
  // 非 H5 环境：使用 JSON-RPC provider
  const address = walletConnection.currentAddress
  return new ethers.JsonRpcSigner(provider, address)
  // #endif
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
    
    if (!Array.isArray(contractABI)) {
      console.error(`合约 ${contractName} 的 ABI 格式错误:`, contractABI)
      throw new Error(`合约 ${contractName} 的 ABI 格式错误，应该是数组`)
    }
    
    console.log(`✅ 成功加载合约 ${contractName} 的 ABI，共 ${contractABI.length} 个条目`)
    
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
      // 只读模式：使用只读 provider
      const { NETWORK_CONFIG } = await import('./wallet-config.js')
      const rpcUrl = NETWORK_CONFIG.rpcUrls?.[0] || 'https://rpc-amoy.polygon.technology/'
      const provider = new ethers.JsonRpcProvider(rpcUrl)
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
    if (!contract) {
      throw new Error('合约未初始化')
    }
    
    const method = contract[methodName]
    if (!method) {
      throw new Error(`合约方法 ${methodName} 不存在`)
    }
    
    console.log(`准备调用方法 ${methodName}，参数:`, args)
    
    // 验证参数
    args.forEach((arg, index) => {
      if (arg === null || arg === undefined) {
        throw new Error(`参数 ${index} 为 ${arg}，不能为null或undefined`)
      }
    })
    
    // 检查 WalletConnect 连接状态并确保网络正确
    // #ifdef H5
    const { walletConnection } = await import('./wallet-connection-uniapp.js')
    if (walletConnection.mode === 'walletconnect') {
      try {
        const { getAccount, switchChain } = await import('@wagmi/core')
        const account = getAccount()
        if (!account.isConnected || !account.address) {
          throw new Error('WalletConnect 连接已断开，请重新连接钱包')
        }
        console.log('[blockchain] WalletConnect 连接状态正常:', account.address)
        
        // 检查并切换到正确的网络（Polygon Amoy 测试网）
        const currentChainId = account?.chain?.id
        const targetChainId = 80002 // Polygon Amoy 测试网
        
        console.log('[blockchain] 当前链ID:', currentChainId, '目标链ID:', targetChainId)
        
        if (currentChainId && currentChainId !== targetChainId) {
          console.log('[blockchain] ⚠️ 网络不匹配，尝试切换到 Polygon Amoy 测试网...')
          try {
            // 使用 wagmi 的 switchChain 切换网络
            await switchChain({ chainId: targetChainId })
            console.log('[blockchain] ✅ 网络切换成功')
            
            // 等待网络切换完成
            await new Promise(resolve => setTimeout(resolve, 2000))
            
            // 再次检查
            const newAccount = getAccount()
            const newChainId = newAccount?.chain?.id
            if (newChainId === targetChainId) {
              console.log('[blockchain] ✅ 确认已切换到 Polygon Amoy 测试网')
            } else {
              console.warn('[blockchain] ⚠️ 切换后链ID仍不正确:', newChainId)
              throw new Error('网络切换失败，请在手机钱包中手动切换到 Polygon Amoy 测试网（链ID: 80002）')
            }
          } catch (switchError) {
            console.error('[blockchain] 网络切换失败:', switchError)
            throw new Error('网络切换失败，请在手机钱包中手动切换到 Polygon Amoy 测试网（链ID: 80002）后再提交交易')
          }
        } else if (currentChainId === targetChainId) {
          console.log('[blockchain] ✅ 已连接到正确的网络（Polygon Amoy 测试网）')
        } else {
          console.warn('[blockchain] ⚠️ 无法获取链ID，继续发送交易但可能失败')
        }
      } catch (wcError) {
        console.error('[blockchain] WalletConnect 连接检查失败:', wcError)
        if (wcError.message?.includes('网络切换失败')) {
          throw wcError
        }
        throw new Error('WalletConnect 连接异常，请重新连接钱包')
      }
    }
    // #endif
    
    // 估算 Gas
    let gasEstimate = null
    try {
      if (method && typeof method.estimateGas === 'function') {
        console.log('[blockchain] 开始估算 Gas...')
        gasEstimate = await method.estimateGas(...args)
        console.log(`Gas估算成功:`, gasEstimate.toString())
      }
    } catch (estimateError) {
      console.warn('Gas估算失败:', estimateError)
      if (String(estimateError.message || '').includes('execution reverted')) {
        throw new Error('合约执行回退：' + (estimateError.message || '请检查参数是否正确'))
      }
    }
    
    // 发送交易前，再次确认 WalletConnect 连接状态
    // #ifdef H5
    if (walletConnection.mode === 'walletconnect') {
      try {
        const { getAccount } = await import('@wagmi/core')
        const account = getAccount()
        
        if (!account.isConnected || !account.address || !account.connector) {
          throw new Error('WalletConnect 连接异常，请重新连接钱包')
        }
        
        console.log('[blockchain] WalletConnect 连接状态检查:', {
          isConnected: account.isConnected,
          address: account.address,
          chainId: account.chain?.id,
          connector: account.connector?.name || account.connector?.id
        })
        
        // 确保 connector 有 provider
        const connector = account.connector
        if (!connector) {
          throw new Error('WalletConnect connector 不存在，请重新连接钱包')
        }
        
        // 尝试获取 provider 以确认连接正常
        try {
          const provider = await Promise.resolve(connector.getProvider?.())
          if (!provider) {
            throw new Error('无法获取 WalletConnect provider')
          }
          console.log('[blockchain] ✅ WalletConnect provider 可用')
        } catch (providerError) {
          console.error('[blockchain] 获取 provider 失败:', providerError)
          throw new Error('WalletConnect provider 不可用，请重新连接钱包')
        }
      } catch (wcCheckError) {
        console.error('[blockchain] WalletConnect 连接检查失败:', wcCheckError)
        throw new Error('WalletConnect 连接异常：' + (wcCheckError.message || '请重新连接钱包'))
      }
    }
    // #endif
    
    // 发送交易
    console.log('[blockchain] 准备发送交易，请在手机钱包中确认签名...')
    
    // 对于 WalletConnect，显示提示
    // #ifdef H5
    if (walletConnection.mode === 'walletconnect') {
      uni.showToast({
        title: '请在手机钱包中确认交易',
        icon: 'none',
        duration: 3000
      })
    }
    // #endif
    
    let tx
    try {
      // 添加超时机制，防止交易一直等待
      const sendTxPromise = gasEstimate 
        ? method(...args, { gasLimit: gasEstimate * 120n / 100n })
        : method(...args)
      
      // 设置超时（30秒），如果30秒内没有响应，可能是连接问题
      const timeoutPromise = new Promise((_, reject) => {
        setTimeout(() => {
          reject(new Error('交易发送超时：手机钱包可能没有弹出签名请求，请检查：1. 手机钱包应用是否打开 2. WalletConnect 连接是否正常 3. 网络是否切换到 Polygon Amoy 测试网'))
        }, 30000)
      })
      
      tx = await Promise.race([sendTxPromise, timeoutPromise])
      
      if (!tx || !tx.hash) {
        throw new Error('交易发送失败：未返回交易哈希')
      }
      
      console.log('[blockchain] ✅ 交易发送成功，交易哈希:', tx.hash)
      console.log('[blockchain] 交易详情:', {
        hash: tx.hash,
        from: tx.from,
        to: tx.to,
        value: tx.value?.toString(),
        gasLimit: tx.gasLimit?.toString(),
        chainId: tx.chainId
      })
      
      return tx
    } catch (txError) {
      console.error('[blockchain] 交易发送失败:', txError)
      console.error('[blockchain] 错误详情:', {
        code: txError.code,
        message: txError.message,
        name: txError.name,
        error: txError
      })
      
      // 检查是否是用户拒绝
      if (txError.code === 4001 || 
          txError.message?.includes('user rejected') || 
          txError.message?.includes('denied') ||
          txError.message?.includes('User rejected')) {
        throw new Error('用户取消了交易')
      }
      
      // 检查是否是超时
      if (txError.message?.includes('超时') || txError.message?.includes('timeout')) {
        throw txError
      }
      
      // 检查是否是 WalletConnect 连接问题
      if (txError.message?.includes('WalletConnect') || 
          txError.message?.includes('connection') ||
          txError.message?.includes('disconnected') ||
          txError.message?.includes('provider')) {
        throw new Error('钱包连接异常，请重新连接后重试。错误：' + (txError.message || '未知错误'))
      }
      
      // 对于其他错误，提供更详细的提示
      const errorMsg = txError.message || txError.toString() || '交易发送失败'
      throw new Error(errorMsg + '。如果手机钱包没有弹出签名请求，请：1. 检查手机钱包应用是否打开 2. 重新连接钱包 3. 确认网络已切换到 Polygon Amoy 测试网')
    }
  } catch (error) {
    console.error('[blockchain] 发送交易失败:', error)
    
    if (error.code === 'INSUFFICIENT_FUNDS' || error.message?.includes('insufficient funds')) {
      throw new Error('账户余额不足，请获取更多测试币')
    } else if (error.message?.includes('execution reverted')) {
      throw new Error('合约执行失败：' + error.message)
    } else if (error.message?.includes('用户取消') || error.message?.includes('取消')) {
      throw error
    } else if (error.message?.includes('连接') || error.message?.includes('disconnected')) {
      throw error
    } else {
      // 对于未知错误，提供更友好的提示
      const errorMsg = error.message || error.toString() || '交易发送失败'
      throw new Error(errorMsg + '。如果问题持续，请检查：1. 钱包连接是否正常 2. 网络是否切换到测试网 3. 账户是否有足够的测试币')
    }
  }
}

// 等待交易确认
export const waitForTransaction = async (tx) => {
  console.log('交易已发送，等待确认...', tx.hash)
  
  try {
    const receipt = await tx.wait(3) // 等待3个确认
    console.log('交易已确认:', receipt)
    return receipt
  } catch (error) {
    console.error('交易确认失败:', error)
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
      dailyHabits || '',
      medicationRecord || ''
    )
    return tx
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
    return tx
  } catch (error) {
    console.error('授权数据访问失败:', error)
    throw error
  }
}

// 撤销数据访问授权
export const revokeHealthDataAccess = async (granteeAddress) => {
  try {
    const contract = await getContract('EyeHealthData', true)
    const tx = await sendTransaction(
      contract,
      'revokeAccess',
      granteeAddress
    )
    return tx
  } catch (error) {
    console.error('撤销数据访问授权失败:', error)
    throw error
  }
}

// 连接钱包（封装 walletConnection.connect）
export const connectWallet = async (forceReconnect = false) => {
  try {
    const { walletConnection } = await import('./wallet-connection-uniapp.js')
    
    // 如果强制重新连接，先断开
    if (forceReconnect) {
      try {
        await walletConnection.disconnect()
        // 等待断开完成
        await new Promise(resolve => setTimeout(resolve, 500))
      } catch (e) {
        console.warn('断开连接失败（可能是未连接）:', e)
      }
    }
    
    // 连接钱包（优先注入式，失败则使用 WalletConnect）
    const address = await walletConnection.connect('auto')
    
    if (!address) {
      throw new Error('连接失败：未获取到钱包地址')
    }
    
    console.log('[blockchain] 钱包连接成功:', address)
    return address
  } catch (error) {
    console.error('[blockchain] 连接钱包失败:', error)
    throw error
  }
}

// 断开钱包连接（封装 walletConnection.disconnect）
export const disconnectWallet = async () => {
  try {
    const { walletConnection } = await import('./wallet-connection-uniapp.js')
    await walletConnection.disconnect()
    console.log('[blockchain] 钱包已断开')
  } catch (error) {
    console.error('[blockchain] 断开钱包失败:', error)
    throw error
  }
}

// 请求退款（调用 AutoRefund 合约）
export const requestRefund = async (orderNo, productId, amount, reason) => {
  try {
    console.log('[blockchain] 准备请求退款:', { orderNo, productId, amount, reason })
    
    // 获取合约实例
    const contract = await getContract('AutoRefund', true)
    console.log('[blockchain] AutoRefund 合约实例获取成功')
    
    // 调用合约方法（根据合约 ABI 调整方法名和参数）
    // 假设合约方法名为 requestRefund，参数为 (orderNo, productId, amount, reason)
    const tx = await sendTransaction(
      contract,
      'requestRefund',
      String(orderNo),
      String(productId),
      String(amount),
      String(reason)
    )
    
    // 等待交易确认
    const receipt = await waitForTransaction(tx)
    console.log('[blockchain] 退款请求交易已确认:', receipt.hash)
    
    return {
      transactionHash: receipt.hash,
      blockNumber: receipt.blockNumber,
      status: receipt.status
    }
  } catch (error) {
    console.error('[blockchain] 请求退款失败:', error)
    throw error
  }
}