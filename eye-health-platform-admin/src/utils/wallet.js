/**
 * 钱包连接工具
 * 支持 MetaMask 和 WalletConnect
 */

import { ethers } from 'ethers'

// WalletConnect 项目 ID（与前台保持一致）
const PROJECT_ID = '4744cac4136b8c3cd7d65c4d9c9821ab'

// Polygon Amoy 测试网配置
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

// WalletConnect Provider 全局变量
let walletConnectProvider = null
let isConnecting = false
let lastInitTs = 0

/**
 * 检查是否支持 Web3（MetaMask）
 */
export const isWeb3Supported = () => {
  return typeof window !== 'undefined' && typeof window.ethereum !== 'undefined'
}

/**
 * 连接 MetaMask 钱包
 */
export const connectMetaMask = async (forceReconnect = false) => {
  if (!isWeb3Supported()) {
    throw new Error('请安装 MetaMask 钱包扩展')
  }

  try {
    // 如果需要强制重连，先撤销权限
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

    // 切换到正确的网络
    await switchNetwork()

    // 请求用户授权连接钱包
    const accounts = await window.ethereum.request({
      method: 'eth_requestAccounts'
    })

    if (!accounts || accounts.length === 0) {
      throw new Error('用户拒绝连接钱包')
    }

    // 返回钱包地址
    const address = accounts[0]

    // 监听账户切换事件
    window.ethereum.on('accountsChanged', (accounts) => {
      console.log('账户已切换:', accounts)
      // 可以在这里触发账户切换事件，通知应用更新
      window.dispatchEvent(new CustomEvent('walletAccountChanged', { detail: accounts }))
    })

    // 监听网络切换事件
    window.ethereum.on('chainChanged', (chainId) => {
      console.log('网络已切换:', chainId)
      window.dispatchEvent(new CustomEvent('walletChainChanged', { detail: chainId }))
    })

    return address
  } catch (error) {
    console.error('连接 MetaMask 失败:', error)

    // 提供更友好的错误提示
    if (error.code === 4001) {
      throw new Error('用户拒绝连接钱包')
    } else if (error.code === -32002) {
      throw new Error('连接请求已提交，请检查 MetaMask')
    } else {
      throw error
    }
  }
}

/**
 * 切换网络到 Polygon Amoy
 */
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
        throw new Error('请手动添加 Polygon Amoy 测试网')
      }
    } else {
      throw switchError
    }
  }
}

/**
 * 获取当前 MetaMask 账户
 */
export const getMetaMaskAccount = async () => {
  if (!isWeb3Supported()) {
    return null
  }

  try {
    const accounts = await window.ethereum.request({
      method: 'eth_accounts'
    })
    return accounts && accounts.length > 0 ? accounts[0] : null
  } catch (error) {
    console.error('获取账户失败:', error)
    return null
  }
}

/**
 * 断开 MetaMask 连接
 */
export const disconnectMetaMask = async () => {
  if (!isWeb3Supported()) {
    return
  }

  try {
    // MetaMask 无法直接断开连接，只能清除本地存储的授权状态
    // 实际上断开连接需要用户手动在 MetaMask 中操作
    console.log('MetaMask 断开连接需要用户在钱包中操作')
    return true
  } catch (error) {
    console.error('断开 MetaMask 失败:', error)
  }
}

/**
 * 初始化 WalletConnect Provider
 */
