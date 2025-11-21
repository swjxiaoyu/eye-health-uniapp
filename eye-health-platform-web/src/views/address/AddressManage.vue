<template>
  <div class="address-manage-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <h2>收货地址</h2>
          <el-button type="primary" @click="$router.push('/address/add')">
            <el-icon><Plus /></el-icon>
            添加地址
          </el-button>
        </div>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="addressList.length === 0" class="empty-section">
        <el-empty description="暂无收货地址" :image-size="120">
          <el-button type="primary" @click="$router.push('/address/add')">
            添加地址
          </el-button>
        </el-empty>
      </div>

      <div v-else class="address-list">
        <div
          v-for="address in addressList"
          :key="address.id"
          class="address-card"
          :class="{ default: address.isDefault === 1 }"
        >
          <div class="address-header">
            <div class="address-info">
              <div class="receiver-info">
                <span class="receiver-name">{{ address.name }}</span>
                <span class="receiver-phone">{{ address.phone }}</span>
                <el-tag v-if="address.isDefault === 1" type="primary" size="small">默认</el-tag>
              </div>
              <p class="address-text">
                {{ address.province }} {{ address.city }} {{ address.district }} {{ address.address }}
              </p>
            </div>
            <div class="address-actions">
              <el-button
                type="primary"
                link
                @click="$router.push(`/address/edit/${address.id}`)"
              >
                编辑
              </el-button>
              <el-button
                v-if="address.isDefault !== 1"
                type="info"
                link
                @click="handleSetDefault(address)"
              >
                设为默认
              </el-button>
              <el-button
                type="danger"
                link
                @click="handleDelete(address)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import addressApi from '@/apis/address'

const router = useRouter()
const authStore = useAuthStore()

const addressList = ref([])
const loading = ref(false)

const loadAddressList = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await addressApi.getAddressList()
    if (response.code === 200 && response.data) {
      addressList.value = Array.isArray(response.data) ? response.data : []
    } else {
      ElMessage.warning(response.message || '获取地址列表失败')
      addressList.value = []
    }
  } catch (error) {
    console.error('加载地址列表失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    addressList.value = []
  } finally {
    loading.value = false
  }
}

const handleSetDefault = async (address) => {
  try {
    const response = await addressApi.setDefaultAddress(address.id)
    if (response.code === 200) {
      ElMessage.success('设置默认地址成功')
      await loadAddressList()
    } else {
      ElMessage.error(response.message || '设置失败')
    }
  } catch (error) {
    ElMessage.error('设置失败，请稍后重试')
  }
}

const handleDelete = async (address) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    const response = await addressApi.deleteAddress(address.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      await loadAddressList()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

onMounted(() => {
  loadAddressList()
})
</script>

<style scoped>
.address-manage-container {
  max-width: 1200px;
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

.loading-section,
.empty-section {
  padding: 40px 0;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.address-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  transition: all 0.3s;
  background: #fff;
}

.address-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #27ae60;
}

.address-card.default {
  border-color: #27ae60;
  background: #f0f9f4;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}

.address-info {
  flex: 1;
}

.receiver-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.receiver-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.receiver-phone {
  font-size: 14px;
  color: #666;
}

.address-text {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.address-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .address-manage-container {
    padding: 10px;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .address-header {
    flex-direction: column;
    gap: 16px;
  }

  .address-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
