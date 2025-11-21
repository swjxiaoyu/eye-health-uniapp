<template>
  <div class="health-record-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <h2>健康档案</h2>
          <el-button type="primary" @click="$router.push('/health/add')">
            <el-icon><Plus /></el-icon>
            添加档案
          </el-button>
        </div>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="healthRecords.length === 0" class="empty-section">
        <el-empty description="暂无健康档案" :image-size="120">
          <el-button type="primary" @click="$router.push('/health/add')">
            添加档案
          </el-button>
        </el-empty>
      </div>

      <div v-else class="records-list">
        <el-row :gutter="20">
          <el-col
            v-for="record in healthRecords"
            :key="record.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
          >
            <el-card
              shadow="hover"
              class="record-card"
              @click="$router.push(`/health/${record.id}`)"
            >
              <div class="record-header">
                <h3 class="record-title">{{ record.title || '未命名档案' }}</h3>
                <el-tag :type="getRecordTypeTag(record.recordType)" size="small">
                  {{ getRecordTypeText(record.recordType) }}
                </el-tag>
              </div>
              <div class="record-content">
                <p class="record-text">{{ record.content || '暂无描述' }}</p>
              </div>
              <div class="record-footer">
                <div class="record-meta">
                  <span class="record-date">{{ formatDate(record.recordDate || record.createdTime) }}</span>
                  <span v-if="record.hospitalName" class="record-hospital">{{ record.hospitalName }}</span>
                </div>
                <div class="record-actions">
                  <el-button
                    type="primary"
                    link
                    size="small"
                    @click.stop="$router.push(`/health/edit/${record.id}`)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    type="danger"
                    link
                    size="small"
                    @click.stop="handleDelete(record)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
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
import healthApi from '@/apis/health'

const router = useRouter()
const authStore = useAuthStore()

const healthRecords = ref([])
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

const loadHealthRecords = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await healthApi.getHealthRecords()
    if (response.code === 200 && response.data) {
      const records = Array.isArray(response.data) ? response.data : []
      
      // 解析后端返回的JSON格式数据
      healthRecords.value = records.map(record => {
        let parsedData = null
        let recordType = 1
        
        // 根据字段存在情况确定类型并解析数据
        if (record.eyeExamData) {
          try {
            parsedData = JSON.parse(record.eyeExamData)
            recordType = 1 // 验光单或检查报告
          } catch (e) {
            parsedData = { content: record.eyeExamData }
          }
        } else if (record.medicationRecord) {
          try {
            parsedData = JSON.parse(record.medicationRecord)
            recordType = 3 // 用药记录
          } catch (e) {
            parsedData = { content: record.medicationRecord }
          }
        } else if (record.dailyHabits) {
          try {
            parsedData = JSON.parse(record.dailyHabits)
            recordType = 4 // 用眼习惯
          } catch (e) {
            parsedData = { content: record.dailyHabits }
          }
        }
        
        // 构造前端显示需要的record对象
        return {
          id: record.id,
          recordType: recordType,
          title: parsedData?.title || '未命名档案',
          recordDate: parsedData?.recordDate || '',
          hospitalName: parsedData?.hospitalName || '',
          doctorName: parsedData?.doctorName || '',
          content: parsedData?.content || '暂无描述',
          fileUrl: parsedData?.fileUrl || '',
          createdTime: record.createdTime
        }
      })
    } else {
      ElMessage.warning(response.message || '获取健康档案失败')
      healthRecords.value = []
    }
  } catch (error) {
    console.error('加载健康档案失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    healthRecords.value = []
  } finally {
    loading.value = false
  }
}

const handleDelete = async (record) => {
  try {
    await ElMessageBox.confirm('确定要删除该健康档案吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    const response = await healthApi.deleteHealthRecord(record.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      await loadHealthRecords()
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
  loadHealthRecords()
})
</script>

<style scoped>
.health-record-container {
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

.records-list {
  margin-top: 20px;
}

.record-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
}

.record-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.record-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.record-content {
  margin-bottom: 16px;
}

.record-text {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.record-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.record-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-date {
  font-size: 12px;
  color: #999;
}

.record-hospital {
  font-size: 12px;
  color: #666;
}

.record-actions {
  display: flex;
  gap: 8px;
}

@media (max-width: 768px) {
  .health-record-container {
    padding: 10px;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
