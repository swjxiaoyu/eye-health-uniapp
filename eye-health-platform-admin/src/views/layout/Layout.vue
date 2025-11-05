<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, User, SwitchButton } from '@element-plus/icons-vue'
import { getAdminInfo, updateAdminInfo, logoutAdmin } from '../../apis/auth'
import { uploadToMinio } from '../../apis/upload'

const router = useRouter()
const collapsed = ref(false)
const userInfo = ref({
  id: null,
  username: '',
  nickname: '',
  avatar: null,
  email: null,
  phone: null
})
const loading = ref(false)
const editDialogVisible = ref(false)
const editForm = ref({
  nickname: '',
  email: '',
  phone: '',
  avatar: ''
})
const editFormRef = ref(null)
const avatarUploading = ref(false)

const menuClick = (path) => router.push(path)

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getAdminInfo()
    if (res.code === 200 && res.data) {
      userInfo.value = res.data
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 下拉菜单命令处理
const handleCommand = async (command) => {
  if (command === 'logout') {
    await handleLogout()
  } else if (command === 'edit') {
    handleEdit()
  }
}

// 编辑用户
const handleEdit = () => {
  // 填充表单数据
  editForm.value = {
    nickname: userInfo.value.nickname || '',
    email: userInfo.value.email || '',
    phone: userInfo.value.phone || '',
    avatar: userInfo.value.avatar || ''
  }
  editDialogVisible.value = true
}

// 上传头像
const handleAvatarUpload = async (options) => {
  const { file } = options
  avatarUploading.value = true
  
  try {
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error('只能上传图片文件')
      return
    }
    
    // 验证文件大小（5MB）
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('文件大小不能超过5MB')
      return
    }
    
    // 创建FormData
    const formData = new FormData()
    formData.append('file', file)
    
    // 上传到MinIO（使用avatars文件夹）
    const res = await uploadToMinio(formData, 'avatars')
    
    if (res.code === 200 && res.data) {
      // 更新表单中的头像URL
      editForm.value.avatar = res.data
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.message || '头像上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '头像上传失败'
    ElMessage.error(errorMsg)
  } finally {
    avatarUploading.value = false
  }
}

// 删除头像
const handleRemoveAvatar = () => {
  editForm.value.avatar = ''
}

// 保存编辑
const saveEdit = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const res = await updateAdminInfo({
        nickname: editForm.value.nickname || undefined,
        email: editForm.value.email || undefined,
        phone: editForm.value.phone || undefined,
        avatar: editForm.value.avatar || undefined
      })
      
      if (res.code === 200) {
        ElMessage.success('更新成功')
        editDialogVisible.value = false
        loadUserInfo() // 重新加载用户信息
      } else {
        ElMessage.error(res.message || '更新失败')
      }
    } catch (error) {
      console.error('更新用户信息失败:', error)
      const errorMsg = error.response?.data?.message || error.message || '更新失败，请稍后重试'
      ElMessage.error(errorMsg)
    }
  })
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    loading.value = true
    try {
      await logoutAdmin()
    } catch (error) {
      console.error('退出登录接口调用失败:', error)
    }
    
    localStorage.removeItem('admin_token')
    ElMessage.success('已退出登录')
    router.push({ name: 'login' })
  } catch (error) {
    // 用户取消
  } finally {
    loading.value = false
  }
}

// 获取默认头像（根据用户名首字母生成）
const getDefaultAvatar = (username) => {
  if (!username) return ''
  const firstLetter = username.charAt(0).toUpperCase()
  return `https://ui-avatars.com/api/?name=${firstLetter}&background=27ae60&color=fff&size=40`
}

onMounted(() => {
  loadUserInfo()
})
</script>

