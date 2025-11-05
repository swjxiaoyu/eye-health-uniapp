<template>
  <view class="container">
    <!-- 头部 -->
    <view class="header">
      <view class="header-left" @click="goBack">
        <component :is="renderIcon(ArrowLeft, 32, '#ffffff')" />
      </view>
      <view class="header-content">
        <text class="header-title">眼健康数据管理</text>
        <text class="header-subtitle">区块链加密存储，完全由您掌控</text>
      </view>
      <view class="header-right">
        <view v-if="isConnected" class="wallet-status" @tap="handleDisconnect">
          <component :is="renderIcon(Connection, 20, '#ffffff')" class="wallet-icon" />
          <text class="wallet-text">{{ shortAddress }}</text>
        </view>
        <view v-else class="connect-btn" @tap="connectMetaMask">
          <component :is="renderIcon(Connection, 20, '#ffffff')" class="connect-icon" />
          <text class="connect-text">连接钱包</text>
        </view>
      </view>
    </view>

    <!-- 未连接提示 -->
    <view v-if="!isConnected" class="connect-prompt">
      <view class="prompt-icon-wrapper">
        <component :is="renderIcon(Connection, 120, '#3498db')" />
      </view>
      <text class="prompt-text">请先连接钱包</text>
      <text class="prompt-desc">使用区块链功能需要连接钱包</text>
      <button class="connect-wallet-btn" @click="connectMetaMask">
        <component :is="renderIcon(Connection, 28, '#ffffff')" class="btn-icon" />
        <text class="btn-text">连接钱包</text>
      </button>
    </view>

    <!-- 主要内容 -->
    <view v-else class="main-content">
      <!-- 添加新记录 -->
      <view class="add-record-section">
        <view class="section-header-wrapper">
          <component :is="renderIcon(Plus, 28, '#3498db')" class="section-icon" />
          <text class="section-title">添加新记录</text>
        </view>
        <view class="form-container">
          <view class="form-group">
            <view class="form-label-wrapper">
              <component :is="renderIcon(InfoFilled, 24, '#3498db')" class="label-icon" />
              <text class="form-label">验光单数据</text>
            </view>
            <text class="form-example">例如：左眼-500度，右眼-450度，散光-100度</text>
            <textarea 
              v-model="newRecord.eyeExamData" 
              placeholder="请输入验光单数据"
              class="form-textarea"
              :class="{ error: errors.eyeExamData }"
            />
            <text v-if="errors.eyeExamData" class="error-text">{{ errors.eyeExamData }}</text>
          </view>

          <view class="form-group">
            <view class="form-label-wrapper">
              <component :is="renderIcon(Clock, 24, '#3498db')" class="label-icon" />
              <text class="form-label">日常用眼习惯</text>
            </view>
            <text class="form-example">例如：每天用眼8小时，经常熬夜，长时间看电脑</text>
            <textarea 
              v-model="newRecord.dailyHabits" 
              placeholder="请输入日常用眼习惯"
              class="form-textarea"
              :class="{ error: errors.dailyHabits }"
            />
            <text v-if="errors.dailyHabits" class="error-text">{{ errors.dailyHabits }}</text>
          </view>

          <view class="form-group">
            <view class="form-label-wrapper">
              <component :is="renderIcon(Box, 24, '#3498db')" class="label-icon" />
              <text class="form-label">用药记录</text>
            </view>
            <text class="form-example">例如：叶黄素每日一粒，护眼贴每周使用3次</text>
            <textarea 
              v-model="newRecord.medicationRecord" 
              placeholder="请输入用药记录"
              class="form-textarea"
              :class="{ error: errors.medicationRecord }"
            />
            <text v-if="errors.medicationRecord" class="error-text">{{ errors.medicationRecord }}</text>
          </view>

          <button class="btn-submit" @click="submitRecord" :disabled="isLoading">
            <component :is="renderIcon(Connection, 28, '#ffffff')" class="submit-icon" />
            <text class="submit-text">{{ isLoading ? '提交中...' : '提交到区块链' }}</text>
          </button>
        </view>
      </view>

      <!-- 历史记录 -->
      <view class="records-section">
        <view class="section-header">
          <view class="section-header-wrapper">
            <component :is="renderIcon(Document, 28, '#3498db')" class="section-icon" />
            <text class="section-title">历史记录 ({{ records.length }})</text>
          </view>
          <button class="btn-refresh" @click="loadRecords" :disabled="isLoading">
            <component :is="renderIcon(Refresh, 24, '#3498db')" />
          </button>
        </view>
        
        <view v-if="records.length === 0" class="empty-state">
          <view class="empty-icon-wrapper">
            <component :is="renderIcon(Document, 120, '#ccc')" />
          </view>
          <text class="empty-text">暂无记录，请添加您的第一条眼健康数据</text>
        </view>

        <view v-else class="records-list">
          <view v-for="(record, index) in records" :key="index" class="record-card">
            <view class="record-header">
              <text class="record-number">#{{ index + 1 }}</text>
              <text class="record-time">{{ formatTime(record.timestamp) }}</text>
            </view>

            <view class="record-content">
              <view class="record-item">
                <view class="item-label-wrapper">
                  <component :is="renderIcon(InfoFilled, 20, '#3498db')" class="item-icon" />
                  <text class="item-label">验光单：</text>
                </view>
                <text class="item-value">{{ record.eyeExamData }}</text>
              </view>

              <view class="record-item">
                <view class="item-label-wrapper">
                  <component :is="renderIcon(Clock, 20, '#3498db')" class="item-icon" />
                  <text class="item-label">用眼习惯：</text>
                </view>
                <text class="item-value">{{ record.dailyHabits }}</text>
              </view>

              <view class="record-item">
                <view class="item-label-wrapper">
                  <component :is="renderIcon(Box, 20, '#3498db')" class="item-icon" />
                  <text class="item-label">用药记录：</text>
                </view>
                <text class="item-value">{{ record.medicationRecord }}</text>
              </view>
            </view>

            <view class="record-footer">
              <view class="badge">
                <component :is="renderIcon(Lock, 16, '#3498db')" class="badge-icon" />
                <text class="badge-text">已加密</text>
              </view>
              <view class="badge">
                <component :is="renderIcon(Connection, 16, '#3498db')" class="badge-icon" />
                <text class="badge-text">区块链存储</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 数据授权管理 -->
      <view class="authorization-section">
        <view class="section-header-wrapper">
          <component :is="renderIcon(Lock, 28, '#3498db')" class="section-icon" />
          <text class="section-title">数据授权管理</text>
        </view>
        <text class="section-desc">授权医生或平台访问您的眼健康数据</text>

        <view class="auth-form">
          <input 
            v-model="authAddress" 
            placeholder="输入授权地址（0x...）"
            class="auth-input"
          />
          <view class="auth-buttons">
            <button class="btn-grant" @click="grantAccess" :disabled="!authAddress.trim() || isLoading">
              <component :is="renderIcon(Check, 24, '#ffffff')" class="btn-icon" />
              <text class="btn-text">授权访问</text>
            </button>
            <button class="btn-revoke" @click="revokeAccess" :disabled="!authAddress.trim() || isLoading">
              <component :is="renderIcon(Close, 24, '#ffffff')" class="btn-icon" />
              <text class="btn-text">撤销授权</text>
            </button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, h } from 'vue'
