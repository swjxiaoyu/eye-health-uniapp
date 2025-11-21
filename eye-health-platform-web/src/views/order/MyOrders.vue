<template>
  <div class="my-orders-container">
    <el-card shadow="never">
      <template #header>
        <div class="header-section">
          <h2>我的订单</h2>
          <el-radio-group v-model="statusFilter" @change="loadOrders" size="small">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button :label="1">待支付</el-radio-button>
            <el-radio-button :label="2">已支付</el-radio-button>
            <el-radio-button :label="3">已发货</el-radio-button>
            <el-radio-button :label="4">已完成</el-radio-button>
            <el-radio-button :label="5">已取消</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="orderList.length === 0" class="empty-section">
        <el-empty description="暂无订单" :image-size="120" />
      </div>

      <div v-else class="orders-section">
        <div
          v-for="order in orderList"
          :key="order.id"
          class="order-card"
        >
          <div class="order-header">
            <div class="order-info">
              <span class="order-number">订单号：{{ order.orderNumber }}</span>
              <span class="order-time">{{ formatDate(order.createdTime) }}</span>
            </div>
            <div class="order-status">
              <el-tag :type="getStatusType(order.status)">
                {{ getStatusText(order.status) }}
              </el-tag>
            </div>
          </div>

          <div class="order-goods">
            <div
              v-for="item in order.orderGoods"
              :key="item.id"
              class="order-goods-item"
            >
              <el-image
                :src="item.goodsImage || '/default-product.jpg'"
                fit="cover"
                class="goods-image"
              />
              <div class="goods-info">
                <h4 class="goods-name">{{ item.goodsName }}</h4>
                <p class="goods-spec">规格：{{ item.specs || '默认' }}</p>
              </div>
              <div class="goods-price">
                <span>¥{{ item.goodsPrice }}</span>
                <span class="quantity">x{{ item.quantity }}</span>
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="order-total">
              <span>共 {{ getTotalQuantity(order.orderGoods) }} 件商品，</span>
              <span>合计：</span>
              <span class="total-price">¥{{ order.totalAmount }}</span>
            </div>
            <div class="order-actions">
              <el-button
                v-if="order.status === 1"
                type="primary"
                @click="handlePay(order)"
              >
                立即支付
              </el-button>
              <el-button
                v-if="order.status === 1"
                type="info"
                plain
                @click="handleCancel(order)"
              >
                取消订单
              </el-button>
              <el-button
                v-if="order.status === 3"
                type="success"
                @click="handleConfirm(order)"
              >
                确认收货
              </el-button>
              <el-button
                type="info"
                plain
                @click="$router.push(`/order/${order.id}`)"
              >
                查看详情
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-section" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadOrders"
          @current-change="loadOrders"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import orderApi from '@/apis/order'

const router = useRouter()
const authStore = useAuthStore()

const orderList = ref([])
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

const getStatusText = (status) => {
  // 后端状态：1=待支付，2=已支付，3=已发货，4=已完成，5=已取消
  const statusMap = {
    1: '待支付',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    1: 'warning',  // 待支付
    2: 'info',     // 已支付
    3: 'success',  // 已发货
    4: '',         // 已完成
    5: 'info'      // 已取消
  }
  return typeMap[status] || ''
}

const getTotalQuantity = (orderGoods) => {
  if (!orderGoods || !Array.isArray(orderGoods)) return 0
  return orderGoods.reduce((sum, item) => sum + (item.quantity || 0), 0)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadOrders = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value
    }
    if (statusFilter.value !== '') {
      params.status = statusFilter.value
    }

    const response = await orderApi.getOrderList(params)
    if (response.code === 200 && response.data) {
      // 后端可能返回 {records, total} 格式或直接数组
      if (response.data.records) {
        orderList.value = Array.isArray(response.data.records) ? response.data.records : []
        total.value = response.data.total || 0
      } else if (Array.isArray(response.data)) {
        orderList.value = response.data
        total.value = response.data.length
      } else {
        orderList.value = []
        total.value = 0
      }
    } else {
      ElMessage.warning(response.message || '获取订单列表失败')
      orderList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载订单列表失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    orderList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handlePay = (order) => {
  // 使用路由参数而不是query参数
  router.push(`/payment/${order.id}`)
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.prompt('请输入取消原因', '取消订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入取消原因',
    })

    const response = await orderApi.cancelOrder(order.id, '用户取消')
    if (response.code === 200) {
      ElMessage.success('订单已取消')
      await loadOrders()
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败，请稍后重试')
    }
  }
}

const handleConfirm = async (order) => {
  try {
    await ElMessageBox.confirm('确认已收货？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })

    const response = await orderApi.confirmOrder(order.id)
    if (response.code === 200) {
      ElMessage.success('确认收货成功')
      await loadOrders()
    } else {
      ElMessage.error(response.message || '确认失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败，请稍后重试')
    }
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.my-orders-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.header-section h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.loading-section,
.empty-section {
  padding: 40px 0;
}

.orders-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  transition: all 0.3s;
}

.order-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.order-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.order-number {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-goods {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.order-goods-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
}

.goods-info {
  flex: 1;
}

.goods-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #333;
}

.goods-spec {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.goods-price {
  text-align: right;
  min-width: 100px;
}

.goods-price span {
  display: block;
  font-size: 14px;
  color: #333;
}

.goods-price .quantity {
  font-size: 12px;
  color: #999;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.order-total {
  font-size: 14px;
  color: #666;
}

.total-price {
  font-size: 18px;
  color: #e74c3c;
  font-weight: bold;
  margin-left: 4px;
}

.order-actions {
  display: flex;
  gap: 8px;
}

.pagination-section {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .my-orders-container {
    padding: 10px;
  }

  .header-section {
    flex-direction: column;
    align-items: flex-start;
  }

  .order-header,
  .order-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .order-actions {
    width: 100%;
    flex-wrap: wrap;
  }

  .order-actions .el-button {
    flex: 1;
    min-width: 100px;
  }
}
</style>
