<template>
	<view class="container">
		<!-- 表单 -->
		<view class="form-container">
			<view class="form-item">
				<text class="form-label">档案名称 *</text>
				<textarea 
					v-model="form.name" 
					placeholder="请输入档案名称" 
					class="form-textarea"
					maxlength="50"
					:auto-height="true"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">年龄 *</text>
				<picker 
					mode="selector" 
					:value="ageIndex" 
					:range="ageRange"
					@change="onAgeChange"
					class="picker-wrapper"
				>
					<view class="picker-display">
						<text class="picker-text">{{ form.age || '请选择年龄' }}</text>
						<text class="picker-arrow">▼</text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">性别 *</text>
				<view class="gender-selector">
					<view 
						:class="['gender-option', { active: form.gender === 1 }]"
						@click="form.gender = 1"
					>
						<text class="gender-text">男</text>
					</view>
					<view 
						:class="['gender-option', { active: form.gender === 2 }]"
						@click="form.gender = 2"
					>
						<text class="gender-text">女</text>
					</view>
				</view>
			</view>
			
			<view class="form-item">
				<text class="form-label">身高 (cm)</text>
				<picker 
					mode="selector" 
					:value="heightIndex" 
					:range="heightRange"
					@change="onHeightChange"
					class="picker-wrapper"
				>
					<view class="picker-display">
						<text class="picker-text">{{ form.height || '请选择身高' }}</text>
						<text class="picker-arrow">▼</text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">体重 (kg)</text>
				<picker 
					mode="selector" 
					:value="weightIndex" 
					:range="weightRange"
					@change="onWeightChange"
					class="picker-wrapper"
				>
					<view class="picker-display">
						<text class="picker-text">{{ form.weight || '请选择体重' }}</text>
						<text class="picker-arrow">▼</text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">左眼视力</text>
				<picker 
					mode="selector" 
					:value="leftEyeIndex" 
					:range="visionRange"
					@change="onLeftEyeChange"
					class="picker-wrapper"
				>
					<view class="picker-display">
						<text class="picker-text">{{ form.leftEyeVision || '请选择左眼视力' }}</text>
						<text class="picker-arrow">▼</text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">右眼视力</text>
				<picker 
					mode="selector" 
					:value="rightEyeIndex" 
					:range="visionRange"
					@change="onRightEyeChange"
					class="picker-wrapper"
				>
					<view class="picker-display">
						<text class="picker-text">{{ form.rightEyeVision || '请选择右眼视力' }}</text>
						<text class="picker-arrow">▼</text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">眼压 (mmHg)</text>
				<picker 
					mode="selector" 
					:value="eyePressureIndex" 
					:range="eyePressureRange"
					@change="onEyePressureChange"
					class="picker-wrapper"
				>
					<view class="picker-display">
						<text class="picker-text">{{ form.eyePressure || '请选择眼压' }}</text>
						<text class="picker-arrow">▼</text>
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<text class="form-label">眼部疾病史</text>
				<textarea 
					v-model="form.eyeDiseases" 
					placeholder="请输入眼部疾病史（如有）" 
					class="form-textarea"
					maxlength="200"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">用药情况</text>
				<textarea 
					v-model="form.medications" 
					placeholder="请输入用药情况（如有）" 
					class="form-textarea"
					maxlength="200"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">过敏史</text>
				<textarea 
					v-model="form.allergies" 
					placeholder="请输入过敏史（如有）" 
					class="form-textarea"
					maxlength="200"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">备注</text>
				<textarea 
					v-model="form.notes" 
					placeholder="请输入备注信息" 
					class="form-textarea"
					maxlength="300"
				/>
			</view>
		</view>

		<!-- 保存按钮 -->
		<view class="save-btn" @click="saveProfile">
			<text class="save-btn-text">保存档案</text>
		</view>
	</view>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const form = reactive({
	name: '',
	age: '',
	gender: 0,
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

// Picker相关数据
const ageIndex = ref(0)
const heightIndex = ref(0)
const weightIndex = ref(0)
const leftEyeIndex = ref(0)
const rightEyeIndex = ref(0)
const eyePressureIndex = ref(0)

// 年龄范围 (1-120岁)
const ageRange = ref([])
for (let i = 1; i <= 120; i++) {
	ageRange.value.push(i + '岁')
}

// 身高范围 (100-220cm)
const heightRange = ref([])
for (let i = 100; i <= 220; i++) {
	heightRange.value.push(i + 'cm')
}

// 体重范围 (20-200kg)
const weightRange = ref([])
for (let i = 20; i <= 200; i++) {
	weightRange.value.push(i + 'kg')
}

// 视力范围
const visionRange = ref([
	'0.1', '0.2', '0.3', '0.4', '0.5', '0.6', '0.7', '0.8', '0.9', '1.0',
	'1.1', '1.2', '1.3', '1.4', '1.5', '1.6', '1.7', '1.8', '1.9', '2.0'
])

// 眼压范围 (8-30mmHg)
const eyePressureRange = ref([])
for (let i = 8; i <= 30; i++) {
	eyePressureRange.value.push(i + 'mmHg')
}

// Picker事件处理
const onAgeChange = (e) => {
	ageIndex.value = e.detail.value
	form.age = ageRange.value[e.detail.value].replace('岁', '')
}

const onHeightChange = (e) => {
	heightIndex.value = e.detail.value
	form.height = heightRange.value[e.detail.value].replace('cm', '')
}

const onWeightChange = (e) => {
	weightIndex.value = e.detail.value
	form.weight = weightRange.value[e.detail.value].replace('kg', '')
}

const onLeftEyeChange = (e) => {
	leftEyeIndex.value = e.detail.value
	form.leftEyeVision = visionRange.value[e.detail.value]
}

const onRightEyeChange = (e) => {
	rightEyeIndex.value = e.detail.value
	form.rightEyeVision = visionRange.value[e.detail.value]
}

const onEyePressureChange = (e) => {
	eyePressureIndex.value = e.detail.value
	form.eyePressure = eyePressureRange.value[e.detail.value].replace('mmHg', '')
}

// 表单验证
const validateForm = () => {
	if (!form.name.trim()) {
		uni.showToast({
			title: '请输入档案名称',
			icon: 'none'
		})
		return false
	}
	
	if (!form.age || form.age < 1 || form.age > 120) {
		uni.showToast({
			title: '请输入正确的年龄',
			icon: 'none'
		})
		return false
	}
	
	if (form.gender === 0) {
		uni.showToast({
			title: '请选择性别',
			icon: 'none'
		})
		return false
	}
	
	return true
}

// 保存档案
const saveProfile = async () => {
	if (!validateForm()) {
		return
	}
	
	try {
		const profileData = {
			name: form.name.trim(),
			age: parseInt(form.age),
			gender: form.gender,
			height: form.height ? parseFloat(form.height) : null,
			weight: form.weight ? parseFloat(form.weight) : null,
			leftEyeVision: form.leftEyeVision ? parseFloat(form.leftEyeVision) : null,
			rightEyeVision: form.rightEyeVision ? parseFloat(form.rightEyeVision) : null,
			eyePressure: form.eyePressure ? parseFloat(form.eyePressure) : null,
			eyeDiseases: form.eyeDiseases.trim() || null,
			medications: form.medications.trim() || null,
			allergies: form.allergies.trim() || null,
			notes: form.notes.trim() || null
		}
		
		await api.health.createHealthProfile(profileData)
		
		uni.showToast({
			title: '保存成功',
			icon: 'success'
		})
		
		setTimeout(() => {
			navigation.goBack()
		}, 1500)
		
	} catch (error) {
		console.error('保存健康档案失败:', error)
		uni.showToast({
			title: error.message || '保存失败，请重试',
			icon: 'none'
		})
	}
}

// 生命周期
onMounted(() => {
	console.log('添加健康档案页面已挂载')
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 100rpx;
}

/* 表单样式 */
.form-container {
	padding: 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
}

.form-item {
	margin-bottom: 40rpx;
}

.form-item:last-child {
	margin-bottom: 0;
}

.form-label {
	font-size: 28rpx;
	color: #333;
	margin-bottom: 20rpx;
	display: block;
	font-weight: 500;
}

/* 输入框样式 */
.form-input {
	width: 100%;
	padding: 24rpx 30rpx;
	background-color: #ffffff;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
}

.form-input:focus {
	border-color: #27ae60;
	background-color: #ffffff;
}

/* Picker样式 */
.picker-wrapper {
	width: 100%;
}

.picker-display {
	width: 100%;
	padding: 24rpx 30rpx;
	background-color: #ffffff;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	font-size: 28rpx;
	color: #333;
	box-sizing: border-box;
	display: flex;
	justify-content: space-between;
	align-items: center;
}

.picker-text {
	flex: 1;
	color: #333;
}

.picker-text:empty::before {
	content: attr(placeholder);
	color: #999;
}

.picker-arrow {
	color: #999;
	font-size: 24rpx;
}

/* 文本域样式 */
.form-textarea {
	width: 100%;
	padding: 24rpx 30rpx;
	background-color: #ffffff;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	font-size: 28rpx;
	color: #333;
	min-height: 120rpx;
	box-sizing: border-box;
}

.form-textarea:focus {
	border-color: #27ae60;
	background-color: #ffffff;
}

/* 档案名称特殊样式 - 单行显示 */
.form-item:first-child .form-textarea {
	min-height: 80rpx;
	max-height: 80rpx;
	overflow: hidden;
}

/* 性别选择器 */
.gender-selector {
	display: flex;
	gap: 20rpx;
}

.gender-option {
	flex: 1;
	padding: 24rpx;
	background-color: #f8f9fa;
	border-radius: 12rpx;
	border: 2rpx solid #e9ecef;
	text-align: center;
	cursor: pointer;
	transition: all 0.3s ease;
}

.gender-option.active {
	background-color: #27ae60;
	border-color: #27ae60;
}

.gender-text {
	font-size: 28rpx;
	color: #666;
	transition: color 0.3s ease;
}

.gender-option.active .gender-text {
	color: white;
}

/* 保存按钮 */
.save-btn {
	margin: 40rpx 30rpx;
	background-color: #27ae60;
	border-radius: 50rpx;
	padding: 30rpx;
	text-align: center;
	cursor: pointer;
	transition: background-color 0.3s ease;
}

.save-btn:hover {
	background-color: #229954;
}

.save-btn-text {
	font-size: 32rpx;
	color: white;
	font-weight: bold;
}
</style>