import { connectWallet, formatAddress, formatTimestamp, disconnectWallet, getContract, getSigner, sendTransaction, waitForTransaction } from '@/utils/blockchain'
import { api } from '@/utils/api'
// ElementPlus 图标
import { ArrowLeft, Connection, Plus, InfoFilled, Clock, Box, Document, Refresh, Lock, Check, Close } from '@element-plus/icons-vue'

// 图标渲染函数
const renderIcon = (IconComponent, size = 28, color = '#333') => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: size + 'rpx', 
			height: size + 'rpx',
			color: color
		} 
	})
}

// 响应式数据
const isConnected = ref(false)
const currentAddress = ref('')
const shortAddress = computed(() => {
  if (!currentAddress.value || typeof currentAddress.value !== 'string') {
    return ''
  }
  return formatAddress(currentAddress.value)
})

const isLoading = ref(false)
const newRecord = reactive({
  eyeExamData: '',
  dailyHabits: '',
  medicationRecord: ''
})

const errors = reactive({
  eyeExamData: '',
  dailyHabits: '',
  medicationRecord: ''
})

const records = ref([])
const authAddress = ref('')

// 返回
const goBack = () => {
  uni.navigateBack({
    delta: 1
  })
}

// 连接钱包
const connectMetaMask = async () => {
  try {
    uni.showLoading({ title: '连接中...' })
    
    const address = await connectWallet(true)
    
    if (!address || typeof address !== 'string') {
      throw new Error('获取地址失败')
    }
    
    currentAddress.value = String(address)
    isConnected.value = true
    
    uni.hideLoading()
    uni.showToast({
      title: '连接成功',
      icon: 'success'
    })
    
    // 加载记录
    await loadRecords()
  } catch (error) {
    uni.hideLoading()
    console.error('连接钱包失败:', error)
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
        records.value = []
      }
    }
  })
}

