<template>
	<view class="container">
		<!-- 页面标题 -->
		<view class="page-header">
			<text class="page-title">健康档案</text>
			<text class="add-btn" @click="addProfile">+ 添加档案</text>
		</view>
		
		<!-- 档案列表 -->
		<view v-if="profiles.length > 0" class="profiles-list">
			<view v-for="profile in profiles" :key="profile.id" class="profile-item">
				<view class="profile-header">
					<text class="profile-name">{{ profile.name }}</text>
					<text class="profile-time">{{ formatTime(profile.createdTime) }}</text>
				</view>
				<view class="profile-content">
					<view class="profile-info">
						<text class="info-item">年龄: {{ profile.age || '--' }}</text>
						<text class="info-item">性别: {{ getGenderText(profile.gender) }}</text>
						<text class="info-item">身高: {{ profile.height || '--' }}cm</text>
						<text class="info-item">体重: {{ profile.weight || '--' }}kg</text>
					</view>
					<view class="vision-info">
						<text class="vision-item">左眼视力: {{ profile.leftEyeVision || '--' }}</text>
						<text class="vision-item">右眼视力: {{ profile.rightEyeVision || '--' }}</text>
						<text class="vision-item">眼压: {{ profile.eyePressure || '--' }}</text>
					</view>
				</view>
				<view class="profile-actions">
					<button class="action-btn edit-btn" @click="editProfile(profile)">编辑</button>
					<button class="action-btn view-btn" @click="viewProfile(profile)">查看</button>
					<button class="action-btn delete-btn" @click="deleteProfile(profile.id)">删除</button>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view v-else class="empty-box">
			<text class="empty-icon">📋</text>
			<text class="empty-text">暂无健康档案</text>
			<text class="empty-tip">点击右上角"添加档案"开始创建</text>
		</view>
		
		<!-- 添加/编辑档案弹窗 -->
		<view v-if="showAddModal || showEditModal" class="modal-overlay" @click="closeModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">{{ showEditModal ? '编辑档案' : '添加档案' }}</text>
					<text class="close-btn" @click="closeModal">×</text>
				</view>
				
				<view class="modal-body">
					<view class="form-item">
						<text class="form-label">档案名称</text>
						<input v-model="formData.name" class="form-input" placeholder="请输入档案名称" />
					</view>
					
					<view class="form-item">
						<text class="form-label">年龄</text>
						<input v-model="formData.age" type="number" class="form-input" placeholder="请输入年龄" />
					</view>
					
					<view class="form-item">
						<text class="form-label">性别</text>
						<picker mode="selector" :value="genderIndex" :range="genders" @change="onGenderChange">
							<view class="picker-input">{{ formData.genderText || '请选择性别' }}</view>
						</picker>
					</view>
					
					<view class="form-item">
						<text class="form-label">身高(cm)</text>
						<input v-model="formData.height" type="number" class="form-input" placeholder="请输入身高" />
					</view>
					
					<view class="form-item">
						<text class="form-label">体重(kg)</text>
						<input v-model="formData.weight" type="number" class="form-input" placeholder="请输入体重" />
					</view>
					
					<view class="form-item">
						<text class="form-label">左眼视力</text>
						<input v-model="formData.leftEyeVision" class="form-input" placeholder="如：5.0" />
					</view>
					
					<view class="form-item">
						<text class="form-label">右眼视力</text>
						<input v-model="formData.rightEyeVision" class="form-input" placeholder="如：5.0" />
					</view>
					
					<view class="form-item">
						<text class="form-label">眼压</text>
						<input v-model="formData.eyePressure" class="form-input" placeholder="如：正常" />
					</view>
					
					<view class="form-item">
						<text class="form-label">眼部疾病史</text>
						<textarea v-model="formData.eyeDiseases" class="form-textarea" placeholder="请输入眼部疾病史"></textarea>
					</view>
					
					<view class="form-item">
						<text class="form-label">用药情况</text>
						<textarea v-model="formData.medications" class="form-textarea" placeholder="请输入用药情况"></textarea>
					</view>
					
					<view class="form-item">
						<text class="form-label">过敏史</text>
						<textarea v-model="formData.allergies" class="form-textarea" placeholder="请输入过敏史"></textarea>
					</view>
					
					<view class="form-item">
						<text class="form-label">备注</text>
						<textarea v-model="formData.notes" class="form-textarea" placeholder="请输入备注"></textarea>
					</view>
				</view>
				
				<view class="modal-footer">
					<button class="cancel-btn" @click="closeModal">取消</button>
					<button class="confirm-btn" @click="saveProfile" :disabled="isSaving">
						{{ isSaving ? '保存中...' : '保存' }}
					</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { api } from '@/utils/api.js'
