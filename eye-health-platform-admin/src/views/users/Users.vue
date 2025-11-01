<script setup>
import { ref, onMounted } from 'vue'
import * as api from '../../apis/user'
import { ElMessage, ElMessageBox } from 'element-plus'
const list = ref([])
const loading = ref(false)
const query = ref({ keyword: '', page: 1, size: 10 })
const total = ref(0)
const loginTypeMap = { 1: '钱包登录', 0: '账号密码', 2: '短信登录' }
const statusMapCn = { 1: '正常', 0: '禁用' }
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listUsers({ keyword: query.value.keyword, page: query.value.page, size: query.value.size })
    // 兼容多种返回结构：{data:{records,total}} 或 直接 {records,total}
    const data = res.data || res
    const records = data.records || data.list || []
    // 适配后端字段为表格列
    list.value = records.map((r) => ({
      id: r.id,
      avatar: r.avatar || '',
      name: r.username || r.nickname || r.name || '-',
      nickname: r.nickname || '-',
      phone: r.phone || '-',
      email: r.email || '-',
      walletAddress: r.walletAddress || '-',
      status: r.status,
      statusText: statusMapCn[r.status] || (r.status === 1 ? '正常' : '禁用'),
      loginTypeText: loginTypeMap[r.loginType] || '-',
      createdAt: (r.createdTime || r.createTime || '').toString().replace('T',' '),
      _raw: r,
    }))
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
onMounted(fetchData)

const handleView = async (row) => {
  try {
    const res = await api.getUserDetail(row.id)
    const d = (res.data || res)
    const data = { ...row._raw, ...d }
    ElMessageBox.alert(
      `用户名：${data.username || row.name}<br/>`+
      `昵称：${data.nickname || '-'}<br/>`+
      `钱包地址：${data.walletAddress || '-'}<br/>`+
      `登录方式：${loginTypeMap[data.loginType] || '-'}<br/>`+
      `状态：${statusMapCn[data.status] || (data.status === 1 ? '正常' : '禁用')}<br/>`+
      `邮箱：${data.email || '-'}<br/>`+
      `手机号：${data.phone || '-'}<br/>`+
      `创建时间：${(data.createdTime || '').toString().replace('T',' ')}`,
      '用户详情',
      { dangerouslyUseHTMLString: true }
    )
  } catch (e) {
    ElMessage.error('获取用户详情失败')
  }
}

const handleDisable = async (row) => {
  const isEnabled = row.status === 1
  try {
    await ElMessageBox.confirm(
      isEnabled ? `确定要禁用用户「${row.name || row.username}」吗？` : `确定要恢复用户「${row.name || row.username}」吗？`,
      '提示'
    )
    if (isEnabled) {
      await api.disableUser(row.id)
      ElMessage.success('已禁用')
    } else {
      await api.enableUser(row.id)
      ElMessage.success('已恢复')
    }
    fetchData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px;">
      <el-input v-model="query.keyword" placeholder="搜索用户名/手机号/邮箱" style="max-width:280px;" />
      <el-button type="primary" @click="fetchData">搜索</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column  type="index" label="序号" width="80" />
      <el-table-column label="头像" width="90">
        <template #default="{ row }">
          <el-avatar :size="40" :src="row.avatar" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="用户名" width="160" />
      <el-table-column prop="nickname" label="昵称" width="140" />
      <el-table-column prop="phone" label="手机号" width="150" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="walletAddress" label="钱包地址" min-width="220" show-overflow-tooltip />
      <el-table-column prop="loginTypeText" label="登录方式" width="120" />
      <el-table-column prop="statusText" label="状态" width="100" />
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
          <el-button
            v-if="row.status === 1"
            link type="danger" @click="handleDisable(row)">禁用</el-button>
          <el-button
            v-else
            link type="success" @click="handleDisable(row)">恢复</el-button>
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
</template>