// 提交记录
const submitRecord = async () => {
  // 验证表单
  let isValid = true
  errors.eyeExamData = ''
  errors.dailyHabits = ''
  errors.medicationRecord = ''
  
  if (!newRecord.eyeExamData.trim()) {
    errors.eyeExamData = '请输入验光单数据'
    isValid = false
  }
  
  if (!newRecord.dailyHabits.trim()) {
    errors.dailyHabits = '请输入用眼习惯'
    isValid = false
  }
  
  if (!newRecord.medicationRecord.trim()) {
    errors.medicationRecord = '请输入用药记录'
    isValid = false
  }
  
  if (!isValid) {
    return
  }
  
  isLoading.value = true
  
  try {
    uni.showLoading({ title: '提交中...' })
    
    // 打印提交的数据
    console.log('准备提交的数据:', {
      eyeExamData: newRecord.eyeExamData,
      dailyHabits: newRecord.dailyHabits,
      medicationRecord: newRecord.medicationRecord,
      eyeExamDataLength: newRecord.eyeExamData.length,
      dailyHabitsLength: newRecord.dailyHabits.length,
      medicationRecordLength: newRecord.medicationRecord.length
    })
    
    // 验证 eyeExamData 不能为空（合约要求）
    if (!newRecord.eyeExamData.trim()) {
      uni.hideLoading()
      uni.showToast({
        title: '验光单数据不能为空',
        icon: 'none'
      })
      return
    }
    
    // 获取合约实例
    const contract = await getContract('EyeHealthData', true)
    console.log('合约实例获取成功')
    
    // 发送交易
    const tx = await sendTransaction(
      contract,
      'storeHealthData',
      newRecord.eyeExamData.trim(),
      newRecord.dailyHabits.trim() || '',
      newRecord.medicationRecord.trim() || ''
    )
    
    // 等待交易确认
    const receipt = await waitForTransaction(tx)
    console.log('交易已确认:', receipt.hash)
    
    // 获取用户钱包地址
    const signer = await getSigner()
    const walletAddress = await signer.getAddress()
    
    // 保存到后端数据库
    try {
      await api.health.addBlockchainHealthRecord({
        walletAddress: walletAddress,
        eyeExamData: newRecord.eyeExamData,
        dailyHabits: newRecord.dailyHabits,
        medicationRecord: newRecord.medicationRecord,
        transactionHash: receipt.hash,
        blockNumber: receipt.blockNumber,
        timestamp: Math.floor(Date.now() / 1000)
      })
      console.log('数据已保存到数据库')
    } catch (error) {
      console.error('保存到数据库失败:', error)
      // 即使数据库保存失败，也不影响用户体验
      uni.showToast({
        title: '区块链记录已保存，但数据库同步失败',
        icon: 'none',
        duration: 3000
      })
    }
    
    uni.hideLoading()
    uni.showToast({
      title: '已提交到区块链',
      icon: 'success'
    })
    
    // 清空表单
    newRecord.eyeExamData = ''
    newRecord.dailyHabits = ''
    newRecord.medicationRecord = ''
    
    // 重新加载记录
    await loadRecords()
  } catch (error) {
    console.error('提交记录失败:', error)
    console.error('错误详情:', {
      message: error.message,
      code: error.code,
      name: error.name,
      receipt: error.receipt,
      error
    })
    uni.hideLoading()
    
    let errorMsg = '提交失败'
    if (error.message) {
      if (error.message.includes('user rejected') || error.message.includes('denied')) {
        errorMsg = '您取消了交易'
      } else if (error.message.includes('insufficient funds')) {
        errorMsg = '账户余额不足，无法支付Gas费'
      } else if (error.message.includes('revert') || error.message.includes('execution reverted')) {
        errorMsg = '合约执行失败，可能是数据格式错误'
      } else if (error.code === 'CALL_EXCEPTION' && error.receipt && error.receipt.status === 0) {
        errorMsg = '交易被回滚，请检查数据是否为空或格式是否正确'
      } else {
        errorMsg = error.message
      }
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

// 加载记录
const loadRecords = async () => {
  try {
    isLoading.value = true
    console.log('开始加载记录...')
    
    // 获取合约实例（只读）
    const contract = await getContract('EyeHealthData', false)
    
    // 获取用户地址
    const signer = await getSigner()
    const address = await signer.getAddress()
    console.log('当前用户地址:', address)
    
    // 调用合约方法获取记录
    const userRecords = await contract.getUserHealthRecords(address)
    console.log('从区块链获取到记录:', userRecords.length, '条')
    
    // 格式化记录
    let blockchainRecords = userRecords.map(record => ({
      eyeExamData: record.eyeExamData,
      dailyHabits: record.dailyHabits,
      medicationRecord: record.medicationRecord,
      timestamp: Number(record.timestamp),
      owner: record.owner,
      source: 'blockchain' // 标记来源
    }))
    
    // 尝试从后端数据库加载补充数据
    try {
      const backendResponse = await api.health.getBlockchainHealthRecords()
      if (backendResponse && backendResponse.data) {
        console.log('从数据库获取到记录:', backendResponse.data.length, '条')
        // 将数据库记录转换为统一格式
        const dbRecords = backendResponse.data.map(record => ({
          eyeExamData: record.eyeExamData,
          dailyHabits: record.dailyHabits,
          medicationRecord: record.medicationRecord,
          timestamp: record.timestamp,
          transactionHash: record.transactionHash,
          blockNumber: record.blockNumber,
          source: 'database' // 标记来源
        }))
        // 合并记录，优先使用区块链数据
        records.value = [...blockchainRecords, ...dbRecords]
      } else {
        records.value = blockchainRecords
      }
    } catch (dbError) {
      console.warn('从数据库加载记录失败，仅使用区块链数据:', dbError)
      records.value = blockchainRecords
    }
    
    console.log('记录加载完成，共', records.value.length, '条')
  } catch (error) {
    console.error('加载记录失败:', error)
    
    // 提供更友好的错误提示
    let errorMessage = '加载记录失败'
    if (error.message.includes('请安装MetaMask')) {
      errorMessage = '请先连接钱包'
    } else if (error.message.includes('provider')) {
      errorMessage = '钱包连接错误，请重新连接'
    }
    
    uni.showToast({
      title: errorMessage,
      icon: 'none',
      duration: 3000
    })
  } finally {
    isLoading.value = false
  }
}

// 授权访问
const grantAccess = async () => {
  if (!authAddress.value.trim()) {
    uni.showToast({
      title: '请输入授权地址',
      icon: 'none'
    })
    return
  }
  
  // 验证地址格式
  const address = authAddress.value.trim()
  if (!address.startsWith('0x') || address.length !== 42) {
    uni.showToast({
      title: '无效的钱包地址',
      icon: 'none'
    })
    return
  }
  
  isLoading.value = true
  
  try {
    uni.showLoading({ title: '授权中...' })
    
    const contract = await getContract('EyeHealthData', true)
    console.log('合约实例:', contract)
    
    // 授权7天
    const durationSeconds = 7 * 24 * 60 * 60
    console.log('准备授权，地址:', address, '时长:', durationSeconds)
    
    // 估算 Gas
    let gasEstimate = null
    try {
      gasEstimate = await contract.estimateGas.grantAccess(address, durationSeconds)
      console.log('Gas估算:', gasEstimate.toString())
    } catch (estimateError) {
      console.warn('Gas估算失败:', estimateError)
    }
    
    // 发送交易
    let tx
    if (gasEstimate) {
      // 如果估算成功，添加 20% 缓冲
      tx = await contract.grantAccess(address, durationSeconds, {
        gasLimit: gasEstimate.mul(120).div(100)
      })
    } else {
      // 如果估算失败，直接发送
      tx = await contract.grantAccess(address, durationSeconds)
    }
    
    console.log('交易已发送:', tx.hash)
    
    // 等待交易确认
    const receipt = await waitForTransaction(tx)
    console.log('交易已确认:', receipt)
    
    // 保存授权记录到数据库
    try {
      // 获取用户钱包地址
      const signer = await getSigner()
      const ownerAddress = await signer.getAddress()
      
      // 计算过期时间
      const expireTime = new Date(Date.now() + durationSeconds * 1000)
      
      // 保存到数据库
      await api.health.addBlockchainAuthorization({
        ownerWalletAddress: ownerAddress,
        authorizedAddress: address,
        authorizationType: 'health_data',
        duration: durationSeconds,
        expireTime: expireTime.toISOString(),
        transactionHash: receipt.hash,
        blockNumber: receipt.blockNumber,
        status: 1 // 有效
      })
      console.log('授权记录已保存到数据库')
    } catch (dbError) {
      console.error('保存到数据库失败:', dbError)
      // 即使数据库保存失败，也不影响用户体验
      uni.showToast({
        title: '区块链授权成功，但数据库同步失败',
        icon: 'none',
        duration: 3000
      })
    }
    
    uni.hideLoading()
    uni.showToast({
      title: '授权成功（7天有效期）',
      icon: 'success'
    })
    
    authAddress.value = ''
  } catch (error) {
    console.error('授权失败:', error)
    uni.hideLoading()
    
    let errorMessage = '授权失败'
    if (error.message) {
      if (error.message.includes('user rejected')) {
        errorMessage = '用户取消授权'
      } else if (error.message.includes('insufficient funds')) {
        errorMessage = '余额不足，无法支付Gas费'
      } else if (error.message.includes('revert')) {
        errorMessage = '合约执行失败，请检查地址是否正确'
      } else {
        errorMessage = error.message
      }
    }
    
    uni.showToast({
      title: errorMessage,
      icon: 'none',
      duration: 3000
    })
  } finally {
    isLoading.value = false
  }
}

// 撤销授权
const revokeAccess = async () => {
  if (!authAddress.value.trim()) {
    uni.showToast({
      title: '请输入要撤销的地址',
      icon: 'none'
    })
    return
  }
  
  isLoading.value = true
  
  try {
    uni.showLoading({ title: '撤销中...' })
    
    const contract = await getContract('EyeHealthData', true)
    console.log('准备撤销授权，地址:', authAddress.value.trim())
    
    // 尝试多次发送，逐渐增加 Gas
    let tx = null
    for (let attempt = 1; attempt <= 3; attempt++) {
      try {
        // 估算 Gas
        let gasEstimate = null
        try {
          gasEstimate = await contract.estimateGas.revokeAccess(authAddress.value.trim())
          console.log(`第${attempt}次尝试，Gas估算:`, gasEstimate.toString())
        } catch (estimateError) {
          console.warn(`Gas估算失败（尝试${attempt}）:`, estimateError)
        }
        
        // 发送交易
        if (gasEstimate) {
          // 每次尝试增加更多的 Gas 缓冲
          const buffer = 100 + (attempt * 30) // 首次130%，每次增加30%
          tx = await contract.revokeAccess(authAddress.value.trim(), {
            gasLimit: gasEstimate.mul(buffer).div(100)
          })
        } else {
          // 如果没有估算值，使用一个较大的固定值
          const fixedGas = 50000 + (attempt * 10000) // 首次50000，每次增加10000
          tx = await contract.revokeAccess(authAddress.value.trim(), {
            gasLimit: fixedGas
          })
        }
        
        console.log(`交易已发送（尝试${attempt}）:`, tx.hash)
        break // 成功则跳出循环
      } catch (sendError) {
        console.error(`第${attempt}次尝试失败:`, sendError)
        if (attempt === 3) {
          throw sendError // 如果所有尝试都失败，抛出错误
        }
        // 等待一下再重试
        await new Promise(resolve => setTimeout(resolve, 1000))
      }
    }
    
    if (!tx) {
      throw new Error('无法发送交易')
    }
    
    const receipt = await waitForTransaction(tx)
    console.log('撤销交易已确认:', receipt)
    
    // 更新数据库中的授权状态
    try {
      await api.health.revokeBlockchainAuthorization({
        authorizedAddress: authAddress.value.trim(),
        transactionHash: receipt.hash
      })
      console.log('授权撤销记录已更新到数据库')
    } catch (dbError) {
      console.error('更新数据库失败:', dbError)
      // 即使数据库更新失败，也不影响用户体验
    }
    
    uni.hideLoading()
    uni.showToast({
      title: '撤销成功',
      icon: 'success'
    })
    
    authAddress.value = ''
  } catch (error) {
    console.error('撤销失败:', error)
    uni.hideLoading()
    uni.showToast({
      title: error.message || '撤销失败',
      icon: 'none'
    })
  } finally {
    isLoading.value = false
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  return formatTimestamp(timestamp)
}

// 生命周期
onMounted(async () => {
  console.log('眼健康数据管理页面已加载')
  
  // 检查本地存储是否已经有钱包地址
  const savedWalletAddress = uni.getStorageSync('walletAddress')
  const loginType = uni.getStorageSync('loginType')
  
  if (savedWalletAddress && loginType) {
    console.log('检测到已保存的钱包地址:', savedWalletAddress)
    currentAddress.value = savedWalletAddress
    isConnected.value = true
    
    // 加载记录
    await loadRecords()
  } else {
    console.log('未检测到钱包地址，需要连接钱包')
  }
})
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 头部 */
.header {
  background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
  color: white;
  padding: 50rpx 30rpx 40rpx;
  position: relative;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  box-shadow: 0 4rpx 20rpx rgba(52, 152, 219, 0.2);
}

.header-left {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10rpx);
  transition: all 0.3s ease;
}

.header-left:active {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(0.95);
}

.header-content {
  flex: 1;
  text-align: center;
  padding: 0 20rpx;
}

.header-title {
  font-size: 36rpx;
  font-weight: 600;
  margin-bottom: 8rpx;
  display: block;
}

.header-subtitle {
  font-size: 24rpx;
  opacity: 0.9;
  display: block;
}

.header-right {
  display: flex;
  align-items: center;
}

.connect-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 22rpx;
  color: white;
  padding: 12rpx 24rpx;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 40rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10rpx);
}

.connect-icon {
  flex-shrink: 0;
}

.connect-text {
  font-weight: 500;
}

.wallet-status {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 22rpx;
  color: white;
  padding: 12rpx 24rpx;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 40rpx;
  font-family: monospace;
  backdrop-filter: blur(10rpx);
}

.wallet-icon {
  flex-shrink: 0;
}

.wallet-text {
  font-weight: 500;
}

/* 连接提示 */
.connect-prompt {
  padding: 120rpx 40rpx;
  text-align: center;
}

.prompt-icon-wrapper {
  width: 200rpx;
  height: 200rpx;
  margin: 0 auto 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.6;
}

.prompt-text {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 24rpx;
  display: block;
}

.prompt-desc {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 60rpx;
  display: block;
}

.connect-wallet-btn {
  width: 70%;
  max-width: 500rpx;
  padding: 28rpx;
  background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
  color: white;
  border: none;
  border-radius: 50rpx;
  font-size: 30rpx;
  font-weight: 600;
  box-shadow: 0 8rpx 24rpx rgba(52, 152, 219, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  margin: 0 auto;
}

.btn-icon {
  flex-shrink: 0;
}

.btn-text {
  font-weight: 600;
}

/* 主要内容 */
.main-content {
  padding: 30rpx;
  padding-bottom: 100rpx;
}

/* 添加记录区域 */
.add-record-section,
.records-section,
.authorization-section {
  background: white;
  border-radius: 30rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.section-header-wrapper {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 30rpx;
}

.section-icon {
  flex-shrink: 0;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.section-desc {
  font-size: 24rpx;
  color: #666;
  margin-bottom: 30rpx;
  display: block;
  line-height: 1.6;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.btn-refresh {
  padding: 12rpx 20rpx;
  background: rgba(52, 152, 219, 0.1);
  border: none;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.btn-refresh:active {
  background: rgba(52, 152, 219, 0.2);
  transform: scale(0.95);
}

.form-container {
  display: flex;
  flex-direction: column;
  gap: 30rpx;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-label-wrapper {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.label-icon {
  flex-shrink: 0;
}

.form-label {
  font-weight: 600;
  color: #333;
  font-size: 28rpx;
}

.form-example {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 16rpx;
  display: block;
  line-height: 1.5;
}

.form-textarea {
  width: 100%;
  min-height: 180rpx;
  padding: 24rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 16rpx;
  font-size: 28rpx;
  background-color: #fafafa;
  box-sizing: border-box;
  transition: all 0.3s ease;
}

.form-textarea:focus {
  border-color: #3498db;
  background-color: white;
  box-shadow: 0 0 0 4rpx rgba(52, 152, 219, 0.1);
}

.form-textarea.error {
  border-color: #e74c3c;
}

.error-text {
  font-size: 22rpx;
  color: #e74c3c;
  margin-top: 12rpx;
  display: block;
}

.btn-submit {
  background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
  color: white;
  border: none;
  padding: 28rpx;
  border-radius: 50rpx;
  font-size: 28rpx;
  font-weight: 600;
  box-shadow: 0 8rpx 24rpx rgba(52, 152, 219, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  margin-top: 20rpx;
  transition: all 0.3s ease;
}

.btn-submit:active {
  transform: translateY(1rpx);
  box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
}

.btn-submit:disabled {
  opacity: 0.6;
  transform: none;
}

.submit-icon {
  flex-shrink: 0;
}

.submit-text {
  font-weight: 600;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80rpx 0;
}

.empty-icon-wrapper {
  width: 200rpx;
  height: 200rpx;
  margin: 0 auto 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.4;
}

.empty-text {
  font-size: 26rpx;
  color: #999;
  font-weight: 500;
}

/* 记录列表 */
.records-list {
  display: flex;
  flex-direction: column;
  gap: 30rpx;
  width: 100%;
}

.record-card {
  border: 2rpx solid #e0e0e0;
  border-radius: 20rpx;
  padding: 30rpx;
  background: white;
  transition: all 0.3s ease;
  overflow: hidden;
  width: 100%;
  box-sizing: border-box;
}

.record-card:active {
  transform: translateY(-2rpx);
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 15rpx;
  border-bottom: 1rpx solid #e0e0e0;
  width: 100%;
  flex-wrap: wrap;
  gap: 12rpx;
}

.record-number {
  font-weight: 600;
  color: #3498db;
  font-size: 28rpx;
  flex-shrink: 0;
}

.record-time {
  color: #999;
  font-size: 24rpx;
  flex-shrink: 0;
  white-space: nowrap;
}

.record-content {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 20rpx;
  width: 100%;
}

.record-item {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  width: 100%;
  overflow: hidden;
}

.record-footer {
  display: flex;
  gap: 15rpx;
  flex-wrap: wrap;
}

.item-label-wrapper {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 8rpx;
  flex-shrink: 0;
}

.item-icon {
  flex-shrink: 0;
}

.item-label {
  color: #333;
  font-size: 26rpx;
  font-weight: 600;
  flex-shrink: 0;
}

.item-value {
  color: #666;
  font-size: 24rpx;
  line-height: 1.6;
  word-break: break-all;
  word-wrap: break-word;
  overflow-wrap: break-word;
  white-space: pre-wrap;
  max-width: 100%;
  overflow: hidden;
  display: block;
}

.badge {
  background: rgba(52, 152, 219, 0.1);
  color: #3498db;
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  font-size: 22rpx;
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-weight: 500;
  flex-shrink: 0;
}

.badge-icon {
  flex-shrink: 0;
}

.badge-text {
  font-weight: 500;
  white-space: nowrap;
}

/* 授权表单 */
.auth-form {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.auth-input {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #ecf0f1;
  border-radius: 12rpx;
  font-size: 28rpx;
  background-color: #f8f9fa;
}

.auth-buttons {
  display: flex;
  gap: 20rpx;
}

.btn-grant,
.btn-revoke {
  flex: 1;
  padding: 24rpx;
  border: none;
  border-radius: 12rpx;
  font-size: 26rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  transition: all 0.3s ease;
}

.btn-grant {
  background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
  color: white;
}

.btn-grant:active {
  transform: translateY(1rpx);
  box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.3);
}

.btn-revoke {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
}

.btn-revoke:active {
  transform: translateY(1rpx);
  box-shadow: 0 2rpx 8rpx rgba(231, 76, 60, 0.3);
}
</style>

