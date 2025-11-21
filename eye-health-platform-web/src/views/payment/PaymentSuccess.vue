<template>
  <div class="payment-success-container">
    <el-card shadow="never" class="success-card">
      <div class="success-content">
        <el-icon :size="80" color="#27ae60" class="success-icon">
          <CircleCheckFilled />
        </el-icon>
        <h1 class="success-title">支付成功！</h1>
        <p class="success-message">您的订单已成功支付，我们会尽快为您安排发货</p>
        
        <div v-if="order" class="order-info">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="订单号">
              {{ order.orderNumber }}
            </el-descriptions-item>
            <el-descriptions-item label="支付金额">
              <span class="amount-text">¥{{ order.payAmount }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="支付时间">
              {{ formatDateTime(new Date()) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="success-actions">
          <el-button type="primary" size="large" @click="$router.push(`/order/${orderId}`)">
            查看订单
          </el-button>
          <el-button size="large" @click="$router.push('/mall')">
            继续购物
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import orderApi from '@/apis/order'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const order = ref(null)
const orderId = ref(null)

const formatDateTime = (date) => {
  return date.toLocaleString('zh-CN')
}

const loadOrderDetail = async () => {
  const orderIdParam = route.query.orderId
  if (!orderIdParam) {
    return
  }

  orderId.value = orderIdParam
  try {
    const response = await orderApi.getOrderDetail(orderIdParam)
    if (response.code === 200 && response.data) {
      order.value = response.data
    }
  } catch (error) {
    console.error('加载订单详情失败:', error)
  }
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style scoped>
.payment-success-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
}

.success-card {
  text-align: center;
}

.success-content {
  padding: 40px 20px;
}

.success-icon {
  margin-bottom: 24px;
}

.success-title {
  margin: 0 0 16px 0;
  font-size: 28px;
  color: #333;
  font-weight: 600;
}

.success-message {
  margin: 0 0 32px 0;
  font-size: 16px;
  color: #666;
}

.order-info {
  max-width: 500px;
  margin: 0 auto 32px;
}

.amount-text {
  font-size: 20px;
  color: #e74c3c;
  font-weight: bold;
}

.success-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

@media (max-width: 768px) {
  .payment-success-container {
    padding: 20px 10px;
  }

  .success-actions {
    flex-direction: column;
  }

  .success-actions .el-button {
    width: 100%;
  }
}
</style>