<template>
  <div class="layout full-height">
    <el-container class="full-height">
      <el-aside :width="collapsed ? '64px' : '220px'" style="background: linear-gradient(180deg, #27ae60, #229954); color: #fff;">
        <div style="padding:16px; font-weight: 700; text-align:center;">眼健康平台</div>
        <el-menu
          :default-active="$route.name"
          class="el-menu-vertical-demo"
          background-color="transparent"
          text-color="#fff"
          active-text-color="#fff"
        >
          <el-menu-item index="dashboard" @click="menuClick('/')">📊 数据概览</el-menu-item>
          <el-menu-item index="users" @click="menuClick('/users')">👥 用户管理</el-menu-item>
          <el-menu-item index="goods" @click="menuClick('/goods')">🛍️ 商品管理</el-menu-item>
          <el-menu-item index="goods-reviews" @click="menuClick('/goods/reviews')">⭐ 商品评价</el-menu-item>
          <el-menu-item index="goods-categories" @click="menuClick('/goods/categories')">📂 商品分类</el-menu-item>
          <el-menu-item index="supply-chain" @click="menuClick('/goods/supply-chain')">🔗 添加溯源环节</el-menu-item>
          <el-menu-item index="banners" @click="menuClick('/banners')">🖼️ 轮播图管理</el-menu-item>
          <el-menu-item index="orders" @click="menuClick('/orders')">📦 订单管理</el-menu-item>
          <el-menu-item index="coupons" @click="menuClick('/coupons')">🎟️ 优惠券管理</el-menu-item>
          <el-menu-item index="health" @click="menuClick('/health')">📋 健康档案</el-menu-item>
          <el-menu-item index="chat-history" @click="menuClick('/ai/chat')">💬 AI聊天记录</el-menu-item>
          <el-menu-item index="settings" @click="menuClick('/settings')">⚙️ 系统设置</el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header style="background:#fff; border-bottom:1px solid #eee; display:flex; align-items:center; justify-content:space-between; padding:0 20px;">
          <div style="display:flex; align-items:center; gap:12px;">
            <el-button link @click="collapsed = !collapsed" style="font-size:20px; padding:0 8px;">≡</el-button>
            <div style="font-weight:600;">{{$route.meta.title || '数据概览'}}</div>
          </div>
          <div style="display:flex; align-items:center; gap:12px;">
            <el-dropdown @command="handleCommand" placement="bottom-end">
              <div style="display:flex; align-items:center; gap:8px; padding:4px 8px; border-radius:4px; cursor:pointer; transition:background 0.3s;" 
                   @mouseenter="$event.target.style.background='#f5f7fa'" 
                   @mouseleave="$event.target.style.background='transparent'">
                <el-avatar 
                  :size="36" 
                  :src="userInfo.avatar || getDefaultAvatar(userInfo.username || userInfo.nickname)"
                >
                  <span v-if="!userInfo.avatar">{{ (userInfo.nickname || userInfo.username || 'A').charAt(0).toUpperCase() }}</span>
                </el-avatar>
                <span style="font-size:14px; color:#606266; max-width:100px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap;">
                  {{ userInfo.nickname || userInfo.username || '管理员' }}
                </span>
                <el-icon style="color:#909399; font-size:12px;"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">
                    <el-icon><User /></el-icon>
                    <span style="margin-left:8px;">编辑用户</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    <span style="margin-left:8px;">退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
    
    <!-- 编辑用户对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑用户信息"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        label-width="80px"
        :rules="{
          email: [
            { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
          ],
          phone: [
            { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
          ]
        }"
      >
        <el-form-item label="头像">
          <div style="display:flex; align-items:center; gap:16px;">
            <el-avatar 
              :size="80" 
              :src="editForm.avatar || getDefaultAvatar(userInfo.username || userInfo.nickname)"
              style="border:2px solid #ddd;"
            >
              <span v-if="!editForm.avatar">{{ (userInfo.nickname || userInfo.username || 'A').charAt(0).toUpperCase() }}</span>
            </el-avatar>
            <el-upload
              :http-request="handleAvatarUpload"
              :show-file-list="false"
              accept="image/*"
              :disabled="avatarUploading"
            >
              <el-button :loading="avatarUploading" type="primary" size="small">
                {{ avatarUploading ? '上传中...' : '上传头像' }}
              </el-button>
            </el-upload>
            <el-button 
              v-if="editForm.avatar" 
              type="danger" 
              size="small" 
              @click="handleRemoveAvatar"
            >
              删除
            </el-button>
          </div>
          <div style="font-size:12px; color:#909399; margin-top:8px;">
            支持 JPG、PNG 格式，文件大小不超过 5MB
          </div>
        </el-form-item>
        
        <el-form-item label="昵称" prop="nickname">
          <el-input 
            v-model="editForm.nickname" 
            placeholder="请输入昵称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input 
            v-model="editForm.email" 
            type="email"
            placeholder="请输入邮箱（可选）"
          />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="editForm.phone" 
            placeholder="请输入手机号（可选）"
            maxlength="11"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEdit">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.layout {
  width: 100vw;
  height: 100vh;
}
.layout :deep(.el-container) {
  height: 100%;
}
.layout :deep(.el-main) {
  padding: 16px;
  overflow: auto;
  background: #f5f7fa;
}
.layout :deep(.el-menu-item.is-active) {
  background: rgba(255,255,255,0.2);
}
</style>

