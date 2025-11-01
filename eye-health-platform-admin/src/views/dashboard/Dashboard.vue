<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { dashboardOverview, dashboardOrderStats, dashboardStatusDistribution, dashboardUserGrowth, dashboardCategorySales } from '../../apis/health'
const stats = ref({ 
  users: 0, goods: 0, orders: 0, revenue: 0,
  todayOrders: 0, todayRevenue: 0, todayUsers: 0,
  pendingOrders: 0, paidOrders: 0, lowStockGoods: 0,
  coupons: 0, todayCoupons: 0,
  healthRecords: 0, todayHealthRecords: 0,
  reviews: 0, chatSessions: 0,
  avgOrderAmount: 0
})
const latest = ref([])
const topGoods = ref([])
let chartLine, chartPie, chartUserGrowth, chartCategory
onMounted(async () => {
  const res = await dashboardOverview()
  const data = res.data || res
  stats.value.users = data.users || 0
  stats.value.goods = data.goods || 0
  stats.value.orders = data.orders || 0
  stats.value.revenue = data.revenue || 0
  stats.value.todayOrders = data.todayOrders || 0
  stats.value.todayRevenue = data.todayRevenue || 0
  stats.value.todayUsers = data.todayUsers || 0
  stats.value.pendingOrders = data.pendingOrders || 0
  stats.value.paidOrders = data.paidOrders || 0
  stats.value.lowStockGoods = data.lowStockGoods || 0
  stats.value.coupons = data.coupons || 0
  stats.value.todayCoupons = data.todayCoupons || 0
  stats.value.healthRecords = data.healthRecords || 0
  stats.value.todayHealthRecords = data.todayHealthRecords || 0
  stats.value.reviews = data.reviews || 0
  stats.value.chatSessions = data.chatSessions || 0
  stats.value.avgOrderAmount = data.avgOrderAmount || 0
  topGoods.value = (data.topGoods || []).slice(0, 10).map(g => ({
    ...g,
    categoryText: categoryText(g.categoryId)
  }))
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
  try {
    const s = await dashboardOrderStats({ days: 7 })
    const sd = s?.data || s || {}
    const el1 = document.getElementById('chart-orders')
    if (el1) {
      chartLine = echarts.init(el1)
      chartLine.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: Array.isArray(sd.xAxis) ? sd.xAxis : [] },
        yAxis: [{ type: 'value', name: '订单数' }, { type: 'value', name: '营收', axisLabel: { formatter: '¥{value}' } }],
        legend: { data: ['订单数', '营收'] },
        grid: { left: 40, right: 40, top: 40, bottom: 30 },
        series: [
          { name: '订单数', type: 'line', smooth: true, data: Array.isArray(sd.orders) ? sd.orders : [] },
          { name: '营收', type: 'line', smooth: true, yAxisIndex: 1, data: Array.isArray(sd.revenue) ? (sd.revenue || []).map(v => Number(v)) : [] }
        ]
      })
    }
  } catch (err) {
    console.error('加载订单/营收趋势失败:', err)
  }

  // 渲染订单状态分布
  try {
    const p = await dashboardStatusDistribution()
    const pd = Array.isArray(p?.data) ? p.data : (Array.isArray(p) ? p : [])
    const pie = pd.map(i => ({ name: statusText(i.status), value: i.cnt }))
    const el2 = document.getElementById('chart-status')
    if (el2) {
      chartPie = echarts.init(el2)
      chartPie.setOption({
        tooltip: { trigger: 'item' },
        legend: { top: 'bottom' },
        series: [{ type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false, data: pie }]
      })
    }
  } catch (err) {
    console.error('加载订单状态分布失败:', err)
  }

  // 渲染用户增长趋势
  try {
    const ug = await dashboardUserGrowth()
    const ugd = ug?.data || ug || {}
    const el3 = document.getElementById('chart-user-growth')
    if (el3) {
      chartUserGrowth = echarts.init(el3)
      chartUserGrowth.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: Array.isArray(ugd.xAxis) ? ugd.xAxis : [] },
        yAxis: { type: 'value', name: '新增用户数' },
        legend: { data: ['新增用户'] },
        grid: { left: 40, right: 40, top: 40, bottom: 30 },
        series: [
          { name: '新增用户', type: 'line', smooth: true, data: Array.isArray(ugd.users) ? ugd.users : [] }
        ]
      })
    }
  } catch (err) {
    console.error('加载用户增长趋势失败:', err)
  }

  // 渲染商品分类销售统计
  try {
    const cs = await dashboardCategorySales()
    console.log('商品分类销售统计原始数据:', cs)
    const csd = Array.isArray(cs?.data) ? cs.data : (Array.isArray(cs) ? cs : [])
    console.log('商品分类销售统计数据:', csd)
    if (csd.length === 0) {
      console.warn('商品分类销售统计数据为空')
      // 显示空数据提示
      const el4 = document.getElementById('chart-category')
      if (el4) {
        chartCategory = echarts.init(el4)
        chartCategory.setOption({
          title: {
            text: '暂无数据',
            left: 'center',
            top: 'center',
            textStyle: { color: '#999', fontSize: 14 }
          }
        })
      }
    } else {
      const categoryData = csd.map(item => ({
        name: item.categoryName || categoryText(item.categoryId) || `分类${item.categoryId}`,
        value: Number(item.totalSales || 0)
      }))
      console.log('商品分类销售统计图表数据:', categoryData)
      const el4 = document.getElementById('chart-category')
      if (el4) {
        chartCategory = echarts.init(el4)
        chartCategory.setOption({
          tooltip: { 
            trigger: 'item',
            formatter: '{a} <br/>{b}: {c} ({d}%)'
          },
          legend: { top: 'bottom' },
          series: [{ 
            name: '销量占比',
            type: 'pie', 
            radius: ['40%', '70%'], 
            avoidLabelOverlap: false, 
            data: categoryData,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }]
        })
      }
    }
  } catch (err) {
    console.error('加载商品分类销售统计失败:', err)
    // 显示错误提示
    const el4 = document.getElementById('chart-category')
    if (el4) {
      chartCategory = echarts.init(el4)
      chartCategory.setOption({
        title: {
          text: '加载失败',
          left: 'center',
          top: 'center',
          textStyle: { color: '#f56c6c', fontSize: 14 }
        }
      })
    }
  }

  window.addEventListener('resize', resizeCharts)
})

