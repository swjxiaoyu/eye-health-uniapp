<script setup>
import { ref, onMounted } from 'vue'
import * as api from '../../apis/banner'
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadToMinio } from '../../apis/upload'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('创建轮播图')
const formRef = ref(null)
const form = ref({
  id: null,
  title: '',
  description: '',
  image: '',
  linkUrl: '',
  linkType: 0, // 0-无链接 1-商品详情 2-分类页面 3-外部链接
  linkValue: '',
  sortOrder: 0,
  status: 1, // 0-禁用 1-启用
  startTime: '',
  endTime: ''
})

const statusMap = { 0: '禁用', 1: '启用' }
const linkTypeMap = {
  0: '无链接',
  1: '商品详情',
  2: '分类页面',
  3: '外部链接'
}

// 加载数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listBanners()
    if (res.code === 200 && res.data) {
      list.value = res.data.map((item) => ({
        id: item.id,
        title: item.title || '-',
        description: item.description || '-',
        image: item.image || '',
        linkUrl: item.linkUrl || '-',
        linkType: item.linkType || 0,
        linkTypeText: linkTypeMap[item.linkType] || '无链接',
        linkValue: item.linkValue || '-',
        sortOrder: item.sortOrder || 0,
        status: item.status,
        statusText: statusMap[item.status] || '禁用',
        clickCount: item.clickCount || 0,
        startTime: item.startTime ? item.startTime.replace('T', ' ') : '-',
        endTime: item.endTime ? item.endTime.replace('T', ' ') : '-',
        createdAt: item.createdTime ? item.createdTime.replace('T', ' ') : '-',
        _raw: item
      }))
    }
  } catch (error) {
    console.error('加载轮播图列表失败:', error)
    ElMessage.error('加载轮播图列表失败')
  } finally {
    loading.value = false
  }
}

// 打开创建对话框
const handleCreate = () => {
  form.value = {
    id: null,
    title: '',
    description: '',
    image: '',
    linkUrl: '',
    linkType: 0,
    linkValue: '',
    sortOrder: 0,
    status: 1,
    startTime: '',
    endTime: ''
  }
  dialogTitle.value = '创建轮播图'
  dialogVisible.value = true
}

// 打开编辑对话框
const handleEdit = (row) => {
  const raw = row._raw
  form.value = {
    id: raw.id,
    title: raw.title || '',
    description: raw.description || '',
    image: raw.image || '',
    linkUrl: raw.linkUrl || '',
    linkType: raw.linkType || 0,
    linkValue: raw.linkValue || '',
    sortOrder: raw.sortOrder || 0,
    status: raw.status !== undefined ? raw.status : 1,
    startTime: raw.startTime ? raw.startTime.replace('T', ' ').slice(0, 16) : '',
    endTime: raw.endTime ? raw.endTime.replace('T', ' ').slice(0, 16) : ''
  }
  dialogTitle.value = '编辑轮播图'
  dialogVisible.value = true
}

// 上传图片
const handleImageUpload = async (options) => {
  const { file } = options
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
    
    // 上传到MinIO（使用banners文件夹）
    const res = await uploadToMinio(formData, 'banners')
    
    if (res.code === 200 && res.data) {
      form.value.image = res.data
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error(res.message || '图片上传失败')
    }
  } catch (error) {
    console.error('上传图片失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '图片上传失败'
    ElMessage.error(errorMsg)
  }
}

// 保存
const handleSave = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const data = {
        title: form.value.title || undefined,
        description: form.value.description || undefined,
        image: form.value.image || undefined,
        linkUrl: form.value.linkUrl || undefined,
        linkType: form.value.linkType,
        linkValue: form.value.linkValue || undefined,
        sortOrder: form.value.sortOrder || 0,
        status: form.value.status,
        startTime: form.value.startTime ? form.value.startTime.replace(' ', 'T') : undefined,
        endTime: form.value.endTime ? form.value.endTime.replace(' ', 'T') : undefined
      }
      
      if (form.value.id) {
        // 更新
        const res = await api.updateBanner(form.value.id, data)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(res.message || '更新失败')
        }
      } else {
        // 创建
        const res = await api.createBanner(data)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(res.message || '创建失败')
        }
      }
    } catch (error) {
      console.error('保存失败:', error)
      const errorMsg = error.response?.data?.message || error.message || '保存失败，请重试'
      ElMessage.error(errorMsg)
    }
  })
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除轮播图「${row.title}」吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await api.deleteBanner(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchData()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败，请重试')
    }
  }
}

