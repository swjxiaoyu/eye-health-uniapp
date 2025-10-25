<template>
	<view class="container">
		<!-- 页面标题 -->
		<view class="page-header">
			<text class="page-title">视力检测记录</text>
			<text class="add-btn" @click="addRecord">+ 添加记录</text>
		</view>
		
		<!-- 记录列表 -->
		<view v-if="records.length > 0" class="records-list">
			<view v-for="record in records" :key="record.id" class="record-item">
				<view class="record-header">
					<text class="test-type">{{ record.testType || '视力检测' }}</text>
					<text class="test-time">{{ formatTime(record.testTime) }}</text>
				</view>
				
				<view class="record-content">
					<view class="eye-results">
						<view class="eye-result">
							<text class="eye-label">左眼</text>
							<text class="eye-value">{{ record.leftEyeResult || '--' }}</text>
						</view>
						<view class="eye-result">
							<text class="eye-label">右眼</text>
							<text class="eye-value">{{ record.rightEyeResult || '--' }}</text>
						</view>
					</view>
					
					<view v-if="record.notes" class="notes">
						<text class="notes-label">备注：</text>
						<text class="notes-content">{{ record.notes }}</text>
					</view>
				</view>
				
				<view class="record-actions">
					<text class="edit-btn" @click="editRecord(record)">编辑</text>
					<text class="delete-btn" @click="deleteRecord(record.id)">删除</text>
				</view>
			</view>
		</view>
		
		<!-- 空状态 -->
		<view v-else class="empty-state">
			<text class="empty-icon">👁️</text>
			<text class="empty-text">暂无视力检测记录</text>
			<text class="empty-tip">点击右上角"添加记录"开始记录</text>
		</view>
		
		<!-- 添加/编辑记录弹窗 -->
		<view v-if="showAddModal || showEditModal" class="modal-overlay" @click="closeModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">{{ showEditModal ? '编辑记录' : '添加记录' }}</text>
					<text class="close-btn" @click="closeModal">×</text>
				</view>
				
				<view class="modal-body">
					<view class="form-item">
						<text class="form-label">检测类型</text>
						<view class="picker-input" @click="showTestTypePicker = true">
							{{ formData.testType || '请选择检测类型' }}
						</view>
					</view>
					
					<view class="form-item">
						<text class="form-label">左眼结果</text>
						<view class="picker-input" @click="showLeftEyePicker = true">
							{{ formData.leftEyeResult || '请选择左眼视力' }}
						</view>
					</view>
					
					<view class="form-item">
						<text class="form-label">右眼结果</text>
						<view class="picker-input" @click="showRightEyePicker = true">
							{{ formData.rightEyeResult || '请选择右眼视力' }}
						</view>
					</view>
					
					<view class="form-item">
						<text class="form-label">检测时间</text>
						<view class="picker-input" @click="showDatePicker = true">
							{{ formData.testTime || '请选择日期' }}
						</view>
					</view>
					
					<view class="form-item">
						<text class="form-label">备注</text>
						<textarea v-model="formData.notes" class="form-textarea" placeholder="可选，记录检测时的特殊情况"></textarea>
					</view>
				</view>
				
				<view class="modal-footer">
					<button class="cancel-btn" @click="closeModal">取消</button>
					<button class="confirm-btn" @click="saveRecord" :disabled="isSaving">
						{{ isSaving ? '保存中...' : '保存' }}
					</button>
				</view>
			</view>
		</view>
	</view>
	
	<!-- 检测类型选择器 -->
	<view v-if="showTestTypePicker" class="picker-overlay" @click="showTestTypePicker = false">
		<view class="picker-popup" @click.stop>
			<view class="picker-header">
				<text class="picker-title">选择检测类型</text>
				<text class="picker-close" @click="showTestTypePicker = false">×</text>
			</view>
			<view class="picker-list">
				<view v-for="(type, index) in testTypes" :key="index" 
					class="picker-item" 
					:class="{ active: formData.testType === type }"
					@click="selectTestType(type)">
					{{ type }}
				</view>
			</view>
		</view>
	</view>
	
	<!-- 左眼结果选择器 -->
	<view v-if="showLeftEyePicker" class="picker-overlay" @click="showLeftEyePicker = false">
		<view class="picker-popup" @click.stop>
			<view class="picker-header">
				<text class="picker-title">选择左眼视力</text>
				<text class="picker-close" @click="showLeftEyePicker = false">×</text>
			</view>
			<view class="picker-list">
				<view v-for="(level, index) in visionLevels" :key="index" 
					class="picker-item" 
					:class="{ active: formData.leftEyeResult === level }"
					@click="selectLeftEye(level)">
					{{ level }}
				</view>
			</view>
		</view>
	</view>
	
	<!-- 右眼结果选择器 -->
	<view v-if="showRightEyePicker" class="picker-overlay" @click="showRightEyePicker = false">
		<view class="picker-popup" @click.stop>
			<view class="picker-header">
				<text class="picker-title">选择右眼视力</text>
				<text class="picker-close" @click="showRightEyePicker = false">×</text>
			</view>
			<view class="picker-list">
				<view v-for="(level, index) in visionLevels" :key="index" 
					class="picker-item" 
					:class="{ active: formData.rightEyeResult === level }"
					@click="selectRightEye(level)">
					{{ level }}
				</view>
			</view>
		</view>
	</view>
	
	<!-- 日期选择器 -->
	<view v-if="showDatePicker" class="picker-overlay" @click="showDatePicker = false">
		<view class="picker-popup date-picker-popup" @click.stop>
			<view class="picker-header">
				<text class="picker-title">选择检测日期</text>
				<text class="picker-close" @click="showDatePicker = false">×</text>
			</view>
			<view class="date-picker-content">
				<view class="date-inputs">
					<view class="date-input-group year-group">
						<text class="date-label">年</text>
						<input v-model="selectedYear" type="number" class="date-input" placeholder="请输入年份" />
					</view>
					<view class="date-input-group">
						<text class="date-label">月</text>
						<input v-model="selectedMonth" type="number" class="date-input" placeholder="请输入月份" min="1" max="12" />
					</view>
					<view class="date-input-group">
						<text class="date-label">日</text>
						<input v-model="selectedDay" type="number" class="date-input" placeholder="请输入日期" min="1" max="31" />
					</view>
				</view>
				<view class="date-picker-actions">
					<button class="date-cancel-btn" @click="showDatePicker = false">取消</button>
					<button class="date-confirm-btn" @click="confirmDate">确定</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { api } from '@/utils/api.js'

