<script setup>
import { ref, onMounted } from 'vue'
import * as api from '../../apis/health'
const list = ref([])
const loading = ref(false)
const type = ref('')
const keyword = ref('')
const detailVisible = ref(false)
const detail = ref({})
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listHealthArchives({ type: type.value, keyword: keyword.value })
    const data = res.data || res
    const records = data.records || []
    // 适配后端区块链健康记录字段到表格展示模型
    list.value = records.map(r => {
      // 根据内容字段判断档案类型
      let archiveType = '-'
      if (r.eyeExamData) archiveType = '验光单'
      else if (r.medicationRecord) archiveType = '用药记录'
      else if (r.dailyHabits) archiveType = '用眼习惯'
      
      return {
        id: r.id,
        userName: r.userId ?? '-',
        archiveType: archiveType,
        network: r.network ?? '-',
        title: r.eyeExamData || r.medicationRecord || r.dailyHabits || '-',
        transactionHash: r.transactionHash || '-',
        source: '区块链',
        createdAt: r.createdTime ?? '-',
        _raw: r
      }
    })
  } finally { loading.value = false }
}
onMounted(fetchData)
const handleView = async (row) => {
  const res = await api.getHealthArchiveDetail(row.id)
  detail.value = res.data || res
  detailVisible.value = true
}
const handleDelete = async (row) => {
  if (confirm(`确定删除该健康档案吗？`)) {
    await api.deleteHealthArchive(row.id)
    await fetchData()
  }
}
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px; flex-wrap:wrap;">
      <el-input v-model="keyword" placeholder="搜索用户ID/钱包地址/内容" style="max-width:260px;" />
      <el-select v-model="type" placeholder="档案类型" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="验光单" value="exam"/>
        <el-option label="用药记录" value="medicine"/>
        <el-option label="用眼习惯" value="habit"/>
        <el-option label="健康检查" value="health"/>
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column type="index" label="序号" width="80" />
      <el-table-column prop="userName" label="用户" width="120"/>
      <el-table-column prop="archiveType" label="档案类型" width="120"/>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip/>
      <el-table-column prop="transactionHash" label="交易哈希" min-width="240" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.transactionHash !== '-'" style="font-family: monospace; font-size: 12px;">
            {{ row.transactionHash.substring(0, 20) }}...
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="network" label="区块链网络" width="140"/>
      <el-table-column prop="createdAt" label="创建时间" width="180"/>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-drawer v-model="detailVisible" size="520px" title="健康档案详情">
    <div style="line-height:28px;">
      <div><b>ID：</b>{{ detail.id }}</div>
      <div><b>用户ID：</b>{{ detail.userId || '-' }}</div>
      <div><b>钱包地址：</b>{{ detail.walletAddress || '-' }}</div>
      <div><b>区块链网络：</b>{{ detail.network || '-' }}</div>
      <div v-if="detail.eyeExamData"><b>验光数据：</b>{{ detail.eyeExamData }}</div>
      <div v-if="detail.dailyHabits"><b>用眼习惯：</b>{{ detail.dailyHabits }}</div>
      <div v-if="detail.medicationRecord"><b>用药记录：</b>{{ detail.medicationRecord }}</div>
      <div v-if="detail.transactionHash"><b>交易哈希：</b>{{ detail.transactionHash }}</div>
      <div v-if="detail.blockNumber"><b>区块号：</b>{{ detail.blockNumber }}</div>
      <div v-if="detail.blockHash"><b>区块哈希：</b>{{ detail.blockHash }}</div>
      <div v-if="detail.timestamp"><b>时间戳：</b>{{ detail.timestamp }}</div>
      <div><b>创建时间：</b>{{ (detail.createdTime || '').toString().replace('T',' ') }}</div>
      <div v-if="detail.updatedTime"><b>更新时间：</b>{{ (detail.updatedTime || '').toString().replace('T',' ') }}</div>
    </div>
  </el-drawer>
</template>

