<template>
  <div class="eye-analyzer">
    <div class="upload-section">
      <h2>上传或拍摄眼睛图片</h2>
      <div class="upload-options">
        <input
          ref="fileInput"
          type="file"
          accept="image/*"
          @change="handleFileSelect"
          style="display: none"
        />
        <button @click="triggerFileSelect" class="btn btn-primary">
          📁 选择图片
        </button>
        <button @click="triggerCamera" class="btn btn-secondary">
          📷 拍照
        </button>
      </div>
      <input
        ref="cameraInput"
        type="file"
        accept="image/*"
        capture="environment"
        @change="handleCameraCapture"
        style="display: none"
      />
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>AI 正在分析中...</p>
    </div>

    <div v-if="error" class="error">
      <p>❌ {{ error }}</p>
    </div>

    <div v-if="result" class="result-section">
      <div class="result-header">
        <h3>分析结果</h3>
        <button @click="downloadReport" class="btn btn-download">
          📥 下载报告
        </button>
      </div>

      <div class="result-content">
        <div class="image-comparison">
          <div class="image-wrapper">
            <img :src="originalImage" alt="原图" class="comparison-image" />
            <p>原图</p>
          </div>
          <div class="slider-container">
            <input
              type="range"
              min="0"
              max="100"
              v-model="sliderValue"
              class="slider"
            />
          </div>
          <div class="image-wrapper">
            <div class="result-image-wrapper">
              <img :src="originalImage" alt="分析结果" class="comparison-image" />
              <svg
                class="overlay-svg"
                :viewBox="`0 0 ${imageWidth} ${imageHeight}`"
                xmlns="http://www.w3.org/2000/svg"
              >
                <!-- 关键点连线 -->
                <g v-if="result.keypoints">
                  <path
                    v-for="(points, eye) in result.keypoints"
                    :key="eye"
                    :d="drawEyeContour(points)"
                    stroke="#00ff00"
                    stroke-width="2"
                    fill="none"
                  />
                  <circle
                    v-for="(point, idx) in flattenPoints(result.keypoints)"
                    :key="`${eye}-${idx}`"
                    :cx="point[0]"
                    :cy="point[1]"
                    r="3"
                    fill="#00ff00"
                  />
                </g>

                <!-- 掩膜轮廓 -->
                <g v-if="result.masks">
                  <path
                    v-if="result.masks.dark_circle"
                    :d="maskPath"
                    fill="rgba(139, 69, 19, 0.3)"
                    stroke="#8b4513"
                    stroke-width="2"
                  />
                </g>
              </svg>
            </div>
            <p>分析结果</p>
          </div>
        </div>

        <div class="metrics-section">
          <h4>评估指标</h4>
          <div class="metrics-grid">
            <div class="metric-card" v-for="(value, key) in result.metrics" :key="key">
              <div class="metric-label">{{ formatMetricKey(key) }}</div>
              <div class="metric-value">
                {{ (value * 100).toFixed(1) }}%
              </div>
              <div class="metric-bar">
                <div
                  class="metric-fill"
                  :style="{ width: `${value * 100}%` }"
                ></div>
              </div>
            </div>
          </div>
        </div>

        <div class="recommendations-section">
          <h4>建议</h4>
          <div
            v-for="(rec, idx) in result.recommendations"
            :key="idx"
            class="recommendation-card"
          >
            <div class="recommendation-score">
              置信度: {{ (rec.score * 100).toFixed(0) }}%
            </div>
            <div class="recommendation-text">{{ rec.text }}</div>
          </div>
        </div>

        <div class="warnings-section">
          <p class="warning">⚠️ {{ result.warnings?.[0] || 'This is NOT a medical diagnosis.' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { analyzeImage } from '@/services/api'

interface KeyPoints {
  left_eye: number[][]
  right_eye: number[][]
}

interface AnalysisResult {
  image_id: string
  keypoints: KeyPoints
  masks: {
    dark_circle: string
    eye_bag: string
    conjunctiva: string
  }
  metrics: {
    dark_circle_score: number
    eye_bag_score?: number
    conjunctiva_red_ratio: number
  }
  recommendations: Array<{
    code: string
    score: number
    text: string
  }>
  warnings: string[]
}

const fileInput = ref<HTMLInputElement | null>(null)
const cameraInput = ref<HTMLInputElement | null>(null)
const originalImage = ref<string>('')
const result = ref<AnalysisResult | null>(null)
const loading = ref(false)
const error = ref<string>('')
const sliderValue = ref(50)
const imageWidth = ref(800)
const imageHeight = ref(600)

const maskPath = computed(() => {
  // 简化：这里从 base64 掩膜生成 SVG path
  // 实际应该解析掩膜图像并提取轮廓
  if (!result.value?.masks?.dark_circle) return ''
  return 'M 100 200 L 150 200 L 180 220 L 150 240 L 100 240 Z'
})

const triggerFileSelect = () => {
  fileInput.value?.click()
}

const triggerCamera = () => {
  cameraInput.value?.click()
}

const handleFileSelect = (e: Event) => {
  const target = e.target as HTMLInputElement
  if (target.files && target.files[0]) {
    handleImageFile(target.files[0])
  }
}

const handleCameraCapture = (e: Event) => {
  const target = e.target as HTMLInputElement
  if (target.files && target.files[0]) {
    handleImageFile(target.files[0])
  }
}

const handleImageFile = (file: File) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    const imageUrl = e.target?.result as string
    originalImage.value = imageUrl
    analyzeImageFile(file)
  }
  reader.readAsDataURL(file)
}

