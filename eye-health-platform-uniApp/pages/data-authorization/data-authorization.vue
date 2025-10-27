<template>
  <view class="container">
    <!-- 头部 -->
    <view class="header">
      <text class="back-btn" @click="goBack">‹</text>
      <view class="header-content">
        <text class="header-title">数据授权管理</text>
        <text class="header-subtitle">区块链访问控制</text>
      </view>
      <text v-if="isConnected" class="wallet-status" @click="handleDisconnect">
        {{ shortAddress }}
      </text>
      <text v-else class="connect-btn" @click="connectMetaMask">连接钱包</text>
    </view>

    <!-- 连接提示 -->
    <view v-if="!isConnected" class="connect-prompt">
      <view class="prompt-icon">🔗</view>
      <text class="prompt-text">请先连接MetaMask钱包</text>
      <text class="prompt-desc">管理数据授权需要连接钱包</text>
      <button class="connect-wallet-btn" @click="connectMetaMask">连接钱包</button>
    </view>

    <!-- 主要内容 -->
    <view v-else class="main-content">
      <!-- 授权表单 -->
      <view class="auth-section">
        <text class="section-title">添加授权</text>
        <text class="section-desc">授权地址可以访问您的眼健康数据</text>
        
        <view class="form-group">
          <text class="input-label">授权地址</text>
          <input 
            v-model="authorizeAddress" 
            placeholder="0x..." 
            class="input-field"
            :class="{ error: errors.address }"
          />
          <text v-if="errors.address" class="error-text">{{ errors.address }}</text>
        </view>

        <view class="form-group">
          <text class="input-label">授权时长</text>
          <picker 
            :value="durationIndex" 
            :range="durations" 
            range-key="label"
            @change="selectDuration"
            class="picker-field"
          >
            <view class="picker-value">
              {{ durations[durationIndex].label }}
            </view>
          </picker>
        </view>

        <button 
          class="grant-btn" 
          @click="handleGrant" 
          :disabled="!authorizeAddress.trim() || isLoading"
        >
          {{ isLoading ? '处理中...' : '✓ 授权访问' }}
        </button>
      </view>

      <!-- 我的授权列表 -->
      <view class="authorized-list">
        <text class="section-title">已授权地址</text>
        <text class="section-desc">以下地址可以访问您的数据</text>

        <view v-if="authorizedList.length === 0" class="empty-state">
          <text class="empty-icon">📋</text>
          <text class="empty-text">暂无授权记录</text>
        </view>

        <view v-else class="authorized-items">
          <view 
            v-for="(item, index) in authorizedList" 
            :key="index" 
            class="authorized-item"
          >
            <view class="item-header">
              <text class="item-address">{{ item.address ? formatAddress(item.address) : '无效地址' }}</text>
              <view class="item-badges">
                <text v-if="item.isExpired" class="badge expired">已过期</text>
                <text v-else class="badge active">有效</text>
              </view>
            </view>
            
            <view class="item-info">
              <text class="info-label">到期时间</text>
              <text class="info-value">{{ safeFormatTimestamp(item.expiry) }}</text>
            </view>

            <view class="item-actions">
              <button class="revoke-btn" @click="handleRevoke(item.address)" :disabled="!item.address">
                ✗ 撤销授权
              </button>
            </view>
          </view>
        </view>
      </view>

      <!-- 区块链说明 -->
      <view class="info-section">
        <text class="info-title">ℹ️ 区块链数据授权</text>
        <text class="info-text">• 数据存储在区块链上，完全由您掌控</text>
        <text class="info-text">• 您可以随时授权或撤销访问权限</text>
        <text class="info-text">• 授权信息不可篡改，永久记录</text>
        <text class="info-text">• 授权后数据可安全共享给医生或AI分析</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { 
  connectWallet, 
  disconnectWallet, 
  formatAddress, 
  formatTimestamp,
  grantHealthDataAccess,
  revokeHealthDataAccess,
  checkAccessPermission,
  isWeb3Supported
} from '../../utils/blockchain'
import { api } from '../../utils/api.js'

