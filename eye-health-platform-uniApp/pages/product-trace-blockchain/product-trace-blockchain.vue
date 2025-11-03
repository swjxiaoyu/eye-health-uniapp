<template>
  <view class="container">
    <!-- 头部 -->
    <view class="header">
      <text class="back-btn" @click="goBack">‹</text>
      <view class="header-content">
        <text class="header-title">产品溯源</text>
        <text class="header-subtitle">区块链真伪验证</text>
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
      <text class="prompt-desc">使用区块链功能需要连接钱包</text>
      <button class="connect-wallet-btn" @click="connectMetaMask">连接钱包</button>
    </view>

    <!-- 主要内容 -->
    <view v-else class="main-content">
      <!-- 扫码区域 -->
      <view class="scan-area">
        <view class="scan-box" @click="startScan">
          <view class="scan-icon-wrapper">
            <view class="qr-code-icon">
              <view class="qr-code-corner tl"></view>
              <view class="qr-code-corner tr"></view>
              <view class="qr-code-corner bl"></view>
              <view class="qr-code-corner br"></view>
            </view>
          </view>
          <text class="scan-hint">点击扫码</text>
        </view>
        <text class="scan-text">扫描产品二维码或手动输入验证码</text>
        <!-- #ifdef H5 -->
        <button class="scan-btn-main" @click="startScan">
          📷 使用摄像头扫描
        </button>
        <!-- #endif -->
        <!-- #ifndef H5 -->
        <button class="scan-btn-main" @click="startScan">
          📷 打开摄像头
        </button>
        <!-- #endif -->
      </view>

      <!-- 手动输入 -->
      <view class="manual-input">
        <text class="input-title">手动输入验证码</text>
        <view class="input-group">
          <text class="input-label">产品验证码</text>
          <input 
            v-model="verificationCode" 
            placeholder="请输入产品验证码" 
            class="input-field"
            :class="{ error: errors.code }"
          />
          <text v-if="errors.code" class="error-text">{{ errors.code }}</text>
        </view>
        <button class="verify-btn" @click="verifyProduct" :disabled="!verificationCode.trim() || isLoading">
          {{ isLoading ? '验证中...' : '区块链验证' }}
        </button>
      </view>

      <!-- 验证结果 -->
      <view v-if="traceabilityResult" class="traceability-result">
        <view class="result-header">
          <view class="result-icon" :class="{ verified: traceabilityResult.isVerified }">
            <text>{{ traceabilityResult.isVerified ? '✓' : '✗' }}</text>
          </view>
          <view class="result-info">
            <text class="result-title">{{ traceabilityResult.isVerified ? '区块链验证通过' : '验证失败' }}</text>
            <text class="result-subtitle">{{ traceabilityResult.message }}</text>
          </view>
        </view>

        <view v-if="traceabilityResult.isVerified" class="trace-info">
          <text class="trace-title">区块链溯源信息</text>
          <view class="trace-item">
            <text class="trace-label">产品名称</text>
            <text class="trace-value">{{ traceabilityResult.productName }}</text>
          </view>
          <view class="trace-item">
            <text class="trace-label">生产日期</text>
            <text class="trace-value">{{ traceabilityResult.productionDate }}</text>
          </view>
          <view class="trace-item">
            <text class="trace-label">批次号</text>
            <text class="trace-value">{{ traceabilityResult.batchNumber }}</text>
          </view>
          <view class="trace-item">
            <text class="trace-label">生产厂家</text>
            <text class="trace-value">{{ traceabilityResult.manufacturer }}</text>
          </view>
          <view class="trace-item">
            <text class="trace-label">供应链步骤</text>
            <text class="trace-value">{{ traceabilityResult.supplyChainSteps }} 个步骤</text>
          </view>
        </view>

        <view v-if="traceabilityResult.isVerified && traceabilityResult.contractAddress" class="trace-item">
          <text class="trace-label">合约地址</text>
          <text class="trace-value blockchain-address" @click="viewOnExplorer(traceabilityResult.contractAddress)">
            {{ traceabilityResult.contractAddress }}
          </text>
        </view>
      </view>

      <!-- 供应链记录 -->
      <view v-if="supplyChainSteps.length > 0" class="supply-chain">
        <text class="supply-chain-title">供应链追踪</text>
        <view v-for="(step, index) in supplyChainSteps" :key="index" class="supply-chain-item">
          <view class="step-icon">
            <text>{{ step.index || index + 1 }}</text>
          </view>
          <view class="step-content">
            <text class="step-name">{{ step.stepName }}</text>
            <text class="step-info">{{ step.location }} · {{ step.operator }}</text>
            <text class="step-time">{{ step.formatTime || formatTimestamp(step.timestamp) }}</text>
            <text v-if="step.notes" class="step-notes">{{ step.notes }}</text>
          </view>
        </view>
      </view>

      <!-- 区块链状态 -->
      <view v-if="isVerified" class="blockchain-status">
        <text class="status-icon">⛓️</text>
        <text class="status-text">此产品已通过区块链验证，数据不可篡改</text>
      </view>
    </view>

    <!-- 交易历史 -->
    <view v-if="verificationHistory.length > 0" class="history-section">
      <view class="history-header">
        <text class="history-title">验证历史</text>
        <text class="clear-btn" @click="clearHistory">清空</text>
      </view>
      <view class="history-list">
        <view v-for="history in verificationHistory" :key="history.id" class="history-item">
          <view class="history-info">
            <text class="history-product">{{ history.productName }}</text>
            <text class="history-time">{{ formatTime(history.verifyTime) }}</text>
          </view>
          <view class="history-status" :class="{ verified: history.isVerified }">
            <text class="status-text">{{ history.isVerified ? '✓' : '✗' }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { connectWallet, formatAddress, formatTimestamp, disconnectWallet, getContract } from '@/utils/blockchain'
import { parseProductData, formatUnixTimestamp } from '@/utils/productData'

// 响应式数据
const isConnected = ref(false)
const currentAddress = ref('')
const shortAddress = computed(() => {
  // 确保currentAddress有值且是字符串
  if (!currentAddress.value || typeof currentAddress.value !== 'string') {
    return ''
  }
  return formatAddress(currentAddress.value)
})
const verificationCode = ref('')
const isLoading = ref(false)
const isVerified = ref(false)
const traceabilityResult = ref(null)
const supplyChainSteps = ref([])

const errors = reactive({
  code: ''
})

const verificationHistory = ref([])

// 方法
const goBack = () => {
  uni.navigateBack()
}

const connectMetaMask = async (forceReconnect = false) => {
  try {
    uni.showLoading({ title: '连接中...' })
    
    // 如果是重新连接，先撤销之前的权限
    let address
    if (forceReconnect || !isConnected.value) {
      address = await connectWallet(true) // 强制重新授权
    } else {
      address = await connectWallet(false)
    }
    
    // 确保地址是字符串类型
    if (!address || typeof address !== 'string') {
      throw new Error('获取地址失败')
    }
    
    // 安全赋值
    currentAddress.value = String(address)
    isConnected.value = true
    
    uni.hideLoading()
    uni.showToast({
      title: '连接成功',
      icon: 'success'
    })
  } catch (error) {
    uni.hideLoading()
    
    // 确保错误时清空状态
    currentAddress.value = ''
    isConnected.value = false
    
    uni.showToast({
      title: error.message || '连接失败',
      icon: 'none'
    })
  }
}

const handleDisconnect = async () => {
  uni.showModal({
    title: '确认断开',
    content: '确定要断开钱包连接吗？断开后下次需要重新授权。',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '断开中...' })
          
          // 断开钱包连接（撤销权限）
          await disconnectWallet()
          
          // 清除本地状态
          isConnected.value = false
          currentAddress.value = ''
          traceabilityResult.value = null
          supplyChainSteps.value = []
          
          uni.hideLoading()
          uni.showToast({
            title: '已断开',
            icon: 'success'
          })
        } catch (error) {
          uni.hideLoading()
          console.error('断开钱包失败:', error)
          uni.showToast({
            title: '断开失败',
            icon: 'none'
          })
        }
      }
    }
  })
}

