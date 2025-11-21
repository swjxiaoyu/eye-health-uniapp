<template>
  <div class="order-detail-container">
    <el-card shadow="never" v-if="order">
      <template #header>
        <div class="order-header">
          <div class="order-info">
            <h2>订单详情</h2>
            <div class="order-number">订单号：{{ order.orderNumber }}</div>
            <div class="order-time">下单时间：{{ formatDate(order.createdTime) }}</div>
          </div>
          <div class="order-status">
            <el-tag :type="getStatusType(order.status)" size="large">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
        </div>
      </template>

      <!-- 收货地址 -->
      <el-card shadow="never" class="section-card">
        <template #header>
          <h3>收货信息</h3>
        </template>
        <div v-if="order.address" class="address-info">
          <div class="receiver-info">
            <span class="receiver-name">{{ order.address.name }}</span>
            <span class="receiver-phone">{{ order.address.phone }}</span>
          </div>
          <p class="address-text">
            {{ order.address.province }} {{ order.address.city }} {{ order.address.district }} {{ order.address.address }}
          </p>
        </div>
        <el-empty v-else description="暂无收货地址" :image-size="80" />
      </el-card>

      <!-- 商品信息 -->
      <el-card shadow="never" class="section-card" style="margin-top: 20px;">
        <template #header>
          <h3>商品信息</h3>
        </template>
        <div v-for="item in order.orderGoods" :key="item.id" class="order-item">
          <el-image
            :src="item.goodsImage || '/default-product.jpg'"
            fit="cover"
            class="item-image"
          />
          <div class="item-info">
            <h4 class="item-name" @click="$router.push(`/product/${item.goodsId}`)">
              {{ item.goodsName }}
            </h4>
            <p class="item-spec">规格：{{ item.specs || '默认' }}</p>
          </div>
          <div class="item-price">
            <p class="price">¥{{ item.goodsPrice }}</p>
            <p class="quantity">x{{ item.quantity }}</p>
          </div>
          <div class="item-total">
            ¥{{ (item.goodsPrice * item.quantity).toFixed(2) }}
          </div>
        </div>
      </el-card>

      <!-- 订单金额 -->
      <el-card shadow="never" class="section-card" style="margin-top: 20px;">
        <template #header>
          <h3>订单金额</h3>
        </template>
        <div class="amount-list">
          <div class="amount-item">
            <span>商品小计：</span>
            <span>¥{{ order.totalAmount }}</span>
          </div>
          <div class="amount-item">
            <span>运费：</span>
            <span>¥{{ order.shippingFee || 0 }}</span>
          </div>
          <div v-if="order.discountAmount && order.discountAmount > 0" class="amount-item discount">
            <span>优惠金额：</span>
            <span>-¥{{ order.discountAmount }}</span>
          </div>
          <el-divider />
          <div class="amount-item total">
            <span>实付金额：</span>
            <span class="total-price">¥{{ order.payAmount }}</span>
          </div>
        </div>
      </el-card>

      <!-- 订单备注 -->
      <el-card v-if="order.remark" shadow="never" class="section-card" style="margin-top: 20px;">
        <template #header>
          <h3>订单备注</h3>
        </template>
        <p class="remark-text">{{ order.remark }}</p>
      </el-card>

      <!-- 操作按钮 -->
      <div class="action-section">
        <el-button @click="$router.back()">返回</el-button>
        <el-button
          v-if="order.status === 1"
          type="primary"
          @click="handlePay"
        >
          立即支付
        </el-button>
        <el-button
          v-if="order.status === 1"
          type="info"
          plain
          @click="handleCancel"
        >
          取消订单
        </el-button>
        <el-button
          v-if="order.status === 3"
          type="success"
          @click="handleConfirm"
        >
          确认收货
        </el-button>
        <el-button
          v-if="order.status === 2 || order.status === 3"
          type="warning"
          @click="viewLogistics"
        >
          查看物流
        </el-button>
        <el-button
          v-if="order.status === 4"
          type="primary"
          @click="rateOrder"
        >
          评价订单
        </el-button>
        <el-button
          v-if="order.status === 4"
          type="info"
          @click="viewLogistics"
        >
          查看物流
        </el-button>
      </div>
    </el-card>

    <el-skeleton v-else :loading="loading" :rows="10" animated />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import orderApi from '@/apis/order'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const order = ref(null)
