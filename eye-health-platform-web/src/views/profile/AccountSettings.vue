<template>
  <div class="account-settings-container">
    <h2>账户设置</h2>

    <!-- 用户信息 -->
    <el-card class="user-card" shadow="never">
      <div class="user-info">
        <el-avatar :size="80" :src="userInfo.avatar">
          <el-icon><User /></el-icon>
        </el-avatar>
        <div class="user-details">
          <div class="user-name">{{ userInfo.nickname || userInfo.username }}</div>
          <div class="user-id">ID: {{ userInfo.id }}</div>
        </div>
      </div>
    </el-card>

    <!-- 设置列表 -->
    <el-card class="settings-card" shadow="never">
      <el-collapse v-model="activeNames">
        <!-- 个人信息 -->
        <el-collapse-item title="个人信息" name="1">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="昵称">
              {{ userInfo.nickname || '未设置' }}
              <el-button type="text" @click="editNickname">编辑</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userInfo.phone || '未绑定' }}
              <el-button type="text" @click="bindPhone">绑定</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userInfo.email || '未绑定' }}
              <el-button type="text" @click="bindEmail">绑定</el-button>
            </el-descriptions-item>
          </el-descriptions>
        </el-collapse-item>

        <!-- 安全设置 -->
        <el-collapse-item title="安全设置" name="2">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="修改密码">
              <el-button type="text" @click="changePassword">修改密码</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="绑定手机">
              <span>{{ userInfo.phone ? '已绑定' : '未绑定' }}</span>
              <el-button type="text" @click="bindPhone">绑定</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="安全设置">
              <el-button type="text" @click="securitySettings">安全设置</el-button>
            </el-descriptions-item>
          </el-descriptions>
        </el-collapse-item>

        <!-- 账户管理 -->
        <el-collapse-item title="账户管理" name="3">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="账户状态">
              <el-tag type="success">正常</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="数据导出">
              <el-button type="text" @click="dataExport">导出数据</el-button>
            </el-descriptions-item>
            <el-descriptions-item label="注销账户">
              <el-button type="text" style="color: #f56c6c" @click="deleteAccount">注销账户</el-button>
            </el-descriptions-item>
          </el-descriptions>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="500px">
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="原密码" required>
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" required>
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPasswordChange" :loading="changingPassword">
          确认修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import userApi from '@/apis/user'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const activeNames = ref(['1', '2', '3'])
const userInfo = ref({})
const showPasswordDialog = ref(false)
const changingPassword = ref(false)

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const loadUserInfo = async () => {
  try {
    const response = await userApi.getUserInfo()
    if (response.code === 200 && response.data) {
      userInfo.value = response.data
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
  }
}

const editNickname = () => {
  router.push('/profile/edit')
}

const bindPhone = () => {
  ElMessage.info('绑定手机功能开发中')
}

const bindEmail = () => {
  ElMessage.info('绑定邮箱功能开发中')
}

const changePassword = () => {
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  showPasswordDialog.value = true
}

const submitPasswordChange = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword || !passwordForm.value.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }

  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.error('密码长度不能少于6位')
    return
  }

  changingPassword.value = true
  try {
    await userApi.changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    ElMessage.success('密码修改成功')
    showPasswordDialog.value = false
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error(error.message || '修改密码失败')
  } finally {
    changingPassword.value = false
  }
}

const securitySettings = () => {
  ElMessage.info('安全设置功能开发中')
}

const dataExport = () => {
  ElMessage.info('数据导出功能开发中')
}

