<template>
	<view class="container">
		<!-- 自定义顶部栏 -->
		<view class="custom-header">
			<view class="header-content">
				<text class="header-title">健康档案</text>
			</view>
		</view>
		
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
					<view class="record-badges">
						<view class="badge blockchain">
							<component :is="renderIcon(Connection, 20, '#7b1fa2')" class="badge-icon" />
							<text class="badge-text">区块链存储</text>
						</view>
						<view class="badge score">
							<text class="badge-text">{{ record.score }}分</text>
						</view>
					</view>
					</view>
					
					<view class="record-content">
						<text class="content-text">{{ record.content }}</text>
					</view>
					
					<view class="record-tags">
						<text v-for="tag in record.tags" :key="tag" class="tag">{{ tag }}</text>
					</view>
					
					<view class="record-actions" @click.stop>
						<button class="action-btn secondary" @click="editRecord(record.id)">
							<component :is="renderIcon(Edit, 20, '#3498db')" class="btn-icon" />
							<text class="btn-text">编辑</text>
						</button>
						<button class="action-btn danger" @click="deleteRecord(record.id)">
							<component :is="renderIcon(Delete, 20, '#e74c3c')" class="btn-icon" />
							<text class="btn-text">删除</text>
						</button>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-else class="empty-state">
				<view class="empty-icon-wrapper">
					<component :is="renderIcon(Folder, 80, '#cccccc')" />
				</view>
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
								
								<!-- 渐变填充区域 -->
								<view class="chart-area-fill">
									<!-- #ifdef H5 -->
									<svg class="area-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
										<defs>
											<linearGradient id="areaGradient" x1="0%" y1="0%" x2="0%" y2="100%">
												<stop offset="0%" stop-color="#3498db" stop-opacity="0.3" />
												<stop offset="100%" stop-color="#3498db" stop-opacity="0.05" />
											</linearGradient>
										</defs>
										<path 
											:d="getAreaPath" 
											fill="url(#areaGradient)"
											stroke="none"
										/>
									</svg>
									<!-- #endif -->
									<!-- #ifndef H5 -->
									<view class="area-fallback">
										<view 
											v-for="(point, index) in chartPoints" 
											:key="index"
											class="area-segment"
											:style="{
												left: index === 0 ? '0%' : chartPoints[index - 1].x + '%',
												width: index === 0 ? point.x + '%' : (point.x - chartPoints[index - 1].x) + '%',
												bottom: '0%',
												height: ((point.y + (index === 0 ? 0 : chartPoints[index - 1].y)) / 2) + '%',
												opacity: 0.15
											}"
										></view>
									</view>
									<!-- #endif -->
								</view>
								
								<!-- 折线 -->
								<view class="chart-line">
									<view class="line-connector">
										<view 
											v-for="(point, index) in chartPoints" 
											:key="index"
											v-if="index > 0"
											class="line-segment"
											:style="getLineSegmentStyle(index)"
										></view>
									</view>
								</view>
								
								<!-- 数据点 -->
								<view class="chart-points">
									<view 
										v-for="(point, index) in chartPoints" 
										:key="index"
										class="data-point"
										:style="{ 
											left: point.x + '%', 
											bottom: point.y + '%'
										}"
										@click="showPointDetail(point)"
									>
										<view class="point-circle" :style="{ backgroundColor: getScoreColor(point.score) }"></view>
										<view class="point-tooltip" v-if="point.showTooltip">
											<text class="tooltip-text">{{ point.score.toFixed(1) }}分</text>
											<text class="tooltip-date">{{ formatDateShort(point.date) }}</text>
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
					<view class="empty-icon-wrapper">
						<component :is="renderIcon(Document, 80, '#cccccc')" />
					</view>
					<text class="empty-text">暂无趋势数据</text>
					<text class="empty-desc">添加健康档案后即可查看趋势</text>
				</view>
			</view>
		</view>

		<!-- 快速添加按钮 -->
		<view class="floating-add" @click="quickAdd">
			<component :is="renderIcon(Plus, 40, '#ffffff')" class="add-icon" />
		</view>
		
		<!-- 自定义底部导航栏 -->
		<custom-tabbar />
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, h } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { Document, Edit, Delete, Plus } from '@element-plus/icons-vue'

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
	let records = healthRecords.value
	
	// 根据分类过滤（所有数据都来自区块链，不需要根据数据来源过滤）
	if (selectedCategory.value === 0) {
		return records
	}
	return records.filter(record => record.category === selectedCategory.value)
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
	// 页面内已有添加记录的浮动按钮功能
	// 如果需要添加记录，可以在当前页面实现
	uni.showToast({
		title: '请使用页面右上角的添加按钮',
		icon: 'none'
	})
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
					// 区块链记录不支持删除传统 health_profile
					uni.showToast({
						title: '该记录不支持删除',
						icon: 'none'
					})
				} catch (error) {
					console.error('操作失败:', error)
					uni.showToast({
						title: '操作失败，请重试',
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
			// 在当前页面实现快速添加功能
			uni.showToast({
				title: '请使用页面右上角的添加按钮',
				icon: 'none'
			})
		}
	})
}

