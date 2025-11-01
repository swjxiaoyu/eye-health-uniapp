<script setup>
import { ref, onMounted } from 'vue'
import * as api from '../../apis/goods'
import { uploadToMinio } from '../../apis/upload'
const list = ref([])
const loading = ref(false)
const query = ref({ keyword: '', category: '', page: 1, size: 10 })
const total = ref(0)
const drawerVisible = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = ref({
  name: '', categoryId: null, price: null, originalPrice: null, stock: 0, sales: 0,
  description: '', images: '', specifications: '', usageMethod: '', precautions: '',
  traceCode: '', status: 1
})
const imageList = ref([]) // 当前编辑的图片数组（url 列表）
const openCreate = () => {
  editingId.value = null
  form.value = { name: '', categoryId: null, price: null, originalPrice: null, stock: 0, sales: 0,
    description: '', images: '', specifications: '', usageMethod: '', precautions: '', traceCode: '', status: 1 }
  imageList.value = []
  drawerVisible.value = true
}
const openEdit = async (row) => {
  const res = await api.getGoodsDetail(row.id)
  const d = res.data || res
  editingId.value = row.id
  form.value = { ...d }
  // 解析已有图片为数组
  imageList.value = getImages(d.images)
  drawerVisible.value = true
}
const submit = async () => {
  const data = { ...form.value }
  // 将图片数组写入 images（JSON 数组字符串），后端也可直接接收数组
  data.images = JSON.stringify(imageList.value)
  if (editingId.value) {
    await api.updateGoods(editingId.value, data)
  } else {
    await api.createGoods(data)
  }
  drawerVisible.value = false
  await fetchData()
}
const handleDelete = async (row) => {
  if (confirm(`确定删除「${row.name}」吗？`)) {
    await api.deleteGoods(row.id)
    await fetchData()
  }
}

// 上传相关
const uploadHeaders = { }
const handleUpload = async (options) => {
  const fd = new FormData()
  fd.append('file', options.file)
  const res = await uploadToMinio(fd)
  const resp = res?.data ?? res
  let url = ''
  if (typeof resp === 'string') {
    url = resp
  } else if (typeof resp?.data === 'string') {
    url = resp.data
  } else {
    url = resp?.url || resp?.data?.url || resp?.data?.path || ''
  }
  if (url) imageList.value.push(url)
  options.onSuccess?.(resp)
}
const removeImageAt = (idx) => { imageList.value.splice(idx, 1) }
const getCover = (images) => {
  if (!images) return ''
  // 兼容 JSON 数组 / 逗号分隔 / 单一字符串
  try {
    const arr = JSON.parse(images)
    if (Array.isArray(arr) && arr.length) return arr[0]
  } catch {}
  if (typeof images === 'string') {
    const parts = images.split(',').map(s => s.trim()).filter(Boolean)
    return parts[0] || images
  }
  return ''
}
const getImages = (images) => {
  if (!images) return []
  try { const arr = JSON.parse(images); if (Array.isArray(arr)) return arr.filter(Boolean) } catch {}
  if (typeof images === 'string') return images.split(',').map(s => s.trim()).filter(Boolean)
  return []
}
const categoryText = (id) => {
  // 若后端仅返回 categoryId，这里做一个简单映射；未知则展示原值
  const map = {
    1: '营养补充剂',
    2: '护眼设备',
    3: '眼药水',
    4: '护理用品',
    5: '其他'
  }
  return map[id] || id || '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listGoods({ ...query.value })
    const data = res.data || res
    const records = data.records || []
    list.value = records.map(r => ({ 
      ...r,
      cover: getCover(r.images),
      imagesArr: getImages(r.images),
      categoryText: categoryText(r.categoryId),
      statusText: (r.status === 1 || r.status === '1') ? '上架' : '下架'
    }))
    total.value = data.total || 0
  } finally { loading.value = false }
}
onMounted(fetchData)
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px;">
      <el-input v-model="query.keyword" placeholder="搜索商品名称/编号" style="max-width:280px;" />
      <el-select v-model="query.category" placeholder="分类" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="营养补充剂" value="supplement"/>
        <el-option label="护眼设备" value="equipment"/>
        <el-option label="眼药水" value="medicine"/>
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button type="success" @click="openCreate">新增商品</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column  type="index" label="序号" width="80" />

      <el-table-column label="图片" width="220">
        <template #default="{ row }">
          <div style="display:flex; gap:6px; align-items:center;">
            <template v-if="row.imagesArr && row.imagesArr.length">
              <el-image v-for="(img, idx) in row.imagesArr.slice(0,3)" :key="idx"
                        :src="img" :preview-src-list="row.imagesArr"
                        :preview-teleported="true" :z-index="4000"
                        fit="cover" style="width:56px; height:56px; border-radius:6px;"/>
            </template>
            <div v-else style="width:56px; height:56px; background:#f2f3f5; border-radius:6px;"></div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="categoryText" label="分类" width="140" />
      <el-table-column label="价格" width="120">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column prop="sales" label="销量" width="100" />
      <el-table-column prop="description" label="描述" min-width="240" show-overflow-tooltip />
      <el-table-column prop="usageMethod" label="使用方法" min-width="180" show-overflow-tooltip />
      <el-table-column prop="traceCode" label="溯源码" width="160" show-overflow-tooltip />
      <el-table-column prop="statusText" label="上架" width="100" />
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="display:flex; justify-content:flex-end; margin-top:12px;">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="query.size"
        v-model:current-page="query.page"
        @current-change="fetchData"
      />
    </div>
  </el-card>

  <el-drawer v-model="drawerVisible" size="620px" :title="editingId ? '编辑商品' : '新增商品'">
    <el-form ref="formRef" :model="form" label-width="96px">
      <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="分类ID"><el-input v-model.number="form.categoryId" /></el-form-item>
      <el-form-item label="价格"><el-input v-model.number="form.price" /></el-form-item>
      <el-form-item label="原价"><el-input v-model.number="form.originalPrice" /></el-form-item>
      <el-form-item label="库存"><el-input v-model.number="form.stock" /></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      <el-form-item label="商品图片">
        <el-upload
          class="upload-block"
          :http-request="handleUpload"
          :headers="uploadHeaders"
          list-type="picture-card"
          :show-file-list="false">
          <div>上传</div>
        </el-upload>
        <div style="display:flex; flex-wrap:wrap; gap:8px;">
          <div v-for="(url,idx) in imageList" :key="idx" style="position:relative;">
            <img :src="url" style="width:92px; height:92px; object-fit:cover; border-radius:6px;"/>
            <el-icon style="position:absolute; right:4px; top:4px; cursor:pointer; color:#f56c6c;" @click="removeImageAt(idx)">
              <i class="el-icon-close"></i>
            </el-icon>
          </div>
        </div>
      </el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      <el-form-item label="使用方法"><el-input v-model="form.usageMethod" type="textarea" /></el-form-item>
      <el-form-item label="注意事项"><el-input v-model="form.precautions" type="textarea" /></el-form-item>
      <el-form-item label="溯源码"><el-input v-model="form.traceCode" /></el-form-item>
      <div style="text-align:right; margin-top:8px;">
        <el-button @click="drawerVisible=false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </div>
    </el-form>
  </el-drawer>
</template>

