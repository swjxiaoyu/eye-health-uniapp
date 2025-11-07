<template>
	<view class="container">
		<!-- 加载状态 -->
		<view v-if="isLoading" class="loading-state">
			<text class="loading-text">正在加载档案详情...</text>
		</view>
		
		<!-- 档案详情 -->
		<view v-else-if="profile" class="profile-container">
			<!-- 基本信息 -->
			<view class="info-section">
				<view class="section-header">
					<text class="section-title">基本信息</text>
					<!-- 编辑按钮已隐藏 -->
					<!-- <button class="edit-btn" @click="editProfile">编辑</button> -->
				</view>
				
				<view class="info-grid">
					<view class="info-item">
						<text class="info-label">档案名称</text>
						<text class="info-value">{{ profile.name || '未填写' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">年龄</text>
						<text class="info-value">{{ profile.age || '未填写' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">性别</text>
						<text class="info-value">{{ getGenderText(profile.gender) }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">身高</text>
						<text class="info-value">{{ profile.height ? profile.height + 'cm' : '未填写' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">体重</text>
						<text class="info-value">{{ profile.weight ? profile.weight + 'kg' : '未填写' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">创建时间</text>
						<text class="info-value">{{ formatDate(profile.createdTime) }}</text>
					</view>
				</view>
			</view>
			
			<!-- 眼部健康 -->
			<view class="info-section">
				<view class="section-header">
					<text class="section-title">眼部健康</text>
				</view>
				
				<view class="info-grid">
					<view class="info-item">
						<text class="info-label">左眼视力</text>
						<text class="info-value">{{ profile.leftEyeVision || '未测量' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">右眼视力</text>
						<text class="info-value">{{ profile.rightEyeVision || '未测量' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">眼压</text>
						<text class="info-value">{{ profile.eyePressure ? profile.eyePressure + 'mmHg' : '未测量' }}</text>
					</view>
					<view class="info-item">
						<text class="info-label">健康评分</text>
						<text class="info-value score">{{ calculateHealthScore(profile) }}分</text>
					</view>
				</view>
			</view>
			
			<!-- 疾病史和用药 -->
			<view class="info-section">
				<view class="section-header">
					<text class="section-title">疾病史和用药</text>
				</view>
				
				<view class="info-content">
					<view class="info-item-full">
						<text class="info-label">眼部疾病史</text>
						<text class="info-value">{{ profile.eyeDiseases || '无' }}</text>
					</view>
					<view class="info-item-full">
						<text class="info-label">用药情况</text>
						<text class="info-value">{{ profile.medications || '无' }}</text>
					</view>
					<view class="info-item-full">
						<text class="info-label">过敏史</text>
						<text class="info-value">{{ profile.allergies || '无' }}</text>
					</view>
					<view class="info-item-full">
						<text class="info-label">备注</text>
						<text class="info-value">{{ profile.notes || '无' }}</text>
					</view>
				</view>
			</view>
			
			<!-- 健康建议 -->
			<view class="info-section">
				<view class="section-header">
					<text class="section-title">健康建议</text>
				</view>
				
				<view class="suggestions">
					<view v-for="suggestion in healthSuggestions" :key="suggestion.id" class="suggestion-item">
						<text class="suggestion-icon">{{ suggestion.icon }}</text>
						<text class="suggestion-text">{{ suggestion.text }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view v-else class="empty-state">
			<text class="empty-icon">📋</text>
			<text class="empty-text">档案不存在</text>
			<text class="empty-desc">该健康档案可能已被删除或不存在</text>
		</view>
		
		<!-- 操作按钮已隐藏 -->
		<!-- <view v-if="profile" class="action-buttons">
			<button class="action-btn secondary" @click="editProfile">编辑档案</button>
			<button class="action-btn danger" @click="deleteProfile">删除档案</button>
		</view> -->
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const profile = ref(null)
const isLoading = ref(false)
const profileId = ref(null)

// 计算属性
const healthSuggestions = computed(() => {
	if (!profile.value) return []
	
	const suggestions = []
	const score = calculateHealthScore(profile.value)
	
	// 基于评分给出建议
	if (score >= 9.0) {
		suggestions.push({
			id: 1,
			icon: '🎉',
			text: '您的眼部健康状况优秀，请继续保持良好的用眼习惯！'
		})
	} else if (score >= 7.0) {
		suggestions.push({
			id: 2,
			icon: '👍',
			text: '您的眼部健康状况良好，建议定期检查。'
		})
	} else {
		suggestions.push({
			id: 3,
			icon: '⚠️',
			text: '建议您及时就医检查，关注眼部健康。'
		})
	}
	
	// 基于具体数据给出建议
	if (profile.value.leftEyeVision && profile.value.rightEyeVision) {
		const avgVision = (profile.value.leftEyeVision + profile.value.rightEyeVision) / 2
		if (avgVision < 4.5) {
			suggestions.push({
				id: 4,
				icon: '👓',
				text: '建议佩戴合适的眼镜或隐形眼镜。'
			})
		}
	}
	
	if (profile.value.eyePressure && profile.value.eyePressure > 21) {
		suggestions.push({
			id: 5,
			icon: '🏥',
			text: '眼压偏高，建议及时就医检查。'
		})
	}
	
	if (profile.value.eyeDiseases) {
		suggestions.push({
			id: 6,
			icon: '💊',
			text: '请按医嘱用药，定期复查。'
		})
	}
	
	// 通用建议
	suggestions.push({
		id: 7,
		icon: '💡',
		text: '保持良好的用眼习惯，避免长时间用眼。'
	})
	
	suggestions.push({
		id: 8,
		icon: '🌞',
		text: '增加户外活动时间，多接触自然光。'
	})
	
	return suggestions
})

// 方法
const getGenderText = (gender) => {
	switch (gender) {
		case 1: return '男'
		case 2: return '女'
		default: return '未填写'
	}
}

const formatDate = (dateString) => {
	if (!dateString) return '未知'
	const date = new Date(dateString)
	return date.toLocaleDateString('zh-CN')
}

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
	
	return Math.max(0, Math.min(10, score)).toFixed(1)
}

const loadProfileDetail = async (id) => {
	try {
		isLoading.value = true
		console.log('开始加载健康档案详情:', id)
		
		const response = await api.health.getHealthProfileDetail(id)
		console.log('健康档案详情API响应:', response)
		
		if (response.data) {
			profile.value = response.data
			console.log('健康档案详情加载成功:', profile.value)
		} else {
			profile.value = null
		}
		
	} catch (error) {
		console.error('加载健康档案详情失败:', error)
		profile.value = null
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const editProfile = () => {
	if (profile.value) {
		navigation.navigate(`/pages/edit-health-record/edit-health-record?id=${profile.value.id}`)
	}
}

const deleteProfile = () => {
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这个健康档案吗？删除后无法恢复。',
		success: async (res) => {
			if (res.confirm) {
				try {
					await api.health.deleteHealthProfile(profile.value.id)
					
					uni.showToast({
						title: '删除成功',
						icon: 'success'
					})
					
					// 延迟返回，让用户看到成功提示
					setTimeout(() => {
						navigation.goBack()
					}, 1500)
					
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

// 生命周期
onLoad((options) => {
	console.log('健康档案详情页面onLoad参数:', options)
	
	if (options.id) {
		profileId.value = options.id
		loadProfileDetail(options.id)
	} else {
		uni.showToast({
			title: '档案ID缺失',
			icon: 'none'
		})
		navigation.goBack()
	}
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 加载状态 */
.loading-state {
	padding: 100rpx 40rpx;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: #999;
}

/* 档案容器 */
.profile-container {
	padding: 30rpx;
}

.info-section {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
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

.edit-btn {
	background-color: #27ae60;
	color: white;
	padding: 12rpx 24rpx;
	border-radius: 20rpx;
	font-size: 24rpx;
	border: none;
}

/* 信息网格 */
.info-grid {
	display: grid;
	grid-template-columns: 1fr 1fr;
	gap: 30rpx;
}

.info-item {
	display: flex;
	flex-direction: column;
}

.info-label {
	font-size: 24rpx;
	color: #666;
	margin-bottom: 10rpx;
}

.info-value {
	font-size: 28rpx;
	color: #333;
	font-weight: 500;
}

.info-value.score {
	color: #27ae60;
	font-weight: bold;
	font-size: 32rpx;
}

/* 完整信息项 */
.info-content {
	display: flex;
	flex-direction: column;
	gap: 30rpx;
}

.info-item-full {
	display: flex;
	flex-direction: column;
}

.info-item-full .info-label {
	font-size: 26rpx;
	color: #666;
	margin-bottom: 15rpx;
}

.info-item-full .info-value {
	font-size: 28rpx;
	color: #333;
	line-height: 1.6;
	min-height: 40rpx;
}

/* 健康建议 */
.suggestions {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.suggestion-item {
	display: flex;
	align-items: flex-start;
	gap: 20rpx;
	padding: 20rpx;
	background-color: #f8f9fa;
	border-radius: 12rpx;
}

.suggestion-icon {
	font-size: 32rpx;
	flex-shrink: 0;
}

.suggestion-text {
	font-size: 26rpx;
	color: #333;
	line-height: 1.5;
	flex: 1;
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

/* 操作按钮 */
.action-buttons {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background-color: white;
	padding: 20rpx 30rpx;
	display: flex;
	gap: 20rpx;
	box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.1);
}

.action-btn {
	flex: 1;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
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
</style>
