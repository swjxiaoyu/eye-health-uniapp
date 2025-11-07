/**
 * 钱包连接工具（适配 uniApp）
 * 整合三种登录方式：
 * 1. 手机钱包登录（WalletConnect）- 使用 Web3Modal v2
 * 2. 浏览器钱包登录（注入式钱包，如 MetaMask）
 * 3. 嵌入式钱包登录（本地钱包）
 */

import { walletStore } from './wallet-store.js'
import { NETWORK_CONFIG, WALLETCONNECT_PROJECT_ID, SUPPORTED_CHAINS } from './wallet-config.js'

// Web3Modal v2 + Wagmi 相关导入（仅在 H5 环境）
let wagmiConfig = null
let ethereumClient = null
let web3modalInstance = null

// 动态导入 Web3Modal（仅在 H5 环境）
async function ensureWalletConnectInitialized() {
  // #ifndef H5
  throw new Error('WalletConnect 仅在 H5 环境下可用')
  // #endif
  
  // #ifdef H5
  if (web3modalInstance) return
  if (!WALLETCONNECT_PROJECT_ID) throw new Error('未配置 WalletConnect ProjectId (VITE_WALLETCONNECT_PROJECT_ID)')
  
  try {
    // 动态导入 Web3Modal 和 Wagmi
    const wagmiCore = await import('@wagmi/core')
    const { configureChains, createConfig, getAccount, connect, disconnect } = wagmiCore
    const wagmiSignMessage = wagmiCore.signMessage
    const { Web3Modal } = await import('@web3modal/html')
    const { EthereumClient, w3mConnectors, w3mProvider } = await import('@web3modal/ethereum')
    
    function buildChains() {
      return SUPPORTED_CHAINS.map(c => ({
        id: c.id,
        name: c.name,
        network: c.network || c.name?.toLowerCase(),
        nativeCurrency: c.nativeCurrency || { name: 'ETH', symbol: 'ETH', decimals: 18 },
        rpcUrls: { 
          default: { 
            http: Array.isArray(c.rpcUrls?.default?.http) ? c.rpcUrls.default.http : [c.rpcUrls?.default?.http || 'https://ethereum.publicnode.com'].filter(Boolean)
          },
          public: {
            http: Array.isArray(c.rpcUrls?.default?.http) ? c.rpcUrls.default.http : [c.rpcUrls?.default?.http || 'https://ethereum.publicnode.com'].filter(Boolean)
          }
        },
        blockExplorers: c.blockExplorers || { default: { name: 'Etherscan', url: 'https://etherscan.io' } },
        contracts: c.contracts || {}
      }))
    }
    
    const chains = buildChains()
    console.log('[wallet] 初始化链配置:', chains)
    
    // 验证链配置
    if (!chains || chains.length === 0) {
      throw new Error('链配置为空')
    }
    
    const { publicClient } = configureChains(chains, [ 
      w3mProvider({ projectId: WALLETCONNECT_PROJECT_ID }) 
    ])
    
    if (!publicClient) {
      throw new Error('publicClient 初始化失败')
    }
    
    const connectors = w3mConnectors({ 
      projectId: WALLETCONNECT_PROJECT_ID, 
      chains,
      version: '2'
    })
    
    if (!connectors || connectors.length === 0) {
      throw new Error('连接器初始化失败')
    }
    
    wagmiConfig = createConfig({ 
      autoConnect: false,
      publicClient, 
      connectors
    })
    
    ethereumClient = new EthereumClient(wagmiConfig, chains)
    
    if (!ethereumClient) {
      throw new Error('EthereumClient 创建失败')
    }
    
    // 找到 Polygon Amoy 测试网作为默认链
    const amoyChain = chains.find(c => c.id === 80002)
    const defaultChain = amoyChain || chains.find(c => c.id === 137) || chains[0]
    
    console.log('[wallet] 设置默认链:', defaultChain?.name, defaultChain?.id)
    
    web3modalInstance = new Web3Modal({
      projectId: WALLETCONNECT_PROJECT_ID,
      themeMode: 'light',
      enableAccountView: true,
      enableNetworkView: true,
      defaultChain: defaultChain,
      enableExplorer: false
    }, ethereumClient)
    
    if (!web3modalInstance) {
      throw new Error('Web3Modal 创建失败')
    }
    
    console.log('[wallet] WalletConnect 初始化完成')
    
    // 注意：不再在初始化时清除缓存，允许用户保持连接状态
    // 只有在用户主动点击登录时才会清除缓存（在 connectWalletConnect 中处理）
    
    // 保存到全局变量，供后续使用
    window.wagmiConfig = wagmiConfig
    window.web3modalInstance = web3modalInstance
    window.ethereumClient = ethereumClient
    window.getAccount = getAccount
    window.wagmiDisconnect = disconnect
    window.wagmiSignMessage = wagmiSignMessage
    
  } catch (error) {
    console.error('[wallet] WalletConnect 初始化失败:', error)
    
    // 检测 WebSocket 连接错误
    const errorMsg = error.message || error.toString() || ''
    if (errorMsg.includes('Socket stalled') || errorMsg.includes('WebSocket')) {
      window.lastWalletConnectError = errorMsg
      throw new Error('WalletConnect 初始化失败：WebSocket 连接被阻止。\n\n这通常是由于网络限制导致的。请尝试：\n1. 检查网络连接\n2. 关闭 VPN 或代理\n3. 切换到其他网络\n4. 使用浏览器钱包（MetaMask）登录')
    }
    
    wagmiConfig = null
    ethereumClient = null
    web3modalInstance = null
    throw error
  }
  // #endif
}

