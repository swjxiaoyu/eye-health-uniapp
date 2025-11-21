<template>
  <div class="ai-recommend-container">
    <el-row :gutter="20">
      <!-- 左侧：症状输入 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="6">
        <el-card shadow="never" class="symptom-card">
          <template #header>
            <h3>症状描述</h3>
          </template>

          <el-form :model="symptomForm" label-width="100px" label-position="top">
            <el-form-item label="眼疲劳等级">
              <el-rate
                v-model="symptomForm.fatigueLevel"
                :max="5"
                show-score
                text-color="#ff9900"
                score-template="{value}"
              />
            </el-form-item>

            <el-form-item label="症状选择">
              <el-checkbox-group v-model="symptomForm.symptoms">
                <el-checkbox label="眼干涩">眼干涩</el-checkbox>
                <el-checkbox label="眼疲劳">眼疲劳</el-checkbox>
                <el-checkbox label="视力模糊">视力模糊</el-checkbox>
                <el-checkbox label="眼睛疼痛">眼睛疼痛</el-checkbox>
                <el-checkbox label="流泪">流泪</el-checkbox>
                <el-checkbox label="畏光">畏光</el-checkbox>
                <el-checkbox label="眼痒">眼痒</el-checkbox>
                <el-checkbox label="异物感">异物感</el-checkbox>
              </el-checkbox-group>
            </el-form-item>

            <el-form-item label="其他症状">
              <el-input
                v-model="symptomForm.otherSymptoms"
                type="textarea"
                :rows="3"
                placeholder="请描述其他症状（选填）"
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleGetRecommend" :loading="loading" :disabled="!canRecommend">
                获取AI推荐
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 推荐历史 -->
        <el-card shadow="never" class="history-card" style="margin-top: 20px;">
          <template #header>
            <h3>推荐历史</h3>
          </template>
          <el-scrollbar height="400px">
            <div
              v-for="item in recommendationHistory"
              :key="item.id"
              class="history-item"
              @click="handleViewHistory(item)"
            >
              <div class="history-title">{{ item.title || '推荐记录' }}</div>
              <div class="history-time">{{ formatDate(item.createdTime) }}</div>
            </div>
            <el-empty v-if="recommendationHistory.length === 0" description="暂无推荐历史" :image-size="80" />
          </el-scrollbar>
        </el-card>
      </el-col>

      <!-- 右侧：推荐结果 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="18">
        <el-card shadow="never" class="recommend-card">
          <template #header>
            <h2>AI智能推荐</h2>
          </template>

          <div v-if="loading" class="loading-section">
            <el-skeleton :rows="6" animated />
          </div>

          <div v-else-if="recommendations.length === 0" class="empty-section">
            <el-empty description="请填写症状信息并获取推荐" :image-size="120">
              <p class="empty-tip">
                根据您的症状描述，AI将为您推荐最适合的护眼产品
              </p>
            </el-empty>
          </div>

          <div v-else class="recommendations-list">
            <div
              v-for="recommendation in recommendations"
              :key="recommendation.id"
              class="recommendation-card"
            >
              <div class="recommendation-header">
                <div class="recommendation-info">
                  <h3 class="recommendation-title">{{ recommendation.title || 'AI推荐' }}</h3>
                  <p class="recommendation-description">{{ recommendation.description || recommendation.reason || '基于您的症状推荐' }}</p>
                </div>
                <div class="recommendation-badge">
                  <el-tag :type="getConfidenceTag(recommendation.confidenceScore)">
                    置信度: {{ (recommendation.confidenceScore * 100).toFixed(0) }}%
                  </el-tag>
                </div>
              </div>

              <!-- 推荐的产品列表 -->
              <div v-if="recommendation.products && recommendation.products.length > 0" class="products-section">
                <h4 class="products-title">推荐产品</h4>
                <el-row :gutter="16">
                  <el-col
                    v-for="product in recommendation.products"
                    :key="product.id"
                    :xs="12"
                    :sm="8"
                    :md="6"
                  >
                    <el-card
                      shadow="hover"
                      class="product-card"
                      @click="$router.push(`/product/${product.id}`)"
                    >
                      <el-image
                        :src="product.image || product.mainImage || '/default-product.jpg'"
                        fit="cover"
                        class="product-image"
                      />
                      <div class="product-info">
                        <h4 class="product-name">{{ product.name }}</h4>
                        <p class="product-price">¥{{ product.price }}</p>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>

              <!-- 推荐理由 -->
              <div v-if="recommendation.reason" class="reason-section">
                <h4>推荐理由</h4>
                <p class="reason-text">{{ recommendation.reason }}</p>
              </div>

              <!-- 操作按钮 -->
              <div class="recommendation-actions">
                <el-button
                  type="primary"
                  size="small"
                  @click="handleMarkViewed(recommendation)"
                  :loading="markingIds.includes(recommendation.id)"
                >
                  已查看
                </el-button>
                <el-button
                  type="success"
                  size="small"
                  @click="handleMarkAdopted(recommendation)"
                  :loading="adoptingIds.includes(recommendation.id)"
                >
                  已采纳
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import aiApi from '@/apis/ai'

const router = useRouter()
const authStore = useAuthStore()

const symptomForm = reactive({
  fatigueLevel: 0,
  symptoms: [],
  otherSymptoms: ''
})

