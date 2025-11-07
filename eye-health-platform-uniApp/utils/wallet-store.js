/**
 * 嵌入式钱包 Store
 * 适配 uniApp 环境
 * 参考 eye-health-v2.0/eye-front/src/stores/wallet.js
 */

import { Wallet } from 'ethers'

const STORAGE_KEY_ENC = 'embeddedWallet.enc.v1'
const STORAGE_KEY_META = 'embeddedWallet.meta.v1'
const AUTO_LOCK_MINUTES = 15 // 自动锁定时间（分钟）

function nowTs() {
  return Date.now()
}

// 获取存储的值
function getStorage(key) {
  try {
    const value = uni.getStorageSync(key)
    return value || null
  } catch (error) {
    console.error('读取存储失败:', error)
    return null
  }
}

// 设置存储的值
function setStorage(key, value) {
  try {
    uni.setStorageSync(key, value)
  } catch (error) {
    console.error('写入存储失败:', error)
  }
}

// 移除存储
function removeStorage(key) {
  try {
    uni.removeStorageSync(key)
  } catch (error) {
    console.error('删除存储失败:', error)
  }
}

class WalletStore {
  constructor() {
    this.encryptedJson = getStorage(STORAGE_KEY_ENC)
    this.meta = null
    try {
      const metaStr = getStorage(STORAGE_KEY_META)
      this.meta = metaStr ? JSON.parse(metaStr) : null
    } catch (error) {
      this.meta = null
    }
    this.address = null
    this.unlocked = false
    this._wallet = null
    this._autoLockTimer = null
    this.lastUnlockTs = null
    this.creating = false
    this.unlocking = false
    this.tempMnemonic = null
  }

  // 检查是否有加密的钱包
  get hasEncrypted() {
    return !!this.encryptedJson
  }

  // 检查是否已解锁
  get isUnlocked() {
    return this.unlocked && !!this._wallet
  }

  // 获取钱包地址
  get walletAddress() {
    return this.address || this.meta?.address || null
  }

  // 设置自动锁定定时器
  _setAutoLockTimer() {
    if (this._autoLockTimer) {
      clearTimeout(this._autoLockTimer)
    }
    this._autoLockTimer = setTimeout(() => {
      this.lock()
    }, AUTO_LOCK_MINUTES * 60 * 1000)
  }

  // 持久化存储
  _persist() {
    if (this.encryptedJson) {
      setStorage(STORAGE_KEY_ENC, this.encryptedJson)
    }
    if (this.meta) {
      setStorage(STORAGE_KEY_META, JSON.stringify(this.meta))
    }
  }

  /**
   * 创建并加密钱包
   * @param {string} password - 密码
   * @param {object} options - 选项 { withMnemonic: true }
   * @returns {Promise<string>} 钱包地址
   */
  async createAndEncrypt(password, { withMnemonic = true } = {}) {
    if (this.creating) {
      return this.meta?.address
    }
    if (!password) {
      throw new Error('需要密码来创建并加密钱包')
    }
    if (this.encryptedJson) {
      return this.meta?.address
    }

    try {
      this.creating = true

      // 生成随机钱包
      let wallet
      let mnemonicPhrase = null
      if (withMnemonic) {
        wallet = Wallet.createRandom()
        mnemonicPhrase = wallet.mnemonic?.phrase || null
      } else {
        wallet = Wallet.createRandom()
      }

      // 加密钱包
      const enc = await wallet.encrypt(password)

      // 保存加密的 keystore
      this.encryptedJson = enc
      this.address = wallet.address.toLowerCase()
      this.meta = {
        address: this.address,
        version: '1',
        hasMnemonic: !!mnemonicPhrase
      }
      this.tempMnemonic = mnemonicPhrase

      // 持久化
      this._persist()

      console.log('✅ 钱包创建成功:', this.address)
      return this.address
    } catch (error) {
      console.error('创建钱包失败:', error)
      throw new Error('创建钱包失败: ' + error.message)
    } finally {
      this.creating = false
    }
  }

  /**
   * 解锁钱包
   * @param {string} password - 密码
   * @returns {Promise<string>} 钱包地址
   */
  async unlock(password) {
    if (this.unlocking) {
      throw new Error('正在解锁中，请稍候')
    }
    if (!this.encryptedJson) {
      throw new Error('请先创建或导入钱包')
    }
    if (!password) {
      throw new Error('请输入密码')
    }

    try {
      this.unlocking = true

      // 解密钱包
      const wallet = await Wallet.fromEncryptedJson(this.encryptedJson, password)

      this._wallet = wallet
      this.address = wallet.address.toLowerCase()
      this.unlocked = true
      this.lastUnlockTs = nowTs()

      // 设置自动锁定定时器
      this._setAutoLockTimer()

      console.log('✅ 钱包解锁成功:', this.address)
      return this.address
    } catch (error) {
      console.error('解锁失败:', error)
      if (error.message && error.message.includes('invalid password')) {
        throw new Error('密码错误')
      }
      throw new Error('解锁失败: ' + error.message)
    } finally {
      this.unlocking = false
    }
  }

  /**
   * 锁定钱包
   */
  lock() {
    if (this._autoLockTimer) {
      clearTimeout(this._autoLockTimer)
      this._autoLockTimer = null
    }

    this._wallet = null
    this.unlocked = false
    this.lastUnlockTs = null

    console.log('🔒 钱包已锁定')
  }

  /**
   * 从助记词恢复钱包
   * @param {string} mnemonic - 助记词
   * @param {string} password - 密码
   * @param {object} options - 选项 { overwrite: false }
   * @returns {Promise<string>} 钱包地址
   */
  async restoreFromMnemonic(mnemonic, password, { overwrite = false } = {}) {
    if (!mnemonic || !password) {
      throw new Error('助记词和密码不能为空')
    }

    if (this.encryptedJson && !overwrite) {
      throw new Error('钱包已存在，请先清除或使用 overwrite: true')
    }

    try {
      // 从助记词创建钱包
      const wallet = Wallet.fromPhrase(mnemonic.trim())

      // 加密钱包
      const enc = await wallet.encrypt(password)

      // 保存
      this.encryptedJson = enc
      this.address = wallet.address.toLowerCase()
      this.meta = {
        address: this.address,
        version: '1',
        hasMnemonic: true
      }

      // 持久化
      this._persist()

      console.log('✅ 钱包恢复成功:', this.address)
      return this.address
    } catch (error) {
      console.error('恢复钱包失败:', error)
      throw new Error('恢复钱包失败: ' + error.message)
    }
  }

  /**
   * 签名消息
   * @param {string} message - 要签名的消息
   * @returns {Promise<string>} 签名
   */
  async signMessage(message) {
    if (!this.isUnlocked || !this._wallet) {
      throw new Error('钱包未解锁，请先解锁')
    }

    try {
      const signature = await this._wallet.signMessage(message)
      
      // 更新最后解锁时间，重置自动锁定定时器
      this.lastUnlockTs = nowTs()
      this._setAutoLockTimer()

      return signature
    } catch (error) {
      console.error('签名失败:', error)
      throw new Error('签名失败: ' + error.message)
    }
  }

  /**
   * 清除所有数据
   */
  clearAll() {
    this.lock()
    this.encryptedJson = null
    this.meta = null
    this.address = null
    this.tempMnemonic = null
    removeStorage(STORAGE_KEY_ENC)
    removeStorage(STORAGE_KEY_META)
  }
}

// 创建单例
export const walletStore = new WalletStore()

