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
				<view class="header-actions">
					<button class="refresh-btn" @click="refreshData">刷新</button>
					<button class="add-btn" @click="addRecord">+ 添加</button>
				</view>
			</view>
			
			<!-- 加载状态 -->
			<view v-if="isLoading" class="loading-state">
				<text class="loading-text">正在加载健康档案...</text>
			</view>
			
			<view v-else-if="filteredRecords.length > 0" class="records-list">
				<view v-for="record in filteredRecords" :key="record.id" class="record-item" @click="viewRecordDetail(record.id)">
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
					
					<view class="record-actions" @click.stop>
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
			<view class="section-header">
				<text class="section-title">健康趋势</text>
				<view class="chart-controls">
					<view 
						v-for="period in chartPeriods" 
						:key="period.value"
						:class="['period-btn', { active: selectedPeriod === period.value }]"
						@click="selectPeriod(period.value)"
					>
						<text class="period-text">{{ period.label }}</text>
					</view>
				</view>
			</view>
			<view class="chart-container">
				<!-- 加载状态 -->
				<view v-if="isLoadingChart" class="chart-loading">
					<text class="loading-text">正在加载趋势数据...</text>
				</view>
				
				<!-- 图表内容 -->
				<view v-else-if="chartData.length > 0" class="chart-content">
					<!-- 图表标题 -->
					<view class="chart-title">
						<text class="title-text">健康评分趋势</text>
						<text class="subtitle-text">最近{{ selectedPeriod }}天</text>
					</view>
					
					<!-- 图表区域 -->
					<view class="chart-area">
						<view class="chart-grid">
							<!-- Y轴标签 -->
							<view class="y-axis">
								<text class="y-label">10</text>
								<text class="y-label">8</text>
								<text class="y-label">6</text>
								<text class="y-label">4</text>
								<text class="y-label">2</text>
							</view>
							
							<!-- 图表主体 -->
							<view class="chart-main">
								<!-- 网格线 -->
								<view class="grid-lines">
									<view class="grid-line" v-for="i in 4" :key="i"></view>
								</view>
								
								<!-- 数据点连线 -->
								<view class="chart-line">
									<view 
										v-for="(point, index) in chartPoints" 
										:key="index"
										class="data-point"
										:style="{ 
											left: point.x + '%', 
											bottom: point.y + '%',
											backgroundColor: getScoreColor(point.score)
										}"
										@click="showPointDetail(point)"
									>
										<view class="point-tooltip" v-if="point.showTooltip">
											<text class="tooltip-text">{{ point.score.toFixed(1) }}分</text>
											<text class="tooltip-date">{{ point.date }}</text>
										</view>
									</view>
								</view>
							</view>
						</view>
						
						<!-- X轴标签 -->
						<view class="x-axis">
							<text 
								v-for="(point, index) in chartPoints" 
								:key="index"
								class="x-label"
								:style="{ left: point.x + '%' }"
							>
								{{ formatDateShort(point.date) }}
							</text>
						</view>
					</view>
					
					<!-- 图例 -->
					<view class="chart-legend">
						<view class="legend-item">
							<view class="legend-color excellent"></view>
							<text class="legend-text">优秀 (8.5-10)</text>
						</view>
						<view class="legend-item">
							<view class="legend-color good"></view>
							<text class="legend-text">良好 (7.5-8.5)</text>
						</view>
						<view class="legend-item">
							<view class="legend-color normal"></view>
							<text class="legend-text">一般 (6.5-7.5)</text>
						</view>
						<view class="legend-item">
							<view class="legend-color poor"></view>
							<text class="legend-text">较差 (6.5以下)</text>
						</view>
					</view>
				</view>
				
				<!-- 空状态 -->
				<view v-else class="chart-empty">
					<text class="empty-icon">📊</text>
					<text class="empty-text">暂无趋势数据</text>
					<text class="empty-desc">添加健康档案后即可查看趋势</text>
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
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { api } from '@/utils/api.js'

