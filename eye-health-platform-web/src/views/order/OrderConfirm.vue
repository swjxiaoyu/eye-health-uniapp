<template>
  <div class="order-confirm-container">
    <el-steps :active="1" finish-status="success" align-center style="margin-bottom: 30px;">
      <el-step title="选择商品" />
      <el-step title="确认订单" />
      <el-step title="支付订单" />
      <el-step title="完成订单" />
    </el-steps>

    <el-row :gutter="20">
      <!-- 左侧订单信息 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <!-- 收货地址 -->
        <el-card shadow="never" class="address-card">
          <template #header>
            <div class="card-header">
              <span>收货地址</span>
              <el-button type="primary" link @click="showAddressDialog = true">
                {{ selectedAddress ? '更换地址' : '选择地址' }}
              </el-button>
            </div>
          </template>
          <div v-if="selectedAddress" class="address-info">
            <div class="address-header">
              <span class="receiver-name">{{ selectedAddress.name }}</span>
              <span class="receiver-phone">{{ selectedAddress.phone }}</span>
              <el-tag v-if="selectedAddress.isDefault === 1" type="primary" size="small">默认</el-tag>
            </div>
            <p class="address-text">
              {{ selectedAddress.province }} {{ selectedAddress.city }} {{ selectedAddress.district }} {{ selectedAddress.address }}
            </p>
          </div>
          <el-empty v-else description="请选择收货地址" :image-size="80" />
        </el-card>

        <!-- 商品列表 -->
        <el-card shadow="never" class="goods-card" style="margin-top: 20px;">
          <template #header>
            <span>商品信息</span>
          </template>
          <div v-for="item in orderItems" :key="item.goodsId" class="order-item">
            <el-image
              :src="item.goodsImage || '/default-product.jpg'"
              fit="cover"
              class="item-image"
            />
            <div class="item-info">
              <h4 class="item-name">{{ item.goodsName }}</h4>
              <p class="item-spec">规格：默认</p>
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

        <!-- 备注 -->
        <el-card shadow="never" class="remark-card" style="margin-top: 20px;">
          <template #header>
            <span>订单备注</span>
          </template>
          <el-input
            v-model="orderForm.remark"
            type="textarea"
            :rows="3"
            placeholder="选填，可以输入特殊要求"
            maxlength="200"
            show-word-limit
          />
        </el-card>
      </el-col>

      <!-- 右侧订单摘要 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card shadow="never" class="summary-card" style="position: sticky; top: 20px;">
          <template #header>
            <span>订单摘要</span>
          </template>
          <div class="summary-item">
            <span>商品小计：</span>
            <span>¥{{ orderSummary.subtotal.toFixed(2) }}</span>
          </div>
          <div class="summary-item">
            <span>运费：</span>
            <span>¥{{ orderSummary.shippingFee.toFixed(2) }}</span>
          </div>
          <div v-if="selectedCoupon" class="summary-item discount">
            <span>优惠券：</span>
            <span>-¥{{ orderSummary.discountAmount.toFixed(2) }}</span>
          </div>
          <el-divider />
          <div class="summary-item total">
            <span>实付金额：</span>
            <span class="total-price">¥{{ orderSummary.payAmount.toFixed(2) }}</span>
          </div>

          <!-- 优惠券选择 -->
          <div class="coupon-section" style="margin-top: 20px;">
            <el-button type="primary" plain @click="showCouponDialog = true">
              {{ selectedCoupon ? `已选：${selectedCoupon.name}` : '选择优惠券' }}
            </el-button>
          </div>

          <!-- 提交订单 -->
          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            @click="handleSubmitOrder"
            :loading="submitting"
            :disabled="!selectedAddress"
          >
            提交订单
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地址选择弹窗 -->
    <el-dialog
      v-model="showAddressDialog"
      title="选择收货地址"
      width="600px"
    >
      <div v-if="addressList.length > 0">
        <div
          v-for="address in addressList"
          :key="address.id"
          :class="['address-option', { selected: selectedAddress?.id === address.id }]"
          @click="handleSelectAddress(address)"
        >
          <div class="address-option-header">
            <span class="receiver-name">{{ address.name }}</span>
            <span class="receiver-phone">{{ address.phone }}</span>
            <el-tag v-if="address.isDefault === 1" type="primary" size="small">默认</el-tag>
            <el-button
              type="primary"
              link
              @click.stop="$router.push(`/address/edit/${address.id}`)"
            >
              编辑
            </el-button>
          </div>
          <p class="address-option-text">
            {{ address.province }} {{ address.city }} {{ address.district }} {{ address.address }}
          </p>
        </div>
      </div>
      <el-empty v-else description="暂无地址，请先添加" :image-size="100" />
      <template #footer>
        <el-button @click="showAddressDialog = false">取消</el-button>
        <el-button type="primary" @click="$router.push('/address/add')">新增地址</el-button>
        <el-button type="primary" @click="handleConfirmAddress" :disabled="!selectedAddress">
          确认
        </el-button>
      </template>
    </el-dialog>

    <!-- 优惠券选择弹窗 -->
    <el-dialog
      v-model="showCouponDialog"
      title="选择优惠券"
      width="600px"
    >
      <div v-if="availableCoupons.length > 0">
        <div
          v-for="coupon in availableCoupons"
          :key="coupon.id"
          :class="['coupon-option', { selected: selectedCoupon?.id === coupon.id }]"
          @click="handleSelectCoupon(coupon)"
        >
          <div class="coupon-info">
            <h4>{{ coupon.name }}</h4>
            <p>满¥{{ coupon.minAmount }}可用，减免¥{{ coupon.discount }}</p>
          </div>
          <el-button
            v-if="selectedCoupon?.id !== coupon.id"
            type="primary"
            size="small"
          >
            选择
          </el-button>
          <el-icon v-else class="selected-icon"><Check /></el-icon>
        </div>
      </div>
      <el-empty v-else description="暂无可用优惠券" :image-size="100" />
      <template #footer>
        <el-button @click="showCouponDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmCoupon" :disabled="!selectedCoupon">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import orderApi from '@/apis/order'
