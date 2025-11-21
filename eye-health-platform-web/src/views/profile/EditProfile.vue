<template>
  <div class="edit-profile-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <h2>编辑资料</h2>
          <el-button @click="$router.push('/profile')">返回</el-button>
        </div>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="10" animated />
      </div>

      <el-form
        v-else
        ref="formRef"
        :model="userForm"
        :rules="rules"
        label-width="100px"
        label-position="left"
      >
        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-avatar :size="100" :src="userForm.avatar">
              {{ userForm.nickname?.charAt(0) || userForm.username?.charAt(0) || 'U' }}
            </el-avatar>
            <el-button type="primary" link @click="showAvatarDialog = true">
              更换头像
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="userForm.username" disabled />
          <span class="form-tip">用户名不可修改</span>
        </el-form-item>

        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="userForm.gender">
            <el-radio :label="0">未知</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="生日" prop="birthday">
          <el-date-picker
            v-model="userForm.birthday"
            type="date"
            placeholder="选择生日"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="钱包地址">
          <el-input v-model="userForm.walletAddress" disabled />
          <span class="form-tip" v-if="userForm.walletAddress">
            已绑定钱包地址
          </span>
          <span class="form-tip" v-else>
            未绑定钱包地址
          </span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            保存修改
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 头像上传对话框 -->
    <el-dialog
      v-model="showAvatarDialog"
      title="更换头像"
      width="500px"
    >
      <el-upload
        class="avatar-uploader"
        action="#"
        :show-file-list="false"
        :before-upload="beforeAvatarUpload"
        :http-request="handleAvatarUpload"
      >
        <el-avatar v-if="avatarUrl" :src="avatarUrl" :size="150" />
        <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
      </el-upload>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmAvatar">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import http from '@/apis/http'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const showAvatarDialog = ref(false)
const avatarUrl = ref('')
const originalUserInfo = ref(null)

const userForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  gender: 0,
  birthday: '',
  avatar: '',
  walletAddress: ''
})

const rules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const loadUserInfo = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const userResponse = await authStore.getCurrentUser()
    if (userResponse) {
      originalUserInfo.value = { ...userResponse }
      userForm.username = userResponse.username || ''
      userForm.nickname = userResponse.nickname || ''
      userForm.email = userResponse.email || ''
      userForm.phone = userResponse.phone || ''
      userForm.gender = userResponse.gender || 0
      userForm.birthday = userResponse.birthday || ''
      userForm.avatar = userResponse.avatar || ''
      userForm.walletAddress = userResponse.walletAddress || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const response = await http.put('/user/info', {
        nickname: userForm.nickname,
        email: userForm.email,
        phone: userForm.phone,
        gender: userForm.gender,
        birthday: userForm.birthday,
        avatar: userForm.avatar
      })

      if (response.code === 200) {
        ElMessage.success('保存成功')
        // 更新 auth store
        await authStore.getCurrentUser()
        router.push('/profile')
      } else {
        ElMessage.error(response.message || '保存失败')
      }
    } catch (error) {
      ElMessage.error('保存失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

const handleReset = () => {
  if (originalUserInfo.value) {
    userForm.nickname = originalUserInfo.value.nickname || ''
    userForm.email = originalUserInfo.value.email || ''
    userForm.phone = originalUserInfo.value.phone || ''
    userForm.gender = originalUserInfo.value.gender || 0
    userForm.birthday = originalUserInfo.value.birthday || ''
    userForm.avatar = originalUserInfo.value.avatar || ''
  }
}

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleAvatarUpload = (options) => {
  // TODO: 实现头像上传逻辑
  const file = options.file
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarUrl.value = e.target.result
  }
  reader.readAsDataURL(file)
}

const confirmAvatar = () => {
  if (avatarUrl.value) {
    userForm.avatar = avatarUrl.value
    showAvatarDialog.value = false
    ElMessage.success('头像已更新，请保存修改')
  } else {
    ElMessage.warning('请先选择头像图片')
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.edit-profile-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.loading-section {
  padding: 40px 0;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-uploader-icon {
  font-size: 80px;
  color: #8c939d;
}

@media (max-width: 768px) {
  .edit-profile-container {
    padding: 10px;
  }
}
</style>
