<template>
  <div class="coupons-container">
    <el-card shadow="never">
      <template #header>
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="我的优惠券" name="my">
            <template #label>
              <span>我的优惠券</span>
              <el-badge v-if="myCoupons.length > 0" :value="myCoupons.length" class="item" />
            </template>
          </el-tab-pane>
          <el-tab-pane label="可领取" name="available">
            <template #label>
              <span>可领取</span>
              <el-badge v-if="availableCoupons.length > 0" :value="availableCoupons.length" class="item" />
            </template>
          </el-tab-pane>
        </el-tabs>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="5" animated />
      </div>

      <!-- 我的优惠券 -->
      <div v-else-if="activeTab === 'my'" class="coupons-list">
        <el-empty v-if="myCoupons.length === 0" description="暂无优惠券" :image-size="120" />
        <div v-else class="coupons-grid">
          <div
            v-for="coupon in myCoupons"
            :key="coupon.id"
            :class="['coupon-card', getCouponStatus(coupon)]"
          >
            <div class="coupon-content">
              <div class="coupon-left">
                <div class="coupon-amount">
                  <span class="currency">¥</span>
                  <span class="amount">{{ coupon.discount }}</span>
                </div>
                <div class="coupon-condition">
                  满{{ coupon.minAmount }}可用
                </div>
              </div>
              <div class="coupon-right">
                <h4 class="coupon-name">{{ coupon.name }}</h4>
                <p class="coupon-desc">{{ coupon.description || '无使用限制' }}</p>
                <div class="coupon-time">
                  {{ formatDate(coupon.startTime) }} 至 {{ formatDate(coupon.endTime) }}
                </div>
                <el-tag :type="getStatusTagType(coupon)" size="small">
                  {{ getStatusText(coupon) }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 可领取优惠券 -->
      <div v-else-if="activeTab === 'available'" class="coupons-list">
        <el-empty v-if="availableCoupons.length === 0" description="暂无可领取优惠券" :image-size="120" />
        <div v-else class="coupons-grid">
          <div
            v-for="coupon in availableCoupons"
            :key="coupon.id"
            class="coupon-card available"
          >
            <div class="coupon-content">
              <div class="coupon-left">
                <div class="coupon-amount">
                  <span class="currency">¥</span>
                  <span class="amount">{{ coupon.discount }}</span>
                </div>
                <div class="coupon-condition">
                  满{{ coupon.minAmount }}可用
                </div>
              </div>
              <div class="coupon-right">
                <h4 class="coupon-name">{{ coupon.name }}</h4>
                <p class="coupon-desc">{{ coupon.description || '无使用限制' }}</p>
                <div class="coupon-time">
                  {{ formatDate(coupon.startTime) }} 至 {{ formatDate(coupon.endTime) }}
                </div>
                <el-button
                  type="primary"
                  size="small"
                  @click="handleReceive(coupon)"
                  :loading="receivingIds.includes(coupon.id)"
                >
                  立即领取
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import couponApi from '@/apis/coupon'

const router = useRouter()
const authStore = useAuthStore()

const activeTab = ref('my')
const myCoupons = ref([])
const availableCoupons = ref([])
const loading = ref(false)
const receivingIds = ref([])

const getCouponStatus = (coupon) => {
  const now = new Date()
  const endTime = new Date(coupon.endTime)
  const startTime = new Date(coupon.startTime)
  
  if (coupon.status === 1) {
    return 'used'
  } else if (now > endTime) {
    return 'expired'
  } else if (now < startTime) {
    return 'not-started'
  } else {
    return 'available'
  }
}

const getStatusText = (coupon) => {
  if (coupon.status === 1) {
    return '已使用'
  }
  const now = new Date()
  const endTime = new Date(coupon.endTime)
  if (now > endTime) {
    return '已过期'
  }
  return '可使用'
}

const getStatusTagType = (coupon) => {
  if (coupon.status === 1) {
    return 'info'
  }
  const now = new Date()
  const endTime = new Date(coupon.endTime)
  if (now > endTime) {
    return 'info'
  }
  return 'success'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const loadMyCoupons = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await couponApi.getUserCoupons()
    if (response.code === 200 && response.data) {
      myCoupons.value = Array.isArray(response.data) ? response.data : []
    } else {
      ElMessage.warning(response.message || '获取优惠券失败')
      myCoupons.value = []
    }
  } catch (error) {
    console.error('加载我的优惠券失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    myCoupons.value = []
  } finally {
    loading.value = false
  }
}

const loadAvailableCoupons = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await couponApi.getAvailableCoupons()
    if (response.code === 200 && response.data) {
      availableCoupons.value = Array.isArray(response.data) ? response.data : []
    } else {
      ElMessage.warning(response.message || '获取优惠券失败')
      availableCoupons.value = []
    }
  } catch (error) {
    console.error('加载可领取优惠券失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    availableCoupons.value = []
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tabName) => {
  if (tabName === 'my') {
    loadMyCoupons()
  } else if (tabName === 'available') {
    loadAvailableCoupons()
  }
}

const handleReceive = async (coupon) => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  receivingIds.value.push(coupon.id)
  try {
    const response = await couponApi.receiveCoupon(coupon.id)
    if (response.code === 200) {
      ElMessage.success('领取成功')
      // 重新加载可领取列表
      await loadAvailableCoupons()
      // 切换到我的优惠券并刷新
      activeTab.value = 'my'
      await loadMyCoupons()
    } else {
      ElMessage.error(response.message || '领取失败')
    }
  } catch (error) {
    ElMessage.error('领取失败，请稍后重试')
  } finally {
    receivingIds.value = receivingIds.value.filter(id => id !== coupon.id)
  }
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  loadMyCoupons()
})
</script>

<style scoped>
.coupons-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.loading-section {
  padding: 40px 0;
}

.coupons-list {
  min-height: 400px;
}

.coupons-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.coupon-card {
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.coupon-card.available {
  border-color: #27ae60;
  background: linear-gradient(135deg, #27ae60 0%, #229954 100%);
}

.coupon-card.used {
  background: linear-gradient(135deg, #95a5a6 0%, #7f8c8d 100%);
  opacity: 0.7;
}

.coupon-card.expired {
  background: linear-gradient(135deg, #95a5a6 0%, #7f8c8d 100%);
  opacity: 0.7;
}

.coupon-card.not-started {
  background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
}

.coupon-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.coupon-content {
  display: flex;
  padding: 20px;
}

.coupon-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 120px;
  padding-right: 20px;
  border-right: 2px dashed rgba(255, 255, 255, 0.3);
}

.coupon-amount {
  display: flex;
  align-items: baseline;
  margin-bottom: 12px;
}

.currency {
  font-size: 20px;
  font-weight: bold;
}

.amount {
  font-size: 36px;
  font-weight: bold;
}

.coupon-condition {
  font-size: 12px;
  opacity: 0.9;
}

.coupon-right {
  flex: 1;
  padding-left: 20px;
}

.coupon-name {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
}

.coupon-desc {
  margin: 0 0 12px 0;
  font-size: 12px;
  opacity: 0.9;
  line-height: 1.5;
}

.coupon-time {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 12px;
}

@media (max-width: 768px) {
  .coupons-container {
    padding: 10px;
  }

  .coupons-grid {
    grid-template-columns: 1fr;
  }
}
</style>