const loading = ref(false)

const getStatusText = (status) => {
  const statusMap = {
    0: '待支付',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'info',
    2: 'success',
    3: '',
    4: 'info'
  }
  return typeMap[status] || ''
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadOrderDetail = async () => {
  const orderId = route.params.id
  if (!orderId) {
    ElMessage.error('订单ID无效')
    router.push('/order')
    return
  }

  loading.value = true
  try {
    const response = await orderApi.getOrderDetail(orderId)
    if (response.code === 200 && response.data) {
      order.value = response.data
    } else {
      ElMessage.error(response.message || '获取订单详情失败')
      router.push('/order')
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    router.push('/order')
  } finally {
    loading.value = false
  }
}

const handlePay = () => {
  router.push({
    path: '/payment',
    query: { orderId: order.value.id }
  })
}

const handleCancel = async () => {
  try {
    await ElMessageBox.prompt('请输入取消原因', '取消订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入取消原因',
    })

    const response = await orderApi.cancelOrder(order.value.id, '用户取消')
    if (response.code === 200) {
      ElMessage.success('订单已取消')
      await loadOrderDetail()
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败，请稍后重试')
    }
  }
}

const handleConfirm = async () => {
  try {
    await ElMessageBox.confirm('确认已收货？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })

    const response = await orderApi.confirmOrder(order.value.id)
    if (response.code === 200) {
      ElMessage.success('确认收货成功')
      await loadOrderDetail()
    } else {
      ElMessage.error(response.message || '确认失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败，请稍后重试')
    }
  }
}

const viewLogistics = () => {
  router.push(`/logistics/${order.value.id}`)
}

const rateOrder = () => {
  const items = order.value.orderGoods?.map(item => ({
    goodsId: item.goodsId,
    goodsName: item.goodsName,
    goodsImage: item.goodsImage,
    specs: item.specs
  })) || []
  router.push({
    path: '/order-rating',
    query: {
      orderId: order.value.id,
      items: JSON.stringify(items)
    }
  })
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  loadOrderDetail()
})
</script>

<style scoped>
.order-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
}

.order-info h2 {
  margin: 0 0 12px 0;
  font-size: 20px;
  color: #333;
}

.order-number {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.section-card {
  margin-bottom: 20px;
}

.section-card h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.address-info {
  padding: 16px;
}

.receiver-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.receiver-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.receiver-phone {
  font-size: 14px;
  color: #666;
}

.address-text {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
}

.item-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: color 0.3s;
}

.item-name:hover {
  color: #27ae60;
}

.item-spec {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.item-price {
  text-align: right;
  min-width: 100px;
}

.price {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #333;
}

.quantity {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.item-total {
  min-width: 80px;
  text-align: right;
  font-size: 16px;
  font-weight: 600;
  color: #e74c3c;
}

.amount-list {
  padding: 16px;
}

.amount-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}

.amount-item.discount {
  color: #27ae60;
}

.amount-item.total {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.total-price {
  font-size: 24px;
  color: #e74c3c;
  font-weight: bold;
}

.remark-text {
  margin: 0;
  padding: 16px;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.action-section {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .order-detail-container {
    padding: 10px;
  }

  .order-header {
    flex-direction: column;
    gap: 12px;
  }

  .order-item {
    flex-wrap: wrap;
  }

  .action-section {
    flex-direction: column;
  }

  .action-section .el-button {
    width: 100%;
  }
}
</style>