// 状态
const isConnected = ref(false)
const currentAddress = ref('')
const authorizeAddress = ref('')
const durationIndex = ref(2) // 默认7天
const isLoading = ref(false)
const errors = ref({ address: '' })
const authorizedList = ref([])

// 授权时长选项
const durations = [
  { label: '1天', value: 1 },
  { label: '3天', value: 3 },
  { label: '7天', value: 7 },
  { label: '30天', value: 30 },
  { label: '90天', value: 90 },
  { label: '永久', value: 999999 }
]

// 计算属性
const shortAddress = computed(() => {
  if (!currentAddress.value || typeof currentAddress.value !== 'string') {
    return ''
  }
  return formatAddress(currentAddress.value)
})

// 安全的格式化时间戳
const safeFormatTimestamp = (timestamp) => {
  if (!timestamp) {
    return '未知'
  }
  
  try {
    // 如果是字符串日期格式（如 "2024-01-01T00:00:00Z"）
    const date = new Date(timestamp)
    
    // 检查日期是否有效
    if (isNaN(date.getTime())) {
      return '未知'
    }
    
    // 如果是有效日期，直接格式化
    if (typeof timestamp === 'string' && timestamp.includes('-')) {
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 如果是数字时间戳，先转换
    const num = Number(timestamp)
    if (isNaN(num) || num <= 0) {
      return '未知'
    }
    return formatTimestamp(timestamp)
  } catch (error) {
    console.error('格式化时间戳失败:', error)
    return '未知'
  }
}

// 连接钱包
const connectMetaMask = async () => {
  try {
    if (!isWeb3Supported()) {
      uni.showToast({
        title: '请安装MetaMask钱包',
        icon: 'none'
      })
      return
    }

    const address = await connectWallet(true)
    if (!address || typeof address !== 'string') {
      throw new Error('获取地址失败')
    }
    
    currentAddress.value = String(address)
    isConnected.value = true
    
    uni.showToast({
      title: '连接成功',
      icon: 'success'
    })
    
    // 连接成功后加载授权列表
    await loadAuthorizedList()
  } catch (error) {
    console.error('连接失败:', error)
    uni.showToast({
      title: error.message || '连接失败',
      icon: 'none'
    })
  }
}

// 断开连接
const handleDisconnect = async () => {
  uni.showModal({
    title: '确认断开',
    content: '确定要断开钱包连接吗？',
    success: async (res) => {
      if (res.confirm) {
        await disconnectWallet()
        isConnected.value = false
        currentAddress.value = ''
      }
    }
  })
}

// 选择授权时长
const selectDuration = (e) => {
  durationIndex.value = e.detail.value
}

// 授权访问
const handleGrant = async () => {
  // 验证地址
  if (!authorizeAddress.value.trim()) {
    errors.value.address = '请输入授权地址'
    return
  }

  if (!authorizeAddress.value.startsWith('0x') || authorizeAddress.value.length !== 42) {
    errors.value.address = '请输入有效的以太坊地址'
    return
  }

  // 检查是否连接钱包
  if (!isConnected.value) {
    uni.showToast({
      title: '请先连接钱包',
      icon: 'none'
    })
    return
  }
  
  // 检查是否授权给自己
  if (authorizeAddress.value.toLowerCase() === currentAddress.value.toLowerCase()) {
    uni.showToast({
      title: '不能授权给自己',
      icon: 'none'
    })
    return
  }
  
  // 检查是否已经授权过这个地址
  const alreadyAuthorized = authorizedList.value.find(item => 
    item.address.toLowerCase() === authorizeAddress.value.toLowerCase()
  )
  
  if (alreadyAuthorized && !alreadyAuthorized.isExpired) {
    uni.showToast({
      title: '该地址已经授权过',
      icon: 'none'
    })
    return
  }

  isLoading.value = true

  try {
    const durationSeconds = durations[durationIndex.value].value * 24 * 60 * 60

    uni.showLoading({
      title: '处理中...',
      mask: true
    })

    console.log('开始授权，地址:', authorizeAddress.value.trim())
    console.log('时长:', durationSeconds)

    const result = await grantHealthDataAccess(
      authorizeAddress.value.trim(),
      durationSeconds
    )

    uni.hideLoading()

    uni.showToast({
      title: '授权成功',
      icon: 'success'
    })

    // 清空表单
    authorizeAddress.value = ''
    errors.value.address = ''

    // 刷新授权列表
    await loadAuthorizedList()

  } catch (error) {
    uni.hideLoading()
    console.error('授权失败:', error)
    console.error('错误详情:', {
      message: error.message,
      code: error.code,
      name: error.name,
      receipt: error.receipt
    })
    
    let errorMsg = '授权失败'
    if (error.message) {
      errorMsg = error.message
      // 处理常见的ethers错误
      if (error.message.includes('user rejected') || error.message.includes('denied transaction')) {
        errorMsg = '用户拒绝了交易'
      } else if (error.message.includes('insufficient funds')) {
        errorMsg = '账户余额不足，请确保钱包有足够的测试币'
      } else if (error.message.includes('revert') || error.message.includes('execution reverted')) {
        errorMsg = '智能合约执行失败，可能是重复授权或参数错误'
      } else if (error.message.includes('could not coalesce') || error.message.includes('Internal JSON-RPC error')) {
        errorMsg = '网络错误，请检查 MetaMask 连接或切换网络'
      } else if (error.message.includes('Invalid address')) {
        errorMsg = '无效的地址格式'
      } else if (error.message.includes('out of gas')) {
        errorMsg = 'Gas 不足，请重试'
      }
    }
    
    // 如果是 Gas 相关错误，提供更详细的提示
    if (error.code === 'UNPREDICTABLE_GAS_LIMIT' || error.code === -32000) {
      errorMsg = 'Gas 估算失败，请确保账户有足够的测试币'
    }
    
    // 如果是交易被回滚的错误
    if (error.code === 'CALL_EXCEPTION' || error.name === 'ContractTransactionReceiptError') {
      errorMsg = '交易被回滚，可能该地址已经授权过，请查看已授权列表并先撤销'
    }
    
    uni.showToast({
      title: errorMsg,
      icon: 'none',
      duration: 3000
    })
  } finally {
    isLoading.value = false
  }
}

// 撤销授权
const handleRevoke = (address) => {
  uni.showModal({
    title: '确认撤销',
    content: `确定要撤销对 ${formatAddress(address)} 的授权吗？`,
    success: async (res) => {
      if (res.confirm) {
        await revokeAuthorization(address)
      }
    }
  })
}

// 执行撤销授权
const revokeAuthorization = async (address) => {
  // 检查是否连接钱包
  if (!isConnected.value) {
    uni.showToast({
      title: '请先连接钱包',
      icon: 'none'
    })
    return
  }
  
  isLoading.value = true

  try {
    uni.showLoading({
      title: '处理中...',
      mask: true
    })

    console.log('开始撤销授权，地址:', address)

    // 1. 先在区块链上撤销授权
    const result = await revokeHealthDataAccess(address)
    
    console.log('区块链撤销成功，交易哈希:', result.transactionHash)
    
    // 2. 更新后端数据库（标记为已撤销）
    if (result && result.transactionHash) {
      // 找到对应的授权记录
      const authorization = authorizedList.value.find(item => item.address === address)
      
      if (authorization && authorization.transactionHash) {
        console.log('更新数据库授权记录...')
        
        try {
          await api.health.revokeBlockchainAuthorization({
            authorizedAddress: address,
            transactionHash: result.transactionHash
          })
          console.log('数据库更新成功')
        } catch (dbError) {
          console.error('数据库更新失败:', dbError)
          // 数据库更新失败不影响成功消息
        }
      }
    }

    uni.hideLoading()

    uni.showToast({
      title: '撤销成功',
      icon: 'success'
    })

    // 刷新授权列表
    await loadAuthorizedList()

  } catch (error) {
    uni.hideLoading()
    console.error('撤销失败:', error)
    
    let errorMsg = '撤销失败'
    if (error.message) {
      errorMsg = error.message
      // 处理常见的ethers错误
      if (error.message.includes('user rejected') || error.message.includes('denied transaction')) {
        errorMsg = '用户拒绝了交易'
      } else if (error.message.includes('insufficient funds')) {
        errorMsg = '账户余额不足，请确保钱包有足够的测试币'
      } else if (error.message.includes('revert') || error.message.includes('execution reverted')) {
        errorMsg = '智能合约执行失败，可能是重复授权或参数错误'
      } else if (error.message.includes('could not coalesce') || error.message.includes('Internal JSON-RPC error')) {
        errorMsg = '网络错误，请检查 MetaMask 连接或切换网络'
      } else if (error.message.includes('Invalid address')) {
        errorMsg = '无效的地址格式'
      } else if (error.message.includes('out of gas')) {
        errorMsg = 'Gas 不足，请重试'
      }
    }
    
    // 如果是 Gas 相关错误，提供更详细的提示
    if (error.code === 'UNPREDICTABLE_GAS_LIMIT' || error.code === -32000) {
      errorMsg = 'Gas 估算失败，请确保账户有足够的测试币'
    }
    
    uni.showToast({
      title: errorMsg,
      icon: 'none',
      duration: 3000
    })
  } finally {
    isLoading.value = false
  }
}

// 加载授权列表
const loadAuthorizedList = async () => {
  try {
    console.log('开始加载授权列表...')
    
    // 调用后端API获取授权列表
    const response = await api.health.getBlockchainAuthorizations()
    
    console.log('获取授权列表响应:', response)
    console.log('响应数据结构:', JSON.stringify(response, null, 2))
    
    if (response && response.data) {
      const data = response.data
      
      // 处理不同的数据结构
      const list = Array.isArray(data) ? data : []
      
      // 确保每个元素都有必要的字段
      authorizedList.value = list.map(item => {
        console.log('处理授权项:', item)
        
        // 处理字段名映射（后端返回 authorizedAddress 而不是 address）
        const address = item.address || item.authorizedAddress || item.granteeAddress || ''
        const expiryTime = item.expireTime || item.expiryTime || item.expiry || ''
        
        console.log('原始过期时间:', expiryTime)
        
        // 判断是否过期
        let isExpired = false
        if (expiryTime) {
          try {
            const expiryDate = new Date(expiryTime)
            const now = new Date()
            isExpired = expiryDate < now
            console.log('过期时间解析:', expiryDate, '当前时间:', now, '是否过期:', isExpired)
          } catch (e) {
            console.error('解析过期时间失败:', e)
          }
        }
        
        return {
          address: address,
          expiry: expiryTime,  // 保留原始字符串
          isExpired: isExpired,
          grantor: item.grantor || item.ownerWalletAddress || '',
          timestamp: item.timestamp || item.createdTime || Date.now(),
          transactionHash: item.transactionHash || '',
          status: item.status
        }
      })
      
      console.log('授权列表处理完成, 数量:', authorizedList.value.length)
      console.log('授权列表内容:', authorizedList.value)
    } else {
      console.warn('获取授权列表失败，返回空数组')
      authorizedList.value = []
    }
  } catch (error) {
    console.error('加载授权列表失败:', error)
    console.error('错误详情:', error.message)
    authorizedList.value = []
  }
}

// 返回
const goBack = () => {
  uni.navigateBack()
}

// 页面加载
onMounted(async () => {
  console.log('数据授权管理页面已加载')
  
  // 检查本地存储是否已经有钱包地址
  const savedWalletAddress = uni.getStorageSync('walletAddress')
  const loginType = uni.getStorageSync('loginType')
  
  if (savedWalletAddress && loginType) {
    // 用户已通过钱包登录，直接使用保存的钱包地址
    console.log('检测到已保存的钱包地址:', savedWalletAddress)
    console.log('登录类型:', loginType)
    
    currentAddress.value = savedWalletAddress
    isConnected.value = true
    
    uni.showToast({
      title: '使用已登录钱包',
      icon: 'success',
      duration: 1500
    })
    
    // 加载授权列表
    await loadAuthorizedList()
  } else {
    // 没有保存的钱包地址，需要连接钱包
    console.log('未检测到钱包地址，需要连接钱包')
  }
})
</script>

<style scoped>
.container {
  min-height: 100vh;
  background: linear-gradient(135deg, #27ae60 0%, #1e8449 100%);
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 40rpx 30rpx 30rpx;
}

.back-btn, .connect-btn {
  font-size: 50rpx;
  color: white;
  font-weight: 300;
}

.header-content {
  flex: 1;
  text-align: center;
}

.header-title {
  display: block;
  font-size: 36rpx;
  color: white;
  font-weight: bold;
}

.header-subtitle {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 10rpx;
}

.wallet-status {
  font-size: 24rpx;
  color: white;
  padding: 10rpx 20rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 30rpx;
}

.connect-prompt {
  padding: 100rpx 60rpx;
  text-align: center;
}

.prompt-icon {
  font-size: 100rpx;
  margin-bottom: 30rpx;
}

.prompt-text {
  display: block;
  font-size: 32rpx;
  color: white;
  margin-bottom: 20rpx;
}

.prompt-desc {
  display: block;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 40rpx;
}

.connect-wallet-btn {
  background: white;
  color: #667eea;
  border: none;
  padding: 20rpx 60rpx;
  border-radius: 50rpx;
  font-size: 28rpx;
  font-weight: bold;
}

.main-content {
  background: #f5f5f5;
  border-radius: 40rpx 40rpx 0 0;
  padding: 30rpx;
  min-height: calc(100vh - 200rpx);
}

.auth-section, .authorized-list, .info-section {
  background: white;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
}

.section-title {
  display: block;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.section-desc {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 30rpx;
}

.form-group {
  margin-bottom: 30rpx;
}

.input-label {
  display: block;
  font-size: 26rpx;
  color: #333;
  margin-bottom: 15rpx;
}

.input-field, .picker-field {
  width: 100%;
  padding: 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 15rpx;
  font-size: 28rpx;
  background: #f9f9f9;
}

.input-field.error {
  border-color: #ff4444;
}

.error-text {
  display: block;
  font-size: 22rpx;
  color: #ff4444;
  margin-top: 10rpx;
}

.picker-value {
  padding: 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 15rpx;
  font-size: 28rpx;
  background: #f9f9f9;
}

.grant-btn {
  width: 100%;
  background: linear-gradient(135deg, #27ae60 0%, #1e8449 100%);
  color: white;
  border: none;
  padding: 25rpx;
  border-radius: 15rpx;
  font-size: 28rpx;
  font-weight: bold;
}

.grant-btn:disabled {
  opacity: 0.5;
}

.empty-state {
  text-align: center;
  padding: 80rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 20rpx;
}

.empty-text {
  display: block;
  font-size: 26rpx;
  color: #999;
}

.authorized-items {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.authorized-item {
  border: 2rpx solid #e0e0e0;
  border-radius: 15rpx;
  padding: 25rpx;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.item-address {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  font-family: monospace;
}

.item-badges {
  display: flex;
  gap: 10rpx;
}

.badge {
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 22rpx;
}

.badge.active {
  background: #d4edda;
  color: #155724;
}

.badge.expired {
  background: #f8d7da;
  color: #721c24;
}

.item-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.info-label {
  font-size: 24rpx;
  color: #999;
}

.info-value {
  font-size: 24rpx;
  color: #333;
}

.item-actions {
  margin-top: 20rpx;
}

.revoke-btn {
  width: 100%;
  background: #ff4444;
  color: white;
  border: none;
  padding: 15rpx;
  border-radius: 15rpx;
  font-size: 26rpx;
}

.info-section {
  background: #f0f4ff;
}

.info-title {
  display: block;
  font-size: 28rpx;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 20rpx;
}

.info-text {
  display: block;
  font-size: 24rpx;
  color: #666;
  line-height: 1.8;
  margin-bottom: 15rpx;
}
</style>

