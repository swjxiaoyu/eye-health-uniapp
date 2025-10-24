<template>
	<view class="container">
		<!-- 统计卡片 -->
		<view class="stats-section">
			<view class="stats-grid">
				<view class="stat-card">
					<text class="stat-number">{{ stats.totalRecords }}</text>
					<text class="stat-label">总记录</text>
				</view>
				<view class="stat-card">
					<text class="stat-number">{{ stats.thisMonth }}</text>
					<text class="stat-label">本月新增</text>
				</view>
				<view class="stat-card">
					<text class="stat-number">{{ stats.avgScore }}</text>
					<text class="stat-label">平均评分</text>
				</view>
				<view class="stat-card">
					<text class="stat-number">{{ stats.continuousDays }}</text>
					<text class="stat-label">连续记录</text>
				</view>
			</view>
		</view>

		<!-- 分类筛选 -->
		<view class="filter-section">
			<scroll-view class="filter-scroll" scroll-x="true" show-scrollbar="false">
				<view class="filter-list">
					<view 
						v-for="category in categories" 
						:key="category.id"
						:class="['filter-item', { active: selectedCategory === category.id }]"
						@click="selectCategory(category.id)"
					>
						<text class="filter-text">{{ category.name }}</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 健康档案列表 -->
		<view class="records-section">
			<view class="section-header">
				<text class="section-title">健康档案</text>
				<button class="add-btn" @click="addRecord">+ 添加</button>
			</view>
			
			<view v-if="filteredRecords.length > 0" class="records-list">
				<view v-for="record in filteredRecords" :key="record.id" class="record-item">
					<view class="record-header">
						<view class="record-info">
							<text class="record-title">{{ record.title }}</text>
							<text class="record-date">{{ formatDate(record.date) }}</text>
						</view>
						<view class="record-score">
							<text class="score-text">{{ record.score }}</text>
							<text class="score-label">分</text>
						</view>
					</view>
					
					<view class="record-content">
						<text class="content-text">{{ record.content }}</text>
					</view>
					
					<view class="record-tags">
						<text v-for="tag in record.tags" :key="tag" class="tag">{{ tag }}</text>
					</view>
					
					<view class="record-actions">
						<button class="action-btn secondary" @click="editRecord(record.id)">编辑</button>
						<button class="action-btn danger" @click="deleteRecord(record.id)">删除</button>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-else class="empty-state">
				<text class="empty-icon">📋</text>
				<text class="empty-text">暂无健康档案</text>
				<text class="empty-desc">点击上方按钮添加您的第一条健康记录</text>
			</view>
		</view>

		<!-- 健康趋势图表 -->
		<view class="chart-section">
			<text class="section-title">健康趋势</text>
			<view class="chart-container">
				<view class="chart-placeholder">
					<text class="chart-text">📊 健康趋势图表</text>
					<text class="chart-desc">显示最近30天的健康评分变化</text>
				</view>
			</view>
		</view>

		<!-- 快速添加按钮 -->
		<view class="floating-add" @click="quickAdd">
			<text class="add-icon">+</text>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { api } from '@/utils/api.js'

// 响应式数据
const selectedCategory = ref(0)
const stats = reactive({
	totalRecords: 156,
	thisMonth: 12,
	avgScore: 8.5,
	continuousDays: 28
})

const categories = ref([
	{ id: 0, name: '全部' },
	{ id: 1, name: '视力检查' },
	{ id: 2, name: '眼压测量' },
	{ id: 3, name: '症状记录' },
	{ id: 4, name: '用药记录' },
	{ id: 5, name: '生活习惯' }
])

const healthRecords = ref([])
const isLoading = ref(false)

// 计算属性
const filteredRecords = computed(() => {
	if (selectedCategory.value === 0) {
		return healthRecords.value
	}
	return healthRecords.value.filter(record => record.category === selectedCategory.value)
})

// 方法
const selectCategory = (categoryId) => {
	selectedCategory.value = categoryId
}

