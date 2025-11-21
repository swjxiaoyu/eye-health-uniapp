<template>
  <div class="product-detail-container" v-if="product">
    <!-- 商品主体信息 -->
    <section class="product-main-section">
      <div class="product-main-wrapper">
        <!-- 左侧图片 -->
        <div class="image-section glass-effect">
          <div class="main-image-wrapper">
            <el-image
              :src="currentImage"
              fit="cover"
              class="main-image"
              :preview-src-list="imageList"
              :initial-index="currentImageIndex"
            >
              <template #error>
                <div class="image-error">
                  <el-icon :size="64"><Picture /></el-icon>
                  <p>图片加载失败</p>
                </div>
              </template>
            </el-image>
            <div class="image-badge" v-if="product.sales > 100">
              <el-tag type="danger" size="small">热销</el-tag>
            </div>
          </div>

          <!-- 图片缩略图 -->
          <div class="thumbnail-list" v-if="imageList.length > 1">
            <div
              v-for="(img, index) in imageList"
              :key="index"
              :class="['thumbnail', { active: index === currentImageIndex }]"
              @click="currentImageIndex = index"
            >
              <el-image :src="img" fit="cover" class="thumb-image" />
            </div>
          </div>
        </div>

        <!-- 右侧信息 -->
        <div class="info-section glass-effect">
          <div class="product-header">
            <h1 class="product-name gradient-text">{{ product.name }}</h1>
            <p class="product-subtitle">{{ product.description || '优质护眼产品，呵护您的眼部健康' }}</p>
          </div>

          <!-- 价格和评分 -->
          <div class="price-rating-section">
            <div class="price-wrapper">
              <div class="price-section">
                <span class="currency">¥</span>
                <span class="current-price">{{ product.price }}</span>
                <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                  ¥{{ product.originalPrice }}
                </span>
              </div>
              <div class="price-label">优惠价格</div>
            </div>
            <div class="rating-wrapper">
              <el-rate
                v-model="product.rating"
                disabled
                show-score
                text-color="#ff9900"
                score-template="{value}"
                size="large"
              />
              <span class="rating-text">({{ product.sales || 0 }}人已购买)</span>
            </div>
          </div>

          <!-- 商品信息卡片 -->
          <div class="info-cards">
            <div class="info-card-item">
              <el-icon :size="24" class="info-icon"><Star /></el-icon>
              <div class="info-content">
                <div class="info-label">品牌</div>
                <div class="info-value">{{ product.brand || '未知' }}</div>
              </div>
            </div>
            <div class="info-card-item">
              <el-icon :size="24" class="info-icon"><Box /></el-icon>
              <div class="info-content">
                <div class="info-label">库存</div>
                <div class="info-value" :class="{ 'stock-low': product.stock < 10 }">
                  {{ product.stock || 0 }} 件
                </div>
              </div>
            </div>
            <div class="info-card-item">
              <el-icon :size="24" class="info-icon"><Folder /></el-icon>
              <div class="info-content">
                <div class="info-label">分类</div>
                <div class="info-value">{{ product.categoryName || '未分类' }}</div>
              </div>
            </div>
            <div class="info-card-item" v-if="product.traceCode" @click="$router.push(`/product-trace/${product.id}`)" style="cursor: pointer;">
              <el-icon :size="24" class="info-icon"><Connection /></el-icon>
              <div class="info-content">
                <div class="info-label">区块链溯源</div>
                <div class="info-value" style="color: var(--primary-color);">点击查看</div>
              </div>
            </div>
          </div>

          <!-- 购买数量 -->
          <div class="quantity-section">
            <span class="quantity-label">购买数量：</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock || 99"
              size="large"
              class="quantity-input"
            />
            <span class="stock-text">库存 {{ product.stock || 0 }} 件</span>
          </div>

          <!-- 操作按钮 -->
          <div class="action-section">
            <el-button
              type="primary"
              size="large"
              class="action-btn buy-btn"
              @click="handleBuyNow"
              :loading="buying"
              :disabled="product.stock <= 0"
            >
              <el-icon><ShoppingCart /></el-icon>
              立即购买
            </el-button>
            <el-button
              type="primary"
              plain
              size="large"
              class="action-btn cart-btn"
              @click="handleAddToCart"
              :loading="addingCart"
              :disabled="product.stock <= 0"
            >
              <el-icon><ShoppingBag /></el-icon>
              加入购物车
            </el-button>
            <el-button
              :type="isFavorite ? 'danger' : 'info'"
              size="large"
              circle
              class="action-btn favorite-btn"
              @click="handleToggleFavorite"
              :loading="togglingFavorite"
            >
              <el-icon><Star /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 商品详情和评价 -->
    <section class="detail-section">
      <div class="detail-tabs">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="商品详情" name="detail">
            <div class="product-content glass-effect" v-html="product.content || product.description || '暂无详情'"></div>
          </el-tab-pane>
          <el-tab-pane :label="`商品评价 (${reviewList.length})`" name="reviews">
            <div class="reviews-container">
              <div v-if="reviewList.length === 0" class="no-reviews glass-effect">
                <el-empty description="暂无评价" :image-size="120" />
              </div>
              <div v-else class="reviews-list">
                <div
                  v-for="review in reviewList"
                  :key="review.id"
                  class="review-item glass-effect fade-in"
                >
                  <div class="review-header">
                    <el-avatar :size="48" class="review-avatar">
                      {{ review.username?.charAt(0) || 'U' }}
                    </el-avatar>
                    <div class="review-info">
                      <p class="review-username">{{ review.username || '匿名用户' }}</p>
                      <div class="review-meta">
                        <el-rate v-model="review.rating" disabled size="small" />
                        <span class="review-date">{{ formatDate(review.createdTime) }}</span>
                      </div>
                    </div>
                  </div>
                  <div v-if="review.tags && review.tags.length > 0" class="review-tags">
                    <el-tag
                      v-for="tag in review.tags"
                      :key="tag"
                      type="success"
                      size="small"
                      class="review-tag"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                  <p class="review-content">{{ review.content }}</p>
                  <div v-if="review.images && review.images.length > 0" class="review-images">
                    <el-image
                      v-for="(image, index) in review.images"
                      :key="index"
                      :src="image"
                      class="review-image"
                      fit="cover"
                      :preview-src-list="review.images"
                      :initial-index="index"
                    />
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>

    <!-- 相关推荐 -->
    <section v-if="relatedProducts.length > 0" class="related-section">
      <div class="section-container">
        <h2 class="section-title">相关推荐</h2>
        <div class="related-products-grid">
          <div
            v-for="item in relatedProducts"
            :key="item.id"
            class="related-product-card glass-effect"
            @click="$router.push(`/product/${item.id}`)"
          >
            <div class="related-product-image-wrapper">
              <el-image
                :src="item.image || item.images?.[0] || '/default-product.jpg'"
                fit="cover"
                class="related-product-image"
              />
            </div>
            <div class="related-product-info">
              <h3 class="related-product-name">{{ item.name }}</h3>
              <div class="related-product-price">
                <span class="currency">¥</span>
                <span class="amount">{{ item.price }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>

  <div v-else class="loading-container">
    <el-skeleton :loading="loading" :rows="10" animated />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture, ShoppingCart, Star, ShoppingBag, Box, Folder, Connection } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import goodsApi from '@/apis/goods'
