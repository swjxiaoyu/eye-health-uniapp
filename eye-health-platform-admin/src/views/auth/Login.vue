<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { loginAdmin } from '../../apis/auth'
const router = useRouter()
const form = ref({ username: '', password: '' })
const loading = ref(false)
const onSubmit = async () => {
  if (!form.value.username || !form.value.password) return
  loading.value = true
  try {
    // 调后端登录接口，示例：/admin/auth/login
    const res = await loginAdmin(form.value)
    const token = res?.data?.token || 'demo-token'
    localStorage.setItem('admin_token', token)
    router.push('/')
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
      </el-form>
    </div>
  </div>
</template>

