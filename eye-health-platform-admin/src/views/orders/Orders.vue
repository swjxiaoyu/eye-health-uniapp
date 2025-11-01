<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as api from '../../apis/order'
const list = ref([])
const loading = ref(false)
const query = ref({ status: '', keyword: '', page: 1, size: 10 })
const total = ref(0)
const statusMap = { 1: 'pending', 2: 'paid', 3: 'shipped', 4: 'completed', 5: 'cancelled' }
const statusMapCn = { pending: '待支付', paid: '已支付', shipped: '已发货', completed: '已完成', cancelled: '已取消' }
const detailVisible = ref(false)
const detail = ref({})
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listOrders({ ...query.value })
    const data = res.data || res
    const records = data.records || []
    // 适配后端字段到表格所需字段
    list.value = records.map((r) => {
      const statusEn = statusMap[r.status] || r.status
      const statusZh = statusMapCn[statusEn] || statusEn
      return {
        id: r.orderNo || r.id,
        userName: r.userName || (r.userId != null ? `用户${r.userId}` : ''),
        amount: r.payAmount ?? r.totalAmount ?? 0,
        paymentMethod: r.paymentMethod || r.payMethod || '-',
        statusText: statusZh,
        status: statusEn,
        createdAt: (r.createdTime || r.createTime || '').toString().replace('T', ' '),
        _raw: r,
      }
    })
    total.value = data.total || 0
  } finally { loading.value = false }
}
onMounted(fetchData)
const handleShip = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要发货订单「${row.id}」吗？`, '确认发货', { type: 'warning' })
    await api.shipOrder(row._raw.id)
    ElMessage.success('发货成功')
    await fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || e.message || '发货失败'
      ElMessage.error(msg)
    }
  }
}
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px;">
      <el-input v-model="query.keyword" placeholder="搜索订单号/用户ID" style="max-width:260px;"/>
      <el-select v-model="query.status" placeholder="订单状态" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="待支付" value="pending"/>
        <el-option label="已支付" value="paid"/>
        <el-option label="已发货" value="shipped"/>
        <el-option label="已完成" value="completed"/>
        <el-option label="已取消" value="cancelled"/>
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column  type="index" label="序号" width="80" />
      <el-table-column prop="id" label="订单编号" width="220" />
      <el-table-column prop="userName" label="用户" width="140" />
      <el-table-column label="金额" width="120">
        <template #default="{ row }">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column prop="paymentMethod" label="支付方式" width="120" />
      <el-table-column prop="statusText" label="状态" width="120" />
      <el-table-column prop="createdAt" label="下单时间" width="180" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="detail = row._raw; detailVisible = true">详情</el-button>
          <el-button 
            v-if="row.status === 'paid' || row._raw.status === 2"
            link type="success" @click="handleShip(row)">发货</el-button>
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

  <el-drawer v-model="detailVisible" size="520px" title="订单详情">
    <div style="line-height:28px;">
      <div><b>订单号：</b>{{ detail.orderNo || detail.id }}</div>
      <div><b>用户：</b>{{ detail.userId ? `用户${detail.userId}` : '-' }}</div>
      <div><b>状态：</b>{{ statusMapCn[statusMap[detail.status] || detail.status] || '-' }}</div>
      <div><b>金额：</b>¥{{ detail.payAmount ?? detail.totalAmount ?? 0 }}</div>
      <div><b>创建时间：</b>{{ (detail.createdTime || '').toString().replace('T',' ') }}</div>
      <div><b>支付时间：</b>{{ (detail.payTime || '') }}</div>
      <div><b>发货时间：</b>{{ (detail.shipTime || '') }}</div>
      <div><b>完成时间：</b>{{ (detail.completeTime || '') }}</div>
      <div v-if="detail.cancelReason"><b>取消原因：</b>{{ detail.cancelReason }}</div>
      <div v-if="detail.remark"><b>备注：</b>{{ detail.remark }}</div>
    </div>
  </el-drawer>
</template>