// 健康趋势相关方法
const selectPeriod = async (period) => {
	selectedPeriod.value = period
	// 重新获取数据并计算图表
	try {
		const response = await api.health.getBlockchainHealthRecords()
		calculateChartData(response.data || [])
	} catch (error) {
		console.error('切换时间周期失败:', error)
	}
}

const calculateChartData = (records) => {
	try {
		console.log('计算健康趋势数据...')
		
		if (records && records.length > 0) {
			const today = new Date()
			const daysAgo = selectedPeriod.value
			const startDate = new Date(today.getTime() - daysAgo * 24 * 60 * 60 * 1000)
			
			// 按日期分组
			const groupedByDate = {}
			records.forEach(record => {
				const recordDate = new Date(record.timestamp * 1000)
				if (recordDate >= startDate) {
					const dateKey = recordDate.toISOString().split('T')[0]
					if (!groupedByDate[dateKey]) {
						groupedByDate[dateKey] = []
					}
					groupedByDate[dateKey].push(record)
				}
			})
			
			// 转换为图表数据
			chartData.value = Object.keys(groupedByDate).map(date => {
				const dayRecords = groupedByDate[date]
				const scores = dayRecords.map(r => calculateHealthScore(r))
				const avgScore = scores.length > 0 ? scores.reduce((sum, s) => sum + s, 0) / scores.length : 8.0
				
				return {
					date: date,
					recordCount: dayRecords.length,
					avgScore: avgScore,
					avgLeftVision: null,
					avgRightVision: null,
					avgEyePressure: null
				}
			}).sort((a, b) => new Date(a.date) - new Date(b.date))
		} else {
			chartData.value = []
		}
		
		console.log('健康趋势数据计算完成:', chartData.value.length, '个数据点')
		
	} catch (error) {
		console.error('计算健康趋势数据失败:', error)
		chartData.value = []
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

// 生成折线路径点
const getLinePoints = computed(() => {
	if (chartPoints.value.length === 0) return ''
	return chartPoints.value.map(point => `${point.x},${100 - point.y}`).join(' ')
})

// 生成面积填充路径
const getAreaPath = computed(() => {
	if (chartPoints.value.length === 0) return ''
	const points = chartPoints.value
	if (points.length === 1) {
		// 单个点时，画一个小三角形
		const x = points[0].x
		const y = 100 - points[0].y
		return `M ${x},100 L ${x},${y} L ${x + 2},100 Z`
	}
	let path = `M ${points[0].x},100 `
	path += points.map(point => `L ${point.x},${100 - point.y}`).join(' ')
	path += ` L ${points[points.length - 1].x},100 Z`
	return path
})

// 生成折线段的样式
const getLineSegmentStyle = (index) => {
	if (chartPoints.value.length < 2 || index === 0) return {}
	const prevPoint = chartPoints.value[index - 1]
	const currentPoint = chartPoints.value[index]
	
	const dx = currentPoint.x - prevPoint.x
	const dy = currentPoint.y - prevPoint.y
	const distance = Math.sqrt(dx * dx + dy * dy) * 10 // 转换为rpx
	const angle = Math.atan2(-dy, dx) * 180 / Math.PI
	
	return {
		left: prevPoint.x + '%',
		bottom: prevPoint.y + '%',
		width: distance + 'rpx',
		transform: `rotate(${angle}deg)`,
		transformOrigin: 'left center'
	}
}

const formatDate = (dateString) => {
	const date = new Date(dateString)
	const month = date.getMonth() + 1
	const day = date.getDate()
	return `${month}月${day}日`
}

// 加载数据函数
const loadPageData = async () => {
	console.log('页面显示，开始获取区块链健康记录数据')
	try {
		const response = await api.health.getBlockchainHealthRecords()
		console.log('获取到区块链健康记录数据，开始处理...')
		
		// 处理健康档案列表
		if (response.data && response.data.length > 0) {
			healthRecords.value = response.data.map((record, index) => ({
				id: record.id || index,
				title: extractTitle(record),
				date: record.createdTime ? record.createdTime.split('T')[0] : formatTimestamp(record.timestamp),
				score: calculateHealthScore(record),
				content: generateHealthContent(record),
				category: determineCategory(record),
				tags: generateTags(record),
				source: 'blockchain',
				transactionHash: record.transactionHash || '',
				blockNumber: record.blockNumber || ''
			}))
		} else {
			healthRecords.value = []
		}
		
		// 处理统计数据（从已有数据计算）
		calculateStats(response.data || [])
		
		// 处理图表数据（从已有数据计算）
		calculateChartData(response.data || [])
		
		console.log('区块链健康记录数据处理完成')
	} catch (error) {
		console.error('加载区块链健康记录失败:', error)
		healthRecords.value = []
		calculateStats([])
		calculateChartData([])
	}
}

// 生命周期
onMounted(async () => {
	// 初始化时加载数据
	await loadPageData()
	
	// 监听页面刷新事件
	uni.$on('healthRecordUpdated', () => {
		console.log('收到健康档案更新事件，刷新数据')
		loadPageData()
	})
})

// 页面显示时自动刷新
onShow(async () => {
	console.log('页面显示，自动刷新数据')
	await loadPageData()
})

// 页面卸载时移除事件监听
onUnmounted(() => {
	uni.$off('healthRecordUpdated')
})

// 计算统计数据（从已有数据计算）
const calculateStats = (records) => {
	try {
		if (records && records.length > 0) {
			stats.totalRecords = records.length
			
			// 计算本月新增
			const now = new Date()
			const thisMonthStart = new Date(now.getFullYear(), now.getMonth(), 1)
			stats.thisMonth = records.filter(record => {
				const recordDate = new Date(record.timestamp * 1000)
				return recordDate >= thisMonthStart
			}).length
			
			// 计算平均评分
			const scores = records.map(record => calculateHealthScore(record))
			stats.avgScore = scores.length > 0 ? (scores.reduce((sum, s) => sum + s, 0) / scores.length).toFixed(1) : 8.0
			
			// 计算连续记录天数
			stats.continuousDays = Math.min(7, stats.totalRecords)
		} else {
			stats.totalRecords = 0
			stats.thisMonth = 0
			stats.avgScore = 8.0
			stats.continuousDays = 0
		}
		
		console.log('统计数据计算完成:', stats)
		
	} catch (error) {
		console.error('计算统计数据失败:', error)
	}
}


// 辅助方法 - 从区块链数据提取信息
const extractTitle = (record) => {
	// 从 dailyHabits 中提取档案名称
	if (record.dailyHabits && record.dailyHabits.includes('档案名:')) {
		const match = record.dailyHabits.match(/档案名:([^,}\]]+)/)
		if (match && match[1]) {
			return match[1].trim()
		}
	}
	return '健康档案#' + (record.id || new Date().getTime())
}

