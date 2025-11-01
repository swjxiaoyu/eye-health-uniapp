<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '../../apis/coupon'
const list = ref([])
const loading = ref(false)
const query = ref({ type: '', status: '', keyword: '', page: 1, size: 10 })
const total = ref(0)
const drawerVisible = ref(false)
const detailVisible = ref(false)
const editingId = ref(null)
const detail = ref({})
const form = ref({
  name: '', code: '', type: 1, discountAmount: null, discountRate: null, minAmount: null, maxDiscount: null,
  totalCount: 0, usedCount: 0, validStartTime: null, validEndTime: null, status: 1
})
const validStartTime = ref(null)
const validEndTime = ref(null)
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.listCoupons({ ...query.value })
    const data = res.data || res
    const records = data.records || []
    const typeMap = { 1: 'discount', 2: 'percent', 3: 'cash' }
    const statusMap = { 1: 'active', 2: 'ended', 3: 'expired' }
    list.value = records.map((r) => ({
      id: r.id,
      name: r.name,
      code: r.code || `CPN${String(r.id).padStart(4,'0')}`,
      type: typeMap[r.type] || r.type,
      typeText: r.type === 1 ? '满减券' : r.type === 2 ? '折扣券' : r.type === 3 ? '现金券' : '-',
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
      statusText: r.status === 1 ? '进行中' : r.status === 2 ? '已结束' : r.status === 3 ? '已过期' : '-',
      _raw: r
    }))
    total.value = data.total || 0
  } finally { loading.value = false }
}
onMounted(fetchData)

