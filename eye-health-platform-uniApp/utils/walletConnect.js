/**
 * WalletConnect 服务
 * 用于连接移动端钱包
 * 参考 sleep-walletconnect-master 项目实现
 */

// WalletConnect 项目 ID
const PROJECT_ID = '4744cac4136b8c3cd7d65c4d9c9821ab'

// 支持的链 - Polygon Amoy 测试网
const POLYGON_AMOY_CHAIN_ID = 80002

// 全局变量
let walletConnectProvider = null
let isConnecting = false
let lastInitTs = 0
let qrModal = null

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
    
    // 动态导入 WalletConnect 和 QR Modal
    const { EthereumProvider } = await import('@walletconnect/ethereum-provider')
    
    console.log('✅ WalletConnect 模块加载成功')

    // 仅在 H5 环境加载 QR Modal
    if (typeof window !== 'undefined') {
      try {
        // 尝试导入 @reown/appkit 的 QR Modal
        const { AppKit } = await import('@reown/appkit')
        qrModal = AppKit
        console.log('✅ @reown/appkit QR Modal 加载成功')
      } catch (error) {
        console.log('⚠️ @reown/appkit 导入失败，将尝试其他方式:', error.message)
      }
    }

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
    // 注意：WalletConnect v2 需要 @reown/appkit 来显示 QR modal
    const providerOptions = {
      projectId: PROJECT_ID,
      chains: [POLYGON_AMOY_CHAIN_ID],
      showQrModal: true, // 自动显示二维码
      enableNetworkSwitching: false,
      disableProviderPing: true,
      metadata: {
        name: '全球去中心化眼健康平台',
        description: '眼健康数据管理和区块链溯源平台',
        url: typeof window !== 'undefined' ? window.location.origin : 'http://localhost:5173',
        icons: ['https://avatars.githubusercontent.com/u/37784886']
      }
    }

    // 如果成功导入了 @reown/appkit，添加配置
    if (qrModal) {
      providerOptions.qrModalOptions = {
        // 使用默认配置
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
      try {
        // 尝试关闭二维码弹窗
        if (walletConnectProvider?.modal?.closeModal) {
          walletConnectProvider.modal.closeModal()
        }
      } catch (e) {
        // 忽略关闭错误
      }
    })

    walletConnectProvider.on('disconnect', () => {
      console.log('WalletConnect 已断开')
      isConnecting = false
    })

    return walletConnectProvider

  } catch (error) {
    console.error('WalletConnect 初始化失败:', error)
    // 如果错误是关于 @reown/appkit，给出更友好的提示
    if (error.message && error.message.includes('@reown/appkit')) {
      throw new Error('需要安装 @reown/appkit 包以支持二维码功能')
    }
    throw new Error('WalletConnect初始化失败: ' + error.message)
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
 * 检查是否已连接
 */
export const isWalletConnectConnected = () => {
  return walletConnectProvider && walletConnectProvider.connected
}

/**
 * 获取当前账户
 */
export const getWalletConnectAccount = () => {
  if (!walletConnectProvider || !walletConnectProvider.connected) {
    return null
  }
  return walletConnectProvider.accounts[0]
}

/**
 * 获取 WalletConnect Provider
 */
export const getWalletConnectProvider = () => {
  return walletConnectProvider
}