// 响应式数据
const records = ref([])
const showAddModal = ref(false)
const showEditModal = ref(false)
const isSaving = ref(false)
const editingRecord = ref(null)

// 选择器弹窗状态
const showTestTypePicker = ref(false)
const showLeftEyePicker = ref(false)
const showRightEyePicker = ref(false)
const showDatePicker = ref(false)

// 日期选择器数据
const selectedYear = ref('')
const selectedMonth = ref('')
const selectedDay = ref('')

// 选择器数据
const testTypes = ref(['视力表检测', '电脑验光', '散瞳验光', '眼底检查', '眼压测量', '其他'])
const visionLevels = ref(['5.0', '4.9', '4.8', '4.7', '4.6', '4.5', '4.4', '4.3', '4.2', '4.1', '4.0', '3.9', '3.8', '3.7', '3.6', '3.5', '3.4', '3.3', '3.2', '3.1', '3.0', '2.9', '2.8', '2.7', '2.6', '2.5', '2.4', '2.3', '2.2', '2.1', '2.0', '1.9', '1.8', '1.7', '1.6', '1.5', '1.4', '1.3', '1.2', '1.1', '1.0', '0.9', '0.8', '0.7', '0.6', '0.5', '0.4', '0.3', '0.2', '0.1', '0.05'])

const formData = reactive({
	testType: '',
	leftEyeResult: '',
	rightEyeResult: '',
	testTime: '',
	notes: ''
})

// 加载视力检测记录
const loadRecords = async () => {
	try {
		const response = await api.health.getVisionTestRecords()
		records.value = response.data || []
		console.log('视力检测记录:', records.value)
	} catch (error) {
		console.error('加载视力检测记录失败:', error)
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	}
}

