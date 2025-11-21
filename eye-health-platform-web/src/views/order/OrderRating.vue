<template>
  <div class="order-rating-container">
    <h2>评价商品</h2>
    <p class="subtitle">请为您的订单商品进行评价</p>

    <!-- 商品列表 -->
    <div class="goods-section">
      <div v-for="(goods, index) in goodsList" :key="goods.goodsId || index" class="goods-item">
        <el-image :src="goods.goodsImage" class="goods-image" fit="cover" />
        <div class="goods-info">
          <div class="goods-name">{{ goods.goodsName }}</div>
          <div class="goods-spec">规格：{{ formatSpecs(goods.specs) }}</div>
        </div>
      </div>
    </div>

    <!-- 评价内容 -->
    <el-form :model="ratingForm" label-width="100px">
      <el-form-item label="满意度评分" required>
        <el-rate v-model="ratingForm.rating" />
      </el-form-item>
      
      <el-form-item label="评价标签">
        <el-checkbox-group v-model="ratingForm.tags">
          <el-checkbox
            v-for="tag in ratingTags"
            :key="tag"
            :label="tag"
          />
        </el-checkbox-group>
      </el-form-item>

      <el-form-item label="评价详情">
        <el-input
          v-model="ratingForm.comment"
          type="textarea"
          :rows="5"
          placeholder="请输入您的评价内容，您的评价对其他用户很有帮助"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="上传图片">
        <el-upload
          v-model:file-list="fileList"
          action="#"
          list-type="picture-card"
          :auto-upload="false"
          :limit="6"
          :on-preview="handlePreview"
          :on-remove="handleRemove"
          :before-upload="beforeUpload"
        >
          <el-icon><Plus /></el-icon>
        </el-upload>
      </el-form-item>
    </el-form>

    <div class="bottom-bar">
      <el-button type="primary" size="large" @click="submitRating" :loading="submitting">
        提交评价
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import goodsApi from '@/apis/goods'
import orderApi from '@/apis/order'
import uploadApi from '@/apis/upload'

const route = useRoute()
const router = useRouter()

const goodsList = ref([])
const ratingForm = ref({
  rating: 5,
  tags: [],
  comment: ''
})
const fileList = ref([])
const submitting = ref(false)

const ratingTags = ['质量好', '性价比高', '服务好', '物流快', '包装精美', '推荐购买']

const canSubmit = computed(() => {
  return ratingForm.value.rating > 0 && ratingForm.value.rating <= 5
})

const formatSpecs = (specs) => {
  if (!specs) return '默认规格'
  if (typeof specs === 'string') {
    try {
      specs = JSON.parse(specs)
    } catch (e) {
      return specs
    }
  }
  if (typeof specs === 'object') {
    return Object.values(specs).join(' / ')
  }
  return '默认规格'
}

const loadGoodsList = async () => {
  const orderId = route.query.orderId
  if (!orderId) {
    ElMessage.error('缺少订单ID参数')
    router.back()
    return
  }

  try {
    // 从订单详情获取商品列表
    const response = await orderApi.getOrderDetail(orderId)
    if (response.code === 200 && response.data) {
      const order = response.data
      goodsList.value = (order.orderGoods || []).map(item => ({
        goodsId: item.goodsId,
        goodsName: item.goodsName,
        goodsImage: item.goodsImage,
        specs: item.specs || {}
      }))
    } else {
      ElMessage.error('获取订单信息失败')
      router.back()
    }
  } catch (error) {
    console.error('加载订单商品失败:', error)
    ElMessage.error('加载订单商品失败')
    router.back()
  }
}

const beforeUpload = (file) => {
  const isValidType = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isValidType) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleRemove = (file) => {
  const index = fileList.value.findIndex(item => item.uid === file.uid)
  if (index > -1) {
    fileList.value.splice(index, 1)
  }
}

const handlePreview = (file) => {
  // 预览图片
  console.log('预览图片:', file.url)
}

const submitRating = async () => {
  if (!canSubmit.value) {
    ElMessage.warning('请至少选择评分')
    return
  }

  if (goodsList.value.length === 0) {
    ElMessage.warning('没有可评价的商品')
    return
  }

  submitting.value = true
  try {
    // 上传图片
    const images = []
    for (const file of fileList.value) {
      if (file.raw) {
        const response = await uploadApi.uploadImage(file.raw, 'reviews')
        if (response.code === 200 && response.data) {
          images.push(response.data)
        }
      } else if (file.url) {
        images.push(file.url)
      }
    }

    // 提交每个商品的评价
    const orderId = route.query.orderId
    let successCount = 0
    let failCount = 0

    for (const goods of goodsList.value) {
      try {
        const ratingData = {
          orderId: orderId,
          goodsId: goods.goodsId,
          rating: ratingForm.value.rating,
          tags: ratingForm.value.tags,
          comment: ratingForm.value.comment,
          images: images
        }

        await goodsApi.submitReview(ratingData)
        successCount++
      } catch (error) {
        console.error(`评价商品${goods.goodsId}失败:`, error)
        failCount++
      }
    }

    if (successCount > 0) {
      ElMessage.success(`成功评价${successCount}个商品${failCount > 0 ? `，${failCount}个失败` : ''}`)
      router.back()
    } else {
      ElMessage.error('评价提交失败，请重试')
    }
  } catch (error) {
    console.error('提交评价失败:', error)
    ElMessage.error('提交评价失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadGoodsList()
})
</script>

<style scoped>
.order-rating-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 20px;
}

.goods-section {
  margin-bottom: 30px;
}

.goods-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 8px;
  margin-bottom: 10px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  margin-right: 15px;
}

.goods-info {
  flex: 1;
}

.goods-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.goods-spec {
  color: #666;
  font-size: 14px;
}

.bottom-bar {
  margin-top: 30px;
  text-align: center;
}
</style>