const startScan = () => {
  // #ifdef H5
  // H5平台：优先使用摄像头扫描
  // 检查是否支持摄像头
  if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
    // 直接请求摄像头权限并启动扫描
    navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
      .then(stream => {
        // 摄像头可用，显示提示让用户手动输入或使用其他方式
        uni.showModal({
          title: '提示',
          content: 'H5环境暂不支持摄像头二维码扫描，请手动输入验证码或使用其他设备扫码',
          showCancel: true,
          cancelText: '选择图片',
          confirmText: '手动输入',
          success: (res) => {
            // 停止摄像头流
            stream.getTracks().forEach(track => track.stop())
            
            if (res.cancel) {
              // 选择图片（作为备选）
              chooseFromAlbum()
            } else {
              // 手动输入（聚焦到输入框）
              // verificationCode已经显示在页面上，用户可以直接输入
            }
          }
        })
      })
      .catch(err => {
        console.error('访问摄像头失败:', err)
        // 摄像头不可用，提示用户手动输入
        uni.showModal({
          title: '提示',
          content: '无法访问摄像头，请手动输入验证码',
          showCancel: true,
          cancelText: '选择图片',
          confirmText: '知道了',
          success: (res) => {
            if (res.cancel) {
              chooseFromAlbum()
            }
          }
        })
      })
  } else {
    // 不支持摄像头API，提示手动输入
    uni.showModal({
      title: '提示',
      content: '当前浏览器不支持摄像头，请手动输入验证码',
      showCancel: true,
      cancelText: '选择图片',
      confirmText: '知道了',
      success: (res) => {
        if (res.cancel) {
          chooseFromAlbum()
        }
      }
    })
  }
  // #endif
  
  // #ifndef H5
  // 小程序和App平台：使用uni.scanCode扫码
  uni.scanCode({
    onlyFromCamera: true, // H5时优先使用摄像头，其他平台也优先摄像头
    scanType: ['qrCode', 'barCode'], // 支持二维码和条形码
    success: (res) => {
      console.log('扫码成功:', res)
      
      // 获取扫码结果
      const scanResult = res.result
      
      // 填充到输入框
      verificationCode.value = scanResult
      
      // 清空错误信息
      errors.code = ''
      
      // 显示成功提示
      uni.showToast({
        title: '扫码成功',
        icon: 'success'
      })
    },
    fail: (err) => {
      console.error('扫码失败:', err)
      
      // 处理扫码失败
      if (err.errMsg.includes('cancel')) {
        // 用户取消
        uni.showToast({
          title: '已取消扫码',
          icon: 'none'
        })
      } else {
        // 其他错误
        uni.showToast({
          title: '扫码失败，请重试',
          icon: 'none'
        })
      }
    }
  })
  // #endif
}

