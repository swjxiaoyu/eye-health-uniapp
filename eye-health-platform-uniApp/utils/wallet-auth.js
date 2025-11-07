/**
 * 钱包登录认证 API
 * 挑战-签名机制
 */

import { request } from './api.js'
import { walletConnection } from './wallet-connection-uniapp.js'

/**
 * 获取钱包登录挑战
 * @param {string} walletAddress - 钱包地址
 * @returns {Promise<{challenge: string, timestamp: number, nonce: string}>}
 */
export async function getWalletChallenge(walletAddress) {
  try {
    const response = await request({
      url: '/auth/wallet/challenge',
      method: 'POST',
      data: { walletAddress },
      loading: false
    })

    const data = response.data || response
    return {
      challenge: data.challenge || data.message || `Sign this message to login: ${Date.now()}`,
      timestamp: data.timestamp || Date.now(),
      nonce: data.nonce || ''
    }
  } catch (error) {
    console.error('获取挑战失败:', error)
    // 如果后端还未实现，返回模拟数据
    const challenge = `Sign this message to login: ${Date.now()}`
    return {
      challenge,
      timestamp: Date.now(),
      nonce: ''
    }
  }
}

/**
 * 钱包登录（挑战-签名机制）
 * @param {string} walletAddress - 钱包地址
 * @param {string} signature - 签名
 * @param {string} message - 挑战消息
 * @param {number} timestamp - 时间戳
 * @returns {Promise<{accessToken: string, user: object}>}
 */
export async function walletLogin(walletAddress, signature, message, timestamp) {
  try {
    const response = await request({
      url: '/auth/wallet/login',
      method: 'POST',
      data: {
        walletAddress,
        signature,
        message,
        timestamp
      },
      loading: false
    })

    const data = response.data || response
    return {
      accessToken: data.accessToken || data.token || data,
      refreshToken: data.refreshToken,
      expiresIn: data.expiresIn,
      user: data.user || {
        userId: data.userId,
        walletAddress: data.walletAddress || walletAddress,
        nickname: data.nickname,
        avatar: data.avatar
      }
    }
  } catch (error) {
    console.error('钱包登录失败:', error)
    throw error
  }
}

/**
 * 使用钱包登录（完整流程）
 * @param {string} prefer - 偏好连接方式：'walletconnect' | 'injected' | 'embedded' | 'auto'
 * @param {string} password - 嵌入式钱包密码（仅当 prefer === 'embedded' 时需要）
 * @returns {Promise<{accessToken: string, user: object}>}
 */
export async function loginWithWallet(prefer = 'auto', password = null) {
  try {
    let walletAddress

    // 1. 根据偏好连接钱包
    if (prefer === 'embedded') {
      if (!password) {
        throw new Error('嵌入式钱包需要密码')
      }
      walletAddress = await walletConnection.connectEmbedded(password)
    } else {
      walletAddress = await walletConnection.connect(prefer)
    }

    // 2. 等待网络切换稳定（如果进行了网络切换）
    await new Promise(resolve => setTimeout(resolve, 2000))

    // 3. 获取挑战
    const challengeData = await getWalletChallenge(walletAddress)
    const challenge = challengeData.challenge || challengeData.message || `Sign this message to login: ${Date.now()}`
    const timestamp = challengeData.timestamp

    console.log('获取到 Challenge:', challenge)

    // 4. 签名挑战（添加重试机制）
    // 显示签名 loading（连接钱包时已经完成，现在可以显示 loading）
    uni.showLoading({ title: '请确认签名...', mask: false })
    
    let signature = null
    let retryCount = 0
    const maxRetries = 3
    while (!signature && retryCount < maxRetries) {
      try {
        signature = await walletConnection.signMessage(challenge)
        console.log('签名成功')
        break
      } catch (error) {
        retryCount++
        const errorMsg = error.message || error.toString() || ''
        const isRetryableError = 
          errorMsg.includes('Invalid Id') || 
          errorMsg.includes('UnknownRpcError') ||
          errorMsg.includes('Cannot read properties of undefined') ||
          errorMsg.includes('网络连接不稳定')
        
        if (isRetryableError) {
          console.warn(`签名失败（可能是网络状态未稳定），重试 ${retryCount}/${maxRetries}...`, error)
          if (retryCount < maxRetries) {
            // 等待时间递增：2秒、4秒、6秒
            await new Promise(resolve => setTimeout(resolve, 2000 * retryCount))
          } else {
            throw new Error('签名失败：网络状态未稳定，请稍后重试。如果问题持续，请尝试刷新页面或重新连接钱包')
          }
        } else {
          throw error
        }
      }
    }

    // 5. 调用登录接口
    uni.hideLoading()
    uni.showLoading({ title: '登录中...', mask: true })
    
    const response = await walletLogin(walletAddress, signature, challenge, timestamp)
    
    uni.hideLoading()

    // 6. 保存登录信息
    uni.setStorageSync('token', response.accessToken)
    uni.setStorageSync('userInfo', response.user)
    uni.setStorageSync('walletAddress', walletAddress)
    uni.setStorageSync('loginType', walletConnection.getWalletType())

    console.log('✅ 钱包登录成功:', response.user)

    return response
  } catch (error) {
    console.error('钱包登录失败:', error)
    uni.hideLoading() // 确保错误时也隐藏 loading
    throw error
  }
}