const analyzeImageFile = async (file: File) => {
  loading.value = true
  error.value = ''
  result.value = null

  try {
    const response = await analyzeImage(file)
    result.value = response.data

    // 获取图片尺寸
    const img = new Image()
    img.onload = () => {
      imageWidth.value = img.width
      imageHeight.value = img.height
    }
    img.src = originalImage.value
  } catch (err: any) {
    error.value = err.response?.data?.message || err.message || '分析失败'
    console.error('分析错误:', err)
  } finally {
    loading.value = false
  }
}

const drawEyeContour = (points: number[][]): string => {
  if (!points || points.length === 0) return ''
  return `M ${points[0][0]} ${points[0][1]} ${points
    .slice(1)
    .map((p) => `L ${p[0]} ${p[1]}`)
    .join(' ')} Z`
}

const flattenPoints = (keypoints: KeyPoints): number[][] => {
  return [
    ...(keypoints.left_eye || []),
    ...(keypoints.right_eye || []),
  ]
}

const formatMetricKey = (key: string): string => {
  const map: Record<string, string> = {
    dark_circle_score: '黑眼圈评分',
    eye_bag_score: '眼袋评分',
    conjunctiva_red_ratio: '红血丝比例',
  }
  return map[key] || key
}

const downloadReport = () => {
  if (!result.value) return
  
  const report = {
    image_id: result.value.image_id,
    metrics: result.value.metrics,
    recommendations: result.value.recommendations,
    timestamp: new Date().toISOString(),
  }
  
  const blob = new Blob([JSON.stringify(report, null, 2)], {
    type: 'application/json',
  })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `eye-analysis-${result.value.image_id}.json`
  a.click()
  URL.revokeObjectURL(url)
}
</script>

<style scoped>
.eye-analyzer {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.upload-section {
  text-align: center;
  padding: 30px;
  border: 2px dashed #ddd;
  border-radius: 10px;
  margin-bottom: 30px;
}

.upload-options {
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 20px;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary {
  background: #667eea;
  color: white;
}

.btn-primary:hover {
  background: #5568d3;
}

.btn-secondary {
  background: #764ba2;
  color: white;
}

.btn-secondary:hover {
  background: #5a3a7a;
}

.btn-download {
  background: #10b981;
  color: white;
}

.loading,
.error {
  text-align: center;
  padding: 40px;
}

.spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  width: 50px;
  height: 50px;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error {
  color: #ef4444;
  background: #fee2e2;
  border-radius: 8px;
}

.result-section {
  margin-top: 30px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.image-comparison {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 30px;
}

.image-wrapper {
  flex: 1;
  text-align: center;
}

.comparison-image {
  width: 100%;
  max-width: 400px;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.result-image-wrapper {
  position: relative;
  display: inline-block;
}

.overlay-svg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.slider-container {
  width: 50px;
  writing-mode: vertical-lr;
}

.slider {
  writing-mode: vertical-lr;
  width: 100%;
  height: 400px;
}

.metrics-section,
.recommendations-section {
  margin-top: 30px;
  padding: 20px;
  background: #f9fafb;
  border-radius: 10px;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  margin-top: 20px;
}

.metric-card {
  background: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.metric-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.metric-value {
  font-size: 24px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 10px;
}

.metric-bar {
  width: 100%;
  height: 8px;
  background: #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
}

.metric-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  transition: width 0.3s;
}

.recommendation-card {
  background: white;
  padding: 15px;
  border-radius: 8px;
  margin-top: 10px;
  border-left: 4px solid #10b981;
}

.recommendation-score {
  font-size: 12px;
  color: #10b981;
  margin-bottom: 5px;
}

.warnings-section {
  margin-top: 20px;
  padding: 15px;
  background: #fef3c7;
  border-radius: 8px;
  border-left: 4px solid #f59e0b;
}

.warning {
  color: #92400e;
  font-weight: 500;
}
</style>