function categoryText(id) {
  const map = { 1: '营养补充剂', 2: '护眼设备', 3: '眼药水', 4: '护理用品', 5: '其他' }
  return map[id] || id || '-'
}

function statusText(s) {
  const map = { 1: '待支付', 2: '已支付', 3: '已发货', 4: '已完成', 5: '已取消' }
  return map[s] || String(s)
}

function resizeCharts() {
  chartLine && chartLine.resize()
  chartPie && chartPie.resize()
  chartUserGrowth && chartUserGrowth.resize()
  chartCategory && chartCategory.resize()
}

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  chartLine && chartLine.dispose()
  chartPie && chartPie.dispose()
  chartUserGrowth && chartUserGrowth.dispose()
  chartCategory && chartCategory.dispose()
})
</script>

<template>
  <div>
    <!-- 待处理事项 - 移到最顶部作为重要提醒 -->
    <div v-if="stats.pendingOrders > 0 || stats.paidOrders > 0 || stats.lowStockGoods > 0" style="margin-bottom:24px;">
      <div style="font-weight:600; font-size:16px; margin-bottom:12px; color:#e74c3c;">⚠️ 待处理事项</div>
      <div style="display:flex; gap:12px; flex-wrap:wrap;">
        <el-card class="page-card" style="cursor:pointer; flex:1; min-width:160px; border-left:3px solid #f39c12;" @click="$router.push({name:'orders', query:{status:'pending'}})" v-if="stats.pendingOrders > 0">
          <div style="font-size:22px; font-weight:700; color:#f39c12;">{{stats.pendingOrders}}</div>
          <div style="color:#666; margin-top:4px; font-size:13px;">待支付订单</div>
        </el-card>
        <el-card class="page-card" style="cursor:pointer; flex:1; min-width:160px; border-left:3px solid #3498db;" @click="$router.push({name:'orders', query:{status:'paid'}})" v-if="stats.paidOrders > 0">
          <div style="font-size:22px; font-weight:700; color:#3498db;">{{stats.paidOrders}}</div>
          <div style="color:#666; margin-top:4px; font-size:13px;">待发货订单</div>
        </el-card>
        <el-card class="page-card" style="cursor:pointer; flex:1; min-width:160px; border-left:3px solid #e74c3c;" @click="$router.push({name:'goods'})" v-if="stats.lowStockGoods > 0">
          <div style="font-size:22px; font-weight:700; color:#e74c3c;">{{stats.lowStockGoods}}</div>
          <div style="color:#666; margin-top:4px; font-size:13px;">库存预警商品</div>
        </el-card>
      </div>
    </div>

    <!-- 核心数据统计 -->
    <div style="font-weight:600; font-size:16px; margin-bottom:16px;">核心数据统计</div>
    <div class="grid" style="display:grid; grid-template-columns: repeat(4,1fr); gap:16px;">
      <el-card class="page-card">
        <div style="font-size:28px; font-weight:700;">{{stats.users}}</div>
        <div style="color:#666; margin-top:4px;">总用户数</div>
        <div style="font-size:12px; color:#27ae60; margin-top:4px;">今日新增：{{stats.todayUsers}}</div>
      </el-card>
      <el-card class="page-card">
        <div style="font-size:28px; font-weight:700;">{{stats.goods}}</div>
        <div style="color:#666; margin-top:4px;">商品总数</div>
        <div v-if="stats.lowStockGoods > 0" style="font-size:12px; color:#e74c3c; margin-top:4px;">库存预警：{{stats.lowStockGoods}}个</div>
      </el-card>
      <el-card class="page-card">
        <div style="font-size:28px; font-weight:700;">{{stats.orders}}</div>
        <div style="color:#666; margin-top:4px;">订单总数</div>
        <div style="font-size:12px; color:#27ae60; margin-top:4px;">今日订单：{{stats.todayOrders}}</div>
      </el-card>
      <el-card class="page-card">
        <div style="font-size:28px; font-weight:700;">¥{{stats.revenue}}</div>
        <div style="color:#666; margin-top:4px;">总销售额</div>
        <div style="font-size:12px; color:#27ae60; margin-top:4px;">今日营收：¥{{stats.todayRevenue}}</div>
      </el-card>
    </div>
  </div>

  <div style="display:grid; grid-template-columns: repeat(4,1fr); gap:16px; margin-top:24px;">
    <el-card class="page-card">
      <div style="font-size:24px; font-weight:700;">{{stats.coupons}}</div>
      <div style="color:#666; margin-top:4px;">优惠券总数</div>
      <div style="font-size:12px; color:#27ae60; margin-top:4px;">今日发放：{{stats.todayCoupons}}</div>
    </el-card>
    <el-card class="page-card">
      <div style="font-size:24px; font-weight:700;">{{stats.healthRecords}}</div>
      <div style="color:#666; margin-top:4px;">健康档案总数</div>
      <div style="font-size:12px; color:#27ae60; margin-top:4px;">今日新增：{{stats.todayHealthRecords}}</div>
    </el-card>
    <el-card class="page-card">
      <div style="font-size:24px; font-weight:700;">{{stats.reviews}}</div>
      <div style="color:#666; margin-top:4px;">商品评价总数</div>
    </el-card>
    <el-card class="page-card">
      <div style="font-size:24px; font-weight:700;">{{stats.chatSessions}}</div>
      <div style="color:#666; margin-top:4px;">AI聊天会话数</div>
      <div style="font-size:12px; color:#27ae60; margin-top:4px;">平均订单金额：¥{{stats.avgOrderAmount}}</div>
    </el-card>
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

  <div style="display:grid; grid-template-columns: 1fr 1fr; gap:16px; margin-top:16px;">
    <el-card class="page-card">
      <div style="font-weight:600; margin-bottom:12px;">近30天用户增长趋势</div>
      <div id="chart-user-growth" style="height:320px;"></div>
    </el-card>
    <el-card class="page-card">
      <div style="font-weight:600; margin-bottom:12px;">商品分类销售占比</div>
      <div id="chart-category" style="height:320px;"></div>
    </el-card>
  </div>

  <el-card class="page-card" style="margin-top:16px;">
    <div style="font-weight:600; margin-bottom:12px;">热门商品TOP10</div>
    <el-table :data="topGoods">
      <el-table-column type="index" label="排名" width="80"/>
      <el-table-column prop="name" label="商品名称" min-width="200" show-overflow-tooltip/>
      <el-table-column prop="categoryText" label="分类" width="120"/>
      <el-table-column prop="sales" label="销量" width="100">
        <template #default="{ row }">{{ row.sales || 0 }}</template>
      </el-table-column>
      <el-table-column label="价格" width="120">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100"/>
    </el-table>
  </el-card>
</template>

