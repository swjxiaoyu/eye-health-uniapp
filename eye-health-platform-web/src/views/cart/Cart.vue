<template>
  <div class="cart-container">
    <el-card shadow="never" v-if="cartList.length > 0">
      <template #header>
        <div class="cart-header">
          <h2>购物车 ({{ cartList.length }})</h2>
          <el-button type="danger" plain @click="handleClearCart" :loading="clearing">
            清空购物车
          </el-button>
        </div>
      </template>

      <el-table :data="cartList" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        
        <el-table-column label="商品信息" width="400">
          <template #default="{ row }">
            <div class="goods-info">
              <el-image
                :src="row.goodsImage || '/default-product.jpg'"
                fit="cover"
                class="goods-image"
                :lazy="true"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="goods-details">
                <h4 class="goods-name" @click="$router.push(`/product/${row.goodsId}`)">
                  {{ row.goodsName }}
                </h4>
                <p class="goods-price">¥{{ row.goodsPrice }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="单价" width="120" align="center">
          <template #default="{ row }">
            <span class="price">¥{{ row.goodsPrice }}</span>
          </template>
        </el-table-column>

        <el-table-column label="数量" width="150" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.quantity"
              :min="1"
              :max="99"
              size="small"
              @change="handleQuantityChange(row)"
              :loading="updatingIds.includes(row.id)"
            />
          </template>
        </el-table-column>

        <el-table-column label="小计" width="120" align="center">
          <template #default="{ row }">
            <span class="subtotal">¥{{ (row.goodsPrice * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              type="danger"
              link
              @click="handleDeleteItem(row)"
              :loading="deletingIds.includes(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 底部结算栏 -->
      <div class="cart-footer">
        <div class="footer-left">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">
            全选
          </el-checkbox>
          <span class="selected-count">已选 {{ selectedCount }} 件商品</span>
        </div>
        <div class="footer-right">
          <div class="total-info">
            <span class="total-label">合计：</span>
            <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <el-button
            type="primary"
            size="large"
            :disabled="selectedItems.length === 0"
            @click="handleCheckout"
            :loading="checking"
          >
            去结算 ({{ selectedItems.length }})
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 空状态 -->
    <el-empty
      v-else
      description="购物车是空的"
      :image-size="200"
    >
      <el-button type="primary" @click="$router.push('/mall')">
        去购物
      </el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import cartApi from '@/apis/cart'

const router = useRouter()
const authStore = useAuthStore()

const cartList = ref([])
const selectedItems = ref([])
const selectAll = ref(false)
const loading = ref(false)
const clearing = ref(false)
const checking = ref(false)
const updatingIds = ref([])
const deletingIds = ref([])

const selectedCount = computed(() => selectedItems.value.length)

const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    return sum + (item.goodsPrice * item.quantity)
  }, 0)
})

const loadCart = async () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await cartApi.getCartList()
    if (response.code === 200 && response.data) {
      cartList.value = Array.isArray(response.data) ? response.data : []
    } else {
      ElMessage.warning(response.message || '获取购物车失败')
      cartList.value = []
    }
  } catch (error) {
    console.error('加载购物车失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    cartList.value = []
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (selection) => {
  selectedItems.value = selection
  selectAll.value = selection.length === cartList.value.length && cartList.value.length > 0
}

const handleSelectAll = (checked) => {
  if (checked) {
    selectedItems.value = [...cartList.value]
  } else {
    selectedItems.value = []
  }
}

const handleQuantityChange = async (item) => {
  if (!item.quantity || item.quantity < 1) {
    item.quantity = 1
    return
  }

  updatingIds.value.push(item.id)
  try {
    const response = await cartApi.updateCartItem(item.goodsId, item.quantity)
    if (response.code === 200) {
      ElMessage.success('更新成功')
      // 触发购物车更新事件
      window.dispatchEvent(new CustomEvent('cart-updated'))
    } else {
      ElMessage.error(response.message || '更新失败')
      // 恢复原数量
      await loadCart()
    }
  } catch (error) {
    ElMessage.error('更新失败，请稍后重试')
    await loadCart()
  } finally {
    updatingIds.value = updatingIds.value.filter(id => id !== item.id)
  }
}

const handleDeleteItem = async (item) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    deletingIds.value.push(item.id)
    const response = await cartApi.deleteCartItem(item.goodsId)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      await loadCart()
      // 从选中项中移除
      selectedItems.value = selectedItems.value.filter(i => i.id !== item.id)
      // 触发购物车更新事件
      window.dispatchEvent(new CustomEvent('cart-updated'))
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败，请稍后重试')
    }
  } finally {
    deletingIds.value = deletingIds.value.filter(id => id !== item.id)
  }
}

const handleClearCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    clearing.value = true
    const response = await cartApi.clearCart()
    if (response.code === 200) {
      ElMessage.success('购物车已清空')
      cartList.value = []
      selectedItems.value = []
      selectAll.value = false
      // 触发购物车更新事件
      window.dispatchEvent(new CustomEvent('cart-updated'))
    } else {
      ElMessage.error(response.message || '清空失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空失败，请稍后重试')
    }
  } finally {
    clearing.value = false
  }
}

const handleCheckout = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }

  // 跳转到订单确认页面，传递选中的商品
  router.push({
    path: '/order-confirm',
    query: {
      items: JSON.stringify(selectedItems.value.map(item => ({
        goodsId: item.goodsId,
        quantity: item.quantity,
        goodsPrice: item.goodsPrice,
        goodsName: item.goodsName,
        goodsImage: item.goodsImage,
      })))
    }
  })
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.cart-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  min-height: calc(100vh - 172px);
  background: var(--bg-primary);
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary) !important;
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.goods-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid var(--border-color);
}

.image-error {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-tertiary);
  color: var(--text-tertiary);
  border-radius: 8px;
}

.goods-details {
  flex: 1;
}

.goods-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary) !important;
  cursor: pointer;
  transition: color 0.3s;
}

.goods-name:hover {
  color: var(--primary-color) !important;
}

.goods-price {
  margin: 0;
  font-size: 14px;
  color: var(--primary-color) !important;
  font-weight: 600;
}

.price,
.subtotal {
  font-size: 14px;
  color: var(--primary-color) !important;
  font-weight: 600;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  margin-top: 20px;
  border-top: 1px solid var(--border-color);
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.selected-count {
  color: var(--text-secondary) !important;
  font-size: 14px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-info {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.total-label {
  font-size: 14px;
  color: var(--text-secondary) !important;
}

.total-price {
  font-size: 24px;
  color: var(--primary-color) !important;
  font-weight: bold;
}

/* Element Plus 组件暗色主题覆盖 */
:deep(.el-card) {
  background: var(--bg-card) !important;
  border: 1px solid var(--border-color) !important;
  backdrop-filter: blur(10px);
}

:deep(.el-card__header) {
  background: transparent !important;
  border-bottom: 1px solid var(--border-color) !important;
  color: var(--text-primary) !important;
}

:deep(.el-card__body) {
  background: transparent !important;
  color: var(--text-primary) !important;
}

:deep(.el-table) {
  background: transparent !important;
  color: var(--text-primary) !important;
}

:deep(.el-table th.el-table__cell) {
  background: var(--bg-tertiary) !important;
  color: var(--text-primary) !important;
  border-bottom-color: var(--border-color) !important;
}

:deep(.el-table td.el-table__cell) {
  border-bottom-color: var(--border-color) !important;
}

:deep(.el-table tr:hover > td) {
  background: var(--bg-card-hover) !important;
}

:deep(.el-checkbox__label) {
  color: var(--text-primary) !important;
}

:deep(.el-empty__description) {
  color: var(--text-secondary) !important;
}

@media (max-width: 768px) {
  .cart-container {
    padding: 10px;
  }

  .cart-footer {
    flex-direction: column;
    gap: 16px;
  }

  .footer-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