class WalletConnection {
  constructor() {
    this.mode = null // 'walletconnect' | 'injected' | 'embedded'
    this.currentAddress = null
  }

  /**
   * 检查是否支持浏览器钱包（注入式钱包）
   */
  async isInjectedWalletAvailable() {
    // #ifdef H5
    return typeof window !== 'undefined' && typeof window.ethereum !== 'undefined'
    // #endif
    // #ifndef H5
    return false
    // #endif
  }

  /**
   * 连接浏览器钱包（注入式钱包，如 MetaMask）
   */
  async connectInjected() {
    // #ifdef H5
    if (!(await this.isInjectedWalletAvailable())) {
      throw new Error('请安装 MetaMask 钱包扩展')
    }

    try {
      // 切换到正确的网络
      await this.switchNetwork()

      // 请求连接钱包
      const accounts = await window.ethereum.request({
        method: 'eth_requestAccounts'
      })

      if (!accounts || accounts.length === 0) {
        throw new Error('用户拒绝连接钱包')
      }

      const address = accounts[0].toLowerCase()
      this.mode = 'injected'
      this.currentAddress = address

      console.log('✅ 浏览器钱包连接成功:', address)
      return address
    } catch (error) {
      console.error('连接浏览器钱包失败:', error)
      if (error.code === 4001) {
        throw new Error('用户拒绝连接钱包')
      }
      throw error
    }
    // #endif
    // #ifndef H5
    throw new Error('浏览器钱包仅在 H5 环境下可用')
    // #endif
  }