import { checkLoginAndRedirect } from '@/utils/auth.js'

// 响应式数据
const profiles = ref([])
const showAddModal = ref(false)
const showEditModal = ref(false)
const isSaving = ref(false)
const editingProfile = ref(null)

// 性别选择器
const genders = ref(['未知', '男', '女'])
const genderIndex = ref(0)

const formData = reactive({
	name: '',
	age: '',
	gender: 0,
	genderText: '',
	height: '',
	weight: '',
	leftEyeVision: '',
	rightEyeVision: '',
	eyePressure: '',
	eyeDiseases: '',
	medications: '',
	allergies: '',
	notes: ''
})

// 加载健康档案列表
const loadProfiles = async () => {
	try {
		const response = await api.health.getHealthProfiles()
		profiles.value = response.data || []
		console.log('健康档案加载成功:', profiles.value)
	} catch (error) {
		console.error('加载健康档案失败:', error)
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	}
}

// 添加档案
const addProfile = () => {
	resetForm()
	showAddModal.value = true
}

// 编辑档案
const editProfile = (profile) => {
	editingProfile.value = profile
	formData.name = profile.name || ''
	formData.age = profile.age || ''
	formData.gender = profile.gender || 0
	formData.genderText = getGenderText(profile.gender)
	formData.height = profile.height || ''
	formData.weight = profile.weight || ''
	formData.leftEyeVision = profile.leftEyeVision || ''
	formData.rightEyeVision = profile.rightEyeVision || ''
	formData.eyePressure = profile.eyePressure || ''
	formData.eyeDiseases = profile.eyeDiseases || ''
	formData.medications = profile.medications || ''
	formData.allergies = profile.allergies || ''
	formData.notes = profile.notes || ''
	
	// 设置性别选择器索引
	genderIndex.value = profile.gender || 0
	
	showEditModal.value = true
}

// 查看档案
const viewProfile = (profile) => {
	uni.navigateTo({
		url: `/pages/health-profile-detail/health-profile-detail?id=${profile.id}`
	})
}