// H5平台：从相册选择图片（备选方案）
// #ifdef H5
const chooseFromAlbum = () => {
  uni.chooseImage({
    count: 1,
    sourceType: ['album'],
    success: (res) => {
      console.log('选择图片:', res)
      
      // 提示用户手动输入（H5环境下图片二维码识别需要额外库）
      uni.showModal({
        title: '提示',
        content: 'H5环境暂不支持图片二维码识别，请手动输入验证码',
        showCancel: false,
        confirmText: '知道了'
      })
    },
    fail: (err) => {
      console.error('选择图片失败:', err)
      uni.showToast({
        title: '选择图片失败',
        icon: 'none'
      })
    }
  })
}
// #endif

const verifyProduct = async () => {
  if (!verificationCode.value.trim()) {
    errors.code = '请输入产品验证码'
    return
  }
  
  errors.code = ''
  isLoading.value = true
  
  try {
    // 直接调用区块链合约进行验证
    console.log('开始验证产品:', verificationCode.value)
    
    // 获取合约实例
    const contract = await getContract('ProductTraceability', true)
    console.log('合约实例获取成功')
    
    // 验证产品真伪
    let isValid = false
    try {
      isValid = await contract.verifyProduct(verificationCode.value)
      console.log('验证结果:', isValid)
    } catch (verifyError) {
      console.error('验证调用失败:', verifyError)
      throw new Error('产品未在区块链上注册')
    }
    
    // 获取产品信息
    let productInfo = null
    let supplyChainData = []
    
    // 如果是 PROD001，直接使用示例数据
    if (verificationCode.value === 'PROD001') {
      console.log('使用示例数据 PROD001')
      const { parseExampleData } = await import('@/utils/productData')
      const example = parseExampleData()
      productInfo = example.productInfo
      supplyChainData = example.supplyChainSteps
    } else {
      try {
        // 尝试从智能合约获取产品信息
        const result = await contract.getProductInfo(verificationCode.value)
        console.log('产品信息:', result)
        
        // 处理返回的数据结构 [productInfo, supplyChainSteps]
        if (result && Array.isArray(result)) {
          productInfo = {
            productId: result[0].productId,
            productName: result[0].productName,
            manufacturer: result[0].manufacturer,
            batchNumber: result[0].batchNumber,
            productionDate: Number(result[0].productionDate),
            expiryDate: Number(result[0].expiryDate),
            isValid: result[0].isValid
          }
          
          // 转换供应链步骤
          supplyChainData = result[1]?.map((step, index) => ({
            stepName: step.stepName,
            location: step.location,
            timestamp: Number(step.timestamp),
            operator: step.operator,
            notes: step.notes
          })) || []
        }
      } catch (infoError) {
        console.error('获取产品信息失败:', infoError)
        // 使用默认值
        productInfo = {
          productId: verificationCode.value,
          productName: '未知产品',
          manufacturer: '未知制造商',
          batchNumber: '未知批次',
          productionDate: 0,
          expiryDate: 0,
          isValid: isValid
        }
        supplyChainData = []
      }
    }
    
    // 格式化产品信息
    traceabilityResult.value = {
      isVerified: isValid,
      message: isValid ? '区块链验证通过，产品为正品' : '区块链验证失败，请检查产品',
      productName: productInfo?.productName || '未知产品',
      productionDate: productInfo?.productionDate ? formatUnixTimestamp(productInfo.productionDate) : '未知',
      batchNumber: productInfo?.batchNumber || '未知批次',
      manufacturer: productInfo?.manufacturer || '未知制造商',
      supplyChainSteps: supplyChainData.length,
      contractAddress: '0xd3411fFec7A85F480b09C6783bB09eF5A8e07db4'
    }
    
    // 格式化供应链步骤
    supplyChainSteps.value = supplyChainData.map((step, index) => ({
      index: index + 1,
      stepName: step.stepName,
      location: step.location,
      timestamp: step.timestamp,
      operator: step.operator,
      notes: step.notes,
      formatTime: formatUnixTimestamp(step.timestamp)
    }))
    
    isVerified.value = isValid
    
    // 添加到验证历史
    verificationHistory.value.unshift({
      id: Date.now(),
      productName: productInfo?.productName || verificationCode.value,
      verifyTime: new Date().toISOString(),
      isVerified: isValid
    })
    
    uni.showToast({
      title: isValid ? '验证成功' : '验证失败',
      icon: isValid ? 'success' : 'none'
    })
    
  } catch (error) {
    console.error('验证产品失败:', error)
    
    // 提供更友好的错误提示
    let errorMessage = '验证失败'
    if (error.message.includes('请安装MetaMask钱包')) {
      errorMessage = '请先连接钱包'
    } else if (error.message.includes('未在区块链上注册')) {
      errorMessage = '该产品未在区块链上注册'
    } else if (error.message.includes('ABI')) {
      errorMessage = '合约配置错误'
    } else {
      errorMessage = error.message || '验证失败，请重试'
    }
    
    uni.showToast({
      title: errorMessage,
      icon: 'none',
      duration: 3000
    })
    
    // 清除验证结果
    traceabilityResult.value = null
    supplyChainSteps.value = []
    isVerified.value = false
  } finally {
    isLoading.value = false
  }
}

