<template>
	<view class="container">
		<view class="form-container">
			<view class="form-item">
				<text class="form-label">档案名称 *</text>
				<textarea v-model="form.name" placeholder="请输入档案名称" class="form-textarea" maxlength="50" />
			</view>
			<view class="form-item">
				<text class="form-label">年龄 *</text>
				<input v-model="form.age" placeholder="请输入年龄" class="form-input" type="number" />
			</view>
			<view class="form-item">
				<text class="form-label">性别 *</text>
				<view class="gender-selector">
					<view :class="['gender-option', { active: form.gender === 1 }]" @click="form.gender = 1">
						<text class="gender-text">男</text>
					</view>
					<view :class="['gender-option', { active: form.gender === 2 }]" @click="form.gender = 2">
						<text class="gender-text">女</text>
					</view>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">身高 (cm)</text>
				<input v-model="form.height" placeholder="请输入身高" class="form-input" type="digit" />
			</view>
			<view class="form-item">
				<text class="form-label">体重 (kg)</text>
				<input v-model="form.weight" placeholder="请输入体重" class="form-input" type="digit" />
			</view>
			<view class="form-item">
				<text class="form-label">左眼视力</text>
				<input v-model="form.leftEyeVision" placeholder="例如：1.0" class="form-input" type="digit" />
			</view>
			<view class="form-item">
				<text class="form-label">右眼视力</text>
				<input v-model="form.rightEyeVision" placeholder="例如：1.0" class="form-input" type="digit" />
			</view>
			<view class="form-item">
				<text class="form-label">眼压 (mmHg)</text>
				<input v-model="form.eyePressure" placeholder="例如：15" class="form-input" type="digit" />
			</view>
			<view class="form-item">
				<text class="form-label">眼部疾病史</text>
				<textarea v-model="form.eyeDiseases" placeholder="请输入眼部疾病史（如有）" class="form-textarea" maxlength="200" />
			</view>
			<view class="form-item">
				<text class="form-label">用药情况</text>
				<textarea v-model="form.medications" placeholder="请输入用药情况（如有）" class="form-textarea" maxlength="200" />
			</view>
			<view class="form-item">
				<text class="form-label">过敏史</text>
				<textarea v-model="form.allergies" placeholder="请输入过敏史（如有）" class="form-textarea" maxlength="200" />
			</view>
			<view class="form-item">
				<text class="form-label">备注</text>
				<textarea v-model="form.notes" placeholder="请输入备注信息" class="form-textarea" maxlength="300" />
			</view>
		</view>
		<!-- 区块链信息提示 -->
		<view class="blockchain-info">
			<text class="info-icon">🔗</text>
			<text class="info-text">数据将保存到区块链并自动同步到数据库</text>
		</view>

		<view class="save-btn" @click="saveProfile" :class="{ disabled: isSaving }">
			<text class="save-btn-text">{{ isSaving ? '保存中...' : '保存到区块链' }}</text>
		</view>
	</view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
import { connectWallet, storeHealthDataOnChain } from '@/utils/blockchain.js'

const form = reactive({
	name: '', age: '', gender: 0, height: '', weight: '',
	leftEyeVision: '', rightEyeVision: '', eyePressure: '',
	eyeDiseases: '', medications: '', allergies: '', notes: ''
})

const isSaving = ref(false)

const validateForm = () => {
	if (!form.name.trim()) {
		uni.showToast({ title: '请输入档案名称', icon: 'none' })
		return false
	}
	if (!form.age || form.age < 1 || form.age > 120) {
		uni.showToast({ title: '请输入正确的年龄', icon: 'none' })
		return false
	}
	if (form.gender === 0) {
		uni.showToast({ title: '请选择性别', icon: 'none' })
		return false
	}
	return true
}