const deleteAccount = async () => {
  try {
    await ElMessageBox.confirm('注销账户后，您的所有数据将被永久删除，此操作不可恢复。确定要注销账户吗？', '注销账户', {
      type: 'warning',
      confirmButtonText: '确定注销',
      cancelButtonText: '取消'
    })
    ElMessage.info('账户注销功能开发中')
  } catch (error) {
    // 用户取消
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.account-settings-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  min-height: 100vh;
  background: var(--bg-primary);
}

.account-settings-container h2 {
  color: var(--text-primary) !important;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 24px;
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-card,
.settings-card {
  margin-bottom: 20px;
  background: var(--bg-card) !important;
  border: 1px solid var(--border-color) !important;
  backdrop-filter: blur(10px);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-name {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 5px;
  color: var(--text-primary) !important;
}

.user-id {
  color: var(--text-secondary) !important;
  font-size: 14px;
}
</style>

<style>
/* Element Plus 组件暗色主题覆盖 */
.account-settings-container :deep(.el-collapse) {
  border: none !important;
  background: transparent !important;
}

.account-settings-container :deep(.el-collapse-item) {
  border-bottom: 1px solid var(--border-color) !important;
  margin-bottom: 12px;
}

.account-settings-container :deep(.el-collapse-item__header) {
  color: var(--text-primary) !important;
  background: transparent !important;
  font-size: 16px;
  font-weight: 600;
  padding: 16px 0;
}

.account-settings-container :deep(.el-collapse-item__header:hover) {
  color: var(--primary-color) !important;
}

.account-settings-container :deep(.el-collapse-item__wrap) {
  background: transparent !important;
  border: none !important;
}

.account-settings-container :deep(.el-collapse-item__content) {
  padding: 16px 0 !important;
  color: var(--text-primary) !important;
}

.account-settings-container :deep(.el-descriptions) {
  background: transparent !important;
}

.account-settings-container :deep(.el-descriptions__header) {
  color: var(--text-primary) !important;
}

.account-settings-container :deep(.el-descriptions__body) {
  background: transparent !important;
}

.account-settings-container :deep(.el-descriptions__table) {
  background: transparent !important;
}

.account-settings-container :deep(.el-descriptions__label) {
  color: var(--text-secondary) !important;
  background: var(--bg-tertiary) !important;
  border-color: var(--border-color) !important;
  font-weight: 500;
}

.account-settings-container :deep(.el-descriptions__content) {
  color: var(--text-primary) !important;
  background: var(--bg-secondary) !important;
  border-color: var(--border-color) !important;
}

.account-settings-container :deep(.el-descriptions__cell) {
  border-color: var(--border-color) !important;
}

.account-settings-container :deep(.el-button--text) {
  color: var(--primary-color) !important;
}

.account-settings-container :deep(.el-button--text:hover) {
  color: var(--primary-light) !important;
}

.account-settings-container :deep(.el-tag) {
  background: rgba(74, 222, 128, 0.2) !important;
  border-color: var(--primary-color) !important;
  color: var(--primary-color) !important;
}

.account-settings-container :deep(.el-dialog) {
  background: var(--bg-card) !important;
  border: 1px solid var(--border-color) !important;
}

.account-settings-container :deep(.el-dialog__header) {
  background: transparent !important;
  border-bottom: 1px solid var(--border-color) !important;
  padding: 20px !important;
}

.account-settings-container :deep(.el-dialog__title) {
  color: var(--text-primary) !important;
  font-size: 18px;
  font-weight: 600;
}

.account-settings-container :deep(.el-dialog__body) {
  background: transparent !important;
  color: var(--text-primary) !important;
  padding: 24px !important;
}

.account-settings-container :deep(.el-dialog__footer) {
  background: transparent !important;
  border-top: 1px solid var(--border-color) !important;
  padding: 16px 20px !important;
}

.account-settings-container :deep(.el-form-item__label) {
  color: var(--text-secondary) !important;
}

.account-settings-container :deep(.el-input__wrapper) {
  background: var(--bg-secondary) !important;
  border-color: var(--border-color) !important;
}

.account-settings-container :deep(.el-input__inner) {
  color: var(--text-primary) !important;
  background: transparent !important;
}

.account-settings-container :deep(.el-input__inner::placeholder) {
  color: var(--text-tertiary) !important;
}

.account-settings-container :deep(.el-input__wrapper:hover) {
  border-color: var(--border-hover) !important;
}

.account-settings-container :deep(.el-input.is-focus .el-input__wrapper) {
  border-color: var(--primary-color) !important;
  box-shadow: 0 0 0 2px rgba(74, 222, 128, 0.2) !important;
}
</style>

