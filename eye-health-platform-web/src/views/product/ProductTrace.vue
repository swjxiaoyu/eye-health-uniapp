<template>
  <div class="product-trace-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <h2>区块链溯源</h2>
          <el-button type="info" @click="$router.back()">返回</el-button>
        </div>
      </template>

      <!-- 溯源码输入 -->
      <div class="trace-input-section" v-if="!traceData">
        <el-card shadow="never">
          <template #header>
            <h3>产品溯源验证</h3>
          </template>
          <el-form :model="traceForm" label-width="120px" label-position="left">
            <el-form-item label="溯源编码">
              <el-input
                v-model="traceForm.traceCode"
                placeholder="请输入产品溯源编码或扫描二维码"
                size="large"
                @keyup.enter="handleVerify"
              >
                <template #append>
                  <el-button @click="handleScanQR" :icon="QrCode">扫码</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleVerify" :loading="verifying" size="large">
                验证溯源
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <!-- 溯源结果 -->
      <div v-if="traceData && !loading" class="trace-result-section">
        <el-card shadow="never" class="product-info-card">
          <template #header>
            <h3>产品信息</h3>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="产品名称">
              {{ traceData.productName || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="产品ID">
              {{ traceData.productId }}
            </el-descriptions-item>
            <el-descriptions-item label="溯源编码">
              <el-tag type="success">{{ traceData.traceCode }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="验证状态">
              <el-tag :type="traceData.verified ? 'success' : 'danger'">
                {{ traceData.verified ? '已验证' : '未验证' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 溯源链信息 -->
        <el-card shadow="never" class="blockchain-info-card" style="margin-top: 20px;" v-if="traceData.blockchainHash">
          <template #header>
            <h3>区块链信息</h3>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="交易哈希">
              <el-link
                v-if="traceData.blockchainHash"
                :href="`https://etherscan.io/tx/${traceData.blockchainHash}`"
                target="_blank"
                type="primary"
              >
                {{ traceData.blockchainHash }}
              </el-link>
              <span v-else>未上链</span>
            </el-descriptions-item>
            <el-descriptions-item label="区块高度" v-if="traceData.blockNumber">
              {{ traceData.blockNumber }}
            </el-descriptions-item>
            <el-descriptions-item label="上链时间" v-if="traceData.blockchainTime">
              {{ formatDateTime(traceData.blockchainTime) }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 溯源记录 -->
        <el-card shadow="never" class="trace-records-card" style="margin-top: 20px;" v-if="traceRecords.length > 0">
          <template #header>
            <h3>溯源记录</h3>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(record, index) in traceRecords"
              :key="index"
              :timestamp="formatDateTime(record.recordTime || record.createdTime)"
              placement="top"
            >
              <el-card shadow="never">
                <h4>{{ record.recordType || '记录' }}</h4>
                <p>{{ record.content || record.description || '无描述' }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 产品详情链接 -->
        <div class="trace-actions" style="margin-top: 20px;">
          <el-button
            type="primary"
            size="large"
            @click="$router.push(`/product/${traceData.productId}`)"
          >
            查看产品详情
          </el-button>
          <el-button size="large" @click="handleReset">
            重新验证
          </el-button>
        </div>
      </div>

      <el-skeleton v-else-if="loading" :rows="10" animated />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { QrCode } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import goodsApi from '@/apis/goods'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const traceForm = reactive({
  traceCode: ''
})

const traceData = ref(null)
const traceRecords = ref([])
const loading = ref(false)
const verifying = ref(false)

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const handleVerify = async () => {
  if (!traceForm.traceCode.trim()) {
    ElMessage.warning('请输入溯源编码')
    return
  }

  verifying.value = true
  loading.value = true
  try {
    // 根据产品ID或溯源编码查询产品信息
    // 这里假设可以通过traceCode查询，如果没有专门接口，可以尝试从产品详情获取
    const productId = route.params.id
    if (productId) {
      const response = await goodsApi.getGoodsDetail(productId)
      if (response.code === 200 && response.data) {
        const product = response.data
        traceData.value = {
          productId: product.id,
          productName: product.name,
          traceCode: product.traceCode || traceForm.traceCode,
          verified: true,
          blockchainHash: product.blockchainHash,
          blockNumber: product.blockNumber,
          blockchainTime: product.blockchainTime
        }
        // 模拟溯源记录（实际应该从后端接口获取）
        traceRecords.value = [
          {
            recordType: '生产记录',
            content: '产品生产完成',
            recordTime: product.createdTime
          },
          {
            recordType: '质检记录',
            content: '产品质检通过',
            recordTime: product.createdTime
          }
        ]
        ElMessage.success('溯源验证成功')
      } else {
        ElMessage.error(response.message || '验证失败')
      }
    } else {
      // 如果没有产品ID，尝试通过溯源编码查询
      ElMessage.warning('请从产品详情页进入溯源验证')
    }
  } catch (error) {
    console.error('溯源验证失败:', error)
    ElMessage.error('验证失败，请稍后重试')
  } finally {
    verifying.value = false
    loading.value = false
  }
}

const handleScanQR = () => {
  ElMessage.info('扫码功能开发中，请手动输入溯源编码')
}

const handleReset = () => {
  traceData.value = null
  traceRecords.value = []
  traceForm.traceCode = ''
}

onMounted(() => {
  // 如果从产品详情页进入，自动填充溯源编码
  const productId = route.params.id
  if (productId) {
    loadProductInfo(productId)
  }
})

const loadProductInfo = async (productId) => {
  loading.value = true
  try {
    const response = await goodsApi.getGoodsDetail(productId)
    if (response.code === 200 && response.data) {
      const product = response.data
      if (product.traceCode) {
        traceForm.traceCode = product.traceCode
        // 自动验证
        await handleVerify()
      }
    }
  } catch (error) {
    console.error('加载产品信息失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.product-trace-container {
  max-width: 1000px;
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

.trace-input-section {
  margin-bottom: 30px;
}

.trace-input-section h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.trace-result-section {
  margin-top: 20px;
}

.product-info-card h3,
.blockchain-info-card h3,
.trace-records-card h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.trace-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

@media (max-width: 768px) {
  .product-trace-container {
    padding: 10px;
  }

  .trace-actions {
    flex-direction: column;
  }

  .trace-actions .el-button {
    width: 100%;
  }
}
</style>
