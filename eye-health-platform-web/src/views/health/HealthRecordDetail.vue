<template>
  <div class="health-record-detail-container">
    <el-card shadow="never" v-if="record">
      <template #header>
        <div class="header">
          <h2>{{ record.title || '健康档案详情' }}</h2>
          <div class="header-actions">
            <el-button type="primary" @click="$router.push(`/health/edit/${record.id}`)">
              编辑
            </el-button>
            <el-button @click="$router.back()">返回</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="档案类型">
          <el-tag :type="getRecordTypeTag(record.recordType)">
            {{ getRecordTypeText(record.recordType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="记录日期">
          {{ formatDate(record.recordDate || record.createdTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="医院/机构" v-if="record.hospitalName">
          {{ record.hospitalName }}
        </el-descriptions-item>
        <el-descriptions-item label="医生姓名" v-if="record.doctorName">
          {{ record.doctorName }}
        </el-descriptions-item>
        <el-descriptions-item label="档案内容" :span="2">
          <div class="content-text">{{ record.content || '暂无内容' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="附件" v-if="record.fileUrl" :span="2">
          <el-link :href="record.fileUrl" target="_blank" type="primary">
            查看附件
          </el-link>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(record.createdTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间" v-if="record.updatedTime">
          {{ formatDateTime(record.updatedTime) }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 区块链信息 -->
      <el-card shadow="never" class="blockchain-card" style="margin-top: 20px;" v-if="record.transactionHash">
        <template #header>
          <h3>区块链信息</h3>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="交易哈希">
            <el-link :href="`https://etherscan.io/tx/${record.transactionHash}`" target="_blank" type="primary">
              {{ record.transactionHash }}
            </el-link>
          </el-descriptions-item>
          <el-descriptions-item label="区块高度" v-if="record.blockNumber">
            {{ record.blockNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="上链时间" v-if="record.blockchainTime">
            {{ formatDateTime(record.blockchainTime) }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-card>

    <el-skeleton v-else :loading="loading" :rows="10" animated />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import healthApi from '@/apis/health'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const record = ref(null)
const loading = ref(false)

const getRecordTypeText = (type) => {
  const typeMap = {
    1: '验光单',
    2: '检查报告',
    3: '用药记录',
    4: '用眼习惯'
  }
  return typeMap[type] || '其他'
}

const getRecordTypeTag = (type) => {
  const tagMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'info'
  }
  return tagMap[type] || ''
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadRecordDetail = async () => {
  const recordId = route.params.id
  if (!recordId) {
    ElMessage.error('档案ID无效')
    router.push('/health')
    return
  }

  loading.value = true
  try {
    const response = await healthApi.getHealthRecordDetail(recordId)
    if (response.code === 200 && response.data) {
      const backendRecord = response.data
      
      // 从后端数据中解析出前端需要的格式
      let parsedData = null
      let recordType = 1
      
      if (backendRecord.eyeExamData) {
        try {
          parsedData = JSON.parse(backendRecord.eyeExamData)
          recordType = 1 // 验光单或检查报告
        } catch (e) {
          parsedData = { content: backendRecord.eyeExamData }
        }
      } else if (backendRecord.medicationRecord) {
        try {
          parsedData = JSON.parse(backendRecord.medicationRecord)
          recordType = 3 // 用药记录
        } catch (e) {
          parsedData = { content: backendRecord.medicationRecord }
        }
      } else if (backendRecord.dailyHabits) {
        try {
          parsedData = JSON.parse(backendRecord.dailyHabits)
          recordType = 4 // 用眼习惯
        } catch (e) {
          parsedData = { content: backendRecord.dailyHabits }
        }
      }
      
      // 构造前端显示需要的record对象
      record.value = {
        id: backendRecord.id,
        recordType: recordType,
        title: parsedData?.title || '',
        recordDate: parsedData?.recordDate || '',
        hospitalName: parsedData?.hospitalName || '',
        doctorName: parsedData?.doctorName || '',
        content: parsedData?.content || '',
        fileUrl: parsedData?.fileUrl || '',
        createdTime: backendRecord.createdTime,
        updatedTime: backendRecord.createdTime, // 使用创建时间作为更新时间
        transactionHash: backendRecord.transactionHash,
        blockNumber: backendRecord.blockNumber,
        blockchainTime: backendRecord.timestamp ? new Date(backendRecord.timestamp * 1000).toISOString() : null
      }
    } else {
      ElMessage.error(response.message || '获取档案详情失败')
      router.push('/health')
    }
  } catch (error) {
    console.error('加载健康档案详情失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    router.push('/health')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  loadRecordDetail()
})
</script>

<style scoped>
.health-record-detail-container {
  max-width: 1000px;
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

.header-actions {
  display: flex;
  gap: 12px;
}

.content-text {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.blockchain-card h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

@media (max-width: 768px) {
  .health-record-detail-container {
    padding: 10px;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .header-actions {
    width: 100%;
  }

  .header-actions .el-button {
    flex: 1;
  }
}
</style>