  /**
   * 连接手机钱包（WalletConnect）- 使用 Web3Modal v2
   */
  async connectWalletConnect() {
    // #ifndef H5
    throw new Error('WalletConnect 仅在 H5 环境下可用')
    // #endif
    
    // #ifdef H5
    try {
      await ensureWalletConnectInitialized()
      
      if (!web3modalInstance) {
        throw new Error('Web3Modal 未初始化')
      }
      
      if (!wagmiConfig) {
        throw new Error('Wagmi 配置未初始化')
      }
      
      const { getAccount, disconnect } = await import('@wagmi/core')
      
      // 强制断开之前的连接，确保每次都需要重新扫码和选择钱包
      try {
        const current = getAccount()
        if (current?.isConnected) {
          console.log('[wallet] 检测到现有连接，先断开:', current.address)
          await disconnect()
          // 等待断开完成
          await new Promise(resolve => setTimeout(resolve, 500))
        }
      } catch (e) {
        console.log('[wallet] 检查现有连接时出错（可能是首次连接）:', e)
      }
      
      // 无论是否有现有连接，都清除缓存，确保每次登录都显示钱包选择界面
      // #ifdef H5
      try {
        if (typeof window !== 'undefined' && window.localStorage) {
          console.log('[wallet] 清除 WalletConnect 缓存，确保每次登录都显示钱包选择界面')
          window.localStorage.removeItem('walletconnect')
          window.localStorage.removeItem('walletconnect@2')
          const wagmiKeys = Object.keys(window.localStorage).filter(key => 
            key.startsWith('wagmi') || key.startsWith('wc@')
          )
          wagmiKeys.forEach(key => {
            window.localStorage.removeItem(key)
          })
          console.log('[wallet] 缓存已清除，用户需要重新选择钱包')
        }
      } catch (e) {
        console.log('[wallet] 清除缓存时出错:', e)
      }
      // #endif
      
      console.log('[wallet] 开启 WalletConnect Modal')
      try { 
        web3modalInstance?.openModal?.()
        console.log('[wallet] 📱 请使用手机钱包扫描二维码并确认连接')
      } catch (error) {
        console.warn('[wallet] 打开 Modal 失败:', error)
      }
      
      const start = Date.now()
      const timeout = 90000 // 90秒超时
      let checkCount = 0
      
      return await new Promise((resolve, reject) => {
        const timer = setInterval(async () => {
          checkCount++

          try {
            let wagmiState
            try {
              wagmiState = getAccount()
            } catch (getAccountError) {
              console.warn(`[wallet] 连接检查 ${checkCount} - getAccount() 失败:`, getAccountError)
              if (getAccountError.message?.includes('Cannot convert undefined or null to object')) {
                clearInterval(timer)
                console.error('[wallet] 检测到致命的对象转换错误')
                try { web3modalInstance?.closeModal?.() } catch {}
                reject(new Error('钱包连接出现内部错误，请刷新页面重试'))
                return
              }
              return
            }

            const { address, isConnected, isConnecting, connector } = wagmiState || {}
            const normalizedAddress = address?.toLowerCase()

            // 更详细的日志输出
            if (checkCount % 10 === 0 || isConnected || normalizedAddress || (checkCount <= 5)) {
              console.log(`[wallet] 连接检查 ${checkCount}: connected=${isConnected}, connecting=${isConnecting}, address=${normalizedAddress || '等待中...'}, connector=${connector?.name || connector?.id || '未找到'}`)
              
              // 如果连接中但一直没有 connector，提供提示
              if (isConnecting && !connector && checkCount > 10) {
                console.warn(`[wallet] ⚠️ 连接进行中但未找到连接器，请确认：\n1. 已在手机上打开钱包应用\n2. 已扫描二维码\n3. 已在手机上确认连接`)
              }
            }
            
            // 如果连接进行中但超过一定时间没有进展，提供用户提示
            if (isConnecting && !connector && checkCount === 15) {
              console.warn('[wallet] ⚠️ 连接时间较长，请确认：\n1. 已在手机上打开钱包应用\n2. 已扫描二维码\n3. 已在手机上确认连接')
            }

            if (isConnected && normalizedAddress) {
              clearInterval(timer)
              this.mode = 'walletconnect'
              this.currentAddress = normalizedAddress
              console.log('[wallet] ✅ WalletConnect 连接成功:', normalizedAddress)
              try { web3modalInstance?.closeModal?.() } catch {}
              
              // 连接成功后，立即切换到 Polygon Amoy 测试网
              try {
                // 等待 WalletConnect 内部状态稳定
                await new Promise(resolve => setTimeout(resolve, 1000))
                
                const account = getAccount()
                const chainId = account?.chain?.id
                const targetChainId = 80002 // Polygon Amoy
                console.log('[wallet] 当前链ID:', chainId, '目标链ID:', targetChainId)
                
                if (chainId && chainId !== targetChainId) {
                  console.log('[wallet] 网络不匹配，尝试切换到 Polygon Amoy...')
                  uni.showLoading({ title: '切换到 Polygon Amoy 测试网...', mask: false })
                  
                  try {
                    const provider = await Promise.resolve(connector?.getProvider?.())
                    if (provider && provider.request) {
                      // 先尝试切换网络
                      try {
                        await provider.request({
                          method: 'wallet_switchEthereumChain',
                          params: [{ chainId: '0x13882' }] // Polygon Amoy
                        })
                        console.log('[wallet] ✅ 网络切换成功')
                        uni.hideLoading()
                        uni.showToast({
                          title: '已切换到 Polygon Amoy 测试网',
                          icon: 'success',
                          duration: 2000
                        })
                        // 网络切换后，再等待一段时间让状态稳定
                        await new Promise(resolve => setTimeout(resolve, 1000))
                      } catch (switchError) {
                        // 如果网络不存在，尝试添加网络
                        if (switchError.code === 4902 || switchError.message?.includes('Unrecognized chain')) {
                          console.log('[wallet] 网络不存在，尝试添加 Polygon Amoy 测试网...')
                          await provider.request({
                            method: 'wallet_addEthereumChain',
                            params: [{
                              chainId: '0x13882',
                              chainName: 'Polygon Amoy Testnet',
                              nativeCurrency: {
                                name: 'MATIC',
                                symbol: 'MATIC',
                                decimals: 18
                              },
                              rpcUrls: ['https://rpc-amoy.polygon.technology/'],
                              blockExplorerUrls: ['https://amoy.polygonscan.com/']
                            }]
                          })
                          console.log('[wallet] ✅ 网络添加成功')
                          uni.hideLoading()
                          uni.showToast({
                            title: '已添加并切换到 Polygon Amoy 测试网',
                            icon: 'success',
                            duration: 2000
                          })
                        } else {
                          uni.hideLoading()
                          // 忽略 WalletConnect 内部的 defaultChain 错误
                          if (!switchError.message?.includes('defaultChain') && 
                              !switchError.message?.includes('Cannot set properties of undefined') &&
                              !switchError.message?.includes('Invalid Id')) {
                            console.warn('[wallet] 网络切换失败（可能需要在手机钱包中手动切换）:', switchError.message)
                            uni.showModal({
                              title: '网络切换提示',
                              content: '请在手机钱包中手动切换到 Polygon Amoy 测试网，否则交易可能失败。',
                              showCancel: false,
                              confirmText: '我知道了'
                            })
                          }
                        }
                      }
                    } else {
                      uni.hideLoading()
                      console.warn('[wallet] 无法获取 provider，请在手机钱包中手动切换网络')
                      uni.showModal({
                        title: '网络切换提示',
                        content: '请在手机钱包中手动切换到 Polygon Amoy 测试网，否则交易可能失败。',
                        showCancel: false,
                        confirmText: '我知道了'
                      })
                    }
                  } catch (networkError) {
                    uni.hideLoading()
                    // 忽略 WalletConnect 内部的错误
                    if (!networkError.message?.includes('defaultChain') && 
                        !networkError.message?.includes('Cannot set properties of undefined') &&
                        !networkError.message?.includes('Invalid Id')) {
                      console.warn('[wallet] 网络检查失败:', networkError)
                      uni.showModal({
                        title: '网络切换提示',
                        content: '请在手机钱包中手动切换到 Polygon Amoy 测试网，否则交易可能失败。',
                        showCancel: false,
                        confirmText: '我知道了'
                      })
                    }
                  }
                } else if (chainId === targetChainId) {
                  console.log('[wallet] ✅ 已连接到正确的网络（Polygon Amoy）')
                } else {
                  console.warn('[wallet] ⚠️ 无法获取链ID，请在手机钱包中确认网络')
                }
              } catch (error) {
                console.warn('[wallet] 网络切换检查失败:', error)
              }
              
              resolve(normalizedAddress)
              return
            }
            
            // 如果连接长时间处于 connecting 状态但没有 connector，可能是用户没有完成连接
            if (isConnecting && !connector && checkCount > 30) {
              clearInterval(timer)
              console.error('[wallet] ❌ 连接超时：连接进行中但未找到连接器')
              try { web3modalInstance?.closeModal?.() } catch {}
              reject(new Error('连接超时：请在手机上完成以下步骤：\n1. 打开钱包应用\n2. 扫描二维码\n3. 确认连接\n\n如果已经完成，请尝试刷新页面重试'))
              return
            }
            
            // 检测连接失败（连接状态变为 false 且没有连接中）
            if (!isConnected && !isConnecting && checkCount > 20) {
              clearInterval(timer)
              console.error('[wallet] ❌ WalletConnect 连接失败：无法连接到中继服务器')
              try { web3modalInstance?.closeModal?.() } catch {}
              
              // 检测 WebSocket 连接错误
              const isWebSocketError = document.querySelector('body')?.textContent?.includes('Socket stalled') || 
                                       window.lastWalletConnectError?.includes('Socket stalled')
              
              if (isWebSocketError) {
                reject(new Error('无法连接到 WalletConnect 服务器（WebSocket 连接失败）。\n\n可能的原因：\n1. 网络防火墙阻止了 WebSocket 连接\n2. 公司/学校网络限制\n3. VPN 或代理配置问题\n\n解决方案：\n1. 检查网络连接是否正常\n2. 尝试关闭 VPN 或代理\n3. 切换到其他网络（如手机热点）\n4. 联系网络管理员开放 WebSocket 连接\n5. 或使用浏览器钱包（MetaMask）登录'))
              } else {
                reject(new Error('无法连接到 WalletConnect 服务器，请检查网络连接'))
              }
              return
            }
            
            if (Date.now() - start > timeout) {
              clearInterval(timer)
              console.error('[wallet] ❌ WalletConnect 连接超时（90秒）')
              try { web3modalInstance?.closeModal?.() } catch {}
              reject(new Error('连接超时，请重试'))
              return
            }
          } catch (error) {
            console.error(`[wallet] 连接检查 ${checkCount} 出错:`, error)
            
            // 保存错误信息供后续检测使用
            if (error.message?.includes('Socket stalled') || error.toString().includes('Socket stalled')) {
              window.lastWalletConnectError = error.message || error.toString()
            }
            
            if (error.message?.includes('Cannot convert undefined or null to object')) {
              clearInterval(timer)
              console.error('[wallet] 检测到致命的对象转换错误')
              try { web3modalInstance?.closeModal?.() } catch {}
              reject(new Error('钱包连接出现内部错误，请刷新页面重试'))
              return
            }
            
            // 检测 WebSocket 连接错误
            if (error.message?.includes('Socket stalled') || error.toString().includes('Socket stalled')) {
              clearInterval(timer)
              console.error('[wallet] ❌ WebSocket 连接失败')
              try { web3modalInstance?.closeModal?.() } catch {}
              reject(new Error('无法连接到 WalletConnect 服务器（WebSocket 连接失败）。\n\n可能的原因：\n1. 网络防火墙阻止了 WebSocket 连接\n2. 公司/学校网络限制\n3. VPN 或代理配置问题\n\n解决方案：\n1. 检查网络连接是否正常\n2. 尝试关闭 VPN 或代理\n3. 切换到其他网络（如手机热点）\n4. 联系网络管理员开放 WebSocket 连接\n5. 或使用浏览器钱包（MetaMask）登录'))
              return
            }
            
            if (checkCount > 30) {
              clearInterval(timer)
              console.error('[wallet] 连接过程中持续出错，放弃连接')
              try { web3modalInstance?.closeModal?.() } catch {}
              reject(new Error('连接过程中出现错误，请重试'))
              return
            }
          }
        }, 1000)
      })
    } catch (error) {
      console.error('WalletConnect 连接失败:', error)
      throw error
    }
    // #endif
  }

