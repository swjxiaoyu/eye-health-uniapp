<template>
  <div class="data-authorization-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <h2>数据授权管理</h2>
          <el-button type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon>
            创建授权
          </el-button>
        </div>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="authorizations.length === 0" class="empty-section">
        <el-empty description="暂无授权记录" :image-size="120">
          <el-button type="primary" @click="showCreateDialog = true">
            创建授权
          </el-button>
        </el-empty>
      </div>

      <div v-else class="authorizations-list">
        <el-table :data="authorizations" stripe>
          <el-table-column label="被授权地址" prop="authorizedAddress" width="300">
            <template #default="{ row }">
              <el-link :href="`https://etherscan.io/address/${row.authorizedAddress}`" target="_blank" type="primary">
                {{ row.authorizedAddress }}
              </el-link>
            </template>
          </el-table-column>
          
          <el-table-column label="授权类型" prop="authorizationType" width="120">
            <template #default="{ row }">
              <el-tag>{{ row.authorizationType || '查看' }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column label="有效期" width="200">
            <template #default="{ row }">
              <span v-if="row.expiryTime">
                {{ formatDateTime(row.expiryTime) }}
              </span>
              <span v-else>永久</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="交易哈希" prop="transactionHash" width="300">
            <template #default="{ row }">
              <el-link
                v-if="row.transactionHash"
                :href="`https://etherscan.io/tx/${row.transactionHash}`"
                target="_blank"
                type="primary"
              >
                {{ row.transactionHash.substring(0, 20) }}...
              </el-link>
              <span v-else>未上链</span>
            </template>
          </el-table-column>

          <el-table-column label="创建时间" prop="createdTime" width="180">
            <template #default="{ row }">
              {{ formatDateTime(row.createdTime) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button
                type="danger"
                link
                size="small"
                @click="handleRevoke(row)"
                :loading="revokingIds.includes(row.id)"
              >
                撤销
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 创建授权对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="创建数据授权"
      width="600px"
    >
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        label-width="120px"
        label-position="left"
      >
        <el-form-item label="被授权地址" prop="authorizedAddress">
          <el-input
            v-model="createForm.authorizedAddress"
            placeholder="请输入钱包地址（0x开头）"
          />
        </el-form-item>

        <el-form-item label="授权类型" prop="authorizationType">
          <el-select v-model="createForm.authorizationType" placeholder="请选择授权类型">
            <el-option label="查看" value="view" />
            <el-option label="编辑" value="edit" />
            <el-option label="全部" value="all" />
          </el-select>
        </el-form-item>

        <el-form-item label="有效期" prop="expiryTime">
          <el-date-picker
            v-model="createForm.expiryTime"
            type="datetime"
            placeholder="选择有效期（选填，不选则为永久）"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="createForm.notes"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">
          创建
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import healthApi from '@/apis/health'

const router = useRouter()
const authStore = useAuthStore()

const authorizations = ref([])
const loading = ref(false)
const creating = ref(false)
const revokingIds = ref([])
const showCreateDialog = ref(false)
const createFormRef = ref(null)

const createForm = reactive({
  authorizedAddress: '',
  authorizationType: 'view',
  expiryTime: '',
  notes: ''
})

const createRules = {
  authorizedAddress: [
    { required: true, message: '请输入被授权地址', trigger: 'blur' },
    { pattern: /^0x[a-fA-F0-9]{40}$/, message: '请输入有效的钱包地址', trigger: 'blur' }
  ],
  authorizationType: [
    { required: true, message: '请选择授权类型', trigger: 'change' }
  ]
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待上链',
    1: '已生效',
    2: '已撤销',
    3: '已过期'
  }
  return statusMap[status] || '未知'
}

const getStatusTag = (status) => {
  const tagMap = {
    0: 'info',
    1: 'success',
    2: 'danger',
    3: 'warning'
  }
  return tagMap[status] || ''
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadAuthorizations = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await healthApi.getDataAuthorizations()
    if (response.code === 200 && response.data) {
      authorizations.value = Array.isArray(response.data) ? response.data : []
    } else {
      ElMessage.warning(response.message || '获取授权列表失败')
      authorizations.value = []
    }
  } catch (error) {
    console.error('加载授权列表失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    authorizations.value = []
  } finally {
    loading.value = false
  }
}

const handleCreate = async () => {
  if (!createFormRef.value) return

  await createFormRef.value.validate(async (valid) => {
    if (!valid) return

    creating.value = true
    try {
      const response = await healthApi.createDataAuthorization({
        authorizedAddress: createForm.authorizedAddress,
        authorizationType: createForm.authorizationType,
        expiryTime: createForm.expiryTime || undefined,
        notes: createForm.notes || undefined
      })

      if (response.code === 200) {
        ElMessage.success('授权创建成功')
        showCreateDialog.value = false
        // 重置表单
        createForm.authorizedAddress = ''
        createForm.authorizationType = 'view'
        createForm.expiryTime = ''
        createForm.notes = ''
        await loadAuthorizations()
      } else {
        ElMessage.error(response.message || '创建失败')
      }
    } catch (error) {
      ElMessage.error('创建失败，请稍后重试')
    } finally {
      creating.value = false
    }
  })
}

const handleRevoke = async (authorization) => {
  try {
    await ElMessageBox.confirm('确定要撤销该授权吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    revokingIds.value.push(authorization.id)
    try {
      const response = await healthApi.revokeDataAuthorization(authorization.id)
      if (response.code === 200) {
        ElMessage.success('授权已撤销')
        await loadAuthorizations()
      } else {
        ElMessage.error(response.message || '撤销失败')
      }
    } catch (error) {
      ElMessage.error('撤销失败，请稍后重试')
    } finally {
      revokingIds.value = revokingIds.value.filter(id => id !== authorization.id)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  loadAuthorizations()
})
</script>

<style scoped>
.data-authorization-container {
  max-width: 1400px;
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

.authorizations-list {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .data-authorization-container {
    padding: 10px;
  }
}
</style>