// 保存记录
const saveRecord = async () => {
	try {
		if (!formData.testType.trim()) {
			uni.showToast({ title: '请输入检测类型', icon: 'none' })
			return
		}
		
		isSaving.value = true
		
		// 获取健康档案ID
		let profileId = null
		if (!showEditModal.value) {
			// 添加模式需要获取健康档案ID
			const profilesResponse = await api.health.getHealthProfiles()
			const profiles = profilesResponse.data || []
			if (profiles.length > 0) {
				profileId = profiles[0].id // 使用第一个健康档案的ID
			} else {
				uni.showToast({
					title: '请先创建健康档案',
					icon: 'none'
				})
				return
			}
		}
		
		const data = {
			testType: formData.testType,
			leftEyeResult: formData.leftEyeResult,
			rightEyeResult: formData.rightEyeResult,
			testTime: formData.testTime,
			notes: formData.notes
		}
		
		// 如果是添加模式，添加健康档案ID
		if (profileId) {
			data.profileId = profileId
		}
		
		if (showEditModal.value && editingRecord.value) {
			await api.health.updateVisionTestRecord(editingRecord.value.id, data)
			uni.showToast({ title: '更新成功', icon: 'success' })
		} else {
			await api.health.addVisionTestRecord(data)
			uni.showToast({ title: '添加成功', icon: 'success' })
		}
		
		closeModal()
		await loadRecords()
		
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

// 编辑记录
const editRecord = (record) => {
	editingRecord.value = record
	formData.testType = record.testType || ''
	formData.leftEyeResult = record.leftEyeResult || ''
	formData.rightEyeResult = record.rightEyeResult || ''
	formData.testTime = record.testTime ? record.testTime.split('T')[0] : ''
	formData.notes = record.notes || ''
	
	// 初始化日期选择器数据
	if (formData.testTime) {
		const dateParts = formData.testTime.split('-')
		selectedYear.value = dateParts[0] || ''
		selectedMonth.value = dateParts[1] || ''
		selectedDay.value = dateParts[2] || ''
	} else {
		selectedYear.value = ''
		selectedMonth.value = ''
		selectedDay.value = ''
	}
	
	showEditModal.value = true
}

// 删除记录
const deleteRecord = (id) => {
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这条记录吗？',
		success: async (res) => {
			if (res.confirm) {
				try {
					await api.health.deleteVisionTestRecord(id)
					uni.showToast({ title: '删除成功', icon: 'success' })
					await loadRecords()
				} catch (error) {
					console.error('删除失败:', error)
					uni.showToast({
						title: '删除失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

// 关闭弹窗
const closeModal = () => {
	showAddModal.value = false
	showEditModal.value = false
	editingRecord.value = null
	showTestTypePicker.value = false
	showLeftEyePicker.value = false
	showRightEyePicker.value = false
	showDatePicker.value = false
	resetForm()
}

// 重置表单
const resetForm = () => {
	formData.testType = ''
	formData.leftEyeResult = ''
	formData.rightEyeResult = ''
	formData.testTime = ''
	formData.notes = ''
	
	// 重置日期选择器数据
	selectedYear.value = ''
	selectedMonth.value = ''
	selectedDay.value = ''
}

// 添加记录
const addRecord = () => {
	resetForm()
	// 设置默认日期为今天
	const today = new Date()
	selectedYear.value = today.getFullYear().toString()
	selectedMonth.value = (today.getMonth() + 1).toString()
	selectedDay.value = today.getDate().toString()
	
	// 检查是否有健康档案，如果没有则先创建
	checkAndCreateHealthProfile()
}

// 检查并创建健康档案
const checkAndCreateHealthProfile = async () => {
	try {
		// 先获取用户的健康档案列表
		const response = await api.health.getHealthProfiles()
		const profiles = response.data || []
		
		if (profiles.length === 0) {
			// 没有健康档案，需要先创建
			uni.showModal({
				title: '提示',
				content: '您还没有健康档案，需要先创建健康档案才能添加视力检测记录。是否现在创建？',
				success: async (res) => {
					if (res.confirm) {
						await createHealthProfile()
					}
				}
			})
		} else {
			// 有健康档案，直接打开添加记录弹窗
			showAddModal.value = true
		}
	} catch (error) {
		console.error('获取健康档案失败:', error)
		uni.showToast({
			title: '获取健康档案失败',
			icon: 'none'
		})
	}
}

// 创建健康档案
const createHealthProfile = async () => {
	try {
		// 获取用户信息
		const userInfo = uni.getStorageSync('userInfo')
		if (!userInfo) {
			uni.showToast({
				title: '请先登录',
				icon: 'none'
			})
			return
		}
		
		// 创建基础健康档案
		const profileData = {
			name: `${userInfo.nickname || '用户'}的健康档案`,
			age: 25, // 默认年龄，用户可以后续修改
			gender: 0, // 0-未知，1-男，2-女
			height: 170, // 默认身高
			weight: 65, // 默认体重
			leftEyeVision: '5.0', // 默认左眼视力
			rightEyeVision: '5.0', // 默认右眼视力
			eyePressure: '正常', // 默认眼压
			eyeDiseases: '无', // 默认眼部疾病史
			medications: '无', // 默认用药情况
			allergies: '无', // 默认过敏史
			notes: '系统自动创建的基础健康档案'
		}
		
		const response = await api.health.createHealthProfile(profileData)
		uni.showToast({
			title: '健康档案创建成功',
			icon: 'success'
		})
		
		// 创建成功后，打开添加记录弹窗
		showAddModal.value = true
		
	} catch (error) {
		console.error('创建健康档案失败:', error)
		uni.showToast({
			title: '创建健康档案失败',
			icon: 'none'
		})
	}
}

// 检测类型选择
const selectTestType = (type) => {
	formData.testType = type
	showTestTypePicker.value = false
}

// 左眼结果选择
const selectLeftEye = (level) => {
	formData.leftEyeResult = level
	showLeftEyePicker.value = false
}

// 右眼结果选择
const selectRightEye = (level) => {
	formData.rightEyeResult = level
	showRightEyePicker.value = false
}

// 日期选择确认
const confirmDate = () => {
	if (!selectedYear.value || !selectedMonth.value || !selectedDay.value) {
		uni.showToast({
			title: '请填写完整的日期',
			icon: 'none'
		})
		return
	}
	
	// 验证日期有效性
	const year = parseInt(selectedYear.value)
	const month = parseInt(selectedMonth.value)
	const day = parseInt(selectedDay.value)
	
	if (year < 1900 || year > 2100) {
		uni.showToast({
			title: '年份范围：1900-2100',
			icon: 'none'
		})
		return
	}
	
	if (month < 1 || month > 12) {
		uni.showToast({
			title: '月份范围：1-12',
			icon: 'none'
		})
		return
	}
	
	if (day < 1 || day > 31) {
		uni.showToast({
			title: '日期范围：1-31',
			icon: 'none'
		})
		return
	}
	
	// 检查日期是否有效
	const date = new Date(year, month - 1, day)
	if (date.getFullYear() !== year || date.getMonth() !== month - 1 || date.getDate() !== day) {
		uni.showToast({
			title: '日期无效',
			icon: 'none'
		})
		return
	}
	
	// 格式化日期为 LocalDateTime 格式 (ISO 8601)
	const formattedDate = `${year}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}T00:00:00`
	formData.testTime = formattedDate
	showDatePicker.value = false
}

// 格式化时间
const formatTime = (timeStr) => {
	if (!timeStr) return '--'
	const date = new Date(timeStr)
	return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 生命周期
onMounted(() => {
	loadRecords()
})
</script>

<style scoped>
/* 全局picker样式 - 确保选择器在弹窗之上 */
:deep(.uni-picker) {
	z-index: 1002 !important;
}

:deep(.uni-picker-view) {
	z-index: 1002 !important;
}

:deep(.uni-picker-view-column) {
	z-index: 1002 !important;
}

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
	padding: 20rpx 0;
	margin-bottom: 20rpx;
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

/* 记录列表 */
.records-list {
	display: flex;
	flex-direction: column;
	gap: 20rpx;
}

.record-item {
	background-color: white;
	border-radius: 20rpx;
	padding: 30rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.record-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.test-type {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.test-time {
	font-size: 24rpx;
	color: #666;
}

.record-content {
	margin-bottom: 20rpx;
}

.eye-results {
	display: flex;
	gap: 40rpx;
	margin-bottom: 20rpx;
}

.eye-result {
	display: flex;
	flex-direction: column;
	align-items: center;
	flex: 1;
}

.eye-label {
	font-size: 24rpx;
	color: #666;
	margin-bottom: 8rpx;
}

.eye-value {
	font-size: 32rpx;
	font-weight: bold;
	color: #27ae60;
}

.notes {
	background-color: #f8f9fa;
	padding: 20rpx;
	border-radius: 10rpx;
}

.notes-label {
	font-size: 24rpx;
	color: #666;
	margin-right: 10rpx;
}

.notes-content {
	font-size: 26rpx;
	color: #333;
}

.record-actions {
	display: flex;
	gap: 20rpx;
	justify-content: flex-end;
}

.edit-btn, .delete-btn {
	font-size: 26rpx;
	padding: 10rpx 20rpx;
	border-radius: 15rpx;
}

.edit-btn {
	color: #3498db;
	background-color: #ecf0f1;
}

.delete-btn {
	color: #e74c3c;
	background-color: #fadbd8;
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
	font-size: 120rpx;
	margin-bottom: 30rpx;
}

.empty-text {
	font-size: 32rpx;
	color: #666;
	margin-bottom: 20rpx;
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
	position: relative;
	z-index: 1000;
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

.form-textarea {
	height: 120rpx;
	resize: none;
}

.picker-input {
	padding: 20rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	font-size: 26rpx;
	color: #333;
}

.modal-footer {
	display: flex;
	gap: 20rpx;
	padding: 30rpx;
	border-top: 2rpx solid #f0f0f0;
}

.cancel-btn, .confirm-btn {
	flex: 1;
	padding: 20rpx;
	border-radius: 10rpx;
	font-size: 28rpx;
	border: none;
}

.cancel-btn {
	background-color: #ecf0f1;
	color: #666;
}

.confirm-btn {
	background-color: #27ae60;
	color: white;
}

.confirm-btn:disabled {
	background-color: #bdc3c7;
}

/* 自定义选择器弹窗样式 */
.picker-overlay {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	z-index: 2000;
	display: flex;
	align-items: center;
	justify-content: center;
}

.picker-popup {
	background-color: white;
	border-radius: 20rpx;
	width: 80%;
	max-width: 500rpx;
	max-height: 60vh;
	overflow: hidden;
}

.picker-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	border-bottom: 2rpx solid #f0f0f0;
	background-color: #f8f8f8;
}

.picker-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.picker-close {
	font-size: 40rpx;
	color: #999;
	padding: 10rpx;
}

.picker-list {
	max-height: 400rpx;
	overflow-y: auto;
}

.picker-item {
	padding: 25rpx 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	font-size: 28rpx;
	color: #333;
	transition: background-color 0.2s;
}

.picker-item:last-child {
	border-bottom: none;
}

.picker-item.active {
	background-color: #e8f5e8;
	color: #27ae60;
	font-weight: bold;
}

.picker-item:active {
	background-color: #f0f0f0;
}

/* 日期选择器样式 */
.date-picker-popup {
	width: 90%;
	max-width: 500rpx;
}

.date-picker-content {
	padding: 30rpx;
}

.date-inputs {
	display: flex;
	justify-content: space-between;
	gap: 20rpx;
	margin-bottom: 50rpx;
	padding: 20rpx;
	background-color: #f9f9f9;
	border-radius: 15rpx;
}

.date-input-group {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	position: relative;
	padding: 10rpx;
	border-radius: 10rpx;
	background-color: white;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.date-input-group.year-group {
	flex: 1.3;
	min-width: 150rpx;
}

.date-input-group.year-group .date-input {
	font-size: 30rpx;
	padding: 20rpx 10rpx;
}

.date-label {
	font-size: 28rpx;
	font-weight: bold;
	color: #27ae60;
	margin-bottom: 15rpx;
	text-align: center;
}

.date-input {
	width: 100%;
	padding: 20rpx 15rpx;
	border: 2rpx solid #27ae60;
	border-radius: 10rpx;
	font-size: 32rpx;
	font-weight: bold;
	text-align: center;
	box-sizing: border-box;
	background-color: #f8fff8;
	color: #333;
	min-height: 80rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.date-input::placeholder {
	color: #999;
	font-size: 28rpx;
	font-weight: normal;
	opacity: 0.8;
}

.date-picker-actions {
	display: flex;
	justify-content: space-between;
	gap: 20rpx;
}

.date-cancel-btn {
	flex: 1;
	padding: 20rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	background-color: white;
	color: #666;
	font-size: 28rpx;
	text-align: center;
}

.date-confirm-btn {
	flex: 1;
	padding: 20rpx;
	border: none;
	border-radius: 10rpx;
	background-color: #27ae60;
	color: white;
	font-size: 28rpx;
	text-align: center;
}
</style>
