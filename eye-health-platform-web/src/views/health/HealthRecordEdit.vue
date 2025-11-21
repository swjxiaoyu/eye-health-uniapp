<template>
  <div class="health-record-edit-container">
    <el-card shadow="never">
      <template #header>
        <h2>编辑健康档案</h2>
      </template>

      <el-skeleton v-if="loading" :rows="10" animated />

      <el-form
        v-else
        ref="formRef"
        :model="recordForm"
        :rules="rules"
        label-width="120px"
        label-position="left"
      >
        <el-form-item label="档案类型" prop="recordType">
          <el-radio-group v-model="recordForm.recordType">
            <el-radio :label="1">验光单</el-radio>
            <el-radio :label="2">检查报告</el-radio>
            <el-radio :label="3">用药记录</el-radio>
            <el-radio :label="4">用眼习惯</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="档案标题" prop="title">
          <el-input
            v-model="recordForm.title"
            placeholder="请输入档案标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="记录日期" prop="recordDate">
          <el-date-picker
            v-model="recordForm.recordDate"
            type="date"
            placeholder="选择记录日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="医院/机构" prop="hospitalName">
          <el-input
            v-model="recordForm.hospitalName"
            placeholder="请输入医院或机构名称（选填）"
          />
        </el-form-item>

        <el-form-item label="医生姓名" prop="doctorName">
          <el-input
            v-model="recordForm.doctorName"
            placeholder="请输入医生姓名（选填）"
          />
        </el-form-item>

        <el-form-item label="档案内容" prop="content">
          <el-input
            v-model="recordForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入档案内容"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            保存
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import healthApi from '@/apis/health'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)

const recordForm = reactive({
  id: null,
  recordType: 1,
  title: '',
  recordDate: '',
  hospitalName: '',
  doctorName: '',
  content: '',
  fileUrl: ''
})

const rules = {
  recordType: [{ required: true, message: '请选择档案类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入档案标题', trigger: 'blur' }],
  recordDate: [{ required: true, message: '请选择记录日期', trigger: 'change' }],
  content: [{ required: true, message: '请输入档案内容', trigger: 'blur' }]
}

const loadRecord = async () => {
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
      const record = response.data
      recordForm.id = record.id
      
      // 从JSON字符串中解析数据，确定recordType并提取字段
      let parsedData = null
      if (record.eyeExamData) {
        try {
          parsedData = JSON.parse(record.eyeExamData)
          recordForm.recordType = 1 // 验光单或检查报告
        } catch (e) {
          parsedData = { content: record.eyeExamData }
        }
      } else if (record.medicationRecord) {
        try {
          parsedData = JSON.parse(record.medicationRecord)
          recordForm.recordType = 3 // 用药记录
        } catch (e) {
          parsedData = { content: record.medicationRecord }
        }
      } else if (record.dailyHabits) {
        try {
          parsedData = JSON.parse(record.dailyHabits)
          recordForm.recordType = 4 // 用眼习惯
        } catch (e) {
          parsedData = { content: record.dailyHabits }
        }
      }
      
      // 设置表单字段
      if (parsedData) {
        recordForm.title = parsedData.title || ''
        recordForm.recordDate = parsedData.recordDate || ''
        recordForm.hospitalName = parsedData.hospitalName || ''
        recordForm.doctorName = parsedData.doctorName || ''
        recordForm.content = parsedData.content || ''
        recordForm.fileUrl = parsedData.fileUrl || ''
      } else {
        recordForm.recordType = 1
        recordForm.title = ''
        recordForm.recordDate = ''
        recordForm.hospitalName = ''
        recordForm.doctorName = ''
        recordForm.content = ''
        recordForm.fileUrl = ''
      }
    } else {
      ElMessage.error(response.message || '获取档案信息失败')
      router.push('/health')
    }
  } catch (error) {
    console.error('加载健康档案失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    router.push('/health')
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
      // 根据recordType将数据映射到后端字段
      const recordData = {
        eyeExamData: recordForm.recordType === 1 || recordForm.recordType === 2 
          ? JSON.stringify({
              title: recordForm.title,
              recordDate: recordForm.recordDate,
              hospitalName: recordForm.hospitalName,
              doctorName: recordForm.doctorName,
              content: recordForm.content,
              fileUrl: recordForm.fileUrl
            })
          : undefined,
        dailyHabits: recordForm.recordType === 4
          ? JSON.stringify({
              title: recordForm.title,
              recordDate: recordForm.recordDate,
              content: recordForm.content,
              fileUrl: recordForm.fileUrl
            })
          : undefined,
        medicationRecord: recordForm.recordType === 3
          ? JSON.stringify({
              title: recordForm.title,
              recordDate: recordForm.recordDate,
              hospitalName: recordForm.hospitalName,
              doctorName: recordForm.doctorName,
              content: recordForm.content,
              fileUrl: recordForm.fileUrl
            })
          : undefined
      }

      // 移除undefined字段
      Object.keys(recordData).forEach(key => {
        if (recordData[key] === undefined) {
          delete recordData[key]
        }
      })

      // 注意：后端暂不支持更新接口，所以先删除旧记录，再添加新记录
      try {
        // 先删除旧记录
        const deleteResponse = await healthApi.deleteHealthRecord(recordForm.id)
        if (deleteResponse.code !== 200) {
          ElMessage.error('删除旧记录失败，无法更新')
          return
        }
        
        // 添加新记录
        const addResponse = await healthApi.addHealthRecord(recordData)
        if (addResponse.code === 200) {
          ElMessage.success('更新成功')
          router.push('/health')
        } else {
          ElMessage.error(addResponse.message || '更新失败')
        }
      } catch (error) {
        console.error('更新健康档案失败:', error)
        ElMessage.error('更新失败：由于后端不支持更新接口，已尝试删除后重新添加，但操作失败')
      }
    } catch (error) {
      console.error('更新健康档案失败:', error)
      ElMessage.error('更新失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  loadRecord()
})
</script>

<style scoped>
.health-record-edit-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

@media (max-width: 768px) {
  .health-record-edit-container {
    padding: 10px;
  }
}
</style>