// 响应式数据
const selectedCategory = ref(0)
const stats = reactive({
	totalRecords: 0,
	thisMonth: 0,
	avgScore: 0,
	continuousDays: 0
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

// 健康趋势相关数据
const chartData = ref([])
const isLoadingChart = ref(false)
const selectedPeriod = ref(30)
const chartPeriods = ref([
	{ label: '7天', value: 7 },
	{ label: '30天', value: 30 },
	{ label: '90天', value: 90 }
])

// 计算属性
const filteredRecords = computed(() => {
	if (selectedCategory.value === 0) {
		return healthRecords.value
	}
	return healthRecords.value.filter(record => record.category === selectedCategory.value)
})

// 图表数据点计算
const chartPoints = computed(() => {
	if (chartData.value.length === 0) return []
	
	const maxScore = 10
	const minScore = 0
	const scoreRange = maxScore - minScore
	
	return chartData.value.map((item, index) => {
		const x = (index / (chartData.value.length - 1)) * 100
		const y = ((item.avgScore - minScore) / scoreRange) * 100
		
		return {
			x: chartData.value.length === 1 ? 50 : x,
			y: Math.max(0, Math.min(100, y)),
			score: item.avgScore,
			date: item.date,
			recordCount: item.recordCount,
			showTooltip: false
		}
	})
})

// 方法
const selectCategory = (categoryId) => {
	selectedCategory.value = categoryId
}

const addRecord = () => {
	navigation.navigate('/pages/add-health-record/add-health-record')
}

const viewRecordDetail = (recordId) => {
	navigation.navigate(`/pages/health-record-detail/health-record-detail?id=${recordId}`)
}

const editRecord = (recordId) => {
	navigation.navigate(`/pages/edit-health-record/edit-health-record?id=${recordId}`)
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
			// 直接跳转到添加页面
			navigation.navigate('/pages/add-health-record/add-health-record')
		}
	})
}

const refreshData = async () => {
	console.log('手动刷新健康档案数据')
	await Promise.all([
		loadHealthRecords(),
		loadStats(),
		loadChartData()
	])
	uni.showToast({
		title: '刷新成功',
		icon: 'success'
	})
}

// 健康趋势相关方法
const selectPeriod = (period) => {
	selectedPeriod.value = period
	loadChartData()
}

const loadChartData = async () => {
	try {
		isLoadingChart.value = true
		console.log('开始加载健康趋势数据...')
		
		const response = await api.health.getHealthTrends(selectedPeriod.value)
		console.log('健康趋势API响应:', response)
		
		if (response.data && response.data.length > 0) {
			chartData.value = response.data.map(item => ({
				date: item.date,
				recordCount: item.recordCount || 0,
				avgScore: parseFloat(item.avgScore) || 8.0,
				avgLeftVision: parseFloat(item.avgLeftVision) || null,
				avgRightVision: parseFloat(item.avgRightVision) || null,
				avgEyePressure: parseFloat(item.avgEyePressure) || null
			}))
		} else {
			chartData.value = []
		}
		
		console.log('健康趋势数据加载完成:', chartData.value)
		
	} catch (error) {
		console.error('加载健康趋势数据失败:', error)
		chartData.value = []
		
		uni.showToast({
			title: '趋势数据加载失败',
			icon: 'none'
		})
	} finally {
		isLoadingChart.value = false
	}
}

const getScoreColor = (score) => {
	if (score >= 8.5) return '#27ae60' // 优秀 - 绿色
	if (score >= 7.5) return '#3498db' // 良好 - 蓝色
	if (score >= 6.5) return '#f39c12' // 一般 - 橙色
	return '#e74c3c' // 较差 - 红色
}

const showPointDetail = (point) => {
	// 隐藏其他提示框
	chartPoints.value.forEach(p => p.showTooltip = false)
	
	// 显示当前提示框
	point.showTooltip = true
	
	// 3秒后自动隐藏
	setTimeout(() => {
		point.showTooltip = false
	}, 3000)
}

const formatDateShort = (dateString) => {
	const date = new Date(dateString)
	const month = date.getMonth() + 1
	const day = date.getDate()
	return `${month}/${day}`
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
	// 加载图表数据
	loadChartData()
	
	// 监听页面刷新事件
	uni.$on('healthRecordUpdated', () => {
		console.log('收到健康档案更新事件，刷新数据')
		refreshData()
	})
})

