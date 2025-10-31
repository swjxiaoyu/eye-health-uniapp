<script setup>
import { ref } from 'vue'
import http from '../../apis/http'
const form = ref({ siteName: '眼健康平台', adminEmail: 'admin@example.com', https: true, mfa: false })
const saving = ref(false)
const save = async () => {
  saving.value = true
  try {
    await http.post('/admin/settings', form.value)
  } finally { saving.value = false }
}
</script>

<template>
  <el-card class="page-card">
    <el-form :model="form" label-width="120px">
      <el-form-item label="站点名称">
        <el-input v-model="form.siteName" />
      </el-form-item>
      <el-form-item label="管理员邮箱">
        <el-input v-model="form.adminEmail" />
      </el-form-item>
      <el-form-item label="强制HTTPS">
        <el-switch v-model="form.https" />
      </el-form-item>
      <el-form-item label="双因素认证">
        <el-switch v-model="form.mfa" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存设置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
  
</template>

