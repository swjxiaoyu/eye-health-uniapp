<template>
  <div class="health-record-add-container">
    <el-card shadow="never">
      <template #header>
        <h2>添加健康档案</h2>
      </template>

      <el-form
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
            placeholder="请输入档案内容，如：左眼-2.00D，右眼-1.75D"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="附件上传">
          <el-upload
            class="file-upload"
            :http-request="handleUpload"
            :file-list="fileList"
            :limit="1"
            :before-upload="beforeUpload"
            :disabled="uploading"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择文件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持PDF、图片等格式，文件大小不超过10MB
              </div>
            </template>
          </el-upload>
          <div v-if="recordForm.fileUrl" style="margin-top: 8px;">
            <el-link :href="recordForm.fileUrl" target="_blank" type="primary">查看已上传文件</el-link>
          </div>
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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import healthApi from '@/apis/health'
import uploadApi from '@/apis/upload'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref(null)
const submitting = ref(false)
const uploading = ref(false)
const fileList = ref([])

const recordForm = reactive({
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

const beforeUpload = (file) => {
  const isValidType = ['image/jpeg', 'image/png', 'image/jpg', 'application/pdf'].includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isValidType) {
    ElMessage.error('上传文件只能是图片或PDF格式!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('上传文件大小不能超过10MB!')
    return false
  }
  return true
}

// 自定义上传处理
const handleUpload = async (options) => {
  const file = options.file
  if (!beforeUpload(file)) {
    return false
  }
  
  // 上传文件到服务器
  uploading.value = true
  try {
    // 根据文件类型选择上传接口
    const response = await uploadApi.uploadImage(file, 'health-records')
    if (response.code === 200 && response.data) {
      recordForm.fileUrl = response.data
      fileList.value = [{
        name: file.name,
        url: response.data
      }]
      ElMessage.success('文件上传成功')
    } else {
      ElMessage.error(response.message || '文件上传失败')
      return false
    }
  } catch (error) {
    console.error('文件上传失败:', error)
    ElMessage.error('文件上传失败，请稍后重试')
    return false
  } finally {
    uploading.value = false
  }
  
  return false // 阻止默认上传
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      // 根据recordType将数据映射到后端字段
      // recordType: 1=验光单, 2=检查报告, 3=用药记录, 4=用眼习惯
      const recordData = {
        // 根据类型映射到对应字段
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

      const response = await healthApi.addHealthRecord(recordData)

      if (response.code === 200) {
        ElMessage.success('添加成功')
        router.push('/health')
      } else {
        ElMessage.error(response.message || '添加失败')
      }
    } catch (error) {
      console.error('添加健康档案失败:', error)
      ElMessage.error('添加失败，请稍后重试')
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
.health-record-add-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.file-upload {
  width: 100%;
}

@media (max-width: 768px) {
  .health-record-add-container {
    padding: 10px;
  }
}
</style>
