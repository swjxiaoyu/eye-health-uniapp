<template>
	<view class="container">
		<!-- AI分析结果 -->
		<view class="ai-analysis">
			<view class="analysis-header">
				<text class="analysis-title">AI智能分析</text>
				<text class="analysis-subtitle">基于您的健康档案和症状</text>
			</view>
			
			<view class="analysis-result">
				<view class="result-card">
					<text class="result-title">眼部状况评估</text>
					<view class="score-display">
						<text class="score-number">{{ analysisResult.score }}</text>
						<text class="score-label">分</text>
					</view>
					<text class="result-desc">{{ analysisResult.description }}</text>
				</view>
				
				<view class="symptoms-list">
					<text class="symptoms-title">检测到的症状</text>
					<view class="symptom-tags">
						<text v-for="symptom in analysisResult.symptoms" :key="symptom" class="symptom-tag">
							{{ symptom }}
						</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 个性化推荐 -->
		<view class="recommendations">
			<view class="section-header">
				<text class="section-title">个性化推荐</text>
				<text class="refresh-btn" @click="refreshRecommendations">🔄 刷新</text>
			</view>
			
			<view class="recommendation-list">
				<view v-for="recommendation in recommendations" :key="recommendation.id" class="recommendation-item">
					<image :src="recommendation.image" class="recommendation-image" mode="aspectFill"></image>
					<view class="recommendation-info">
						<text class="recommendation-name">{{ recommendation.name }}</text>
						<text class="recommendation-reason">{{ recommendation.reason }}</text>
						<view class="recommendation-meta">
							<text class="recommendation-price">¥{{ recommendation.price }}</text>
							<text class="recommendation-rating">⭐ {{ recommendation.rating }}</text>
						</view>
					</view>
					<view class="recommendation-actions">
						<button class="action-btn secondary" @click="addToCart(recommendation)">
							<text class="btn-icon">🛒</text>
						</button>
						<button class="action-btn primary" @click="viewDetail(recommendation.id)">
							查看
						</button>
					</view>
				</view>
			</view>
		</view>

		<!-- 症状分析 -->
		<view class="symptom-analysis">
			<text class="section-title">症状分析</text>
			<view class="analysis-form">
				<view class="form-group">
					<text class="form-label">请描述您的症状</text>
					<textarea 
						v-model="symptomInput" 
						placeholder="例如：眼睛干涩、疲劳、视力模糊等..."
						class="symptom-textarea"
						:maxlength="200"
					></textarea>
					<text class="char-count">{{ symptomInput.length }}/200</text>
				</view>
				<button class="analyze-btn" @click="analyzeSymptoms" :disabled="!symptomInput.trim()">
					分析症状
				</button>
			</view>
		</view>

		<!-- 推荐历史 -->
		<view class="recommendation-history">
			<view class="section-header">
				<text class="section-title">推荐历史</text>
				<text class="clear-btn" @click="clearHistory">清空</text>
			</view>
			
			<view v-if="recommendationHistory.length > 0" class="history-list">
				<view v-for="history in recommendationHistory" :key="history.id" class="history-item">
					<text class="history-date">{{ formatDate(history.date) }}</text>
					<text class="history-content">{{ history.content }}</text>
					<view class="history-products">
						<text v-for="product in history.products" :key="product" class="history-product">
							{{ product }}
						</text>
					</view>
				</view>
			</view>
			
			<view v-else class="empty-history">
				<text class="empty-text">暂无推荐历史</text>
			</view>
		</view>

		<!-- 个性化设置 -->
		<view class="personalization-settings">
			<text class="section-title">个性化设置</text>
			<view class="settings-list">
				<view class="setting-item">
					<text class="setting-label">推荐频率</text>
					<picker :value="frequencyIndex" :range="frequencyOptions" @change="onFrequencyChange">
						<view class="picker-display">
							<text class="picker-text">{{ frequencyOptions[frequencyIndex] }}</text>
							<text class="picker-arrow">></text>
						</view>
					</picker>
				</view>
				<view class="setting-item">
					<text class="setting-label">推荐类型</text>
					<view class="type-options">
						<view 
							v-for="type in recommendationTypes" 
							:key="type.id"
							:class="['type-option', { active: selectedTypes.includes(type.id) }]"
							@click="toggleType(type.id)"
						>
							<text class="type-text">{{ type.name }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'

// 响应式数据
const analysisResult = reactive({
	score: 7.5,
	description: '您的眼部状况整体良好，但存在轻微疲劳症状，建议适当休息并使用护眼产品。',
	symptoms: ['眼部疲劳', '轻微干涩', '视力正常']
})

const recommendations = ref([
	{
		id: 1,
		name: '护眼叶黄素软胶囊',
		reason: '根据您的疲劳症状，推荐补充叶黄素',
		price: 89.00,
		rating: 4.8,
		image: '/static/images/product1.jpg'
	},
	{
		id: 2,
		name: '蓝光护目镜',
		reason: '减少蓝光伤害，缓解眼部疲劳',
		price: 199.00,
		rating: 4.6,
		image: '/static/images/product2.jpg'
	},
	{
		id: 3,
		name: '眼部按摩仪',
		reason: '智能按摩，有效缓解眼部疲劳',
		price: 299.00,
		rating: 4.9,
		image: '/static/images/product3.jpg'
	}
])

const symptomInput = ref('')
const frequencyIndex = ref(0)
const frequencyOptions = ref(['每日', '每周', '每月'])
const selectedTypes = ref([1, 2, 3])

const recommendationTypes = ref([
	{ id: 1, name: '保健品' },
	{ id: 2, name: '医疗器械' },
	{ id: 3, name: '护眼用品' },
	{ id: 4, name: '眼镜配件' }
])

const recommendationHistory = ref([
	{
		id: 1,
		date: '2024-01-20',
		content: '基于眼部疲劳症状推荐',
		products: ['护眼叶黄素', '蓝光护目镜']
	},
	{
		id: 2,
		date: '2024-01-18',
		content: '基于视力检查结果推荐',
		products: ['眼部按摩仪', '护眼贴']
	}
])

// 方法
const refreshRecommendations = () => {
	uni.showLoading({
		title: '刷新中...'
	})
	
	setTimeout(() => {
		uni.hideLoading()
		uni.showToast({
			title: '推荐已刷新',
			icon: 'success'
		})
	}, 1500)
}

const addToCart = (recommendation) => {
	uni.showToast({
		title: `已添加${recommendation.name}到购物车`,
		icon: 'success'
	})
}

const viewDetail = (productId) => {
	uni.navigateTo({
		url: `/pages/product-detail/product-detail?id=${productId}`
	})
}

const analyzeSymptoms = () => {
	if (!symptomInput.value.trim()) {
		uni.showToast({
			title: '请输入症状描述',
			icon: 'none'
		})
		return
	}
	
	uni.showLoading({
		title: '分析中...'
	})
	
	setTimeout(() => {
		uni.hideLoading()
		
		// 模拟分析结果
		const newAnalysis = {
			score: Math.random() * 3 + 6, // 6-9分
			description: '基于您的症状描述，AI分析显示存在眼部疲劳和干涩症状，建议使用相应的护眼产品。',
			symptoms: ['眼部疲劳', '干涩', '轻微不适']
		}
		
		Object.assign(analysisResult, newAnalysis)
		
		uni.showToast({
			title: '分析完成',
			icon: 'success'
		})
	}, 2000)
}

const onFrequencyChange = (e) => {
	frequencyIndex.value = e.detail.value
}

const toggleType = (typeId) => {
	const index = selectedTypes.value.indexOf(typeId)
	if (index > -1) {
		selectedTypes.value.splice(index, 1)
	} else {
		selectedTypes.value.push(typeId)
	}
}

const clearHistory = () => {
	uni.showModal({
		title: '确认清空',
		content: '确定要清空推荐历史吗？',
		success: (res) => {
			if (res.confirm) {
				recommendationHistory.value = []
				uni.showToast({
					title: '已清空',
					icon: 'success'
				})
			}
		}
	})
}

const formatDate = (dateString) => {
	const date = new Date(dateString)
	const month = date.getMonth() + 1
	const day = date.getDate()
	return `${month}月${day}日`
}

// 生命周期
onMounted(() => {
	// 加载AI分析结果
	loadAnalysisResult()
	// 加载个性化推荐
	loadRecommendations()
	// 加载推荐历史
	loadRecommendationHistory()
})

const loadAnalysisResult = () => {
	// 模拟加载AI分析结果
	console.log('加载AI分析结果')
}

const loadRecommendations = () => {
	// 模拟加载个性化推荐
	console.log('加载个性化推荐')
}

const loadRecommendationHistory = () => {
	// 模拟加载推荐历史
	console.log('加载推荐历史')
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 40rpx;
}

/* AI分析结果 */
.ai-analysis {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.analysis-header {
	text-align: center;
	margin-bottom: 30rpx;
}

.analysis-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.analysis-subtitle {
	font-size: 24rpx;
	color: #999;
}

.analysis-result {
	margin-top: 30rpx;
}

.result-card {
	background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
	border-radius: 20rpx;
	padding: 40rpx;
	text-align: center;
	color: white;
	margin-bottom: 30rpx;
}

.result-title {
	font-size: 28rpx;
	margin-bottom: 20rpx;
	display: block;
}

.score-display {
	display: flex;
	align-items: baseline;
	justify-content: center;
	margin-bottom: 20rpx;
}

.score-number {
	font-size: 72rpx;
	font-weight: bold;
}

.score-label {
	font-size: 32rpx;
	margin-left: 10rpx;
}

.result-desc {
	font-size: 26rpx;
	line-height: 1.6;
	opacity: 0.9;
}

.symptoms-list {
	margin-top: 30rpx;
}

.symptoms-title {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.symptom-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 15rpx;
}

.symptom-tag {
	background-color: #e8f5e8;
	color: #27ae60;
	padding: 12rpx 24rpx;
	border-radius: 25rpx;
	font-size: 24rpx;
}

/* 个性化推荐 */
.recommendations {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.section-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.refresh-btn {
	font-size: 24rpx;
	color: #27ae60;
	padding: 10rpx 20rpx;
}

.recommendation-list {
	margin-top: 30rpx;
}

.recommendation-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	background-color: #f8f9fa;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
}

.recommendation-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 15rpx;
	background-color: #e9ecef;
	margin-right: 30rpx;
}

.recommendation-info {
	flex: 1;
}

.recommendation-name {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.recommendation-reason {
	font-size: 24rpx;
	color: #666;
	margin-bottom: 15rpx;
	display: block;
}

.recommendation-meta {
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.recommendation-price {
	font-size: 32rpx;
	color: #27ae60;
	font-weight: bold;
}

.recommendation-rating {
	font-size: 22rpx;
	color: #ff9500;
}

.recommendation-actions {
	display: flex;
	flex-direction: column;
	gap: 15rpx;
	margin-left: 20rpx;
}

.action-btn {
	padding: 16rpx 24rpx;
	border-radius: 25rpx;
	font-size: 22rpx;
	border: none;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
}

.action-btn.secondary {
	background-color: #f8f9fa;
	color: #27ae60;
	border: 2rpx solid #27ae60;
}

.action-btn.primary {
	background-color: #27ae60;
	color: white;
}

.btn-icon {
	font-size: 24rpx;
}

/* 症状分析 */
.symptom-analysis {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.analysis-form {
	margin-top: 30rpx;
}

.form-group {
	margin-bottom: 30rpx;
}

.form-label {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.symptom-textarea {
	width: 100%;
	min-height: 200rpx;
	padding: 20rpx;
	border: 2rpx solid #e9ecef;
	border-radius: 15rpx;
	font-size: 26rpx;
	background-color: #f8f9fa;
}

.char-count {
	font-size: 22rpx;
	color: #999;
	margin-top: 10rpx;
	text-align: right;
	display: block;
}

.analyze-btn {
	width: 100%;
	background-color: #27ae60;
	color: white;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
}

.analyze-btn:disabled {
	background-color: #ccc;
	color: #999;
}

/* 推荐历史 */
.recommendation-history {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.clear-btn {
	font-size: 24rpx;
	color: #e74c3c;
	padding: 10rpx 20rpx;
}

.history-list {
	margin-top: 30rpx;
}

.history-item {
	padding: 30rpx;
	background-color: #f8f9fa;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
}

.history-date {
	font-size: 24rpx;
	color: #999;
	margin-bottom: 15rpx;
	display: block;
}

.history-content {
	font-size: 26rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.history-products {
	display: flex;
	flex-wrap: wrap;
	gap: 15rpx;
}

.history-product {
	background-color: #e8f5e8;
	color: #27ae60;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
}

.empty-history {
	text-align: center;
	padding: 80rpx 40rpx;
}

.empty-text {
	font-size: 26rpx;
	color: #999;
}

/* 个性化设置 */
.personalization-settings {
	padding: 30rpx;
	background-color: white;
}

.settings-list {
	margin-top: 30rpx;
}

.setting-item {
	margin-bottom: 40rpx;
}

.setting-label {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.picker-display {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx;
	background-color: #f8f9fa;
	border-radius: 15rpx;
	border: 2rpx solid #e9ecef;
}

.picker-text {
	font-size: 26rpx;
	color: #333;
}

.picker-arrow {
	font-size: 24rpx;
	color: #999;
}

.type-options {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.type-option {
	padding: 16rpx 24rpx;
	border: 2rpx solid #e9ecef;
	border-radius: 25rpx;
	background-color: #f8f9fa;
}

.type-option.active {
	border-color: #27ae60;
	background-color: #e8f5e8;
}

.type-text {
	font-size: 24rpx;
	color: #666;
}

.type-option.active .type-text {
	color: #27ae60;
}
</style>
