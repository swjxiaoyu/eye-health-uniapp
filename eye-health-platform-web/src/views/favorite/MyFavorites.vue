<template>
  <div class="favorites-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <h2>我的收藏 ({{ favoriteList.length }})</h2>
          <el-button
            v-if="favoriteList.length > 0"
            type="danger"
            plain
            @click="handleClearAll"
            :loading="clearing"
          >
            清空全部
          </el-button>
        </div>
      </template>

      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="6" animated />
      </div>

      <div v-else-if="favoriteList.length === 0" class="empty-section">
        <el-empty description="暂无收藏商品" :image-size="120">
          <el-button type="primary" @click="$router.push('/mall')">
            去逛逛
          </el-button>
        </el-empty>
      </div>

      <div v-else class="favorites-grid">
        <div
          v-for="product in favoriteList"
          :key="product.id"
          class="favorite-card"
        >
          <el-card
            shadow="hover"
            :body-style="{ padding: '0' }"
            @click="$router.push(`/product/${product.id}`)"
          >
            <div class="product-image-wrapper">
              <el-image
                :src="product.image || product.images?.[0] || '/default-product.jpg'"
                fit="cover"
                class="product-image"
                :lazy="true"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="product-badge" v-if="product.isHot">
                <el-tag type="danger" size="small">热销</el-tag>
              </div>
            </div>
            
            <div class="product-info">
              <h3 class="product-name" :title="product.name">{{ product.name }}</h3>
              <p class="product-desc" :title="product.description">{{ product.description || '暂无描述' }}</p>
              
              <div class="product-rating" v-if="product.rating">
                <el-rate
                  v-model="product.rating"
                  disabled
                  show-score
                  text-color="#ff9900"
                  score-template="{value}"
                  size="small"
                />
                <span class="sales-text">销量 {{ product.sales || 0 }}</span>
              </div>
              
              <div class="product-footer">
                <div class="price-section">
                  <span class="product-price">¥{{ product.price }}</span>
                  <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                    ¥{{ product.originalPrice }}
                  </span>
                </div>
                <div class="product-actions">
                  <el-button
                    type="primary"
                    size="small"
                    circle
                    @click.stop="addToCart(product)"
                    :loading="addingCart === product.id"
                  >
                    <el-icon><ShoppingCart /></el-icon>
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    circle
                    @click.stop="removeFavorite(product)"
                    :loading="removingId === product.id"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture, ShoppingCart, Delete } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import favoriteApi from '@/apis/favorite'
import cartApi from '@/apis/cart'

const router = useRouter()
const authStore = useAuthStore()

const favoriteList = ref([])
const loading = ref(false)
const clearing = ref(false)
const addingCart = ref(null)
const removingId = ref(null)

const loadFavorites = async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await favoriteApi.getFavorites()
    if (response.code === 200 && response.data) {
      favoriteList.value = Array.isArray(response.data) ? response.data : []
    } else {
      ElMessage.warning(response.message || '获取收藏列表失败')
      favoriteList.value = []
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    favoriteList.value = []
  } finally {
    loading.value = false
  }
}

const addToCart = async (product) => {
  addingCart.value = product.id
  try {
    const response = await cartApi.addToCart({
      goodsId: product.id,
      quantity: 1
    })
    
    if (response.code === 200) {
      ElMessage.success('已添加到购物车')
    } else {
      ElMessage.error(response.message || '添加失败')
    }
  } catch (error) {
    ElMessage.error('添加失败，请稍后重试')
  } finally {
    addingCart.value = null
  }
}

const removeFavorite = async (product) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    removingId.value = product.id
    const response = await favoriteApi.removeFromFavorites(product.id)
    
    if (response.code === 200) {
      ElMessage.success('已取消收藏')
      await loadFavorites()
    } else {
      ElMessage.error(response.message || '取消收藏失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消收藏失败，请稍后重试')
    }
  } finally {
    removingId.value = null
  }
}

const handleClearAll = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })

    clearing.value = true
    // 逐个删除收藏
    const promises = favoriteList.value.map(product => 
      favoriteApi.removeFromFavorites(product.id).catch(() => null)
    )
    await Promise.all(promises)
    
    ElMessage.success('已清空全部收藏')
    await loadFavorites()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空失败，请稍后重试')
    }
  } finally {
    clearing.value = false
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.favorites-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.loading-section,
.empty-section {
  padding: 40px 0;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.favorite-card {
  transition: transform 0.3s;
}

.favorite-card:hover {
  transform: translateY(-5px);
}

.product-image-wrapper {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
  background: #f5f5f5;
}

.product-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.favorite-card:hover .product-image {
  transform: scale(1.05);
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #999;
}

.product-badge {
  position: absolute;
  top: 8px;
  right: 8px;
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.3s;
}

.product-name:hover {
  color: #27ae60;
}

.product-desc {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px 0;
  height: 36px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-rating {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.sales-text {
  font-size: 12px;
  color: #999;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.product-price {
  font-size: 22px;
  font-weight: bold;
  color: #e74c3c;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.product-actions {
  display: flex;
  gap: 8px;
}

@media (max-width: 768px) {
  .favorites-container {
    padding: 10px;
  }

  .favorites-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 12px;
  }

  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