export const initWalletConnect = async () => {
  try {
    // 防止短时间内重复初始化（5秒内）
    const now = Date.now()
    if (now - lastInitTs < 5000) {
      console.log('⏳ 跳过过快的重复初始化（5秒内）')
      return walletConnectProvider
    }
    lastInitTs = now

    console.log('🔍 开始初始化 WalletConnect...')

    // 动态导入 WalletConnect
    const { EthereumProvider } = await import('@walletconnect/ethereum-provider')

    console.log('✅ WalletConnect 模块加载成功')

    // 检查是否已经有实例
    if (EthereumProvider.instance && EthereumProvider.instance.connected) {
      console.log('✅ EthereumProvider 已连接，使用现有实例')
      walletConnectProvider = EthereumProvider.instance
      return walletConnectProvider
    }

    // 清理旧实例
    if (EthereumProvider.instance) {
      try {
        await EthereumProvider.instance.disconnect()
      } catch (e) {
        console.log('清理旧实例失败:', e)
      }
      EthereumProvider.instance = null
    }

    // 先断开之前的连接
    if (walletConnectProvider) {
      try {
        await walletConnectProvider.disconnect()
      } catch (e) {
        console.log('断开旧连接失败:', e)
      }
    }

    // 创建新的 Provider 实例
    const providerOptions = {
      projectId: PROJECT_ID,
      chains: [80002], // Polygon Amoy 测试网
      showQrModal: true, // 自动显示二维码
      enableNetworkSwitching: false,
      disableProviderPing: true,
      metadata: {
        name: '眼健康平台后台管理',
        description: '全球去中心化眼健康平台后台管理系统',
        url: typeof window !== 'undefined' ? window.location.origin : 'http://localhost:5173',
        icons: ['https://avatars.githubusercontent.com/u/37784886']
      }
    }

    walletConnectProvider = await EthereumProvider.init(providerOptions)

    console.log('✅ WalletConnect Provider 初始化成功')

    // 保存到全局
    if (typeof window !== 'undefined') {
      window.walletConnectProvider = walletConnectProvider
    }

    // 监听连接事件
    walletConnectProvider.on('connect', () => {
      console.log('✅ WalletConnect 已连接')
      isConnecting = false
    })

    walletConnectProvider.on('disconnect', () => {
      console.log('WalletConnect 已断开')
      isConnecting = false
    })

    return walletConnectProvider

  } catch (error) {
    console.error('WalletConnect 初始化失败:', error)
    throw new Error('WalletConnect 初始化失败: ' + error.message)
  }
}

/**
 * 连接 WalletConnect 钱包
 */
export const connectWalletConnect = async () => {
  try {
    if (isConnecting) {
      console.log('⏳ 连接中，请稍候...')
      return
    }

    isConnecting = true

    console.log('🔍 开始连接 WalletConnect...')

    // 初始化 Provider（会自动显示二维码）
    if (!walletConnectProvider) {
      await initWalletConnect()
    }

    // 如果已连接，直接返回
    if (walletConnectProvider.connected) {
      const accounts = walletConnectProvider.accounts
      console.log('✅ 已连接，账户:', accounts)
      isConnecting = false
      return {
        success: true,
        address: accounts[0],
        accounts
      }
    }

    // 发起连接（这会显示二维码）
    console.log('🔍 发起 WalletConnect 连接请求...')
    const accounts = await walletConnectProvider.connect()
    console.log('✅ WalletConnect 连接成功，账户:', accounts)

    isConnecting = false

    return {
      success: true,
      address: accounts[0],
      accounts
    }

  } catch (error) {
    console.error('WalletConnect 连接失败:', error)
    isConnecting = false

    throw new Error(`WalletConnect 连接失败: ${error.message}`)
  }
}

/**
 * 断开 WalletConnect 连接
 */
export const disconnectWalletConnect = async () => {
  try {
    if (!walletConnectProvider) {
      console.log('没有 WalletConnect 连接')
      return
    }

    console.log('🔍 断开 WalletConnect 连接...')

    await walletConnectProvider.disconnect()

    walletConnectProvider = null

    // 清理全局变量
    if (typeof window !== 'undefined') {
      window.walletConnectProvider = null
    }

    console.log('✅ WalletConnect 已断开')

  } catch (error) {
    console.error('断开 WalletConnect 失败:', error)
  }
}

/**
 * 检查 WalletConnect 是否已连接
 */
export const isWalletConnectConnected = () => {
  return walletConnectProvider && walletConnectProvider.connected
}

/**
 * 获取 WalletConnect 当前账户
 */
export const getWalletConnectAccount = () => {
  if (!walletConnectProvider || !walletConnectProvider.connected) {
    return null
  }
  return walletConnectProvider.accounts[0]
}

/**
 * 格式化地址（显示为：0x1234...5678）
 */
export const formatAddress = (address) => {
  if (!address) return ''
  return `${address.slice(0, 6)}...${address.slice(-4)}`
}