import cartApi from '@/apis/cart'
import favoriteApi from '@/apis/favorite'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const product = ref(null)
const activeTab = ref('detail')
const quantity = ref(1)
const currentImageIndex = ref(0)
const isFavorite = ref(false)
const reviewList = ref([])
const relatedProducts = ref([])
const loading = ref(false)
const addingCart = ref(false)
const buying = ref(false)
const togglingFavorite = ref(false)

const imageList = computed(() => {
  if (!product.value) return []
  const images = []
  if (product.value.image) images.push(product.value.image)
  if (product.value.images && Array.isArray(product.value.images)) {
    images.push(...product.value.images)
  }
  return images.length > 0 ? images : ['/default-product.jpg']
})

const currentImage = computed(() => {
  return imageList.value[currentImageIndex.value] || '/default-product.jpg'
})

const loadProduct = async () => {
  const productId = route.params.id
  if (!productId) {
    ElMessage.error('商品ID无效')
    router.push('/mall')
    return
  }

  loading.value = true
  try {
    const response = await goodsApi.getGoodsDetail(productId)
    if (response.code === 200 && response.data) {
      product.value = response.data
      // 加载收藏状态
      if (authStore.isAuthenticated) {
        await checkFavoriteStatus()
      }
      // 加载评价列表
      await loadReviews()
      // 加载相关推荐
      await loadRelatedProducts()
    } else {
      ElMessage.error(response.message || '获取商品详情失败')
      router.push('/mall')
    }
  } catch (error) {
    console.error('加载商品详情失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    router.push('/mall')
  } finally {
    loading.value = false
  }
}

const checkFavoriteStatus = async () => {
  try {
    const response = await favoriteApi.isFavorite(product.value.id)
    if (response.code === 200) {
      isFavorite.value = response.data || false
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

const loadRelatedProducts = async () => {
  if (!product.value || !product.value.categoryId) return
  
  try {
    const response = await goodsApi.getGoodsList({
      categoryId: product.value.categoryId,
      page: 1,
      pageSize: 4
    })
    if (response.code === 200 && response.data) {
      const allProducts = Array.isArray(response.data.records) ? response.data.records : []
      // 排除当前商品
      relatedProducts.value = allProducts.filter(p => p.id !== product.value.id).slice(0, 4)
    }
  } catch (error) {
    console.error('加载相关推荐失败:', error)
  }
}

const loadReviews = async () => {
  if (!product.value || !product.value.id) return
  
  try {
    const response = await goodsApi.getReviewsByGoods(product.value.id, {
      current: 1,
      size: 20
    })
    if (response.code === 200 && response.data) {
      reviewList.value = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('加载评价列表失败:', error)
  }
}

const handleAddToCart = async () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (quantity.value <= 0 || quantity.value > (product.value.stock || 99)) {
    ElMessage.warning('数量不正确')
    return
  }

  addingCart.value = true
  try {
    const response = await cartApi.addToCart({
      goodsId: product.value.id,
      quantity: quantity.value
    })
    if (response.code === 200) {
      ElMessage.success('已添加到购物车')
      // 触发购物车更新事件
      window.dispatchEvent(new CustomEvent('cart-updated'))
    } else {
      ElMessage.error(response.message || '添加失败')
    }
  } catch (error) {
    ElMessage.error('添加失败，请稍后重试')
  } finally {
    addingCart.value = false
  }
}

const handleBuyNow = async () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  buying.value = true
  try {
    // 跳转到订单确认页面
    router.push({
      path: '/order-confirm',
      query: {
        items: JSON.stringify([{
          goodsId: product.value.id,
          quantity: quantity.value,
          goodsPrice: product.value.price,
          goodsName: product.value.name,
          goodsImage: imageList.value[0],
        }])
      }
    })
  } catch (error) {
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    buying.value = false
  }
}

const handleToggleFavorite = async () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  togglingFavorite.value = true
  try {
    if (isFavorite.value) {
      const response = await favoriteApi.removeFromFavorites(product.value.id)
      if (response.code === 200) {
        isFavorite.value = false
        ElMessage.success('已取消收藏')
      } else {
        ElMessage.error(response.message || '操作失败')
      }
    } else {
      const response = await favoriteApi.addToFavorites(product.value.id)
      if (response.code === 200) {
        isFavorite.value = true
        ElMessage.success('已添加收藏')
      } else {
        ElMessage.error(response.message || '操作失败')
      }
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    togglingFavorite.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.image-card {
  margin-bottom: 20px;
}

.main-image {
  width: 100%;
  height: 500px;
  border-radius: 8px;
  cursor: pointer;
}

.image-error {
  width: 100%;
  height: 500px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #999;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  overflow-x: auto;
}

.thumbnail {
  width: 80px;
  height: 80px;
  border: 2px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  flex-shrink: 0;
}

.thumbnail:hover,
.thumbnail.active {
  border-color: #27ae60;
}

.thumb-image {
  width: 100%;
  height: 100%;
  border-radius: 4px;
}

.info-card {
  height: 100%;
}

.product-name {
  font-size: 24px;
  color: #333;
  margin: 0 0 12px 0;
}

.product-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 20px 0;
  line-height: 1.6;
}

.price-rating-section {
  margin-bottom: 20px;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 12px;
}

.current-price {
  font-size: 32px;
  color: #e74c3c;
  font-weight: bold;
}

.original-price {
  font-size: 18px;
  color: #999;
  text-decoration: line-through;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-text {
  font-size: 14px;
  color: #666;
}

.product-info {
  margin: 20px 0;
}

.info-item {
  display: flex;
  padding: 8px 0;
  font-size: 14px;
}

.info-label {
  color: #666;
  min-width: 80px;
}

.info-value {
  color: #333;
}

.stock-low {
  color: #e74c3c;
  font-weight: bold;
}

.quantity-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 20px 0;
}

.quantity-label {
  font-size: 14px;
  color: #666;
}

.stock-text {
  font-size: 14px;
  color: #999;
}

.action-section {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

.detail-card,
.review-card {
  margin-top: 20px;
}

.product-content {
  font-size: 14px;
  line-height: 1.8;
  color: #333;
}

.review-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.review-info {
  flex: 1;
}

.review-username {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.review-date {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}

.review-content {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.review-tags {
  margin: 8px 0;
}

.review-images {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  flex-wrap: wrap;
}

.review-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}

.no-reviews {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

/* 相关推荐 */
.related-section {
  margin-top: 60px;
  padding: 40px 0;
}

.section-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.section-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 32px;
  color: var(--text-primary);
}

.related-products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}

.related-product-card {
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-normal);
  border: 1px solid var(--border-color);
}

.related-product-card:hover {
  transform: translateY(-8px);
  border-color: var(--primary-color);
  box-shadow: 0 8px 32px rgba(74, 222, 128, 0.3);
}

.related-product-image-wrapper {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.related-product-image {
  width: 100%;
  height: 100%;
  transition: transform var(--transition-slow);
}

.related-product-card:hover .related-product-image {
  transform: scale(1.1);
}

.related-product-info {
  padding: 16px;
}

.related-product-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-product-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.related-product-price .currency {
  font-size: 14px;
  color: var(--primary-color);
}

.related-product-price .amount {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-color);
}

@media (max-width: 768px) {
  .product-detail-container {
    padding: 10px;
  }

  .main-image {
    height: 300px;
  }

  .action-section {
    flex-direction: column;
  }

  .action-section .el-button {
    width: 100%;
  }
}
</style>