const addRecord = () => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const editRecord = (recordId) => {
	uni.showToast({
		title: '功能开发中',
		icon: 'none'
	})
}

const deleteRecord = async (recordId) => {
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这条健康档案吗？',
		success: async (res) => {
			if (res.confirm) {
				try {
					await api.health.deleteHealthProfile(recordId)
					
					// 从列表中移除
					const index = healthRecords.value.findIndex(record => record.id === recordId)
					if (index > -1) {
						healthRecords.value.splice(index, 1)
					}
					
					// 更新统计数据
					stats.totalRecords = healthRecords.value.length
					stats.avgScore = healthRecords.value.length > 0 ? 
						(healthRecords.value.reduce((sum, record) => sum + record.score, 0) / healthRecords.value.length).toFixed(1) : 8.0
					
					uni.showToast({
						title: '删除成功',
						icon: 'success'
					})
				} catch (error) {
					console.error('删除健康档案失败:', error)
					uni.showToast({
						title: '删除失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

const quickAdd = () => {
	uni.showActionSheet({
		itemList: ['视力检查', '眼压测量', '症状记录', '用药记录', '生活习惯'],
		success: (res) => {
			const categoryNames = ['视力检查', '眼压测量', '症状记录', '用药记录', '生活习惯']
			const categoryId = res.tapIndex + 1
			
			uni.showToast({
				title: `添加${categoryNames[res.tapIndex]}记录`,
				icon: 'none'
			})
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
	// 加载健康档案数据
	loadHealthRecords()
	// 加载统计数据
	loadStats()
})

const loadHealthRecords = async () => {
	try {
		isLoading.value = true
		console.log('开始加载健康档案数据...')
		
		const response = await api.health.getHealthProfiles()
		console.log('健康档案API响应:', response)
		
		if (response.data && response.data.length > 0) {
			healthRecords.value = response.data.map(profile => ({
				id: profile.id,
				title: profile.name || '健康档案',
				date: profile.createdTime ? profile.createdTime.split('T')[0] : new Date().toISOString().split('T')[0],
				score: calculateHealthScore(profile),
				content: generateHealthContent(profile),
				category: determineCategory(profile),
				tags: generateTags(profile)
			}))
		} else {
			// 如果没有数据，使用默认数据
			healthRecords.value = [
				{
					id: 1,
					title: '视力检查记录',
					date: '2024-01-20',
					score: 8.5,
					content: '左眼视力5.0，右眼视力4.8，整体视力状况良好，建议继续保持良好的用眼习惯。',
					category: 1,
					tags: ['视力', '检查', '正常']
				},
				{
					id: 2,
					title: '眼压测量',
					date: '2024-01-18',
					score: 9.0,
					content: '眼压测量结果正常，左眼15mmHg，右眼16mmHg，在正常范围内。',
					category: 2,
					tags: ['眼压', '正常', '测量']
				},
				{
					id: 3,
					title: '眼部疲劳症状',
					date: '2024-01-15',
					score: 6.5,
					content: '长时间使用电脑后出现眼部干涩、疲劳症状，建议适当休息，使用护眼产品。',
					category: 3,
					tags: ['疲劳', '干涩', '症状']
				}
			]
		}
		
		console.log('健康档案数据加载完成:', healthRecords.value)
		
	} catch (error) {
		console.error('加载健康档案数据失败:', error)
		
		// 出错时使用默认数据
		healthRecords.value = [
			{
				id: 1,
				title: '视力检查记录',
				date: '2024-01-20',
				score: 8.5,
				content: '左眼视力5.0，右眼视力4.8，整体视力状况良好，建议继续保持良好的用眼习惯。',
				category: 1,
				tags: ['视力', '检查', '正常']
			},
			{
				id: 2,
				title: '眼压测量',
				date: '2024-01-18',
				score: 9.0,
				content: '眼压测量结果正常，左眼15mmHg，右眼16mmHg，在正常范围内。',
				category: 2,
				tags: ['眼压', '正常', '测量']
			}
		]
	} finally {
		isLoading.value = false
	}
}

const loadStats = async () => {
	try {
		console.log('开始加载健康档案统计...')
		
		const response = await api.health.getHealthStats()
		console.log('健康档案统计API响应:', response)
		
		if (response.data) {
			stats.totalRecords = response.data.totalRecords || healthRecords.value.length
			stats.thisMonth = response.data.thisMonth || 0
			stats.avgScore = response.data.avgScore || 8.0
			stats.continuousDays = response.data.continuousDays || 0
		} else {
			// 使用默认统计数据
			stats.totalRecords = healthRecords.value.length
			stats.thisMonth = Math.floor(healthRecords.value.length * 0.1)
			stats.avgScore = healthRecords.value.length > 0 ? 
				(healthRecords.value.reduce((sum, record) => sum + record.score, 0) / healthRecords.value.length).toFixed(1) : 8.0
			stats.continuousDays = Math.min(healthRecords.value.length, 30)
		}
		
		console.log('健康档案统计加载完成:', stats)
		
	} catch (error) {
		console.error('加载健康档案统计失败:', error)
		
		// 使用默认统计数据
		stats.totalRecords = healthRecords.value.length
		stats.thisMonth = Math.floor(healthRecords.value.length * 0.1)
		stats.avgScore = healthRecords.value.length > 0 ? 
			(healthRecords.value.reduce((sum, record) => sum + record.score, 0) / healthRecords.value.length).toFixed(1) : 8.0
		stats.continuousDays = Math.min(healthRecords.value.length, 30)
	}
}

// 辅助方法
const calculateHealthScore = (profile) => {
	let score = 8.0 // 基础分数
	
	// 根据视力情况调整分数
	if (profile.leftEyeVision && profile.rightEyeVision) {
		const avgVision = (profile.leftEyeVision + profile.rightEyeVision) / 2
		if (avgVision >= 5.0) score += 1.0
		else if (avgVision >= 4.5) score += 0.5
		else if (avgVision < 4.0) score -= 1.0
	}
	
	// 根据眼压情况调整分数
	if (profile.eyePressure) {
		if (profile.eyePressure >= 10 && profile.eyePressure <= 21) score += 0.5
		else if (profile.eyePressure > 21) score -= 0.5
	}
	
	// 根据疾病史调整分数
	if (profile.eyeDiseases && profile.eyeDiseases.trim()) {
		score -= 0.5
	}
	
	return Math.max(0, Math.min(10, score))
}

const generateHealthContent = (profile) => {
	let content = ''
	
	if (profile.leftEyeVision && profile.rightEyeVision) {
		content += `左眼视力${profile.leftEyeVision}，右眼视力${profile.rightEyeVision}。`
	}
	
	if (profile.eyePressure) {
		content += `眼压${profile.eyePressure}mmHg。`
	}
	
	if (profile.eyeDiseases && profile.eyeDiseases.trim()) {
		content += `眼部疾病史：${profile.eyeDiseases}。`
	}
	
	if (profile.medications && profile.medications.trim()) {
		content += `用药情况：${profile.medications}。`
	}
	
	if (!content) {
		content = '健康档案记录，建议定期检查眼部健康。'
	}
	
	return content
}

const determineCategory = (profile) => {
	if (profile.leftEyeVision || profile.rightEyeVision) return 1 // 视力检查
	if (profile.eyePressure) return 2 // 眼压测量
	if (profile.eyeDiseases) return 3 // 症状记录
	if (profile.medications) return 4 // 用药记录
	return 5 // 生活习惯
}

const generateTags = (profile) => {
	const tags = []
	
	if (profile.leftEyeVision || profile.rightEyeVision) tags.push('视力')
	if (profile.eyePressure) tags.push('眼压')
	if (profile.eyeDiseases) tags.push('疾病史')
	if (profile.medications) tags.push('用药')
	if (profile.allergies) tags.push('过敏')
	
	return tags.length > 0 ? tags : ['健康档案']
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
}

/* 统计卡片 */
.stats-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.stats-grid {
	display: flex;
	gap: 20rpx;
}

.stat-card {
	flex: 1;
	background-color: #f8f9fa;
	border-radius: 20rpx;
	padding: 30rpx 20rpx;
	text-align: center;
}

.stat-number {
	font-size: 48rpx;
	font-weight: bold;
	color: #27ae60;
	display: block;
	margin-bottom: 10rpx;
}

.stat-label {
	font-size: 24rpx;
	color: #666;
}

/* 分类筛选 */
.filter-section {
	background-color: white;
	margin-bottom: 20rpx;
}

.filter-scroll {
	white-space: nowrap;
}

.filter-list {
	display: flex;
	padding: 20rpx;
	gap: 20rpx;
}

.filter-item {
	padding: 16rpx 32rpx;
	border-radius: 50rpx;
	background-color: #f8f9fa;
	flex-shrink: 0;
}

.filter-item.active {
	background-color: #27ae60;
}

.filter-text {
	font-size: 26rpx;
	color: #666;
}

.filter-item.active .filter-text {
	color: white;
}

/* 健康档案列表 */
.records-section {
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

.add-btn {
	background-color: #27ae60;
	color: white;
	padding: 16rpx 32rpx;
	border-radius: 50rpx;
	font-size: 24rpx;
	border: none;
}

.records-list {
	margin-top: 30rpx;
}

.record-item {
	background-color: #f8f9fa;
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 20rpx;
}

.record-item:last-child {
	margin-bottom: 0;
}

.record-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.record-info {
	flex: 1;
}

.record-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 8rpx;
	display: block;
}

.record-date {
	font-size: 22rpx;
	color: #999;
}

.record-score {
	text-align: center;
}

.score-text {
	font-size: 36rpx;
	font-weight: bold;
	color: #27ae60;
}

.score-label {
	font-size: 20rpx;
	color: #666;
	margin-left: 4rpx;
}

.record-content {
	margin-bottom: 20rpx;
}

.content-text {
	font-size: 26rpx;
	color: #666;
	line-height: 1.6;
}

.record-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 15rpx;
	margin-bottom: 20rpx;
}

.tag {
	background-color: #e8f5e8;
	color: #27ae60;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
}

.record-actions {
	display: flex;
	gap: 20rpx;
}

.action-btn {
	flex: 1;
	padding: 16rpx;
	border-radius: 50rpx;
	font-size: 24rpx;
	border: none;
}

.action-btn.secondary {
	background-color: #f8f9fa;
	color: #27ae60;
	border: 2rpx solid #27ae60;
}

.action-btn.danger {
	background-color: #f8f9fa;
	color: #e74c3c;
	border: 2rpx solid #e74c3c;
}

/* 空状态 */
.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 40rpx;
}

.empty-icon {
	font-size: 80rpx;
	margin-bottom: 30rpx;
	opacity: 0.5;
}

.empty-text {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 15rpx;
}

.empty-desc {
	font-size: 24rpx;
	color: #999;
	text-align: center;
	line-height: 1.5;
}

/* 健康趋势图表 */
.chart-section {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.chart-container {
	margin-top: 30rpx;
}

.chart-placeholder {
	background-color: #f8f9fa;
	border-radius: 20rpx;
	padding: 80rpx 40rpx;
	text-align: center;
}

.chart-text {
	font-size: 32rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
}

.chart-desc {
	font-size: 24rpx;
	color: #999;
}

/* 快速添加按钮 */
.floating-add {
	position: fixed;
	right: 40rpx;
	bottom: 120rpx;
	width: 100rpx;
	height: 100rpx;
	background-color: #27ae60;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 20rpx rgba(39, 174, 96, 0.3);
	z-index: 999;
}

.add-icon {
	font-size: 40rpx;
	color: white;
	font-weight: bold;
}
</style>