const saveProfile = async () => {
	if (!validateForm() || isSaving.value) return
	
	isSaving.value = true
	try {
		// 1. 连接MetaMask钱包
		uni.showLoading({ title: '连接钱包中...', mask: true })
		const address = await connectWallet(true)
		uni.hideLoading()

		// 2. 准备区块链数据
		const eyeExamData = `验光数据-左眼:${form.leftEyeVision || '未测'} 右眼:${form.rightEyeVision || '未测'} 眼压:${form.eyePressure || '未测'}mmHg`
		const dailyHabits = `基本信息-年龄:${form.age}岁 性别:${form.gender === 1 ? '男' : '女'} 身高:${form.height || '未填'}cm 体重:${form.weight || '未填'}kg 档案名:${form.name}`
		const medicationRecord = `病史-疾病:${form.eyeDiseases || '无'} 用药:${form.medications || '无'} 过敏:${form.allergies || '无'} 备注:${form.notes || '无'}`

		// 3. 保存到区块链
		uni.showLoading({ title: '提交到区块链...', mask: true })
		const blockchainResult = await storeHealthDataOnChain(eyeExamData, dailyHabits, medicationRecord)
		console.log('区块链保存成功:', blockchainResult)

		// 4. 自动同步到数据库（区块链健康记录表）
		uni.showLoading({ title: '同步到数据库...', mask: true })
		const blockchainRecord = {
			eyeExamData: eyeExamData,
			dailyHabits: dailyHabits,
			medicationRecord: medicationRecord,
			transactionHash: blockchainResult.transactionHash || '',
			blockNumber: blockchainResult.receipt?.blockNumber?.toString() || '',
			blockHash: blockchainResult.receipt?.blockHash || '',
			network: 'Polygon Amoy',
			timestamp: Math.floor(Date.now() / 1000)
		}
		await api.health.addBlockchainHealthRecord(blockchainRecord)

		uni.hideLoading()
		uni.showToast({ title: '保存成功', icon: 'success' })
		setTimeout(() => navigation.goBack(), 1500)
	} catch (error) {
		uni.hideLoading()
		console.error('保存失败:', error)
		uni.showToast({ title: error.message || '保存失败，请重试', icon: 'none', duration: 3000 })
	} finally {
		isSaving.value = false
	}
}
</script>

<style scoped>
.container { min-height: 100vh; background-color: #f5f5f5; padding-bottom: 120rpx; }
.form-container { padding: 30rpx; background-color: white; margin-bottom: 20rpx; }
.form-item { margin-bottom: 40rpx; }
.form-item:last-child { margin-bottom: 0; }
.form-label { font-size: 28rpx; color: #333; margin-bottom: 20rpx; display: block; font-weight: 500; }
.form-input { width: 100%; padding: 24rpx 30rpx; background-color: #ffffff; border-radius: 12rpx; border: 2rpx solid #e9ecef; font-size: 28rpx; color: #333; box-sizing: border-box; }
.form-input:focus { border-color: #27ae60; }
.form-textarea { width: 100%; padding: 24rpx 30rpx; background-color: #ffffff; border-radius: 12rpx; border: 2rpx solid #e9ecef; font-size: 28rpx; color: #333; min-height: 120rpx; box-sizing: border-box; }
.form-textarea:focus { border-color: #27ae60; }
.gender-selector { display: flex; gap: 20rpx; }
.gender-option { flex: 1; padding: 24rpx; background-color: #f8f9fa; border-radius: 12rpx; border: 2rpx solid #e9ecef; text-align: center; transition: all 0.3s ease; }
.gender-option.active { background-color: #27ae60; border-color: #27ae60; }
.gender-text { font-size: 28rpx; color: #666; transition: color 0.3s ease; }
.gender-option.active .gender-text { color: white; }
.blockchain-info { padding: 30rpx; background-color: #e8f5e8; border-radius: 20rpx; margin: 30rpx; display: flex; align-items: center; gap: 15rpx; }
.info-icon { font-size: 40rpx; }
.info-text { font-size: 26rpx; color: #27ae60; flex: 1; }
.save-btn { margin: 40rpx 30rpx; background-color: #27ae60; border-radius: 50rpx; padding: 30rpx; text-align: center; }
.save-btn.disabled { background-color: #ccc; opacity: 0.6; }
.save-btn-text { font-size: 32rpx; color: white; font-weight: bold; }
</style>