// 页面卸载时移除事件监听
onUnmounted(() => {
	uni.$off('healthRecordUpdated')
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
			// 如果没有数据，显示空状态
			healthRecords.value = []
		}
		
		console.log('健康档案数据加载完成:', healthRecords.value)
		
	} catch (error) {
		console.error('加载健康档案数据失败:', error)
		
		// 出错时显示空状态
		healthRecords.value = []
		
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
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
			stats.totalRecords = response.data.totalRecords || 0
			stats.thisMonth = response.data.thisMonth || 0
			stats.avgScore = response.data.avgScore || 0
			stats.continuousDays = response.data.continuousDays || 0
		} else {
			// 如果没有统计数据，使用默认值
			stats.totalRecords = 0
			stats.thisMonth = 0
			stats.avgScore = 0
			stats.continuousDays = 0
		}
		
		console.log('健康档案统计加载完成:', stats)
		
	} catch (error) {
		console.error('加载健康档案统计失败:', error)
		
		// 出错时使用默认统计数据
		stats.totalRecords = 0
		stats.thisMonth = 0
		stats.avgScore = 0
		stats.continuousDays = 0
		
		uni.showToast({
			title: '统计数据加载失败',
			icon: 'none'
		})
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

.header-actions {
	display: flex;
	gap: 20rpx;
	align-items: center;
}

.refresh-btn {
	background-color: #f8f9fa;
	color: #27ae60;
	padding: 12rpx 24rpx;
	border-radius: 50rpx;
	font-size: 24rpx;
	border: 2rpx solid #27ae60;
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

/* 加载状态 */
.loading-state {
	display: flex;
	justify-content: center;
	align-items: center;
	padding: 80rpx 40rpx;
}

.loading-text {
	font-size: 28rpx;
	color: #666;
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

.chart-controls {
	display: flex;
	gap: 20rpx;
}

.period-btn {
	padding: 12rpx 24rpx;
	border-radius: 50rpx;
	background-color: #f8f9fa;
	border: 2rpx solid #e9ecef;
}

.period-btn.active {
	background-color: #27ae60;
	border-color: #27ae60;
}

.period-text {
	font-size: 24rpx;
	color: #666;
}

.period-btn.active .period-text {
	color: white;
}

.chart-container {
	margin-top: 30rpx;
}

.chart-loading {
	display: flex;
	justify-content: center;
	align-items: center;
	padding: 80rpx 40rpx;
}

.loading-text {
	font-size: 28rpx;
	color: #666;
}

.chart-content {
	background-color: #f8f9fa;
	border-radius: 20rpx;
	padding: 30rpx;
}

.chart-title {
	text-align: center;
	margin-bottom: 30rpx;
}

.title-text {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 10rpx;
	display: block;
}

.subtitle-text {
	font-size: 24rpx;
	color: #666;
}

.chart-area {
	position: relative;
	height: 400rpx;
	margin-bottom: 30rpx;
}

.chart-grid {
	display: flex;
	height: 100%;
}

.y-axis {
	width: 60rpx;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
	padding: 20rpx 0;
}

.y-label {
	font-size: 20rpx;
	color: #999;
	text-align: center;
}

.chart-main {
	flex: 1;
	position: relative;
	background-color: white;
	border-radius: 10rpx;
	margin-left: 20rpx;
}

.grid-lines {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
}

.grid-line {
	position: absolute;
	left: 0;
	right: 0;
	height: 1rpx;
	background-color: #e9ecef;
}

.grid-line:nth-child(1) { top: 20%; }
.grid-line:nth-child(2) { top: 40%; }
.grid-line:nth-child(3) { top: 60%; }
.grid-line:nth-child(4) { top: 80%; }

.chart-line {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
}

.data-point {
	position: absolute;
	width: 20rpx;
	height: 20rpx;
	border-radius: 50%;
	border: 3rpx solid white;
	box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.1);
	transform: translate(-50%, 50%);
	z-index: 10;
}

.data-point:active {
	transform: translate(-50%, 50%) scale(1.2);
}

.point-tooltip {
	position: absolute;
	bottom: 30rpx;
	left: 50%;
	transform: translateX(-50%);
	background-color: rgba(0,0,0,0.8);
	color: white;
	padding: 10rpx 20rpx;
	border-radius: 10rpx;
	font-size: 20rpx;
	white-space: nowrap;
	z-index: 20;
}

.tooltip-text {
	font-weight: bold;
	margin-bottom: 5rpx;
	display: block;
}

.tooltip-date {
	font-size: 18rpx;
	opacity: 0.8;
}

.x-axis {
	position: absolute;
	bottom: -40rpx;
	left: 80rpx;
	right: 0;
	height: 40rpx;
}

.x-label {
	position: absolute;
	font-size: 20rpx;
	color: #999;
	transform: translateX(-50%);
	white-space: nowrap;
}

.chart-legend {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
	justify-content: center;
	margin-top: 30rpx;
}

.legend-item {
	display: flex;
	align-items: center;
	gap: 10rpx;
}

.legend-color {
	width: 20rpx;
	height: 20rpx;
	border-radius: 50%;
}

.legend-color.excellent {
	background-color: #27ae60;
}

.legend-color.good {
	background-color: #3498db;
}

.legend-color.normal {
	background-color: #f39c12;
}

.legend-color.poor {
	background-color: #e74c3c;
}

.legend-text {
	font-size: 22rpx;
	color: #666;
}

.chart-empty {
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
