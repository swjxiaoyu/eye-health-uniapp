<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerAdmin } from '../../apis/auth'

const router = useRouter()
const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: '',
  phone: ''
})

const loading = ref(false)

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20位', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.value.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  nickname: [
    { max: 50, message: '昵称长度不能超过50位', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const onSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning('请检查表单填写是否正确')
      return
    }
    
    loading.value = true
    try {
      const res = await registerAdmin({
        username: form.value.username,
        password: form.value.password,
        nickname: form.value.nickname || undefined,
        email: form.value.email || undefined,
        phone: form.value.phone || undefined
      })
      
      if (res.code === 200 && res.data) {
        const token = res.data.token
        if (token) {
          localStorage.setItem('admin_token', token)
          ElMessage.success('注册成功')
          router.push('/')
        } else {
          ElMessage.error('注册失败：未获取到token')
        }
      } else {
        ElMessage.error(res.message || '注册失败')
      }
    } catch (error) {
      console.error('注册错误:', error)
      const errorMsg = error.response?.data?.message || error.message || '注册失败，请检查网络连接'
      ElMessage.error(errorMsg)
    } finally {
      loading.value = false
    }
  })
}

const goToLogin = () => {
  router.push({ name: 'login' })
}
</script>

<template>
  <div style="height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#27ae60,#2ecc71);">
    <div class="page-card" style="width:420px; max-height:90vh; overflow-y:auto;">
      <div style="text-align:center; font-weight:700; font-size:20px; margin-bottom:16px; color:#27ae60;">管理员注册</div>
      <el-form 
        ref="formRef"
        :model="form" 
        :rules="rules"
        label-position="top"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="3-20位，只能包含字母、数字和下划线"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="至少6位"
            show-password
            clearable
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="请再次输入密码"
            show-password
            clearable
          />
        </el-form-item>
        
        <el-form-item label="昵称" prop="nickname">
          <el-input 
            v-model="form.nickname" 
            placeholder="可选，默认使用用户名"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input 
            v-model="form.email" 
            type="email"
            placeholder="可选"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="form.phone" 
            placeholder="可选"
            clearable
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%;" @click="onSubmit">
            注册
          </el-button>
        </el-form-item>
        
        <el-form-item>
          <div style="text-align:center; color:#666; font-size:14px;">
            已有账号？
            <el-link type="primary" @click="goToLogin" style="text-decoration:none;">立即登录</el-link>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.page-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}
</style>

