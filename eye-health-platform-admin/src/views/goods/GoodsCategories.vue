<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '../../apis/category'

const list = ref([])
const loading = ref(false)
const query = ref({ keyword: '', parentId: '', status: '', page: 1, size: 10 })
const total = ref(0)
const drawerVisible = ref(false)
const editingId = ref(null)
const form = ref({
  name: '', parentId: 0, level: 1, sortOrder: 0, icon: '', status: 1
})

const fetchData = async () => {
  loading.value = true
  try {
    const params = { ...query.value }
    if (!params.parentId) delete params.parentId
    if (!params.status) delete params.status
    const res = await api.listGoodsCategories(params)
    const data = res.data || res
    list.value = (data.records || []).map(r => ({
      ...r,
      statusText: r.status === 1 ? '启用' : '禁用',
      parentName: r.parentId === 0 || !r.parentId ? '顶级分类' : `父分类ID: ${r.parentId}`
    }))
    total.value = data.total || 0
  } catch (err) {
    ElMessage.error('获取分类列表失败')
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  editingId.value = null
  form.value = { name: '', parentId: 0, level: 1, sortOrder: 0, icon: '', status: 1 }
  drawerVisible.value = true
}

const openEdit = async (row) => {
  try {
    const res = await api.getGoodsCategoryDetail(row.id)
    const data = res.data || res
    editingId.value = row.id
    form.value = { ...data }
    drawerVisible.value = true
  } catch (err) {
    ElMessage.error('获取分类详情失败')
  }
}

const submit = async () => {
  try {
    if (editingId.value) {
      await api.updateGoodsCategory(editingId.value, form.value)
      ElMessage.success('更新成功')
    } else {
      await api.createGoodsCategory(form.value)
      ElMessage.success('创建成功')
    }
    drawerVisible.value = false
    await fetchData()
  } catch (err) {
    ElMessage.error(editingId.value ? '更新失败' : '创建失败')
  }
}

const handleDelete = async (row) => {
  if (!confirm(`确定删除「${row.name}」吗？`)) return
  try {
    await api.deleteGoodsCategory(row.id)
    ElMessage.success('删除成功')
    await fetchData()
  } catch (err) {
    ElMessage.error('删除失败')
  }
}

onMounted(fetchData)
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px; flex-wrap:wrap;">
      <el-input v-model="query.keyword" placeholder="搜索分类名称" style="max-width:260px;" />
      <el-input v-model="query.parentId" placeholder="父分类ID" style="width:120px;" />
      <el-select v-model="query.status" placeholder="状态" style="width:120px;">
        <el-option label="全部" value="" />
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button type="success" @click="openCreate">新增分类</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column type="index" label="序号" width="80" />
      <el-table-column prop="id" label="分类ID" width="100" />
      <el-table-column prop="name" label="分类名称" width="200" />
      <el-table-column prop="parentName" label="父分类" width="150" />
      <el-table-column prop="level" label="层级" width="100" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column prop="icon" label="图标" width="150" show-overflow-tooltip />
      <el-table-column prop="statusText" label="状态" width="100" />
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="220" fixed="right">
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

  <el-drawer v-model="drawerVisible" size="480px" :title="editingId ? '编辑分类' : '新增分类'">
    <el-form :model="form" label-width="100px">
      <el-form-item label="分类名称">
        <el-input v-model="form.name" placeholder="请输入分类名称" />
      </el-form-item>
      <el-form-item label="父分类ID">
        <el-input-number v-model="form.parentId" :min="0" placeholder="0表示顶级分类" />
      </el-form-item>
      <el-form-item label="层级">
        <el-input-number v-model="form.level" :min="1" :max="3" />
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sortOrder" :min="0" />
      </el-form-item>
      <el-form-item label="图标">
        <el-input v-model="form.icon" placeholder="图标URL或图标类名" />
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
      </el-form-item>
      <div style="text-align:right; margin-top:16px;">
        <el-button @click="drawerVisible=false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </div>
    </el-form>
  </el-drawer>
</template>

