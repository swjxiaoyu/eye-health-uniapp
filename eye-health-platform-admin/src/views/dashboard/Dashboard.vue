<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { dashboardOverview, dashboardOrderStats, dashboardStatusDistribution } from '../../apis/health'
const stats = ref({ users: 0, goods: 0, orders: 0, revenue: 0 })
const latest = ref([])
let chartLine, chartPie
onMounted(async () => {
  const res = await dashboardOverview()
  const data = res.data || res
  stats.value.users = data.users || 0
  stats.value.goods = data.goods || 0
  stats.value.orders = data.orders || 0
  stats.value.revenue = data.revenue || 0
  latest.value = (data.latestOrders || []).map(o => ({
    id: o.id,
    orderNo: o.orderNo,
    user: o.userId,
    goods: '-',
    amount: o.payAmount,
    status: o.status,
    createdAt: o.createdTime
  }))

  // 渲染近7天趋势
  const s = await dashboardOrderStats({ days: 7 })
  const sd = s.data || s
  const el1 = document.getElementById('chart-orders')
  chartLine = echarts.init(el1)
  chartLine.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: sd.xAxis || [] },
    yAxis: [{ type: 'value', name: '订单数' }, { type: 'value', name: '营收', axisLabel: { formatter: '¥{value}' } }],
    legend: { data: ['订单数', '营收'] },
    grid: { left: 40, right: 40, top: 40, bottom: 30 },
    series: [
      { name: '订单数', type: 'line', smooth: true, data: sd.orders || [] },
      { name: '营收', type: 'line', smooth: true, yAxisIndex: 1, data: (sd.revenue || []).map(v => Number(v)) }
    ]
  })

  // 渲染订单状态分布
  const p = await dashboardStatusDistribution()
  const pd = (p.data || p) || []
  const pie = pd.map(i => ({ name: statusText(i.status), value: i.cnt }))
  const el2 = document.getElementById('chart-status')
  chartPie = echarts.init(el2)
  chartPie.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'bottom' },
    series: [{ type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false, data: pie }]
  })

  window.addEventListener('resize', resizeCharts)
})

function statusText(s) {
  const map = { 1: '待支付', 2: '已支付', 3: '已发货', 4: '已完成', 5: '已取消' }
  return map[s] || String(s)
}

function resizeCharts() {
  chartLine && chartLine.resize()
  chartPie && chartPie.resize()
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  chartLine && chartLine.dispose()
  chartPie && chartPie.dispose()
})
</script>

<template>
  <div class="grid" style="display:grid; grid-template-columns: repeat(4,1fr); gap:16px;">
    <el-card class="page-card"><div style="font-size:28px; font-weight:700;">{{stats.users}}</div><div>总用户数</div></el-card>
    <el-card class="page-card"><div style="font-size:28px; font-weight:700;">{{stats.goods}}</div><div>商品总数</div></el-card>
    <el-card class="page-card"><div style="font-size:28px; font-weight:700;">{{stats.orders}}</div><div>订单总数</div></el-card>
    <el-card class="page-card"><div style="font-size:28px; font-weight:700;">¥{{stats.revenue}}</div><div>总销售额</div></el-card>
  </div>

  <el-card class="page-card" style="margin-top:16px;">
    <div style="font-weight:600; margin-bottom:12px;">最新订单</div>
    <el-table :data="latest">
      <el-table-column prop="orderNo" label="订单编号" width="160"/>
      <el-table-column prop="user" label="用户" width="120"/>
      <el-table-column prop="goods" label="商品"/>
      <el-table-column prop="amount" label="金额" width="120"/>
      <el-table-column prop="status" label="状态" width="120"/>
      <el-table-column prop="createdAt" label="时间" width="180"/>
    </el-table>
  </el-card>

  <div style="display:grid; grid-template-columns: 1fr 1fr; gap:16px; margin-top:16px;">
    <el-card class="page-card">
      <div style="font-weight:600; margin-bottom:12px;">近7天订单/营收趋势</div>
      <div id="chart-orders" style="height:320px;"></div>
    </el-card>
    <el-card class="page-card">
      <div style="font-weight:600; margin-bottom:12px;">订单状态分布</div>
      <div id="chart-status" style="height:320px;"></div>
    </el-card>
  </div>
</template>