// 切换状态
const handleToggleStatus = async (row) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    await api.updateBanner(row.id, { status: newStatus })
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    fetchData()
  } catch (error) {
    console.error('切换状态失败:', error)
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px;">
      <div style="font-size:18px; font-weight:600;">轮播图管理</div>
      <el-button type="primary" @click="handleCreate">+ 创建轮播图</el-button>
    </div>
    
    <el-table :data="list" v-loading="loading" border>
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="图片" width="120" align="center">
        <template #default="{ row }">
          <el-image 
            v-if="row.image" 
            :src="row.image" 
            style="width:100px; height:60px; border-radius:4px;"
            fit="cover"
            :preview-src-list="[row.image]"
          />
          <span v-else style="color:#909399;">无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="150" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="linkTypeText" label="链接类型" width="120" align="center" />
      <el-table-column prop="linkValue" label="链接值" width="150" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.statusText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="clickCount" label="点击次数" width="100" align="center" />
      <el-table-column prop="startTime" label="开始时间" width="160" />
      <el-table-column prop="endTime" label="结束时间" width="160" />
      <el-table-column label="操作" width="200" fixed="right" align="center">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" size="small" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        label-width="100px"
        :rules="{
          title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
          image: [{ required: true, message: '请上传图片', trigger: 'change' }],
          sortOrder: [{ type: 'number', message: '请输入数字', trigger: 'blur' }]
        }"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="200" show-word-limit />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="图片" prop="image">
          <div style="display:flex; align-items:center; gap:16px;">
            <el-image
              v-if="form.image"
              :src="form.image"
              style="width:200px; height:120px; border-radius:4px; border:1px solid #ddd;"
              fit="cover"
            />
            <el-upload
              :http-request="handleImageUpload"
              :show-file-list="false"
              accept="image/*"
            >
              <el-button type="primary" size="small">上传图片</el-button>
            </el-upload>
            <el-button
              v-if="form.image"
              type="danger"
              size="small"
              @click="form.image = ''"
            >
              删除
            </el-button>
          </div>
          <div style="font-size:12px; color:#909399; margin-top:8px;">
            支持 JPG、PNG 格式，文件大小不超过 5MB，建议尺寸 750x300
          </div>
        </el-form-item>
        
        <el-form-item label="链接类型" prop="linkType">
          <el-select v-model="form.linkType" placeholder="请选择链接类型">
            <el-option label="无链接" :value="0" />
            <el-option label="商品详情" :value="1" />
            <el-option label="分类页面" :value="2" />
            <el-option label="外部链接" :value="3" />
          </el-select>
        </el-form-item>
        
        <el-form-item
          v-if="form.linkType === 1"
          label="商品ID"
          prop="linkValue"
        >
          <el-input
            v-model="form.linkValue"
            placeholder="请输入商品ID"
            type="number"
          />
        </el-form-item>
        
        <el-form-item
          v-if="form.linkType === 2"
          label="分类ID"
          prop="linkValue"
        >
          <el-input
            v-model="form.linkValue"
            placeholder="请输入分类ID"
            type="number"
          />
        </el-form-item>
        
        <el-form-item
          v-if="form.linkType === 3"
          label="外部链接"
          prop="linkValue"
        >
          <el-input
            v-model="form.linkValue"
            placeholder="请输入外部链接URL（如：https://example.com）"
          />
        </el-form-item>
        
        <el-form-item
          v-if="form.linkType === 0"
          label="跳转链接"
          prop="linkUrl"
        >
          <el-input
            v-model="form.linkUrl"
            placeholder="请输入跳转链接（如：/pages/mall/mall）"
          />
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="form.sortOrder"
            :min="0"
            placeholder="数字越小越靠前"
            style="width:200px;"
          />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间（可选）"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
            style="width:100%;"
          />
        </el-form-item>
        
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间（可选）"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
            style="width:100%;"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.page-card {
  margin: 0;
}

.page-card :deep(.el-card__body) {
  padding: 20px;
}
</style>

