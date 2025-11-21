<template>
  <div class="payment-container">
    <el-steps :active="2" finish-status="success" align-center style="margin-bottom: 30px;">
      <el-step title="选择商品" />
      <el-step title="确认订单" />
      <el-step title="支付订单" />
      <el-step title="完成订单" />
    </el-steps>

    <el-card shadow="never" v-if="order">
      <template #header>
        <div class="order-header">
          <h2>订单支付</h2>
          <el-tag :type="getStatusType(order.status)" size="large">
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>
      </template>

      <!-- 订单信息 -->
      <div class="order-info-section">
        <h3>订单信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">
            {{ order.orderNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">
            {{ formatDateTime(order.createdTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="商品数量">
            {{ getTotalQuantity(order.orderGoods) }} 件
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount-text">¥{{ order.payAmount }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 支付方式 -->
      <el-divider />
      <div class="payment-method-section">
        <h3>选择支付方式</h3>
        <el-radio-group v-model="paymentMethod" class="payment-methods">
          <el-radio :label="1" border class="payment-method">
            <div class="method-content">
              <el-icon :size="24" color="#1aad19"><CreditCard /></el-icon>
              <span>微信支付</span>
            </div>
          </el-radio>
          <el-radio :label="2" border class="payment-method">
            <div class="method-content">
              <el-icon :size="24" color="#1890ff"><Money /></el-icon>
              <span>支付宝</span>
            </div>
          </el-radio>
          <el-radio :label="3" border class="payment-method">
            <div class="method-content">
              <el-icon :size="24" color="#27ae60"><Wallet /></el-icon>
              <span>钱包支付</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>

      <!-- 支付金额 -->
      <el-divider />
      <div class="payment-amount-section">
        <div class="amount-item">
          <span>商品金额：</span>
          <span>¥{{ order.totalAmount }}</span>
        </div>
        <div class="amount-item" v-if="order.shippingFee && order.shippingFee > 0">
          <span>运费：</span>
          <span>¥{{ order.shippingFee }}</span>
        </div>
        <div class="amount-item discount" v-if="order.discountAmount && order.discountAmount > 0">
          <span>优惠：</span>
          <span>-¥{{ order.discountAmount }}</span>
        </div>
        <el-divider />
        <div class="amount-item total">
          <span>实付金额：</span>
          <span class="total-amount">¥{{ order.payAmount }}</span>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="payment-actions">
        <el-button @click="$router.back()">返回</el-button>
        <el-button
          type="primary"
          size="large"
          @click="handlePay"
          :loading="paying"
          :disabled="!paymentMethod"
        >
          立即支付
        </el-button>
      </div>
    </el-card>

    <el-skeleton v-else :loading="loading" :rows="10" animated />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CreditCard, Money, Wallet } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import orderApi from '@/apis/order'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const order = ref(null)
const paymentMethod = ref(1)
const loading = ref(false)
const paying = ref(false)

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

const getTotalQuantity = (orderGoods) => {
  if (!orderGoods || !Array.isArray(orderGoods)) return 0
  return orderGoods.reduce((sum, item) => sum + (item.quantity || 0), 0)
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadOrderDetail = async () => {
  const orderId = route.params.orderId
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
      // 后端状态：1=待支付，2=待发货，3=待收货，4=已完成，5=已取消
      // 如果订单已支付，跳转到成功页面
      if (order.value.status !== 1 && order.value.status !== 0) {
        ElMessage.warning('该订单已支付')
        router.push('/payment-success')
      }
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

const handlePay = async () => {
  if (!paymentMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  paying.value = true
  try {
    // 构建支付数据
    const paymentData = {
      paymentMethod: paymentMethod.value,
      orderId: order.value.id,
      amount: order.value.payAmount
    }

    // 更新订单支付状态
    const response = await orderApi.updatePaymentStatus(order.value.id, paymentData)
    if (response.code === 200) {
      ElMessage.success('支付成功')
      router.push({
        path: '/payment-success',
        query: { orderId: order.value.id }
      })
    } else {
      ElMessage.error(response.message || '支付失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error('支付失败，请稍后重试')
  } finally {
    paying.value = false
  }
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
.payment-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.order-info-section,
.payment-method-section,
.payment-amount-section {
  margin: 24px 0;
}

.order-info-section h3,
.payment-method-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.amount-text {
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.payment-method {
  width: 100%;
  padding: 16px;
  border-radius: 8px;
}

.method-content {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
}

.payment-amount-section {
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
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

.total-amount {
  font-size: 24px;
  color: #e74c3c;
  font-weight: bold;
}

.payment-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .payment-container {
    padding: 10px;
  }

  .payment-actions {
    flex-direction: column;
  }

  .payment-actions .el-button {
    width: 100%;
  }
}
</style>
