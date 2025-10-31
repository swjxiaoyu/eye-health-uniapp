<script setup>
import { ref, onMounted } from 'vue'
import * as api from '../../apis/coupon'
const list = ref([])
const loading = ref(false)
const query = ref({ type: '', status: '', keyword: '', page: 1, size: 10 })
const total = ref(0)
const drawerVisible = ref(false)
const editingId = ref(null)
const form = ref({
  name: '', code: '', type: 1, discountAmount: null, discountRate: null, minAmount: null, maxDiscount: null,
  totalCount: 0, usedCount: 0, validStartTime: '', validEndTime: '', status: 1
})
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listCoupons({ ...query.value })
    const data = res.data || res
    const records = data.records || []
    const typeMap = { 1: 'discount', 2: 'percent', 3: 'cash' }
    const statusMap = { 1: 'active', 2: 'ended', 3: 'expired' }
    list.value = records.map((r) => ({
      name: r.name,
      code: r.code || `CPN${String(r.id).padStart(4,'0')}`,
      type: typeMap[r.type] || r.type,
      amount: r.type === 2
        ? (r.discountRate != null ? `${Math.round(Number(r.discountRate) * 100)}%` : '-')
        : (r.discountAmount != null ? Number(r.discountAmount) : '-'),
      threshold: r.minAmount != null ? Number(r.minAmount) : '-',
      issued: r.totalCount ?? '-',
      remain: r.totalCount != null && r.usedCount != null ? (r.totalCount - r.usedCount) : '-',
      validTime: r.validStartTime && r.validEndTime
        ? `${String(r.validStartTime).replace('T',' ')} ~ ${String(r.validEndTime).replace('T',' ')}`
        : '-',
      status: statusMap[r.status] || r.status,
    }))
    total.value = data.total || 0
  } finally { loading.value = false }
}
onMounted(fetchData)

const openCreate = () => {
  editingId.value = null
  form.value = { name: '', code: '', type: 1, discountAmount: null, discountRate: null, minAmount: null, maxDiscount: null,
    totalCount: 0, usedCount: 0, validStartTime: '', validEndTime: '', status: 1 }
  drawerVisible.value = true
}
const openEdit = async (row) => {
  const res = await api.getCouponDetail(row.id)
  const d = res.data || res
  editingId.value = d.id
  form.value = { ...d }
  drawerVisible.value = true
}
const submit = async () => {
  const payload = { ...form.value }
  if (editingId.value) await api.updateCoupon(editingId.value, payload)
  else await api.createCoupon(payload)
  drawerVisible.value = false
  await fetchData()
}
const handleDelete = async (row) => {
  if (confirm(`确定删除「${row.name}」吗？`)) {
    await api.deleteCoupon(row.id)
    await fetchData()
  }
}
</script>

<template>
  <el-card class="page-card">
    <div style="display:flex; gap:12px; margin-bottom:12px; flex-wrap:wrap;">
      <el-input v-model="query.keyword" placeholder="搜索名称/券码" style="max-width:240px;"/>
      <el-select v-model="query.type" placeholder="类型" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="满减券" value="discount"/>
        <el-option label="折扣券" value="percent"/>
        <el-option label="现金券" value="cash"/>
      </el-select>
      <el-select v-model="query.status" placeholder="状态" style="width:160px;">
        <el-option label="全部" value=""/>
        <el-option label="进行中" value="active"/>
        <el-option label="已结束" value="ended"/>
        <el-option label="已过期" value="expired"/>
      </el-select>
      <el-button type="primary" @click="fetchData">搜索</el-button>
      <el-button type="success" @click="openCreate">新增</el-button>
    </div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="name" label="优惠券名称" />
      <el-table-column prop="code" label="券码" width="160" />
      <el-table-column prop="type" label="类型" width="120" />
      <el-table-column prop="amount" label="折扣/金额" width="140" />
      <el-table-column prop="threshold" label="门槛" width="140" />
      <el-table-column prop="issued" label="发放数量" width="120" />
      <el-table-column prop="remain" label="剩余数量" width="120" />
      <el-table-column prop="validTime" label="有效期" width="220" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column label="操作" width="180">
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

  <el-drawer v-model="drawerVisible" size="620px" :title="editingId ? '编辑优惠券' : '新增优惠券'">
    <el-form :model="form" label-width="100px">
      <el-form-item label="名称"><el-input v-model="form.name"/></el-form-item>
      <el-form-item label="券码"><el-input v-model="form.code"/></el-form-item>
      <el-form-item label="类型">
        <el-select v-model.number="form.type" style="width:160px;">
          <el-option label="满减券" :value="1"/>
          <el-option label="折扣券" :value="2"/>
          <el-option label="现金券" :value="3"/>
        </el-select>
      </el-form-item>
      <el-form-item label="金额"><el-input v-model.number="form.discountAmount"/></el-form-item>
      <el-form-item label="折扣(0-1)"><el-input v-model.number="form.discountRate"/></el-form-item>
      <el-form-item label="最低门槛"><el-input v-model.number="form.minAmount"/></el-form-item>
      <el-form-item label="封顶优惠"><el-input v-model.number="form.maxDiscount"/></el-form-item>
      <el-form-item label="总数量"><el-input v-model.number="form.totalCount"/></el-form-item>
      <el-form-item label="已使用"><el-input v-model.number="form.usedCount"/></el-form-item>
      <el-form-item label="开始时间"><el-input v-model="form.validStartTime" placeholder="YYYY-MM-DD HH:mm:ss"/></el-form-item>
      <el-form-item label="结束时间"><el-input v-model="form.validEndTime" placeholder="YYYY-MM-DD HH:mm:ss"/></el-form-item>
      <el-form-item label="状态">
        <el-select v-model.number="form.status" style="width:160px;">
          <el-option label="进行中" :value="1"/>
          <el-option label="已结束" :value="2"/>
          <el-option label="已过期" :value="3"/>
        </el-select>
      </el-form-item>
      <div style="text-align:right;">
        <el-button @click="drawerVisible=false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </div>
    </el-form>
  </el-drawer>
</template>