  /**
   * 使用嵌入式钱包登录（需要先解锁）
   * @param {string} password - 钱包密码
   */
  async connectEmbedded(password) {
    if (!password) {
      throw new Error('请输入钱包密码')
    }

    try {
      // 解锁钱包
      const address = await walletStore.unlock(password)
      this.mode = 'embedded'
      this.currentAddress = address.toLowerCase()

      console.log('✅ 嵌入式钱包解锁成功:', address)
      return address
    } catch (error) {
      console.error('解锁嵌入式钱包失败:', error)
      throw error
    }
  }

  /**
   * 自动连接（优先注入式，失败则使用 WalletConnect）
   */
  async connect(prefer = 'auto') {
    if (prefer === 'walletconnect') {
      return await this.connectWalletConnect()
    } else if (prefer === 'injected') {
      try {
        return await this.connectInjected()
      } catch (error) {
        console.warn('注入式连接失败，回退 WalletConnect:', error.message)
        return await this.connectWalletConnect()
      }
    } else {
      // auto: 优先注入式，失败则 WalletConnect
      if (await this.isInjectedWalletAvailable()) {
        try {
          return await this.connectInjected()
        } catch (error) {
          console.warn('注入式连接失败，回退 WalletConnect:', error.message)
          return await this.connectWalletConnect()
        }
      } else {
        return await this.connectWalletConnect()
      }
    }
  }