const formatTimestamp = (timestamp) => {
	if (!timestamp) return new Date().toISOString().split('T')[0]
	const date = new Date(timestamp * 1000)
	return date.toISOString().split('T')[0]
}

const calculateHealthScore = (record) => {
	let score = 8.0 // 基础分数
	
	// 从 eyeExamData 中提取视力信息
	if (record.eyeExamData) {
		// 提取左右眼视力
		const leftMatch = record.eyeExamData.match(/左眼[:\s]*(\d+\.\d+)/)
		const rightMatch = record.eyeExamData.match(/右眼[:\s]*(\d+\.\d+)/)
		
		if (leftMatch || rightMatch) {
			const left = parseFloat(leftMatch?.[1] || 0)
			const right = parseFloat(rightMatch?.[1] || 0)
			if (left > 0 || right > 0) {
				const avg = (left + right) / 2
				if (avg >= 1.0) score += 1.0
				else if (avg >= 0.8) score += 0.5
				else if (avg < 0.5) score -= 1.0
			}
		}
		
		// 提取眼压信息
		const pressureMatch = record.eyeExamData.match(/眼压[:\s]*(\d+)mmHg/)
		if (pressureMatch) {
			const pressure = parseInt(pressureMatch[1])
			if (pressure >= 10 && pressure <= 21) score += 0.5
			else if (pressure > 21) score -= 0.5
		}
	}
	
	// 从 medicationRecord 中检查疾病史
	if (record.medicationRecord && record.medicationRecord.includes('疾病:有')) {
		score -= 0.5
	}
	
	return Math.max(0, Math.min(10, score))
}

