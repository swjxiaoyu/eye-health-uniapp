<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { loginAdmin } from '../../apis/auth'

const router = useRouter()
const form = ref({ username: '', password: '' })
const loading = ref(false)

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
    </div>
  </div>
</template>