  /**
   * 切换网络
   */
  async switchNetwork() {
    // #ifdef H5
    if (!(await this.isInjectedWalletAvailable())) {
      return
    }

    try {
      await window.ethereum.request({
        method: 'wallet_switchEthereumChain',
        params: [{ chainId: NETWORK_CONFIG.chainId }]
      })
    } catch (switchError) {
      // 如果网络不存在，添加网络
      if (switchError.code === 4902) {
        try {
          await window.ethereum.request({
            method: 'wallet_addEthereumChain',
            params: [NETWORK_CONFIG]
          })
        } catch (addError) {
          console.error('添加网络失败:', addError)
          throw new Error('请手动添加 Polygon Amoy 测试网')
        }
      } else {
        throw switchError
      }
    }
    // #endif
  }

  /**
   * 签名消息
   * @param {string} message - 要签名的消息
   * @returns {Promise<string>} 签名
   */
  async signMessage(message) {
    if (!this.currentAddress) {
      throw new Error('钱包未连接')
    }

    if (this.mode === 'embedded') {
      // 嵌入式钱包签名
      return await walletStore.signMessage(message)
    } else if (this.mode === 'injected') {
      // #ifdef H5
      // 注入式钱包签名
      return await window.ethereum.request({
        method: 'personal_sign',
        params: [message, this.currentAddress]
      })
      // #endif
      // #ifndef H5
      throw new Error('注入式钱包仅在 H5 环境下可用')
      // #endif
    } else if (this.mode === 'walletconnect') {
      // #ifdef H5
      // WalletConnect 签名 - 使用 Wagmi（完全按照 eye-health-v2.0 的实现）
      try {
        await ensureWalletConnectInitialized()
        const { signMessage: wagmiSignMessage, getAccount } = await import('@wagmi/core')
        
        // 确保 wagmi 状态已同步（添加短暂延迟）
        await new Promise(resolve => setTimeout(resolve, 300))
        
        // 获取账户信息（完全按照 eye-health-v2.0 的方式）
        const { address, isConnected } = getAccount()
        if (!isConnected || !address) {
          throw new Error('WalletConnect 未连接')
        }
        
        // 直接使用 wagmiSignMessage（完全按照 eye-health-v2.0 的实现）
        return await wagmiSignMessage({ message })
      } catch (error) {
        console.error('WalletConnect 签名失败:', error)
        throw error
      }
      // #endif
      // #ifndef H5
      throw new Error('WalletConnect 仅在 H5 环境下可用')
      // #endif
    } else {
      throw new Error('未知的钱包连接模式')
    }
  }

