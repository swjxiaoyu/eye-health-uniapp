<template>
  <div class="mall-container">
    <!-- 搜索和筛选区域 -->
    <section class="search-section">
      <div class="search-container glass-effect">
        <div class="search-wrapper">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索护眼产品..."
            class="search-input"
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon class="search-icon"><Search /></el-icon>
            </template>
            <template #append>
              <el-button type="primary" class="search-btn" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </template>
          </el-input>
          <el-button 
            type="primary" 
            plain
            class="filter-btn"
            @click="showFilterDialog = true"
          >
            <el-icon><Filter /></el-icon>
            筛选
          </el-button>
        </div>
      </div>
    </section>

    <!-- 分类和排序区域 -->
    <section class="controls-section">
      <div class="controls-container">
        <!-- 分类标签 -->
        <div class="category-wrapper glass-effect">
          <div class="category-scroll">
            <div 
              v-for="category in categories" 
              :key="category.id"
              :class="['category-chip', { active: selectedCategory === category.id }]"
              @click="selectCategory(category.id)"
            >
              <el-icon v-if="category.icon && isValidIcon(category.icon)">
                <component :is="getIconComponent(category.icon)" />
              </el-icon>
              <span v-else-if="category.icon && !isValidIcon(category.icon)" class="category-emoji">{{ category.icon }}</span>
              <span>{{ category.name }}</span>
            </div>
          </div>
        </div>

        <!-- 排序栏 -->
        <div class="sort-wrapper glass-effect">
          <div class="sort-content">
            <span class="sort-label">排序：</span>
            <el-radio-group v-model="sortBy" @change="handleSortChange" size="small" class="sort-radio-group">
              <el-radio-button label="default">默认</el-radio-button>
              <el-radio-button label="price-asc">价格 ↑</el-radio-button>
              <el-radio-button label="price-desc">价格 ↓</el-radio-button>
              <el-radio-button label="sales">销量</el-radio-button>
              <el-radio-button label="rating">评分</el-radio-button>
            </el-radio-group>
            <div class="total-count">
              <span class="count-label">共</span>
              <span class="count-number">{{ total }}</span>
              <span class="count-label">件商品</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 产品列表 -->
    <section class="products-section">
      <div class="products-container">
        <el-skeleton v-if="loading" :loading="loading" :rows="6" animated class="skeleton-wrapper" />
        
        <el-empty 
          v-else-if="productList.length === 0" 
          description="暂无商品" 
          :image-size="120"
          class="empty-wrapper"
        />
        
        <div v-else class="products-grid">
          <div
            v-for="(product, index) in productList"
            :key="product.id"
            class="product-card glass-effect fade-in"
            :style="{ animationDelay: `${index * 0.1}s` }"
            @click="$router.push(`/product/${product.id}`)"
          >
            <div class="product-image-wrapper">
              <el-image
                :src="product.image || product.images?.[0] || '/default-product.jpg'"
                fit="cover"
                class="product-image"
                :lazy="true"
                loading="lazy"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="product-overlay">
                <el-button type="primary" circle size="large" @click.stop="addToCart(product)" :loading="addingCart === product.id">
                  <el-icon><ShoppingCart /></el-icon>
                </el-button>
                <el-button type="primary" text circle @click.stop="$router.push(`/product/${product.id}`)">
                  <el-icon><View /></el-icon>
                </el-button>
              </div>
              <div class="product-badges">
                <el-tag v-if="product.sales > 100" type="danger" size="small" class="product-badge">热销</el-tag>
                <el-tag v-if="product.rating >= 4.5" type="success" size="small" class="product-badge">推荐</el-tag>
              </div>
            </div>
            
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.description || '优质护眼产品' }}</p>
              
              <div class="product-rating" v-if="product.rating">
                <el-rate
                  v-model="product.rating"
                  disabled
                  show-score
                  text-color="#ff9900"
                  score-template="{value}"
                  size="small"
                />
                <span class="sales-text">已售 {{ product.sales || 0 }}</span>
              </div>
              
              <div class="product-footer">
                <div class="price-section">
                  <span class="product-price">
                    <span class="currency">¥</span>
                    <span class="amount">{{ product.price }}</span>
                  </span>
                  <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                    ¥{{ product.originalPrice }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[12, 24, 48, 96]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
            class="custom-pagination"
          />
        </div>
      </div>
    </section>

    <!-- 筛选弹窗 -->
    <el-dialog
      v-model="showFilterDialog"
      title="筛选条件"
      width="600px"
      class="filter-dialog"
    >
      <el-form label-width="100px">
        <el-form-item label="价格区间">
          <div class="price-range">
            <el-input-number v-model="filterForm.minPrice" :min="0" placeholder="最低价" />
            <span class="range-separator">-</span>
            <el-input-number v-model="filterForm.maxPrice" :min="0" placeholder="最高价" />
          </div>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="filterForm.minRating" :max="5" />
        </el-form-item>
        <el-form-item label="标签">
          <el-checkbox-group v-model="filterForm.tags">
            <el-checkbox label="热销">热销</el-checkbox>
            <el-checkbox label="新品">新品</el-checkbox>
            <el-checkbox label="特价">特价</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showFilterDialog = false">取消</el-button>
        <el-button type="primary" @click="applyFilter">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Search, Filter, Picture, ShoppingCart, View, Document, Box, Goods, Collection
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import goodsApi from '@/apis/goods'
import cartApi from '@/apis/cart'

const router = useRouter()
const authStore = useAuthStore()

// 图标映射表
const iconMap = {
  Document,
  View,
  Box,
  Goods,
  Collection,
  Search,
  Filter,
  Picture,
  ShoppingCart,
}

// 判断是否是有效的图标组件名
const isValidIcon = (icon) => {
  if (!icon || typeof icon !== 'string') return false
  // 检查是否是 emoji（简单判断）
  const emojiRegex = /[\u{1F300}-\u{1F9FF}]|[\u{2600}-\u{26FF}]|[\u{2700}-\u{27BF}]/u
  if (emojiRegex.test(icon)) return false
  // 检查是否在图标映射表中
  return iconMap[icon] !== undefined
}

// 获取图标组件
const getIconComponent = (iconName) => {
  return iconMap[iconName] || Document
}

const loading = ref(false)
const addingCart = ref(null)
const searchKeyword = ref('')
const selectedCategory = ref(null)
const sortBy = ref('default')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const productList = ref([])
const showFilterDialog = ref(false)

const categories = ref([])

const loadCategories = async () => {
  try {
    const response = await goodsApi.getCategories()
    if (response.code === 200 && response.data) {
      // 添加"全部"选项
      categories.value = [
        { id: null, name: '全部', icon: 'Document' },
        ...(Array.isArray(response.data) ? response.data : [])
      ]
    } else {
      // 如果加载失败，使用默认分类
      categories.value = [
        { id: null, name: '全部', icon: 'Document' },
        { id: 1, name: '眼镜', icon: 'View' },
        { id: 2, name: '隐形眼镜', icon: 'Box' },
        { id: 3, name: '护理液', icon: 'Goods' },
        { id: 4, name: '眼药水', icon: 'Collection' },
      ]
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    // 使用默认分类
    categories.value = [
      { id: null, name: '全部', icon: 'Document' },
      { id: 1, name: '眼镜', icon: 'View' },
      { id: 2, name: '隐形眼镜', icon: 'Box' },
      { id: 3, name: '护理液', icon: 'Goods' },
      { id: 4, name: '眼药水', icon: 'Collection' },
    ]
  }
}

const filterForm = reactive({
  minPrice: null,
  maxPrice: null,
  minRating: 0,
  tags: [],
})

const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      categoryId: selectedCategory.value || undefined,
      sortBy: sortBy.value,
      minPrice: filterForm.minPrice || undefined,
      maxPrice: filterForm.maxPrice || undefined,
    }
    
    const response = await goodsApi.getGoodsList(params)
    if (response.code === 200 && response.data) {
      // 后端可能返回 {records, total} 格式或直接数组
      if (response.data.records) {
        productList.value = Array.isArray(response.data.records) ? response.data.records : []
        total.value = response.data.total || 0
      } else if (Array.isArray(response.data)) {
        productList.value = response.data
        total.value = response.data.length
      } else {
        productList.value = []
        total.value = 0
      }
    } else {
      ElMessage.warning(response.message || '获取商品列表失败')
      productList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载失败，请稍后重试')
    productList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId
  currentPage.value = 1
  loadProducts()
}

const handleSortChange = () => {
  currentPage.value = 1
  loadProducts()
}

const applyFilter = () => {
  showFilterDialog.value = false
  currentPage.value = 1
  loadProducts()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadProducts()
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadProducts()
}

const addToCart = async (product) => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  addingCart.value = product.id
  try {
    const response = await cartApi.addToCart({
      goodsId: product.id,
      quantity: 1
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
    addingCart.value = null
  }
}

// 监听搜索关键词变化
watch(searchKeyword, (newVal) => {
  if (newVal === '') {
    loadProducts()
  }
})

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.mall-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.search-card,
.category-card,
.sort-card {
  margin-bottom: 20px;
  border-radius: 8px;
}

.search-section {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  flex: 1;
}

.filter-btn {
  white-space: nowrap;
}

.category-wrapper {
  padding: 16px 20px;
  margin-bottom: 16px;
  border-radius: 12px;
}

.category-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding: 8px 0;
  scrollbar-width: thin;
  scrollbar-color: var(--primary-color) transparent;
}

.category-scroll::-webkit-scrollbar {
  height: 6px;
}

.category-scroll::-webkit-scrollbar-track {
  background: transparent;
}

.category-scroll::-webkit-scrollbar-thumb {
  background: var(--primary-color);
  border-radius: 3px;
}

.sort-wrapper {
  padding: 16px 20px;
  border-radius: 12px;
}

.sort-content {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.sort-label {
  color: var(--text-secondary);
  font-size: 14px;
  white-space: nowrap;
}

.sort-radio-group {
  flex: 1;
}

.total-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary);
  font-size: 14px;
  white-space: nowrap;
}

