<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">AI智能推荐</text>
			<view class="header-right"></view>
		</view>
		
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
				<view class="refresh-btn" @click="refreshRecommendations">
					<component :is="renderIcon(Refresh, 24, '#3498db')" />
					<text class="refresh-text">刷新</text>
				</view>
			</view>
			
			<view class="recommendation-list">
				<view v-for="recommendation in recommendations" :key="recommendation.id" class="recommendation-item">
					<image :src="recommendation.goodsImage || recommendation.image" class="recommendation-image" mode="aspectFill"></image>
					<view class="recommendation-info">
						<text class="recommendation-name">{{ recommendation.goodsName || recommendation.name }}</text>
						<text class="recommendation-reason">{{ recommendation.reason }}</text>
					<view class="recommendation-meta">
						<text class="recommendation-price">¥{{ recommendation.goodsPrice || recommendation.price }}</text>
						<view class="recommendation-rating-wrapper">
							<component :is="renderIcon(StarFilled, 20, '#ff9500')" />
							<text class="recommendation-rating">{{ recommendation.score || recommendation.rating }}</text>
						</view>
					</view>
				</view>
				<view class="recommendation-actions">
					<button class="action-btn secondary" @click="addToCart(recommendation)">
						<component :is="renderIcon(ShoppingCart, 24, '#3498db')" />
					</button>
					<button class="action-btn primary" @click="viewDetail(recommendation)">
						查看
					</button>
				</view>
				</view>
				
				<!-- 空状态 -->
				<view v-if="recommendations.length === 0 && !isLoading" class="empty-recommendations">
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Box, 120, '#ccc')" />
					</view>
					<text class="empty-text">暂无推荐商品</text>
				</view>
				
				<!-- 加载状态 -->
				<view v-if="isLoading" class="loading-recommendations">
					<text class="loading-text">正在加载推荐...</text>
				</view>
			</view>
		</view>

		<!-- 症状分析 -->
		<view class="symptom-analysis">
			<view class="section-header">
				<component :is="renderIcon(Document, 28, '#3498db')" class="section-icon" />
				<text class="section-title">症状分析</text>
			</view>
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
				<component :is="renderIcon(Clock, 28, '#3498db')" class="section-icon" />
				<text class="section-title">推荐历史</text>
				<view class="clear-btn" @click="clearHistory">
					<component :is="renderIcon(Delete, 24, '#e74c3c')" />
					<text class="clear-text">清空</text>
				</view>
			</view>
			
			<view v-if="recommendationHistory.length > 0" class="history-list">
				<view v-for="history in recommendationHistory" :key="history.id" class="history-item">
					<text class="history-date">{{ formatDate(history.createdTime) }}</text>
					<text class="history-content">{{ history.content }}</text>
					<view class="history-products">
						<text v-if="history.goodsName" class="history-product">
							{{ history.goodsName }}
						</text>
						<text v-if="history.reason" class="history-reason">
							推荐理由：{{ history.reason }}
						</text>
					</view>
				</view>
			</view>
			
			<view v-else class="empty-history">
				<view class="empty-icon-wrapper">
					<component :is="renderIcon(Clock, 120, '#ccc')" />
				</view>
				<text class="empty-text">暂无推荐历史</text>
			</view>
		</view>

		<!-- 个性化设置 -->
		<view class="personalization-settings">
			<view class="section-header">
				<component :is="renderIcon(Setting, 28, '#3498db')" class="section-icon" />
				<text class="section-title">个性化设置</text>
			</view>
			<view class="settings-list">
				<view class="setting-item">
					<text class="setting-label">推荐频率</text>
					<picker :value="frequencyIndex" :range="frequencyOptions" @change="onFrequencyChange">
						<view class="picker-display">
							<text class="picker-text">{{ frequencyOptions[frequencyIndex] }}</text>
							<component :is="renderIcon(ArrowLeft, 20, '#999')" class="picker-arrow" style="transform: rotate(180deg);" />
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
import { ref, reactive, onMounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
// ElementPlus 图标
import { ArrowLeft, Refresh, ShoppingCart, StarFilled, Box, Document, Clock, Delete, Setting } from '@element-plus/icons-vue'

// 图标渲染函数
const renderIcon = (IconComponent, size = 28, color = '#333') => {
	return h(IconComponent, { 
		class: 'icon-svg', 
		style: { 
			width: size + 'rpx', 
			height: size + 'rpx',
			color: color
		} 
	})
}

// 返回上一页
const goBack = () => {
	navigation.goBack()
}

// 响应式数据
const analysisResult = reactive({
	score: 7.5,
	description: '您的眼部状况整体良好，但存在轻微疲劳症状，建议适当休息并使用护眼产品。',
	symptoms: ['眼部疲劳', '轻微干涩', '视力正常']
})

const recommendations = ref([])
const isLoading = ref(false)
const userId = ref(1) // 从用户登录状态获取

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

const recommendationHistory = ref([])

// 方法
const refreshRecommendations = async () => {
	isLoading.value = true
	uni.showLoading({
		title: '刷新中...'
	})
	
	try {
		// 调用后端API获取推荐
		const response = await uni.request({
			url: `http://localhost:8080/api/ai/recommend-products?userId=${userId.value}`,
			method: 'GET'
		})
		
		if (response.data.success) {
			recommendations.value = response.data.recommendations || []
			uni.showToast({
				title: '推荐已刷新',
				icon: 'success'
			})
		} else {
			uni.showToast({
				title: response.data.message || '刷新失败',
				icon: 'none'
			})
		}
	} catch (error) {
		console.error('刷新推荐失败:', error)
		uni.showToast({
			title: '网络错误',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
		uni.hideLoading()
	}
}

const addToCart = (recommendation) => {
	// 如果有商品ID，跳转到商品详情页
	if (recommendation.goodsId) {
		uni.navigateTo({
			url: `/pages/product-detail/product-detail?id=${recommendation.goodsId}`
		})
	} else {
		uni.showToast({
			title: `已添加${recommendation.goodsName || recommendation.name}到购物车`,
			icon: 'success'
		})
	}
}

const viewDetail = (recommendation) => {
	// 如果有商品ID，跳转到商品详情页
	if (recommendation.goodsId) {
		uni.navigateTo({
			url: `/pages/product-detail/product-detail?id=${recommendation.goodsId}`
		})
	} else {
		uni.showToast({
			title: '暂无商品详情',
			icon: 'none'
		})
	}
}

const analyzeSymptoms = async () => {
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
	
	try {
		// 调用智能推荐API
		const response = await uni.request({
			url: 'http://localhost:8080/api/ai/smart-recommend',
			method: 'POST',
			data: {
				userId: userId.value,
				symptoms: symptomInput.value.trim(),
				fatigueLevel: 6 // 可以根据症状自动评估
			}
		})
		
		if (response.data.success) {
			// 更新推荐列表
			recommendations.value = response.data.recommendations || []
			
			// 更新分析结果
			analysisResult.score = 7.2
			analysisResult.description = '基于您的症状描述，AI分析显示存在眼部疲劳和干涩症状，建议使用相应的护眼产品。'
			analysisResult.symptoms = ['眼部疲劳', '干涩', '轻微不适']
			
			uni.showToast({
				title: '分析完成',
				icon: 'success'
			})
		} else {
			uni.showToast({
				title: response.data.message || '分析失败',
				icon: 'none'
			})
		}
	} catch (error) {
		console.error('症状分析失败:', error)
		uni.showToast({
			title: '网络错误',
			icon: 'none'
		})
	} finally {
		uni.hideLoading()
	}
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
onMounted(async () => {
	// 加载AI分析结果
	await loadAnalysisResult()
	// 加载个性化推荐
	await loadRecommendations()
	// 加载推荐历史
	await loadRecommendationHistory()
})

const loadAnalysisResult = async () => {
	try {
		// 调用后端API获取眼健康分析结果
		const response = await uni.request({
			url: `http://localhost:8080/api/ai/eye-health-analysis?userId=${userId.value}&analysisType=daily`,
			method: 'POST',
			header: {
				'Content-Type': 'application/json'
			}
		})
		
		if (response.data.success) {
			const analysisData = response.data.data
			// 更新分析结果
			analysisResult.score = analysisData.healthScore / 10 // 转换为10分制
			analysisResult.description = analysisData.improvementSuggestions || '您的眼部状况整体良好，建议继续保持良好的用眼习惯。'
			
			// 根据分析结果生成症状标签
			analysisResult.symptoms = generateSymptomsFromAnalysis(analysisData)
		} else {
			console.warn('获取分析结果失败，使用默认数据')
		}
	} catch (error) {
		console.error('加载分析结果失败:', error)
		// 使用默认数据
	}
}

// 根据分析结果生成症状标签
const generateSymptomsFromAnalysis = (analysisData) => {
	const symptoms = []
	
	// 根据健康评分生成症状
	if (analysisData.healthScore < 60) {
		symptoms.push('眼部疲劳', '视力下降')
	} else if (analysisData.healthScore < 80) {
		symptoms.push('轻微疲劳', '干涩')
	} else {
		symptoms.push('视力正常', '状态良好')
	}
	
	// 根据疲劳指数生成症状
	if (analysisData.fatigueIndex > 7) {
		symptoms.push('高度疲劳')
	} else if (analysisData.fatigueIndex > 4) {
		symptoms.push('中度疲劳')
	}
	
	// 根据风险等级生成症状
	if (analysisData.riskLevel === 'high') {
		symptoms.push('需要关注')
	} else if (analysisData.riskLevel === 'medium') {
		symptoms.push('注意休息')
	}
	
	return [...new Set(symptoms)] // 去重
}

const loadRecommendations = async () => {
	try {
		// 调用后端API获取推荐
		const response = await uni.request({
			url: `http://localhost:8080/api/ai/recommend-products?userId=${userId.value}`,
			method: 'GET'
		})
		
		if (response.data.success) {
			recommendations.value = response.data.recommendations || []
		}
	} catch (error) {
		console.error('加载推荐失败:', error)
	}
}

const loadRecommendationHistory = async () => {
	try {
		// 调用后端API获取推荐历史
		const response = await uni.request({
			url: 'http://localhost:8080/api/ai/recommendation-history',
			method: 'GET',
			data: {
				userId: userId.value
			}
		})
		
		if (response.data.success) {
			recommendationHistory.value = response.data.recommendations || []
		}
	} catch (error) {
		console.error('加载推荐历史失败:', error)
	}
}
</script>

<style scoped>
/* 头部样式 */
.header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 50rpx 30rpx 30rpx;
	background-color: white;
	color: #333;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	position: relative;
}

.header-left {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.05);
	transition: all 0.3s ease;
}

.header-left:active {
	background: rgba(0, 0, 0, 0.1);
	transform: scale(0.95);
}

.title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
	flex: 1;
	text-align: center;
	letter-spacing: 2rpx;
}

.header-right {
	width: 60rpx;
}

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
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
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
	background-color: #EBF5FB;
	color: #3498db;
	padding: 12rpx 24rpx;
	border-radius: 25rpx;
	font-size: 24rpx;
	font-weight: 500;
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
	gap: 16rpx;
}