  /**
   * 断开连接
   */
  async disconnect() {
    // #ifdef H5
    if (this.mode === 'walletconnect') {
      // WalletConnect 断开 - 使用 Wagmi
      try {
        await ensureWalletConnectInitialized()
        const { disconnect } = await import('@wagmi/core')
        await disconnect()
        console.log('[wallet] WalletConnect 断开成功')
      } catch (e) {
        console.warn('[wallet] WalletConnect 断开失败:', e)
      } finally {
        try { web3modalInstance?.closeModal?.() } catch {}
        
        // 清除浏览器 localStorage 中的 WalletConnect 缓存
        try {
          if (typeof window !== 'undefined' && window.localStorage) {
            // 清除 WalletConnect v1 和 v2 的缓存
            window.localStorage.removeItem('walletconnect')
            window.localStorage.removeItem('walletconnect@2')
            // 清除 Wagmi 的缓存
            const wagmiKeys = Object.keys(window.localStorage).filter(key => 
              key.startsWith('wagmi') || key.startsWith('wc@')
            )
            wagmiKeys.forEach(key => {
              window.localStorage.removeItem(key)
            })
            console.log('[wallet] ✅ WalletConnect 浏览器缓存已清除')
          }
        } catch (error) {
          console.warn('[wallet] 清除 WalletConnect 浏览器缓存失败:', error)
        }
      }
    } else if (this.mode === 'injected') {
      // 注入式钱包：移除事件监听器即可
      if (window.ethereum) {
        window.ethereum.removeAllListeners('accountsChanged')
      }
    }
    // #endif
    
    if (this.mode === 'embedded') {
      // 嵌入式钱包：锁定
      walletStore.lock()
    }

    this.mode = null
    this.currentAddress = null
    console.log('🔌 钱包已断开')
  }