const viewOnExplorer = (address) => {
  uni.showToast({
    title: '在区块浏览器中打开',
    icon: 'none'
  })
  // 这里可以跳转到区块浏览器
}

const formatTime = (timeString) => {
  const date = new Date(timeString)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${month}月${day}日 ${hours}:${minutes}`
}

const clearHistory = () => {
  uni.showModal({
    title: '确认清空',
    content: '确定要清空验证历史吗？',
    success: (res) => {
      if (res.confirm) {
        verificationHistory.value = []
        uni.showToast({
          title: '已清空',
          icon: 'success'
        })
      }
    }
  })
}

// 生命周期
onMounted(() => {
  console.log('区块链溯源页面已加载')
  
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
  } else {
    // 没有保存的钱包地址，需要连接钱包
    console.log('未检测到钱包地址，需要连接钱包')
  }
})
</script>

<style scoped>
/* 整体容器 */
.container {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8fffe 0%, #e8f5e9 100%);
}

/* 头部区域 */
.header {
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  color: white;
  padding: 80rpx 30rpx 40rpx;
  position: relative;
  overflow: hidden;
}

.header::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400rpx;
  height: 400rpx;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.header::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 300rpx;
  height: 300rpx;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
}

.back-btn {
  font-size: 48rpx;
  color: white;
  padding: 10rpx;
  z-index: 1;
  position: relative;
}

.header-content {
  flex: 1;
  text-align: center;
  z-index: 1;
  position: relative;
}

.header-title {
  font-size: 40rpx;
  font-weight: bold;
  margin-bottom: 12rpx;
  display: block;
}

.header-subtitle {
  font-size: 24rpx;
  opacity: 0.9;
}

.connect-btn {
  font-size: 24rpx;
  color: white;
  padding: 10rpx 24rpx;
  background-color: rgba(255, 255, 255, 0.25);
  border-radius: 40rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10rpx);
  z-index: 1;
  position: relative;
}

.wallet-status {
  font-size: 22rpx;
  color: white;
  padding: 12rpx 24rpx;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 40rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10rpx);
  font-family: monospace;
  z-index: 1;
  position: relative;
}

/* 连接提示区域 */
.connect-prompt {
  padding: 120rpx 40rpx;
  text-align: center;
}

.prompt-icon {
  font-size: 160rpx;
  margin-bottom: 40rpx;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.prompt-text {
  font-size: 36rpx;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 24rpx;
  display: block;
}

.prompt-desc {
  font-size: 26rpx;
  color: #7f8c8d;
  margin-bottom: 60rpx;
  display: block;
  line-height: 1.6;
}

.connect-wallet-btn {
  width: 70%;
  max-width: 500rpx;
  padding: 28rpx;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  color: white;
  border: none;
  border-radius: 50rpx;
  font-size: 30rpx;
  font-weight: bold;
  box-shadow: 0 8rpx 24rpx rgba(39, 174, 96, 0.4);
  transition: all 0.3s;
}

.connect-wallet-btn:active {
  transform: translateY(2rpx);
  box-shadow: 0 4rpx 12rpx rgba(39, 174, 96, 0.3);
}

/* 主要内容区域 */
.main-content {
  padding: 0 30rpx 100rpx;
}

/* 扫码区域 */
.scan-area {
  background: white;
  border-radius: 30rpx;
  padding: 60rpx 40rpx;
  margin: 30rpx 0;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
  text-align: center;
}

.scan-box {
  width: 300rpx;
  height: 300rpx;
  margin: 0 auto 40rpx;
  border: 4rpx dashed #27ae60;
  border-radius: 30rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f8fff8 0%, #e8f5e8 100%);
  transition: all 0.3s;
  position: relative;
}

.scan-box::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 180rpx;
  height: 4rpx;
  background: repeating-linear-gradient(
    90deg,
    #27ae60 0,
    #27ae60 16rpx,
    transparent 16rpx,
    transparent 32rpx
  );
  opacity: 0.3;
}

.scan-box:active {
  transform: scale(0.95);
  border-color: #2ecc71;
}

/* 扫码图标包装器 */
.scan-icon-wrapper {
  width: 160rpx;
  height: 160rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

/* 二维码图标样式 */
.qr-code-icon {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.qr-code-corner {
  position: absolute;
  width: 40rpx;
  height: 40rpx;
  border: 4rpx solid #27ae60;
}

.qr-code-corner.tl {
  top: 0;
  left: 0;
  border-right: none;
  border-bottom: none;
}

.qr-code-corner.tr {
  top: 0;
  right: 0;
  border-left: none;
  border-bottom: none;
}

.qr-code-corner.bl {
  bottom: 0;
  left: 0;
  border-right: none;
  border-top: none;
}

.qr-code-corner.br {
  bottom: 0;
  right: 0;
  border-left: none;
  border-top: none;
}

.scan-hint {
  font-size: 24rpx;
  color: #7f8c8d;
  margin-top: 10rpx;
  z-index: 2;
  position: relative;
}

.scan-text {
  font-size: 26rpx;
  color: #7f8c8d;
  margin-bottom: 40rpx;
  display: block;
}

.scan-btn-main {
  width: 100%;
  max-width: 400rpx;
  padding: 28rpx;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  color: white;
  border: none;
  border-radius: 50rpx;
  font-size: 28rpx;
  font-weight: bold;
  box-shadow: 0 4rpx 16rpx rgba(39, 174, 96, 0.3);
  transition: all 0.3s;
}

.scan-btn-main:disabled {
  background: #95a5a6;
  box-shadow: none;
}

.scan-btn-main:active:not(:disabled) {
  transform: translateY(2rpx);
  box-shadow: 0 2rpx 8rpx rgba(39, 174, 96, 0.2);
}

/* 手动输入区域 */
.manual-input {
  background: white;
  border-radius: 30rpx;
  padding: 40rpx 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.input-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 30rpx;
  display: block;
}

.input-group {
  margin-bottom: 30rpx;
}

.input-label {
  font-size: 26rpx;
  color: #34495e;
  margin-bottom: 16rpx;
  display: block;
  font-weight: 500;
}

.input-field {
  width: 100%;
  padding: 24rpx;
  border: 2rpx solid #ecf0f1;
  border-radius: 20rpx;
  font-size: 28rpx;
  background-color: #f8f9fa;
  transition: all 0.3s;
}

.input-field:focus {
  border-color: #27ae60;
  background-color: white;
  box-shadow: 0 0 0 4rpx rgba(39, 174, 96, 0.1);
}

.input-field.error {
  border-color: #e74c3c;
}

.error-text {
  font-size: 22rpx;
  color: #e74c3c;
  margin-top: 12rpx;
  display: block;
}

.verify-btn {
  width: 100%;
  padding: 30rpx;
  background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  color: white;
  border: none;
  border-radius: 50rpx;
  font-size: 28rpx;
  font-weight: bold;
  box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
  transition: all 0.3s;
}

.verify-btn:disabled {
  background: #bdc3c7;
  box-shadow: none;
}

.verify-btn:active:not(:disabled) {
  transform: translateY(2rpx);
  box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
}

/* 验证结果区域 */
.traceability-result {
  background: white;
  border-radius: 30rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.result-header {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
  padding-bottom: 30rpx;
  border-bottom: 2rpx solid #ecf0f1;
}

.result-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #e8f5e8 0%, #d4e6d1 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 30rpx;
  font-size: 56rpx;
  color: #27ae60;
  border: 3rpx solid #27ae60;
}

.result-icon.verified {
  background: linear-gradient(135deg, #e8f5e8 0%, #d4e6d1 100%);
  color: #27ae60;
  border-color: #27ae60;
}

.result-info {
  flex: 1;
}

.result-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 12rpx;
  display: block;
}

.result-subtitle {
  font-size: 24rpx;
  color: #7f8c8d;
}

/* 溯源信息 */
.trace-info {
  background: linear-gradient(135deg, #f8fffe 0%, #e8f5e9 100%);
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;
  border: 2rpx solid #d4e6d1;
}

.trace-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #27ae60;
  margin-bottom: 30rpx;
  display: block;
}

.trace-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #e8f5e8;
}

.trace-item:last-child {
  border-bottom: none;
}

.trace-label {
  font-size: 26rpx;
  color: #7f8c8d;
  font-weight: 500;
}

.trace-value {
  font-size: 26rpx;
  color: #2c3e50;
  flex: 1;
  text-align: right;
  margin-left: 20rpx;
}

.blockchain-address {
  font-family: monospace;
  font-size: 24rpx;
  word-break: break-all;
  color: #27ae60;
  text-decoration: underline;
}

/* 供应链区域 */
.supply-chain {
  background: white;
  border-radius: 30rpx;
  padding: 40rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.supply-chain-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 30rpx;
  display: block;
}

.supply-chain-item {
  display: flex;
  padding: 30rpx 0;
  border-bottom: 1rpx solid #ecf0f1;
}

.supply-chain-item:last-child {
  border-bottom: none;
}

.step-icon {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: bold;
  margin-right: 30rpx;
  flex-shrink: 0;
}

.step-content {
  flex: 1;
}

.step-name {
  font-size: 28rpx;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 8rpx;
  display: block;
}

.step-info {
  font-size: 24rpx;
  color: #7f8c8d;
  margin-bottom: 6rpx;
  display: block;
}

.step-time {
  font-size: 22rpx;
  color: #95a5a6;
  margin-bottom: 8rpx;
  display: block;
}

.step-notes {
  font-size: 24rpx;
  color: #34495e;
  line-height: 1.5;
}

/* 区块链状态 */
.blockchain-status {
  background: linear-gradient(135deg, #fff9e6 0%, #fff8dc 100%);
  border-radius: 24rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  display: flex;
  align-items: center;
  border: 2rpx solid #ffd93d;
}

.status-icon {
  font-size: 48rpx;
  margin-right: 20rpx;
}

.status-text {
  font-size: 26rpx;
  color: #f39c12;
  flex: 1;
}

/* 历史记录区域 */
.history-section {
  background: white;
  border-radius: 30rpx 30rpx 0 0;
  padding: 40rpx;
  margin-top: 30rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.history-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #2c3e50;
}

.clear-btn {
  font-size: 26rpx;
  color: #e74c3c;
  padding: 12rpx 24rpx;
}

.history-list {
  margin-top: 20rpx;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx;
  background: #f8f9fa;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  transition: all 0.3s;
}

.history-item:last-child {
  margin-bottom: 0;
}

.history-item:active {
  transform: scale(0.98);
}

.history-info {
  flex: 1;
}

.history-product {
  font-size: 28rpx;
  color: #2c3e50;
  margin-bottom: 8rpx;
  font-weight: 500;
  display: block;
}

.history-time {
  font-size: 22rpx;
  color: #95a5a6;
}

.history-status {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background-color: #ecf0f1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.history-status.verified {
  background: linear-gradient(135deg, #e8f5e8 0%, #d4e6d1 100%);
}

.status-text {
  font-size: 36rpx;
  color: #e74c3c;
}

.history-status.verified .status-text {
  color: #27ae60;
}
</style>

