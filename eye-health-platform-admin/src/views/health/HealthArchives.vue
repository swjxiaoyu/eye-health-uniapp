<script setup>
import { ref, onMounted } from 'vue'
import * as api from '../../apis/health'
const list = ref([])
const loading = ref(false)
const type = ref('')
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listHealthArchives({ type: type.value })
    const data = res.data || res
    const records = data.records || []
    // 适配后端区块链健康记录字段到表格展示模型
    list.value = records.map(r => ({
      id: r.id,
      userName: r.userId ?? '-',
      type: r.network ?? '-',
      title: r.eyeExamData || r.medicationRecord || r.dailyHabits || '-',
      source: '区块链',
      createdAt: r.createdTime ?? '-'
    }))
  } finally { loading.value = false }
}
onMounted(fetchData)
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px;">
      <el-select v-model="type" placeholder="档案类型" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="验光单" value="exam"/>
        <el-option label="用药记录" value="medicine"/>
        <el-option label="用眼习惯" value="habit"/>
        <el-option label="健康检查" value="health"/>
      </el-select>
      <el-button type="primary" @click="fetchData">刷新</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="userName" label="用户" width="160"/>
      <el-table-column prop="type" label="类型" width="140"/>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="source" label="数据源" width="140"/>
      <el-table-column prop="createdAt" label="创建时间" width="180"/>
      <el-table-column label="操作" width="160">
        <template #default>
          <el-button link type="primary">查看</el-button>
          <el-button link type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

