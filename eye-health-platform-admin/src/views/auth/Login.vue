<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { loginAdmin, walletLoginAdmin } from '../../apis/auth'
import { connectMetaMask, isWeb3Supported } from '../../utils/wallet'
import { connectWalletConnect } from '../../utils/wallet'

const router = useRouter()
const form = ref({ username: '', password: '' })
const loading = ref(false)
const walletConnecting = ref(false)

const onSubmit = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    const res = await loginAdmin(form.value)
    
    if (res.code === 200 && res.data) {
      const token = res.data.token
      if (token) {
        localStorage.setItem('admin_token', token)
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error('登录失败：未获取到token')
      }
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    console.error('登录错误:', error)
    const errorMsg = error.response?.data?.message || error.message || '登录失败，请检查网络连接'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

// MetaMask 登录
const loginWithMetaMask = async () => {
  if (walletConnecting.value) {
    return
  }

  // 检查是否支持 MetaMask
  if (!isWeb3Supported()) {
    ElMessage.warning('请先安装 MetaMask 钱包扩展')
    window.open('https://metamask.io/download/', '_blank')
    return
  }

  walletConnecting.value = true

  try {
    ElMessage.info('正在连接 MetaMask...')

    // 1. 连接 MetaMask 钱包
    const address = await connectMetaMask(true)
    
    ElMessage.info('正在登录...')

    // 2. 调用后端钱包登录 API
    const response = await walletLoginAdmin({
      walletAddress: address,
      loginType: 1, // 1-MetaMask
      nickname: ''
    })

    // 3. 保存 Token
    if (response.code === 200 && response.data) {
      const token = response.data.token
      if (token) {
        localStorage.setItem('admin_token', token)
        localStorage.setItem('wallet_address', address)
        localStorage.setItem('login_type', 'metamask')
        
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error('登录失败：未获取到token')
      }
    } else {
      ElMessage.error(response.message || '登录失败')
    }
  } catch (error) {
    console.error('MetaMask 登录失败:', error)
    const errorMsg = error.message || '登录失败，请重试'
    ElMessage.error(errorMsg)
  } finally {
    walletConnecting.value = false
  }
}

// WalletConnect 登录
const loginWithWalletConnect = async () => {
  if (walletConnecting.value) {
    return
  }

  walletConnecting.value = true

  try {
    ElMessage.info('等待扫码连接...')

    // 1. 连接 WalletConnect 钱包（会显示二维码）
    const result = await connectWalletConnect()
    
    ElMessage.info('正在登录...')

    // 2. 调用后端钱包登录 API
    const response = await walletLoginAdmin({
      walletAddress: result.address,
      loginType: 2, // 2-WalletConnect
      nickname: ''
    })

    // 3. 保存 Token
    if (response.code === 200 && response.data) {
      const token = response.data.token
      if (token) {
        localStorage.setItem('admin_token', token)
        localStorage.setItem('wallet_address', result.address)
        localStorage.setItem('login_type', 'walletconnect')
        
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error('登录失败：未获取到token')
      }
    } else {
      ElMessage.error(response.message || '登录失败')
    }
  } catch (error) {
    console.error('WalletConnect 登录失败:', error)
    const errorMsg = error.message || '登录失败，请重试'
    ElMessage.error(errorMsg)
  } finally {
    walletConnecting.value = false
  }
}
</script>

<template>
  <div style="height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#27ae60,#2ecc71);">
    <div class="page-card" style="width:380px;">
      <div style="text-align:center; font-weight:700; font-size:20px; margin-bottom:16px; color:#27ae60;">后台管理登录</div>
      <el-form :model="form" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%;" @click="onSubmit">登录</el-button>
        </el-form-item>
        <el-form-item>
          <div style="text-align:center; color:#666; font-size:14px;">
            还没有账号？
            <el-link type="primary" @click="router.push({name:'register'})" style="text-decoration:none;">立即注册</el-link>
          </div>
        </el-form-item>
      </el-form>

      <!-- 分割线 -->
      <el-divider>
        <span style="color:#999; font-size:14px;">或使用以下方式登录</span>
      </el-divider>

      <!-- 钱包登录按钮 -->
      <div style="display:flex; gap:12px; margin-top:20px;">
        <!-- MetaMask 登录 -->
        <el-button 
          type="primary" 
          :loading="walletConnecting" 
          :disabled="walletConnecting"
          style="flex:1; background:#f6851b; border-color:#f6851b;"
          @click="loginWithMetaMask"
        >
          <span style="margin-right:8px;">🦊</span>
          MetaMask
        </el-button>
        
        <!-- WalletConnect 登录 -->
        <el-button 
          type="primary" 
          :loading="walletConnecting" 
          :disabled="walletConnecting"
          style="flex:1; background:#3b99fc; border-color:#3b99fc;"
          @click="loginWithWalletConnect"
        >
          <span style="margin-right:8px;">🔗</span>
          WalletConnect
        </el-button>
      </div>
    </div>
  </div>
</template>