import addressApi from '@/apis/address'
import couponApi from '@/apis/coupon'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const orderItems = ref([])
const addressList = ref([])
const availableCoupons = ref([])
const selectedAddress = ref(null)
const selectedCoupon = ref(null)
const showAddressDialog = ref(false)
const showCouponDialog = ref(false)
const submitting = ref(false)

const orderForm = ref({
  remark: ''
})

const orderSummary = computed(() => {
  const subtotal = orderItems.value.reduce((sum, item) => {
    return sum + (item.goodsPrice * item.quantity)
  }, 0)
  
  const shippingFee = subtotal >= 200 ? 0 : 10 // 满200免运费
  const discountAmount = selectedCoupon.value && subtotal >= selectedCoupon.value.minAmount
    ? selectedCoupon.value.discount
    : 0
  
  const payAmount = subtotal + shippingFee - discountAmount
  
  return {
    subtotal,
    shippingFee,
    discountAmount,
    payAmount
  }
})

const loadOrderData = async () => {
  // 从路由参数获取商品列表
  const itemsParam = route.query.items
  if (itemsParam) {
    try {
      orderItems.value = JSON.parse(itemsParam)
    } catch (error) {
      ElMessage.error('订单数据错误')
      router.push('/cart')
      return
    }
  } else {
    ElMessage.error('请先选择商品')
    router.push('/mall')
    return
  }

  // 加载地址列表
  await loadAddressList()
  
  // 加载可用优惠券
  await loadAvailableCoupons()
}

const loadAddressList = async () => {
  try {
    const response = await addressApi.getAddressList()
    if (response.code === 200 && response.data) {
      addressList.value = Array.isArray(response.data) ? response.data : []
      // 自动选择默认地址
      const defaultAddress = addressList.value.find(addr => addr.isDefault === 1)
      if (defaultAddress) {
        selectedAddress.value = defaultAddress
      } else if (addressList.value.length > 0) {
        selectedAddress.value = addressList.value[0]
      }
    }
  } catch (error) {
    console.error('加载地址列表失败:', error)
  }
}

const loadAvailableCoupons = async () => {
  try {
    const amount = orderSummary.value.subtotal
    const response = await couponApi.getAvailableUserCoupons(amount)
    if (response.code === 200 && response.data) {
      availableCoupons.value = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
  }
}

const handleSelectAddress = (address) => {
  selectedAddress.value = address
}

const handleConfirmAddress = () => {
  showAddressDialog.value = false
}

const handleSelectCoupon = (coupon) => {
  selectedCoupon.value = coupon
}

const handleConfirmCoupon = () => {
  showCouponDialog.value = false
}

const handleSubmitOrder = async () => {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }

  try {
    await ElMessageBox.confirm('确认提交订单？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })

    submitting.value = true
    
    // 构建订单数据 - 匹配后端OrderCreateRequest格式
    const orderData = {
      items: orderItems.value.map(item => ({
        productId: item.goodsId,
        name: item.goodsName,
        price: item.goodsPrice,
        quantity: item.quantity,
        image: item.goodsImage
      })),
      address: {
        id: selectedAddress.value.id,
        name: selectedAddress.value.name,
        phone: selectedAddress.value.phone,
        province: selectedAddress.value.province,
        city: selectedAddress.value.city,
        district: selectedAddress.value.district,
        address: selectedAddress.value.address,
        isDefault: selectedAddress.value.isDefault
      },
      coupon: selectedCoupon.value ? {
        id: selectedCoupon.value.id,
        name: selectedCoupon.value.name,
        discount: selectedCoupon.value.discount,
        minAmount: selectedCoupon.value.minAmount
      } : null,
      remark: orderForm.value.remark || undefined,
      totalAmount: orderSummary.value.subtotal,
      shippingFee: orderSummary.value.shippingFee,
      discountAmount: orderSummary.value.discountAmount,
      payAmount: orderSummary.value.payAmount
    }

    const response = await orderApi.createOrder(orderData)
    if (response.code === 200 && response.data) {
      ElMessage.success('订单创建成功')
      // 跳转到支付页面
      const orderId = response.data.id || response.data.orderId
      router.push(`/payment/${orderId}`)
    } else {
      ElMessage.error(response.message || '订单创建失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('订单创建失败，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadOrderData()
})
</script>

<style scoped>
.order-confirm-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.address-info {
  padding: 12px;
}

.address-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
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

.goods-card {
  margin-top: 20px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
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
}

.item-info {
  flex: 1;
}

.item-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #333;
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

.summary-card {
  position: sticky;
  top: 20px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}

.summary-item.discount {
  color: #27ae60;
}

.summary-item.total {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.total-price {
  font-size: 24px;
  color: #e74c3c;
  font-weight: bold;
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
  height: 48px;
  font-size: 16px;
}

.address-option {
  padding: 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.address-option:hover {
  border-color: #27ae60;
}

.address-option.selected {
  border-color: #27ae60;
  background: #f0f9f4;
}

.address-option-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.address-option-text {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.coupon-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.coupon-option:hover {
  border-color: #27ae60;
}

.coupon-option.selected {
  border-color: #27ae60;
  background: #f0f9f4;
}

.coupon-info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  color: #333;
}

.coupon-info p {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.selected-icon {
  color: #27ae60;
  font-size: 20px;
}

@media (max-width: 768px) {
  .order-confirm-container {
    padding: 10px;
  }
}
</style>