.count-label {
  color: var(--text-secondary);
}

.count-number {
  color: var(--primary-color);
  font-weight: 600;
}

.category-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 20px;
  cursor: pointer;
  transition: all var(--transition-normal);
  border: 1px solid var(--border-color);
  background: var(--bg-card);
  color: var(--text-primary);
  white-space: nowrap;
}

.category-chip:hover {
  border-color: var(--primary-color);
  background: rgba(74, 222, 128, 0.1);
  transform: translateY(-2px);
}

.category-chip.active {
  background: var(--gradient-primary);
  border-color: var(--primary-color);
  color: white;
  box-shadow: var(--shadow-glow);
}

.category-emoji {
  font-size: 18px;
  display: inline-block;
}

.sort-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.sort-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.total-count {
  color: #666;
  font-size: 14px;
}

.products-section {
  margin-top: 20px;
}

.product-card {
  margin-bottom: 20px;
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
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

.product-card:hover .product-image {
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

.pagination-wrapper {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .mall-container {
    padding: 10px;
  }
  
  .search-section {
    flex-direction: column;
  }
  
  .search-input {
    width: 100%;
  }
  
  .category-section {
    gap: 8px;
  }
  
  .category-item {
    padding: 6px 12px;
    font-size: 13px;
  }
  
  .sort-section {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
