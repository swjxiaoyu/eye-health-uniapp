<template>
  <div class="logistics-tracking-container">
    <h2>物流跟踪</h2>

    <!-- 订单信息 -->
    <el-card class="order-info-card" shadow="never">
      <div class="order-header">
        <span class="order-number">订单号：{{ orderInfo.orderNumber }}</span>
        <el-tag :type="getStatusType(orderInfo.status)">{{ orderInfo.status }}</el-tag>
      </div>
      <div class="order-details">
        <div>下单时间：{{ formatTime(orderInfo.orderTime) }}</div>
        <div v-if="orderInfo.deliveryTime">预计送达：{{ formatTime(orderInfo.deliveryTime) }}</div>
      </div>
    </el-card>

    <!-- 物流信息 -->
    <el-card class="logistics-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>物流信息</span>
          <el-button size="small" @click="refreshLogistics">刷新</el-button>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in logisticsList"
          :key="index"
          :timestamp="formatTime(item.time)"
          :type="index === 0 ? 'primary' : ''"
          placement="top"
        >
          <div class="logistics-desc">{{ item.description }}</div>
          <div v-if="item.location" class="logistics-location">📍 {{ item.location }}</div>
        </el-timeline-item>
        <el-empty v-if="logisticsList.length === 0" description="暂无物流信息" :image-size="80" />
      </el-timeline>
    </el-card>

    <!-- 快递信息 -->
    <el-card class="express-card" shadow="never">
      <template #header>快递信息</template>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="快递公司">{{ expressInfo.company || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="快递单号">
          <span>{{ expressInfo.trackingNumber || '暂无' }}</span>
          <el-button
            v-if="expressInfo.trackingNumber"
            size="small"
            type="text"
            @click="copyTrackingNumber"
            style="margin-left: 10px"
          >
            复制
          </el-button>
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ expressInfo.phone || '暂无' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 商品信息 -->
    <el-card class="product-card" shadow="never">
      <template #header>商品信息</template>
      <div class="product-list">
        <div v-for="product in orderInfo.items" :key="product.id" class="product-item">
          <el-image :src="product.image" class="product-image" fit="cover" />
          <div class="product-details">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-spec">{{ product.spec }}</div>
            <div class="product-meta">
              <span class="product-price">¥{{ product.price }}</span>
              <span class="product-quantity">x{{ product.quantity }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 收货地址 -->
    <el-card class="address-card" shadow="never">
      <template #header>收货地址</template>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="收货人">{{ orderInfo.address?.name || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ orderInfo.address?.phone || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">
          {{ getFullAddress(orderInfo.address) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 底部操作 -->
    <div class="bottom-actions">
      <el-button @click="contactService">联系客服</el-button>
      <el-button
        v-if="orderInfo.status === '已发货' || orderInfo.status === '配送中'"
        type="primary"
        @click="confirmReceipt"
      >
        确认收货
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import orderApi from '@/apis/order'

const route = useRoute()
const router = useRouter()

const orderInfo = ref({
  orderNumber: '',
  status: '',
  orderTime: '',
  deliveryTime: '',
  items: [],
  address: {}
})

const logisticsList = ref([])
const expressInfo = ref({
  company: '',
  trackingNumber: '',
  phone: ''
})

const loadOrderDetail = async () => {
  const orderId = route.params.orderId || route.query.orderId
  if (!orderId) {
    ElMessage.error('缺少订单ID参数')
    router.back()
    return
  }

  try {
    // 加载订单详情
    const orderResponse = await orderApi.getOrderDetail(orderId)
    if (orderResponse.code === 200 && orderResponse.data) {
      const order = orderResponse.data
      orderInfo.value = {
        id: order.id,
        orderNumber: order.orderNo,
        status: order.statusDesc || getStatusText(order.status),
        orderTime: order.createdTime,
        deliveryTime: null,
        items: (order.orderGoods || []).map(item => ({
          id: item.goodsId,
          name: item.goodsName,
          image: item.goodsImage,
          spec: '默认规格',
          price: item.goodsPrice,
          quantity: item.quantity
        })),
        address: order.address || {}
      }
    }

    // 加载物流跟踪信息
    const logisticsResponse = await orderApi.getLogisticsTracking(orderId)
    if (logisticsResponse.code === 200 && logisticsResponse.data) {
      const logistics = logisticsResponse.data
      
      // 设置快递信息
      expressInfo.value = {
        company: logistics.expressCompany || '暂无',
        trackingNumber: logistics.expressNumber || '暂无',
        phone: logistics.phone || '暂无'
      }
      
      // 设置物流跟踪记录
      if (logistics.records && logistics.records.length > 0) {
        logisticsList.value = logistics.records.map(record => ({
          description: record.description,
          time: record.time,
          location: record.location
        }))
      } else {
        logisticsList.value = []
      }
      
      // 设置预计送达时间
      if (logistics.estimatedDeliveryTime) {
        orderInfo.value.deliveryTime = logistics.estimatedDeliveryTime
      }
    } else {
      // 如果没有物流信息，使用空数据
      logisticsList.value = []
      expressInfo.value = {
        company: '暂无',
        trackingNumber: '暂无',
        phone: '暂无'
      }
    }
  } catch (error) {
    console.error('加载物流信息失败:', error)
    ElMessage.error('加载物流信息失败')
  }
}

const getStatusText = (status) => {
  const statusMap = {
    1: '待支付',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[status] || '未知'
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return new Date(timeStr).toLocaleString('zh-CN')
}

const getStatusType = (status) => {
  const statusMap = {
    '待支付': 'warning',
    '已支付': 'info',
    '已发货': 'success',
    '配送中': 'success',
    '已完成': 'success',
    '已取消': 'danger'
  }
  return statusMap[status] || ''
}

const getFullAddress = (address) => {
  if (!address) return '暂无'
  const parts = [address.province, address.city, address.district, address.address].filter(Boolean)
  return parts.join(' ')
}

const refreshLogistics = async () => {
  ElMessage.info('正在刷新物流信息...')
  await loadOrderDetail()
  ElMessage.success('刷新成功')
}

const copyTrackingNumber = () => {
  if (expressInfo.value.trackingNumber) {
    navigator.clipboard.writeText(expressInfo.value.trackingNumber).then(() => {
      ElMessage.success('复制成功')
    })
  }
}

const contactService = () => {
  router.push('/service')
}

const confirmReceipt = async () => {
  try {
    await orderApi.confirmOrder(orderInfo.value.id)
    ElMessage.success('确认收货成功')
    await loadOrderDetail()
  } catch (error) {
    console.error('确认收货失败:', error)
    ElMessage.error('确认收货失败')
  }
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped>
.logistics-tracking-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.order-info-card,
.logistics-card,
.express-card,
.product-card,
.address-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.order-number {
  font-weight: bold;
}

.order-details {
  color: #666;
  font-size: 14px;
}

.logistics-desc {
  font-weight: bold;
  margin-bottom: 5px;
}

.logistics-location {
  color: #666;
  font-size: 14px;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.product-item {
  display: flex;
  align-items: center;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  margin-right: 15px;
}

.product-details {
  flex: 1;
}

.product-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.product-spec {
  color: #666;
  font-size: 14px;
  margin-bottom: 5px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  color: #f56c6c;
  font-weight: bold;
}

.product-quantity {
  color: #666;
}

.bottom-actions {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.bottom-actions .el-button {
  margin: 0 10px;
}
</style>
