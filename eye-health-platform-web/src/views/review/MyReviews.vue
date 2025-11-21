<template>
  <div class="my-reviews-container">
    <h2>我的评价</h2>
    
    <el-table v-loading="loading" :data="reviews" stripe style="width: 100%">
      <el-table-column label="商品信息" width="200">
        <template #default="{ row }">
          <div class="goods-info">
            <el-image
              :src="row.goodsImage || '/default-product.jpg'"
              class="goods-image"
              fit="cover"
              :preview-src-list="[row.goodsImage]"
            />
            <div class="goods-details">
              <div class="goods-name" @click="viewGoodsDetail(row.goodsId)">{{ row.goodsName || '商品' }}</div>
              <div class="review-time">{{ formatTime(row.createdTime) }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="评分" width="150">
        <template #default="{ row }">
          <el-rate v-model="row.rating" disabled show-score />
        </template>
      </el-table-column>
      <el-table-column label="评价标签">
        <template #default="{ row }">
          <el-tag
            v-for="tag in row.tags"
            :key="tag"
            type="success"
            size="small"
            style="margin-right: 5px"
          >
            {{ tag }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="comment" label="评价内容" />
      <el-table-column label="评价图片" width="150">
        <template #default="{ row }">
          <el-image
            v-for="(image, index) in row.images"
            :key="index"
            :src="image"
            class="review-image"
            fit="cover"
            :preview-src-list="row.images"
            :initial-index="index"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="viewGoodsDetail(row.goodsId)">查看商品</el-button>
          <el-button size="small" type="danger" @click="deleteReview(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && reviews.length === 0" description="还没有评价" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import goodsApi from '@/apis/goods'

const router = useRouter()
const loading = ref(false)
const reviews = ref([])

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN')
}

const loadReviews = async () => {
  loading.value = true
  try {
    const response = await goodsApi.getMyReviews()
    if (response.code === 200 && response.data) {
      reviews.value = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('加载评价列表失败:', error)
    ElMessage.error('加载评价列表失败')
  } finally {
    loading.value = false
  }
}

const viewGoodsDetail = (goodsId) => {
  router.push(`/product/${goodsId}`)
}

const deleteReview = async (reviewId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？', '确认删除', {
      type: 'warning'
    })
    await goodsApi.deleteReview(reviewId)
    ElMessage.success('删除成功')
    await loadReviews()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评价失败:', error)
      ElMessage.error('删除评价失败')
    }
  }
}

onMounted(() => {
  loadReviews()
})
</script>

<style scoped>
.my-reviews-container {
  padding: 20px;
}

.goods-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.goods-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
}

.goods-name {
  cursor: pointer;
  color: #409eff;
  font-weight: bold;
}

.goods-name:hover {
  text-decoration: underline;
}

.review-image {
  width: 60px;
  height: 60px;
  margin-right: 5px;
  border-radius: 4px;
}
</style>










