<template>
  <div class="vision-test-container">
    <div class="page-header">
      <h2>视力检测记录</h2>
      <el-button type="primary" @click="showAddDialog = true">+ 添加记录</el-button>
    </div>

    <!-- 记录列表 -->
    <el-table v-loading="loading" :data="records" stripe style="width: 100%">
      <el-table-column prop="testType" label="检测类型" width="150" />
      <el-table-column prop="testTime" label="检测时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.testTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="leftEyeResult" label="左眼" width="100" />
      <el-table-column prop="rightEyeResult" label="右眼" width="100" />
      <el-table-column prop="notes" label="备注" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="editRecord(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteRecord(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <el-empty v-if="!loading && records.length === 0" description="暂无视力检测记录" />

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingRecord ? '编辑记录' : '添加记录'"
      width="600px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="检测类型" required>
          <el-select v-model="formData.testType" placeholder="请选择检测类型" style="width: 100%">
            <el-option label="视力表检测" value="视力表检测" />
            <el-option label="电脑验光" value="电脑验光" />
            <el-option label="散瞳验光" value="散瞳验光" />
            <el-option label="眼底检查" value="眼底检查" />
            <el-option label="眼压测量" value="眼压测量" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="左眼结果" required>
          <el-select v-model="formData.leftEyeResult" placeholder="请选择左眼视力" style="width: 100%">
            <el-option
              v-for="level in visionLevels"
              :key="level"
              :label="level"
              :value="level"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="右眼结果" required>
          <el-select v-model="formData.rightEyeResult" placeholder="请选择右眼视力" style="width: 100%">
            <el-option
              v-for="level in visionLevels"
              :key="level"
              :label="level"
              :value="level"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="检测时间" required>
          <el-date-picker
            v-model="formData.testTime"
            type="datetime"
            placeholder="选择检测时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="formData.notes"
            type="textarea"
            :rows="3"
            placeholder="可选，记录检测时的特殊情况"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveRecord" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import healthApi from '@/apis/health'

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const showAddDialog = ref(false)
const editingRecord = ref(null)

const visionLevels = [
  '5.0', '4.9', '4.8', '4.7', '4.6', '4.5', '4.4', '4.3', '4.2', '4.1', '4.0',
  '3.9', '3.8', '3.7', '3.6', '3.5', '3.4', '3.3', '3.2', '3.1', '3.0',
  '2.9', '2.8', '2.7', '2.6', '2.5', '2.4', '2.3', '2.2', '2.1', '2.0',
  '1.9', '1.8', '1.7', '1.6', '1.5', '1.4', '1.3', '1.2', '1.1', '1.0',
  '0.9', '0.8', '0.7', '0.6', '0.5', '0.4', '0.3', '0.2', '0.1', '0.05'
]

const formData = ref({
  testType: '',
  leftEyeResult: '',
  rightEyeResult: '',
  testTime: '',
  notes: ''
})

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return new Date(timeStr).toLocaleString('zh-CN')
}

const loadRecords = async () => {
  loading.value = true
  try {
    const response = await healthApi.getVisionTestRecords()
    if (response.code === 200 && response.data) {
      records.value = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('加载视力检测记录失败:', error)
    ElMessage.error('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const saveRecord = async () => {
  if (!formData.value.testType || !formData.value.leftEyeResult || !formData.value.rightEyeResult || !formData.value.testTime) {
    ElMessage.warning('请填写完整信息')
    return
  }

  saving.value = true
  try {
    const data = {
      testType: formData.value.testType,
      leftEyeResult: formData.value.leftEyeResult,
      rightEyeResult: formData.value.rightEyeResult,
      testTime: formData.value.testTime,
      notes: formData.value.notes || ''
    }

    if (editingRecord.value) {
      await healthApi.updateVisionTestRecord(editingRecord.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await healthApi.addVisionTestRecord(data)
      ElMessage.success('添加成功')
    }

    showAddDialog.value = false
    resetForm()
    await loadRecords()
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

const editRecord = (record) => {
  editingRecord.value = record
  formData.value = {
    testType: record.testType || '',
    leftEyeResult: record.leftEyeResult || '',
    rightEyeResult: record.rightEyeResult || '',
    testTime: record.testTime || '',
    notes: record.notes || ''
  }
  showAddDialog.value = true
}

const deleteRecord = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '确认删除', {
      type: 'warning'
    })
    await healthApi.deleteVisionTestRecord(id)
    ElMessage.success('删除成功')
    await loadRecords()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  }
}

const resetForm = () => {
  editingRecord.value = null
  formData.value = {
    testType: '',
    leftEyeResult: '',
    rightEyeResult: '',
    testTime: '',
    notes: ''
  }
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.vision-test-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}
</style>