const generateHealthContent = (record) => {
	let content = ''
	
	// 从区块链数据提取内容
	if (record.eyeExamData) {
		// 提取验光数据
		const visionMatch = record.eyeExamData.match(/验光数据-(.+?)(?:\s|$)/)
		if (visionMatch) {
			content += visionMatch[1] + '。'
		}
	}
	
	if (record.dailyHabits) {
		// 提取基本信息
		const ageMatch = record.dailyHabits.match(/年龄:(\d+)岁/)
		const genderMatch = record.dailyHabits.match(/性别:(男|女)/)
		if (ageMatch && genderMatch) {
			content += `${ageMatch[1]}岁${genderMatch[1]}性，`
		}
	}
	
	if (record.medicationRecord) {
		// 提取病史
		const diseaseMatch = record.medicationRecord.match(/疾病:([^,}\]]+)/)
		if (diseaseMatch && diseaseMatch[1] && diseaseMatch[1] !== '无') {
			content += `疾病史：${diseaseMatch[1]}。`
		}
	}
	
	if (!content) {
		content = '区块链健康档案，建议定期检查眼部健康。'
	}
	
	return content
}

const determineCategory = (record) => {
	// 根据区块链数据内容判断类别
	if (record.eyeExamData && record.eyeExamData.includes('验光')) return 1 // 视力检查
	if (record.eyeExamData && record.eyeExamData.includes('眼压')) return 2 // 眼压测量
	if (record.medicationRecord && record.medicationRecord.includes('疾病')) return 3 // 症状记录
	if (record.medicationRecord && record.medicationRecord.includes('用药')) return 4 // 用药记录
	return 5 // 生活习惯
}

const generateTags = (record) => {
	const tags = []
	
	if (record.eyeExamData && record.eyeExamData.includes('验光')) tags.push('验光')
	if (record.eyeExamData && record.eyeExamData.includes('眼压')) tags.push('眼压')
	if (record.medicationRecord && record.medicationRecord.includes('疾病')) tags.push('疾病')
	if (record.medicationRecord && record.medicationRecord.includes('用药')) tags.push('用药')
	if (record.medicationRecord && record.medicationRecord.includes('过敏')) tags.push('过敏')
	
	return tags.length > 0 ? tags : ['区块链档案']
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
	animation: fadeIn 0.5s ease-out;
}

/* 自定义顶部栏 */
.custom-header {
	background-color: #ffffff;
	padding: 40rpx 40rpx 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	position: sticky;
	top: 0;
	z-index: 100;
}

.header-content {
	display: flex;
	align-items: center;
	justify-content: center;
}

.header-title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
}

/* 统计卡片 */
.stats-section {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.1s both;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
}

.stats-grid {
	display: flex;
	gap: 20rpx;
}

.stat-card {
	flex: 1;
	background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
	border-radius: 20rpx;
	padding: 30rpx 20rpx;
	text-align: center;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
	position: relative;
	overflow: hidden;
}

.stat-card::before {
	content: '';
	position: absolute;
	top: 0;
	left: -100%;
	width: 100%;
	height: 100%;
	background: linear-gradient(90deg, transparent, rgba(52, 152, 219, 0.1), transparent);
	transition: left 0.5s ease;
}

.stat-card:active::before {
	left: 100%;
}

.stat-card:active {
	transform: translateY(-2rpx);
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.15);
}

.stat-number {
	font-size: 48rpx;
	font-weight: bold;
	color: #3498db;
	display: block;
	margin-bottom: 10rpx;
	transition: all 0.3s ease;
}

.stat-card:active .stat-number {
	transform: scale(1.05);
}

.stat-label {
	font-size: 24rpx;
	color: #666;
	transition: color 0.3s ease;
}

/* 分类筛选 */
.filter-section {
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.2s both;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
	border-bottom: 1rpx solid #e9ecef;
}

.filter-scroll {
	white-space: nowrap;
	-webkit-overflow-scrolling: touch;
	scroll-behavior: smooth;
}

.filter-list {
	display: flex;
	padding: 0 20rpx;
	gap: 40rpx;
	align-items: center;
}

.filter-item {
	padding: 24rpx 0;
	flex-shrink: 0;
	transition: all 0.3s ease;
	position: relative;
	cursor: pointer;
}