  /**
   * 获取当前钱包地址
   */
  getCurrentAddress() {
    return this.currentAddress
  }

  /**
   * 获取钱包类型
   */
  getWalletType() {
    return this.mode
  }

  /**
   * 获取当前账户（兼容性方法，用于 refund-request.vue）
   */
  async getCurrentAccount() {
    return this.currentAddress
  }

  /**
   * 检查 WalletConnect 是否已连接（兼容性方法）
   */
  isWalletConnectConnected() {
    return this.mode === 'walletconnect' && !!this.currentAddress
  }
}

// 创建单例
export const walletConnection = new WalletConnection()

// 兼容性导出函数（用于 refund-request.vue）
export const getWalletConnectAccount = async () => {
  if (walletConnection.mode === 'walletconnect' && walletConnection.currentAddress) {
    return walletConnection.currentAddress
  }
  
  // #ifdef H5
  try {
    await ensureWalletConnectInitialized()
    const { getAccount } = await import('@wagmi/core')
    const account = getAccount()
    if (account.isConnected && account.address) {
      return account.address.toLowerCase()
    }
  } catch (error) {
    console.warn('获取 WalletConnect 账户失败:', error)
  }
  // #endif
  
  return null
}

export const isWalletConnectConnected = () => {
  return walletConnection.isWalletConnectConnected()
}
