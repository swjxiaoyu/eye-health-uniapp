<template>
  <div class="customer-service-container">
    <el-row :gutter="20">
      <!-- 左侧：常见问题 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="6">
        <el-card shadow="never" class="faq-card">
          <template #header>
            <h3>常见问题</h3>
          </template>
          <el-collapse>
            <el-collapse-item
              v-for="(faq, index) in faqs"
              :key="index"
              :title="faq.question"
              :name="index"
            >
              <div class="faq-answer">{{ faq.answer }}</div>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>

      <!-- 右侧：联系方式 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="18">
        <el-card shadow="never" class="contact-card">
          <template #header>
            <h2>客服中心</h2>
          </template>

          <div class="contact-methods">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-card shadow="hover" class="contact-item">
                  <div class="contact-icon">
                    <el-icon :size="48" color="#27ae60"><Phone /></el-icon>
                  </div>
                  <h3>客服热线</h3>
                  <p class="contact-value">400-123-4567</p>
                  <p class="contact-time">工作时间：9:00-21:00</p>
                </el-card>
              </el-col>

              <el-col :xs="24" :sm="12" :md="8">
                <el-card shadow="hover" class="contact-item">
                  <div class="contact-icon">
                    <el-icon :size="48" color="#1890ff"><ChatDotRound /></el-icon>
                  </div>
                  <h3>在线客服</h3>
                  <el-button type="primary" @click="handleOnlineChat">
                    立即咨询
                  </el-button>
                </el-card>
              </el-col>

              <el-col :xs="24" :sm="12" :md="8">
                <el-card shadow="hover" class="contact-item">
                  <div class="contact-icon">
                    <el-icon :size="48" color="#e74c3c"><Message /></el-icon>
                  </div>
                  <h3>客服邮箱</h3>
                  <p class="contact-value">service@eyehealth.com</p>
                  <p class="contact-time">24小时在线</p>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 留言表单 -->
          <el-divider />
          <div class="feedback-section">
            <h3>意见反馈</h3>
            <el-form :model="feedbackForm" label-width="100px" label-position="left">
              <el-form-item label="反馈类型">
                <el-select v-model="feedbackForm.type" placeholder="请选择反馈类型">
                  <el-option label="产品建议" value="product" />
                  <el-option label="功能建议" value="feature" />
                  <el-option label="问题反馈" value="issue" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>

              <el-form-item label="反馈内容">
                <el-input
                  v-model="feedbackForm.content"
                  type="textarea"
                  :rows="5"
                  placeholder="请输入您的反馈内容"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>

              <el-form-item label="联系方式">
                <el-input
                  v-model="feedbackForm.contact"
                  placeholder="请输入您的联系方式（选填）"
                />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="handleSubmitFeedback" :loading="submitting">
                  提交反馈
                </el-button>
                <el-button @click="handleResetFeedback">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Phone, ChatDotRound, Message } from '@element-plus/icons-vue'
import feedbackApi from '@/apis/feedback'

const router = useRouter()

const feedbackForm = reactive({
  type: '',
  content: '',
  contact: ''
})

const submitting = ref(false)

const faqs = ref([
  {
    question: '如何购买产品？',
    answer: '您可以在商城页面浏览商品，选择心仪的商品加入购物车，然后结算并支付即可完成购买。'
  },
  {
    question: '支持哪些支付方式？',
    answer: '目前支持微信支付、支付宝和钱包支付三种方式。'
  },
  {
    question: '如何查看订单状态？',
    answer: '登录后进入"我的订单"页面，即可查看所有订单及其状态。'
  },
  {
    question: '如何申请退货？',
    answer: '在订单详情页面，对于符合条件的订单可以申请退货，我们会尽快处理您的申请。'
  },
  {
    question: '如何查看健康档案？',
    answer: '登录后进入"健康档案"页面，可以查看、添加和编辑您的健康记录。'
  },
  {
    question: '如何联系客服？',
    answer: '您可以通过客服热线、在线客服或客服邮箱联系我们，我们会在工作时间尽快回复。'
  }
])

const handleOnlineChat = () => {
  router.push('/ai-chat')
}

const handleSubmitFeedback = async () => {
  if (!feedbackForm.content.trim()) {
    ElMessage.warning('请输入反馈内容')
    return
  }

  submitting.value = true
  try {
    const response = await feedbackApi.submitFeedback({
      type: feedbackForm.type || 'other',
      content: feedbackForm.content,
      contact: feedbackForm.contact || ''
    })
    
    if (response.code === 200) {
      ElMessage.success('反馈提交成功，感谢您的建议！')
      handleResetFeedback()
    } else {
      ElMessage.error(response.message || '提交失败')
    }
  } catch (error) {
    console.error('提交反馈失败:', error)
    ElMessage.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const handleResetFeedback = () => {
  feedbackForm.type = ''
  feedbackForm.content = ''
  feedbackForm.contact = ''
}
</script>

<style scoped>
.customer-service-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.faq-card,
.contact-card {
  margin-bottom: 20px;
}

.faq-card h3,
.contact-card h2 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.contact-card h2 {
  font-size: 20px;
}

.faq-answer {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

.contact-methods {
  margin-bottom: 30px;
}

.contact-item {
  text-align: center;
  margin-bottom: 20px;
}

.contact-icon {
  margin-bottom: 16px;
}

.contact-item h3 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.contact-value {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #27ae60;
  font-weight: bold;
}

.contact-time {
  margin: 0;
  font-size: 12px;
  color: #999;
}

.feedback-section {
  margin-top: 30px;
}

.feedback-section h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #333;
}

@media (max-width: 768px) {
  .customer-service-container {
    padding: 10px;
  }
}
</style>