const openCreate = () => {
  editingId.value = null
  form.value = { name: '', code: '', type: 1, discountAmount: null, discountRate: null, minAmount: null, maxDiscount: null,
    totalCount: 0, usedCount: 0, validStartTime: null, validEndTime: null, status: 1 }
  validStartTime.value = null
  validEndTime.value = null
  drawerVisible.value = true
}
const openEdit = async (row) => {
  const res = await api.getCouponDetail(row.id)
  const d = res.data || res
  editingId.value = d.id
  form.value = { ...d }
  // el-date-picker使用value-format="YYYY-MM-DDTHH:mm:ss"时，后端返回的ISO格式可直接使用
  validStartTime.value = d.validStartTime ? d.validStartTime.toString().substring(0, 19) : null
  validEndTime.value = d.validEndTime ? d.validEndTime.toString().substring(0, 19) : null
  drawerVisible.value = true
}
const submit = async () => {
  try {
    const payload = { ...form.value }
    // 过滤空字符串，避免JSON解析错误
    Object.keys(payload).forEach(key => {
      if (typeof payload[key] === 'string' && payload[key].trim() === '') {
        payload[key] = null
      }
    })
    // 处理日期格式（el-date-picker使用value-format时返回字符串）
    payload.validStartTime = validStartTime.value || null
    payload.validEndTime = validEndTime.value || null
    if (editingId.value) {
      await api.updateCoupon(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await api.createCoupon(payload)
      ElMessage.success('创建成功')
    }
    drawerVisible.value = false
    await fetchData()
  } catch (e) {
    let msg = '操作失败'
    if (e.response) {
      // 后端返回的错误
      const data = e.response.data
      if (data) {
        if (typeof data === 'string') {
          msg = data
        } else if (data.message) {
          msg = data.message
        } else if (data.error) {
          msg = data.error
        } else if (data.msg) {
          msg = data.msg
        }
      }
      // 如果是SQL错误，尝试提取更友好的提示
      if (msg.includes('SQLSyntaxErrorException') || msg.includes('BadSqlGrammarException')) {
        if (msg.includes('Unknown column')) {
          msg = '数据库字段错误，请联系管理员'
        } else {
          msg = '数据库操作失败：' + msg.substring(0, 100)
        }
      }
    } else if (e.message) {
      msg = e.message
    }
    ElMessage.error(msg)
    console.error('优惠券操作失败:', e)
  }
}
const handleDelete = async (row) => {
  if (confirm(`确定删除「${row.name}」吗？`)) {
    await api.deleteCoupon(row.id)
    await fetchData()
  }
}
const handleView = async (row) => {
  const res = await api.getCouponDetail(row.id)
  detail.value = res.data || res
  detailVisible.value = true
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
      <el-table-column  type="index" label="序号" width="80" />

      <el-table-column prop="name" label="优惠券名称" />
      <el-table-column prop="code" label="券码" width="160" />
      <el-table-column prop="typeText" label="类型" width="120" />
      <el-table-column prop="amount" label="折扣/金额" width="140" />
      <el-table-column prop="threshold" label="门槛" width="140" />
      <el-table-column prop="issued" label="发放数量" width="120" />
      <el-table-column prop="remain" label="剩余数量" width="120" />
      <el-table-column prop="validTime" label="有效期" width="220" />
      <el-table-column prop="statusText" label="状态" width="120" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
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
      <el-form-item label="名称" required><el-input v-model="form.name" placeholder="请输入优惠券名称"/></el-form-item>
      <el-form-item label="券码"><el-input v-model="form.code" placeholder="可选，不填将自动生成"/></el-form-item>
      <el-form-item label="类型" required>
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
      <el-form-item label="总数量" required><el-input v-model.number="form.totalCount"/></el-form-item>
      <el-form-item label="已使用"><el-input v-model.number="form.usedCount"/></el-form-item>
      <el-form-item label="开始时间" required>
        <el-date-picker
          v-model="validStartTime"
          type="datetime"
          placeholder="选择开始时间"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DDTHH:mm:ss"
          style="width:100%"
        />
      </el-form-item>
      <el-form-item label="结束时间" required>
        <el-date-picker
          v-model="validEndTime"
          type="datetime"
          placeholder="选择结束时间"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DDTHH:mm:ss"
          style="width:100%"
        />
      </el-form-item>
      <el-form-item label="状态" required>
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

  <el-drawer v-model="detailVisible" size="520px" title="优惠券详情">
    <div style="line-height:28px;">
      <div><b>ID：</b>{{ detail.id }}</div>
      <div><b>名称：</b>{{ detail.name || '-' }}</div>
      <div><b>券码：</b>{{ detail.code || '-' }}</div>
      <div><b>类型：</b>{{ detail.type === 1 ? '满减券' : detail.type === 2 ? '折扣券' : detail.type === 3 ? '现金券' : '-' }}</div>
      <div v-if="detail.discountAmount"><b>优惠金额：</b>¥{{ detail.discountAmount }}</div>
      <div v-if="detail.discountRate"><b>折扣率：</b>{{ (detail.discountRate * 100).toFixed(1) }}%</div>
      <div v-if="detail.minAmount"><b>最低门槛：</b>¥{{ detail.minAmount }}</div>
      <div v-if="detail.maxDiscount"><b>封顶优惠：</b>¥{{ detail.maxDiscount }}</div>
      <div><b>总数量：</b>{{ detail.totalCount || 0 }}</div>
      <div><b>已使用：</b>{{ detail.usedCount || 0 }}</div>
      <div><b>剩余：</b>{{ (detail.totalCount || 0) - (detail.usedCount || 0) }}</div>
      <div v-if="detail.validStartTime"><b>开始时间：</b>{{ (detail.validStartTime || '').toString().replace('T',' ') }}</div>
      <div v-if="detail.validEndTime"><b>结束时间：</b>{{ (detail.validEndTime || '').toString().replace('T',' ') }}</div>
      <div><b>状态：</b>{{ detail.status === 1 ? '进行中' : detail.status === 2 ? '已结束' : detail.status === 3 ? '已过期' : '-' }}</div>
      <div v-if="detail.description"><b>描述：</b>{{ detail.description }}</div>
      <div v-if="detail.createdTime"><b>创建时间：</b>{{ (detail.createdTime || '').toString().replace('T',' ') }}</div>
      <div v-if="detail.updatedTime"><b>更新时间：</b>{{ (detail.updatedTime || '').toString().replace('T',' ') }}</div>
    </div>
  </el-drawer>
</template>