// 删除档案
const deleteProfile = (id) => {
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这个健康档案吗？删除后无法恢复。',
		success: async (res) => {
			if (res.confirm) {
				try {
					await api.health.deleteHealthProfile(id)
					uni.showToast({ title: '删除成功', icon: 'success' })
					loadProfiles()
				} catch (error) {
					console.error('删除档案失败:', error)
					uni.showToast({
						title: '删除失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

// 保存档案
const saveProfile = async () => {
	try {
		if (!formData.name.trim()) {
			uni.showToast({ title: '请输入档案名称', icon: 'none' })
			return
		}
		
		isSaving.value = true
		
		const data = {
			name: formData.name,
			age: formData.age ? parseInt(formData.age) : null,
			gender: formData.gender,
			height: formData.height ? parseFloat(formData.height) : null,
			weight: formData.weight ? parseFloat(formData.weight) : null,
			leftEyeVision: formData.leftEyeVision,
			rightEyeVision: formData.rightEyeVision,
			eyePressure: formData.eyePressure,
			eyeDiseases: formData.eyeDiseases,
			medications: formData.medications,
			allergies: formData.allergies,
			notes: formData.notes
		}
		
		if (showEditModal.value && editingProfile.value) {
			await api.health.updateHealthProfile(editingProfile.value.id, data)
			uni.showToast({ title: '更新成功', icon: 'success' })
		} else {
			await api.health.createHealthProfile(data)
			uni.showToast({ title: '添加成功', icon: 'success' })
		}
		
		closeModal()
		await loadProfiles()
		
	} catch (error) {
		console.error('保存失败:', error)
		uni.showToast({
			title: '保存失败，请重试',
			icon: 'none'
		})
	} finally {
		isSaving.value = false
	}
}

// 关闭弹窗
const closeModal = () => {
	showAddModal.value = false
	showEditModal.value = false
	editingProfile.value = null
	resetForm()
}

// 重置表单
const resetForm = () => {
	formData.name = ''
	formData.age = ''
	formData.gender = 0
	formData.genderText = ''
	formData.height = ''
	formData.weight = ''
	formData.leftEyeVision = ''
	formData.rightEyeVision = ''
	formData.eyePressure = ''
	formData.eyeDiseases = ''
	formData.medications = ''
	formData.allergies = ''
	formData.notes = ''
	genderIndex.value = 0
}

// 性别选择
const onGenderChange = (e) => {
	genderIndex.value = e.detail.value
	formData.gender = parseInt(e.detail.value)
	formData.genderText = genders.value[e.detail.value]
}

// 获取性别文本
const getGenderText = (gender) => {
	const genderMap = { 0: '未知', 1: '男', 2: '女' }
	return genderMap[gender] || '未知'
}

// 格式化时间
const formatTime = (timeStr) => {
	if (!timeStr) return '--'
	const date = new Date(timeStr)
	return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 生命周期
onMounted(() => {
	// 检查登录状态
	if (!checkLoginAndRedirect()) {
		// 未登录，会跳转到登录页
		return
	}
	
	loadProfiles()
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding: 20rpx;
}

/* 页面标题 */
.page-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 30rpx;
}

.page-title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
}

.add-btn {
	font-size: 28rpx;
	color: #27ae60;
	padding: 10rpx 20rpx;
	border: 2rpx solid #27ae60;
	border-radius: 20rpx;
}

/* 档案列表 */
.profiles-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.profile-item {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.profile-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.profile-name {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.profile-time {
	font-size: 24rpx;
	color: #666;
}

.profile-content {
	margin-bottom: 20rpx;
}

.profile-info {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
	margin-bottom: 15rpx;
}

.info-item {
	font-size: 26rpx;
	color: #666;
}

.vision-info {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.vision-item {
	font-size: 26rpx;
	color: #27ae60;
	font-weight: 500;
}

.profile-actions {
	display: flex;
	justify-content: flex-end;
	gap: 20rpx;
	margin-top: 30rpx;
	padding-top: 20rpx;
	border-top: 1rpx solid #eee;
}

.action-btn {
	padding: 12rpx 30rpx;
	border-radius: 40rpx;
	font-size: 26rpx;
	text-align: center;
	line-height: 1;
	border: none;
	outline: none;
}

.edit-btn {
	background-color: #e0f7fa;
	color: #00bcd4;
}

.view-btn {
	background-color: #e8f5e8;
	color: #27ae60;
}

.delete-btn {
	background-color: #ffebee;
	color: #f44336;
}

/* 空状态 */
.empty-box {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 100rpx 0;
	background-color: #ffffff;
	margin: 20rpx;
	border-radius: 16rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.empty-icon {
	font-size: 120rpx;
	margin-bottom: 20rpx;
}

.empty-text {
	font-size: 32rpx;
	color: #999;
	margin-bottom: 10rpx;
}

.empty-tip {
	font-size: 24rpx;
	color: #999;
}

/* 弹窗样式 */
.modal-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	z-index: 1000;
	display: flex;
	align-items: center;
	justify-content: center;
}

.modal-content {
	background-color: white;
	border-radius: 20rpx;
	width: 90%;
	max-width: 600rpx;
	max-height: 80vh;
	overflow-y: auto;
}

.modal-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	border-bottom: 2rpx solid #f0f0f0;
}

.modal-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.close-btn {
	font-size: 40rpx;
	color: #999;
}

.modal-body {
	padding: 30rpx;
}

.form-item {
	margin-bottom: 30rpx;
}

.form-label {
	display: block;
	font-size: 28rpx;
	color: #333;
	margin-bottom: 15rpx;
}

.form-input, .form-textarea {
	width: 100%;
	padding: 20rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	font-size: 26rpx;
	box-sizing: border-box;
}

.form-textarea {
	height: 120rpx;
	resize: none;
}

.picker-input {
	width: 100%;
	padding: 20rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	font-size: 26rpx;
	box-sizing: border-box;
	background-color: white;
	color: #333;
	position: relative;
	z-index: 1001;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.picker-input::after {
	content: '▼';
	color: #999;
	font-size: 20rpx;
	margin-left: 10rpx;
}

.modal-footer {
	display: flex;
	justify-content: space-between;
	gap: 20rpx;
	padding: 30rpx;
	border-top: 2rpx solid #f0f0f0;
}

.cancel-btn {
	flex: 1;
	padding: 20rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	background-color: white;
	color: #666;
	font-size: 28rpx;
	text-align: center;
}

.confirm-btn {
	flex: 1;
	padding: 20rpx;
	border: none;
	border-radius: 10rpx;
	background-color: #27ae60;
	color: white;
	font-size: 28rpx;
	text-align: center;
}

.confirm-btn:disabled {
	background-color: #bdc3c7;
}
</style>