const recommendations = ref([])
const recommendationHistory = ref([])
const loading = ref(false)
const markingIds = ref([])
const adoptingIds = ref([])

const canRecommend = computed(() => {
  return symptomForm.fatigueLevel > 0 || symptomForm.symptoms.length > 0 || symptomForm.otherSymptoms.trim()
})

const getConfidenceTag = (score) => {
  if (score >= 0.8) return 'success'
  if (score >= 0.6) return 'warning'
  return 'info'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const loadRecommendationHistory = async () => {
  if (!authStore.isAuthenticated || !authStore.userInfo) return

  try {
    const response = await aiApi.getRecommendationHistory(authStore.userInfo.id)
    if (response.code === 200 && response.data) {
      recommendationHistory.value = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('加载推荐历史失败:', error)
  }
}

const handleGetRecommend = async () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!canRecommend.value) {
    ElMessage.warning('请至少填写一项症状信息')
    return
  }

  loading.value = true
  try {
    const symptoms = symptomForm.symptoms.join(',') + (symptomForm.otherSymptoms ? ',' + symptomForm.otherSymptoms : '')
    const response = await aiApi.smartRecommend(
      authStore.userInfo.id,
      symptoms || null,
      symptomForm.fatigueLevel > 0 ? symptomForm.fatigueLevel : null
    )

    if (response.success && response.recommendations) {
      recommendations.value = Array.isArray(response.recommendations) ? response.recommendations : []
      ElMessage.success('推荐生成成功')
      await loadRecommendationHistory()
    } else {
      ElMessage.error(response.message || '获取推荐失败')
      recommendations.value = []
    }
  } catch (error) {
    console.error('获取推荐失败:', error)
    ElMessage.error('获取推荐失败，请稍后重试')
    recommendations.value = []
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  symptomForm.fatigueLevel = 0
  symptomForm.symptoms = []
  symptomForm.otherSymptoms = ''
  recommendations.value = []
}

const handleMarkViewed = async (recommendation) => {
  markingIds.value.push(recommendation.id)
  try {
    const response = await aiApi.markViewed(recommendation.id)
    if (response.success) {
      ElMessage.success('标记成功')
    } else {
      ElMessage.error(response.message || '标记失败')
    }
  } catch (error) {
    ElMessage.error('标记失败，请稍后重试')
  } finally {
    markingIds.value = markingIds.value.filter(id => id !== recommendation.id)
  }
}

const handleMarkAdopted = async (recommendation) => {
  adoptingIds.value.push(recommendation.id)
  try {
    const response = await aiApi.markAdopted(recommendation.id)
    if (response.success) {
      ElMessage.success('标记已采纳成功')
    } else {
      ElMessage.error(response.message || '标记失败')
    }
  } catch (error) {
    ElMessage.error('标记失败，请稍后重试')
  } finally {
    adoptingIds.value = adoptingIds.value.filter(id => id !== recommendation.id)
  }
}

const handleViewHistory = async (item) => {
  // 加载历史推荐的详细信息
  try {
    const response = await aiApi.getRecommendationHistory(authStore.userInfo.id)
    if (response.code === 200 && response.data) {
      const historyItem = response.data.find(h => h.id === item.id)
      if (historyItem) {
        recommendations.value = [historyItem]
      }
    }
  } catch (error) {
    ElMessage.error('加载历史推荐失败')
  }
}

onMounted(async () => {
  if (!authStore.isAuthenticated) {
    router.push('/login')
    return
  }
  await loadRecommendationHistory()
  
  // 尝试自动获取推荐
  try {
    const response = await aiApi.getRecommendProducts(authStore.userInfo.id)
    if (response.success && response.recommendations && response.recommendations.length > 0) {
      recommendations.value = response.recommendations
    }
  } catch (error) {
    console.error('自动获取推荐失败:', error)
  }
})
</script>

<style scoped>
.ai-recommend-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.symptom-card,
.history-card,
.recommend-card {
  margin-bottom: 20px;
}

.symptom-card h3,
.history-card h3,
.recommend-card h2 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.loading-section,
.empty-section {
  padding: 40px 0;
  text-align: center;
}

.empty-tip {
  margin-top: 16px;
  color: #999;
  font-size: 14px;
}

.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.recommendation-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  transition: all 0.3s;
}

.recommendation-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.recommendation-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.recommendation-title {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333;
  font-weight: 600;
}

.recommendation-description {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.products-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.products-title {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.product-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.product-image {
  width: 100%;
  height: 120px;
  border-radius: 4px;
}

.product-info {
  padding: 12px 0;
}

.product-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  margin: 0;
  font-size: 16px;
  color: #e74c3c;
  font-weight: bold;
}

.reason-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.reason-section h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.reason-text {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

.recommendation-actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.history-item {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s;
}

.history-item:hover {
  background: #f5f5f5;
}

.history-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}

.history-time {
  font-size: 12px;
  color: #999;
}

@media (max-width: 768px) {
  .ai-recommend-container {
    padding: 10px;
  }

  .recommendation-header {
    flex-direction: column;
    gap: 12px;
  }

  .recommendation-actions {
    flex-direction: column;
  }

  .recommendation-actions .el-button {
    width: 100%;
  }
}
</style>