.section-icon {
	flex-shrink: 0;
}

.section-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
	flex: 1;
}

.refresh-btn {
	display: flex;
	align-items: center;
	gap: 8rpx;
	font-size: 24rpx;
	color: #3498db;
	padding: 10rpx 20rpx;
	border-radius: 20rpx;
	background: rgba(52, 152, 219, 0.1);
	transition: all 0.3s ease;
}

.refresh-btn:active {
	background: rgba(52, 152, 219, 0.2);
	transform: scale(0.95);
}

.refresh-text {
	font-weight: 500;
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
	color: #3498db;
	font-weight: 600;
}

.recommendation-rating-wrapper {
	display: flex;
	align-items: center;
	gap: 4rpx;
}

.recommendation-rating {
	font-size: 22rpx;
	color: #ff9500;
	font-weight: 500;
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
	color: #3498db;
	border: 2rpx solid #3498db;
}

.action-btn.primary {
	background-color: #3498db;
	color: white;
}

.btn-icon {
	flex-shrink: 0;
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
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	font-weight: 600;
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s ease;
}

.analyze-btn:active {
	transform: translateY(1rpx);
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.2);
}

.analyze-btn:disabled {
	background: #ccc;
	color: #999;
	box-shadow: none;
}

/* 推荐历史 */
.recommendation-history {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.clear-btn {
	display: flex;
	align-items: center;
	gap: 8rpx;
	font-size: 24rpx;
	color: #e74c3c;
	padding: 10rpx 20rpx;
	border-radius: 20rpx;
	background: rgba(231, 76, 60, 0.1);
	transition: all 0.3s ease;
}

.clear-btn:active {
	background: rgba(231, 76, 60, 0.2);
	transform: scale(0.95);
}

.clear-text {
	font-weight: 500;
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
	background-color: #EBF5FB;
	color: #3498db;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
	font-weight: 500;
}

.empty-icon-wrapper {
	width: 200rpx;
	height: 200rpx;
	margin-bottom: 30rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	opacity: 0.4;
}

.empty-text {
	font-size: 26rpx;
	color: #999;
	font-weight: 500;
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
	flex-shrink: 0;
}

.type-option.active {
	border-color: #3498db;
	background-color: #EBF5FB;
}

.type-text {
	font-size: 24rpx;
	color: #666;
}

.type-option.active .type-text {
	color: #3498db;
	font-weight: 600;
}

/* 空状态和加载状态 */
.empty-recommendations,
.loading-recommendations {
	text-align: center;
	padding: 80rpx 40rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}

.history-reason {
	background-color: #f0f8ff;
	color: #0066cc;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
	margin-top: 10rpx;
	display: block;
}
</style>