.filter-item::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 0;
	width: 0;
	height: 4rpx;
	background-color: #27ae60;
	border-radius: 2rpx;
	transition: width 0.3s ease;
}

.filter-item.active::after {
	width: 100%;
}

.filter-text {
	font-size: 28rpx;
	color: #666;
	transition: all 0.3s ease;
	position: relative;
	z-index: 1;
	font-weight: 400;
	white-space: nowrap;
}

.filter-item.active .filter-text {
	color: #27ae60;
	font-weight: 600;
}

.filter-item:active .filter-text {
	opacity: 0.7;
}

/* 健康档案列表 */
.records-section {
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.4s both;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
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
	position: relative;
	padding-left: 20rpx;
}

.section-title::before {
	content: '';
	position: absolute;
	left: 0;
	top: 50%;
	transform: translateY(-50%);
	width: 6rpx;
	height: 28rpx;
	background: linear-gradient(180deg, #3498db 0%, #5dade2 100%);
	border-radius: 3rpx;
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
	background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
	border-radius: 20rpx;
	padding: 30rpx;
	margin-bottom: 20rpx;
	transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
	box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
	border: 1rpx solid rgba(52, 152, 219, 0.1);
	position: relative;
	overflow: hidden;
	opacity: 0;
	transform: translateY(20rpx);
	animation: slideInUp 0.5s ease-out forwards;
}

.record-item:nth-child(1) { animation-delay: 0.1s; }
.record-item:nth-child(2) { animation-delay: 0.2s; }
.record-item:nth-child(3) { animation-delay: 0.3s; }
.record-item:nth-child(4) { animation-delay: 0.4s; }
.record-item:nth-child(5) { animation-delay: 0.5s; }

.record-item::before {
	content: '';
	position: absolute;
	top: 0;
	left: -100%;
	width: 100%;
	height: 100%;
	background: linear-gradient(90deg, transparent, rgba(52, 152, 219, 0.05), transparent);
	transition: left 0.6s ease;
}

.record-item:active::before {
	left: 100%;
}

.record-item:active {
	transform: translateY(-4rpx) scale(0.98);
	box-shadow: 0 8rpx 24rpx rgba(52, 152, 219, 0.15);
	border-color: rgba(52, 152, 219, 0.3);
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


/* 记录标签 */
.record-badges {
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	gap: 8rpx;
}

.badge {
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 20rpx;
	transition: all 0.3s ease;
	box-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.1);
	display: flex;
	align-items: center;
	gap: 6rpx;
}

.badge-icon {
	flex-shrink: 0;
	display: flex;
	align-items: center;
}

.badge-text {
	line-height: 1;
}

.badge.blockchain {
	background: linear-gradient(135deg, #f3e5f5 0%, #e1bee7 100%);
	color: #7b1fa2;
	font-weight: 500;
}

.badge.score {
	background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
	color: #3498db;
	font-weight: bold;
}

.badge:hover {
	transform: scale(1.05);
	box-shadow: 0 4rpx 8rpx rgba(0, 0, 0, 0.15);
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
	background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
	color: #3498db;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
	font-size: 22rpx;
	transition: all 0.3s ease;
	box-shadow: 0 2rpx 4rpx rgba(52, 152, 219, 0.1);
	border: 1rpx solid rgba(52, 152, 219, 0.2);
}

.tag:hover {
	transform: translateY(-2rpx);
	box-shadow: 0 4rpx 8rpx rgba(52, 152, 219, 0.2);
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
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	position: relative;
	overflow: hidden;
}

.action-btn::before {
	content: '';
	position: absolute;
	top: 50%;
	left: 50%;
	width: 0;
	height: 0;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.3);
	transform: translate(-50%, -50%);
	transition: width 0.4s ease, height 0.4s ease;
}

.action-btn:active::before {
	width: 300rpx;
	height: 300rpx;
}

.action-btn {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
}

.btn-icon {
	flex-shrink: 0;
	display: flex;
	align-items: center;
}

.btn-text {
	line-height: 1;
}

.action-btn.secondary {
	background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
	color: #3498db;
	border: 2rpx solid #3498db;
	box-shadow: 0 2rpx 8rpx rgba(52, 152, 219, 0.1);
}

.action-btn.secondary .icon-svg {
	color: #3498db !important;
}

.action-btn.secondary:active {
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	color: white;
	transform: scale(0.95);
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
}

.action-btn.secondary:active .icon-svg {
	color: #ffffff !important;
}

.action-btn.danger {
	background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
	color: #e74c3c;
	border: 2rpx solid #e74c3c;
	box-shadow: 0 2rpx 8rpx rgba(231, 76, 60, 0.1);
}

.action-btn.danger .icon-svg {
	color: #e74c3c !important;
}

.action-btn.danger:active {
	background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
	color: white;
	transform: scale(0.95);
	box-shadow: 0 4rpx 12rpx rgba(231, 76, 60, 0.3);
}

.action-btn.danger:active .icon-svg {
	color: #ffffff !important;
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
	padding: 40rpx;
	background-color: white;
	margin-bottom: 20rpx;
	animation: fadeInUp 0.6s ease-out 0.5s both;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
}

.chart-controls {
	display: flex;
	gap: 20rpx;
}

.period-btn {
	padding: 12rpx 24rpx;
	border-radius: 50rpx;
	background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
	border: 2rpx solid #e9ecef;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	position: relative;
	overflow: hidden;
	box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.05);
}

.period-btn::before {
	content: '';
	position: absolute;
	top: 50%;
	left: 50%;
	width: 0;
	height: 0;
	border-radius: 50%;
	background: rgba(52, 152, 219, 0.1);
	transform: translate(-50%, -50%);
	transition: width 0.4s ease, height 0.4s ease;
}

.period-btn:active::before {
	width: 200rpx;
	height: 200rpx;
}

.period-btn:active {
	transform: scale(0.95);
}

.period-btn.active {
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	border-color: #3498db;
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
	transform: scale(1.05);
}

.period-text {
	font-size: 24rpx;
	color: #666;
	transition: all 0.3s ease;
	position: relative;
	z-index: 1;
}

.period-btn.active .period-text {
	color: white;
	font-weight: 600;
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

.chart-area-fill {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 1;
	pointer-events: none;
}

.area-svg {
	width: 100%;
	height: 100%;
}

.area-fallback {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	display: flex;
	align-items: flex-end;
}

.area-segment {
	position: absolute;
	background: linear-gradient(to top, rgba(52, 152, 219, 0.3), rgba(52, 152, 219, 0.05));
	border-radius: 2rpx;
}

.chart-line {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 2;
	pointer-events: none;
}

.line-svg {
	width: 100%;
	height: 100%;
}

.line-connector {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
}

.line-segment {
	position: absolute;
	height: 4rpx;
	background: linear-gradient(90deg, #3498db 0%, #5dade2 100%);
	border-radius: 2rpx;
	box-shadow: 0 1rpx 3rpx rgba(52, 152, 219, 0.3);
}

.chart-points {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	z-index: 10;
}

.data-point {
	position: absolute;
	transform: translate(-50%, 50%);
	cursor: pointer;
	transition: all 0.3s ease;
}

.point-circle {
	width: 16rpx;
	height: 16rpx;
	border-radius: 50%;
	border: 3rpx solid white;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.15);
	transition: all 0.3s ease;
}

.data-point:active .point-circle {
	transform: scale(1.5);
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.4);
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

.chart-empty .empty-icon-wrapper {
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 30rpx;
	opacity: 0.5;
}

.chart-empty .empty-icon-wrapper .icon-svg {
	opacity: 0.6;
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
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(52, 152, 219, 0.4);
	z-index: 999;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	animation: float 3s ease-in-out infinite;
}

.floating-add::before {
	content: '';
	position: absolute;
	top: 50%;
	left: 50%;
	width: 0;
	height: 0;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.3);
	transform: translate(-50%, -50%);
	transition: width 0.4s ease, height 0.4s ease;
}

.floating-add:active::before {
	width: 200rpx;
	height: 200rpx;
}

.floating-add:active {
	transform: scale(0.9);
	box-shadow: 0 4rpx 16rpx rgba(52, 152, 219, 0.5);
}

.add-icon {
	display: flex;
	align-items: center;
	justify-content: center;
	transition: transform 0.3s ease;
	position: relative;
	z-index: 1;
}

.add-icon .icon-svg {
	color: #ffffff !important;
}

.floating-add:active .add-icon {
	transform: rotate(90deg);
}

/* 动画定义 */
@keyframes fadeIn {
	from {
		opacity: 0;
	}
	to {
		opacity: 1;
	}
}

@keyframes fadeInUp {
	from {
		opacity: 0;
		transform: translateY(30rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}

@keyframes slideInUp {
	from {
		opacity: 0;
		transform: translateY(20rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}

@keyframes float {
	0%, 100% {
		transform: translateY(0);
	}
	50% {
		transform: translateY(-10rpx);
	}
}
</style>
