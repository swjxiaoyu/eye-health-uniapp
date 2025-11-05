<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">编辑资料</text>
			<view class="header-right" @click="saveProfile" :class="{ disabled: isSaving }">
				<component :is="renderIcon(Check, 28, isSaving ? '#999' : '#27ae60')" v-if="!isSaving" />
				<text class="save-text" :class="{ saving: isSaving }">{{ isSaving ? '保存中...' : '保存' }}</text>
			</view>
		</view>
		
		<!-- 用户头像 -->
		<view class="avatar-section">
			<view class="avatar-container" @click="chooseAvatar">
				<image v-if="form.avatar" :src="form.avatar" class="avatar-image" mode="aspectFill"></image>
				<view v-else class="avatar-placeholder">
					<text class="avatar-text">{{ form.nickname ? form.nickname[0] : '用' }}</text>
				</view>
				<view class="avatar-overlay">
					<component :is="renderIcon(Camera, 28, '#ffffff')" />
				</view>
			</view>
			<text class="avatar-tip">点击更换头像</text>
		</view>
		
		<!-- 编辑表单 -->
		<view class="form-section">
			<view class="form-item">
				<view class="form-icon-wrapper">
					<component :is="renderIcon(User, 28, '#3498db')" />
				</view>
				<text class="form-label">昵称</text>
				<input 
					v-model="form.nickname" 
					class="form-input" 
					placeholder="请输入昵称"
					maxlength="20"
				/>
			</view>
			
			<view class="form-item">
				<view class="form-icon-wrapper">
					<component :is="renderIcon(Phone, 28, '#e74c3c')" />
				</view>
				<text class="form-label">手机号</text>
				<input 
					v-model="form.phone" 
					class="form-input" 
					placeholder="请输入手机号"
					type="number"
					maxlength="11"
				/>
			</view>
			
			<view class="form-item">
				<view class="form-icon-wrapper">
					<component :is="renderIcon(Message, 28, '#f39c12')" />
				</view>
				<text class="form-label">邮箱</text>
				<input 
					v-model="form.email" 
					class="form-input" 
					placeholder="请输入邮箱"
					type="email"
				/>
			</view>
			
			<view class="form-item">
				<view class="form-icon-wrapper">
					<component :is="renderIcon(Male, 28, '#9b59b6')" />
				</view>
				<text class="form-label">性别</text>
				<picker 
					mode="selector" 
					:value="genderIndex" 
					:range="genderOptions"
					@change="onGenderChange"
				>
					<view class="picker-wrapper">
						<text class="picker-text" :class="{ placeholder: !form.gender }">{{ form.gender || '请选择性别' }}</text>
						<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="picker-arrow" style="transform: rotate(180deg);" />
					</view>
				</picker>
			</view>
			
			<view class="form-item">
				<view class="form-icon-wrapper">
					<component :is="renderIcon(Calendar, 28, '#27ae60')" />
				</view>
				<text class="form-label">生日</text>
				<picker 
					mode="date" 
					:value="form.birthday" 
					:start="startDate"
					:end="endDate"
					@change="onBirthdayChange"
				>
					<view class="picker-wrapper">
						<text class="picker-text" :class="{ placeholder: !form.birthday }">{{ formatBirthday(form.birthday) || '请选择生日' }}</text>
						<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="picker-arrow" style="transform: rotate(180deg);" />
					</view>
				</picker>
			</view>
			
			<!-- 背景图设置 -->
			<view class="background-section">
				<view class="form-item" @click="chooseBackgroundImage">
					<view class="form-icon-wrapper">
						<component :is="renderIcon(Picture, 28, '#9b59b6')" />
					</view>
					<text class="form-label">背景图</text>
					<view class="background-preview-wrapper">
						<view v-if="form.backgroundImage" class="background-preview">
							<image :src="form.backgroundImage" class="background-image" mode="aspectFill"></image>
							<view class="background-overlay">
								<component :is="renderIcon(Camera, 24, '#ffffff')" />
							</view>
						</view>
						<view v-else class="background-placeholder">
							<component :is="renderIcon(Picture, 32, '#999')" />
							<text class="placeholder-text">点击选择背景图</text>
						</view>
						<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="picker-arrow" style="transform: rotate(180deg);" />
					</view>
				</view>
			</view>
			
			<!-- 密码修改区域 -->
			<view class="password-section">
				<view class="section-title">
					<view class="section-icon-wrapper">
						<component :is="renderIcon(Lock, 28, '#e74c3c')" />
					</view>
					<text class="title-text">密码设置</text>
				</view>
				
				<view class="form-item">
					<view class="form-icon-wrapper">
						<component :is="renderIcon(Lock, 28, '#e74c3c')" />
					</view>
					<text class="form-label">原密码</text>
					<input 
						v-model="passwordForm.oldPassword" 
						class="form-input" 
						placeholder="请输入原密码"
						:type="showOldPassword ? 'text' : 'password'"
					/>
					<view class="password-toggle" @click="showOldPassword = !showOldPassword">
						<component :is="renderIcon(showOldPassword ? Hide : View, 24, '#999')" />
					</view>
				</view>
				
				<view class="form-item">
					<view class="form-icon-wrapper">
						<component :is="renderIcon(Lock, 28, '#e74c3c')" />
					</view>
					<text class="form-label">新密码</text>
					<input 
						v-model="passwordForm.newPassword" 
						class="form-input" 
						placeholder="请输入新密码"
						:type="showNewPassword ? 'text' : 'password'"
					/>
					<view class="password-toggle" @click="showNewPassword = !showNewPassword">
						<component :is="renderIcon(showNewPassword ? Hide : View, 24, '#999')" />
					</view>
				</view>
				
				<view class="form-item">
					<view class="form-icon-wrapper">
						<component :is="renderIcon(Lock, 28, '#e74c3c')" />
					</view>
					<text class="form-label">确认密码</text>
					<input 
						v-model="passwordForm.confirmPassword" 
						class="form-input" 
						placeholder="请再次输入新密码"
						:type="showConfirmPassword ? 'text' : 'password'"
					/>
					<view class="password-toggle" @click="showConfirmPassword = !showConfirmPassword">
						<component :is="renderIcon(showConfirmPassword ? Hide : View, 24, '#999')" />
					</view>
				</view>
				
				<view class="password-tips">
					<text class="tips-text">• 密码长度至少6位</text>
					<text class="tips-text">• 建议包含字母、数字和特殊字符</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { ArrowLeft, Camera, Check, Edit, User, Phone, Message, Male, Female, Calendar, Lock, View, Hide, Picture } from '@element-plus/icons-vue'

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
const form = reactive({
	nickname: '',
	phone: '',
	email: '',
	gender: '',
	birthday: '',
	avatar: '',
	backgroundImage: ''
})

const passwordForm = reactive({
	oldPassword: '',
	newPassword: '',
	confirmPassword: ''
})

const genderIndex = ref(0)
const genderOptions = ['男', '女', '保密']
const isSaving = ref(false)

// 密码显示/隐藏状态
const showOldPassword = ref(false)
const showNewPassword = ref(false)
const showConfirmPassword = ref(false)

// 日期选择器范围（当前日期往前100年，往后0年）
const endDate = new Date().toISOString().split('T')[0]
const startDate = new Date(new Date().setFullYear(new Date().getFullYear() - 100)).toISOString().split('T')[0]

// 方法
const goBack = () => {
	navigation.goBack()
}

const chooseAvatar = () => {
	uni.chooseImage({
		count: 1,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success: async (res) => {
			const tempFilePath = res.tempFilePaths[0]
			console.log('选择的头像:', tempFilePath)
			
			// 显示上传提示
			uni.showLoading({
				title: '上传中...',
				mask: true
			})
			
			try {
				// 上传头像到服务器
				const uploadResult = await api.upload.uploadImage(tempFilePath, 'avatars')
				
				if (uploadResult.code === 200) {
					let imageUrl = ''
					if (uploadResult.data) {
						if (typeof uploadResult.data === 'string') {
							imageUrl = uploadResult.data
						} else if (uploadResult.data.url) {
							imageUrl = uploadResult.data.url
						} else if (uploadResult.data.data && uploadResult.data.data.url) {
							imageUrl = uploadResult.data.data.url
						}
					}
					
					if (imageUrl) {
						form.avatar = imageUrl
						uni.showToast({
							title: '头像上传成功',
							icon: 'success'
						})
					} else {
						// 如果上传失败，使用本地路径
						form.avatar = tempFilePath
						uni.showToast({
							title: '头像选择成功',
							icon: 'success'
						})
					}
				} else {
					// 上传失败，使用本地路径
					form.avatar = tempFilePath
					uni.showToast({
						title: '头像选择成功',
						icon: 'success'
					})
				}
			} catch (error) {
				console.error('上传头像失败:', error)
				// 上传失败，使用本地路径
				form.avatar = tempFilePath
				uni.showToast({
					title: '头像选择成功',
					icon: 'success'
				})
			} finally {
				uni.hideLoading()
			}
		},
		fail: (error) => {
			console.error('选择头像失败:', error)
			uni.showToast({
				title: '选择头像失败',
				icon: 'none'
			})
		}
	})
}

// 选择背景图
const chooseBackgroundImage = () => {
	uni.chooseImage({
		count: 1,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success: async (res) => {
			const tempFilePath = res.tempFilePaths[0]
			console.log('选择的背景图:', tempFilePath)
			
			// 显示上传提示
			uni.showLoading({
				title: '上传中...',
				mask: true
			})
			
			try {
				// 上传背景图到服务器
				const uploadResult = await api.upload.uploadImage(tempFilePath, 'backgrounds')
				
				if (uploadResult.code === 200) {
					let imageUrl = ''
					if (uploadResult.data) {
						if (typeof uploadResult.data === 'string') {
							imageUrl = uploadResult.data
						} else if (uploadResult.data.url) {
							imageUrl = uploadResult.data.url
						} else if (uploadResult.data.data && uploadResult.data.data.url) {
							imageUrl = uploadResult.data.data.url
						}
					}
					
					if (imageUrl) {
						form.backgroundImage = imageUrl
						uni.showToast({
							title: '背景图上传成功',
							icon: 'success'
						})
					} else {
						// 如果上传失败，使用本地路径
						form.backgroundImage = tempFilePath
						uni.showToast({
							title: '背景图选择成功',
							icon: 'success'
						})
					}
				} else {
					// 上传失败，使用本地路径
					form.backgroundImage = tempFilePath
					uni.showToast({
						title: '背景图选择成功',
						icon: 'success'
					})
				}
			} catch (error) {
				console.error('上传背景图失败:', error)
				// 上传失败，使用本地路径
				form.backgroundImage = tempFilePath
				uni.showToast({
					title: '背景图选择成功',
					icon: 'success'
				})
			} finally {
				uni.hideLoading()
			}
		},
		fail: (error) => {
			console.error('选择背景图失败:', error)
			uni.showToast({
				title: '选择背景图失败',
				icon: 'none'
			})
		}
	})
}

const onGenderChange = (e) => {
	genderIndex.value = e.detail.value
	form.gender = genderOptions[e.detail.value]
}

const onBirthdayChange = (e) => {
	// 确保日期格式为 YYYY-MM-DD
	const dateValue = e.detail.value
	if (dateValue) {
		form.birthday = dateValue
		console.log('选择的生日:', dateValue)
	}
}

// 格式化生日显示
const formatBirthday = (birthday) => {
	if (!birthday) return ''
	
	// 如果是数组格式 [2025, 10, 28]，转换为日期字符串
	if (Array.isArray(birthday)) {
		const [year, month, day] = birthday
		if (year && month && day) {
			// 确保月份和日期是两位数
			const monthStr = String(month).padStart(2, '0')
			const dayStr = String(day).padStart(2, '0')
			return `${year}-${monthStr}-${dayStr}`
		}
		return ''
	}
	
	// 如果是字符串，检查格式
	if (typeof birthday === 'string') {
		// 如果已经是 YYYY-MM-DD 格式，直接返回
		if (/^\d{4}-\d{2}-\d{2}$/.test(birthday)) {
			return birthday
		}
		
		// 尝试解析其他格式
		const date = new Date(birthday)
		if (!isNaN(date.getTime())) {
			const year = date.getFullYear()
			const month = String(date.getMonth() + 1).padStart(2, '0')
			const day = String(date.getDate()).padStart(2, '0')
			return `${year}-${month}-${day}`
		}
	}
	
	return birthday
}

const saveProfile = async () => {
	try {
		// 表单验证
		if (!form.nickname.trim()) {
			uni.showToast({
				title: '请输入昵称',
				icon: 'none'
			})
			return
		}
		
		if (form.phone && !/^1[3-9]\d{9}$/.test(form.phone)) {
			uni.showToast({
				title: '请输入正确的手机号',
				icon: 'none'
			})
			return
		}
		
		if (form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
			uni.showToast({
				title: '请输入正确的邮箱',
				icon: 'none'
			})
			return
		}
		
		// 密码修改验证
		const hasPasswordChange = passwordForm.oldPassword || passwordForm.newPassword || passwordForm.confirmPassword
		if (hasPasswordChange) {
			if (!passwordForm.oldPassword) {
				uni.showToast({
					title: '请输入原密码',
					icon: 'none'
				})
				return
			}
			
			if (!passwordForm.newPassword) {
				uni.showToast({
					title: '请输入新密码',
					icon: 'none'
				})
				return
			}
			
			if (passwordForm.newPassword.length < 6) {
				uni.showToast({
					title: '新密码长度不能少于6位',
					icon: 'none'
				})
				return
			}
			
			if (passwordForm.newPassword !== passwordForm.confirmPassword) {
				uni.showToast({
					title: '两次输入的新密码不一致',
					icon: 'none'
				})
				return
			}
		}
		
		isSaving.value = true
		console.log('保存用户信息:', form)
		console.log('密码修改信息:', passwordForm)
		
		// 转换数据格式以匹配后端API
		const userData = {
			nickname: form.nickname,
			phone: form.phone,
			email: form.email,
			gender: form.gender === '男' ? 1 : form.gender === '女' ? 2 : 0,
			birthday: form.birthday,
			avatar: form.avatar,
			backgroundImage: form.backgroundImage
		}
		
		console.log('发送给后端的数据:', userData)
		
		// 调用API保存用户信息
		const response = await api.user.updateUserInfo(userData)
		console.log('保存用户信息API响应:', response)
		
		// 如果有密码修改，调用密码修改API
		if (hasPasswordChange) {
			try {
				await api.user.changePassword({
					oldPassword: passwordForm.oldPassword,
					newPassword: passwordForm.newPassword
				})
				console.log('密码修改成功')
			} catch (passwordError) {
				console.error('密码修改失败:', passwordError)
				uni.showToast({
					title: passwordError.message || '密码修改失败',
					icon: 'none'
				})
				return
			}
		}
		
	// 保存到本地存储 - 保留原有的id等重要字段
	const currentUserInfo = uni.getStorageSync('userInfo') || {}
	const userInfo = {
		...currentUserInfo,  // 保留原有信息，包括id
		nickname: form.nickname,
		phone: form.phone,
		email: form.email,
		gender: form.gender,
		birthday: form.birthday,
		avatar: form.avatar,
		backgroundImage: form.backgroundImage,
		updateTime: Date.now()
	}
	uni.setStorageSync('userInfo', userInfo)
		
		uni.showToast({
			title: '保存成功',
			icon: 'success'
		})
		
		// 延迟返回，让用户看到成功提示
		setTimeout(() => {
			navigation.goBack()
		}, 1500)
		
	} catch (error) {
		console.error('保存用户信息失败:', error)
		uni.showToast({
			title: error.message || '保存失败',
			icon: 'none'
		})
	} finally {
		isSaving.value = false
	}
}

// 生命周期
onMounted(() => {
	loadUserInfo()
})

const loadUserInfo = () => {
	try {
		// 从本地存储获取用户信息
		const storedUserInfo = uni.getStorageSync('userInfo')
		if (storedUserInfo) {
			form.nickname = storedUserInfo.nickname || ''
			form.phone = storedUserInfo.phone || ''
			form.email = storedUserInfo.email || ''
			
			// 处理性别：后端返回的是数字（0, 1, 2），需要转换为文字
			let gender = storedUserInfo.gender
			if (gender !== null && gender !== undefined && gender !== '') {
				// 如果是数字，转换为文字
				if (typeof gender === 'number') {
					if (gender === 1) {
						gender = '男'
					} else if (gender === 2) {
						gender = '女'
					} else {
						gender = '保密'
					}
				} else if (typeof gender === 'string') {
					// 如果是字符串，检查是否是数字字符串
					const genderNum = parseInt(gender)
					if (!isNaN(genderNum)) {
						if (genderNum === 1) {
							gender = '男'
						} else if (genderNum === 2) {
							gender = '女'
						} else {
							gender = '保密'
						}
					}
				}
			}
			form.gender = gender || ''
			
			// 处理生日格式，确保是 YYYY-MM-DD 格式
			let birthday = storedUserInfo.birthday || ''
			if (birthday) {
				birthday = formatBirthday(birthday)
			}
			form.birthday = birthday
			
			form.avatar = storedUserInfo.avatar || ''
			form.backgroundImage = storedUserInfo.backgroundImage || ''
			
			// 设置性别选择器索引
			if (form.gender) {
				const genderIdx = genderOptions.indexOf(form.gender)
				if (genderIdx !== -1) {
					genderIndex.value = genderIdx
				}
			}
		}
		
		console.log('加载用户信息:', form)
	} catch (error) {
		console.error('加载用户信息失败:', error)
	}
}
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

.header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 30rpx 40rpx;
	background-color: white;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	position: sticky;
	top: 0;
	z-index: 100;
}

.header-left {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	transition: all 0.3s ease;
}

.header-left:active {
	background-color: rgba(0, 0, 0, 0.05);
	transform: scale(0.95);
}

.title {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
	flex: 1;
	text-align: center;
}

.header-right {
	display: flex;
	align-items: center;
	gap: 8rpx;
	padding: 12rpx 24rpx;
	background: linear-gradient(135deg, rgba(39, 174, 96, 0.1) 0%, rgba(39, 174, 96, 0.05) 100%);
	border-radius: 40rpx;
	border: 2rpx solid rgba(39, 174, 96, 0.2);
	transition: all 0.3s ease;
	cursor: pointer;
}

.header-right:active {
	background: linear-gradient(135deg, rgba(39, 174, 96, 0.2) 0%, rgba(39, 174, 96, 0.1) 100%);
	transform: scale(0.98);
}

.header-right.disabled {
	opacity: 0.6;
	pointer-events: none;
}

.save-text {
	font-size: 28rpx;
	color: #27ae60;
	font-weight: 600;
}

.save-text.saving {
	color: #999;
}

.avatar-section {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 50rpx 30rpx;
	background-color: white;
	margin-bottom: 20rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	border-radius: 20rpx;
	margin: 20rpx;
	animation: fadeInUp 0.6s ease-out;
}

.avatar-container {
	position: relative;
	width: 180rpx;
	height: 180rpx;
	border-radius: 90rpx;
	overflow: hidden;
	margin-bottom: 20rpx;
	border: 4rpx solid rgba(39, 174, 96, 0.2);
	box-shadow: 0 4rpx 16rpx rgba(39, 174, 96, 0.2);
	transition: all 0.3s ease;
}

.avatar-container:active {
	transform: scale(0.95);
}

.avatar-image {
	width: 100%;
	height: 100%;
}

.avatar-placeholder {
	width: 100%;
	height: 100%;
	background-color: #e0e0e0;
	display: flex;
	align-items: center;
	justify-content: center;
}

.avatar-text {
	font-size: 60rpx;
	color: #999;
	font-weight: bold;
}

.avatar-overlay {
	position: absolute;
	bottom: 0;
	left: 0;
	right: 0;
	height: 60rpx;
	background: linear-gradient(135deg, rgba(39, 174, 96, 0.8) 0%, rgba(46, 204, 113, 0.8) 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	backdrop-filter: blur(10rpx);
}

.avatar-tip {
	font-size: 24rpx;
	color: #999;
}

.form-section {
	background-color: white;
	margin: 0 20rpx 20rpx;
	border-radius: 20rpx;
	box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
	overflow: hidden;
	animation: fadeInUp 0.6s ease-out 0.1s both;
}

.form-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	transition: all 0.3s ease;
}

.form-item:last-child {
	border-bottom: none;
}

.form-item:active {
	background-color: rgba(39, 174, 96, 0.02);
}

.form-icon-wrapper {
	width: 56rpx;
	height: 56rpx;
	border-radius: 14rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(52, 152, 219, 0.05) 100%);
	flex-shrink: 0;
}

.form-label {
	width: 140rpx;
	font-size: 28rpx;
	color: #333;
	font-weight: 600;
	flex-shrink: 0;
}

.form-input {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	background: transparent;
	border: none;
	outline: none;
}

.form-input::placeholder {
	color: #999;
}

.form-textarea {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	min-height: 120rpx;
	padding: 20rpx 0;
}

.picker-wrapper {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0;
}

.picker-text {
	font-size: 28rpx;
	color: #333;
}

.picker-text.placeholder {
	color: #999;
}

.picker-arrow {
	flex-shrink: 0;
	margin-left: 10rpx;
}


/* 密码设置区域 */
.password-section {
	margin-top: 20rpx;
	padding-top: 30rpx;
	border-top: 2rpx solid #f0f0f0;
}

.section-title {
	padding: 0 30rpx 30rpx 30rpx;
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.section-icon-wrapper {
	width: 48rpx;
	height: 48rpx;
	border-radius: 12rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	background: linear-gradient(135deg, rgba(231, 76, 60, 0.1) 0%, rgba(231, 76, 60, 0.05) 100%);
}

.title-text {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.password-toggle {
	padding: 8rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-left: 10rpx;
	border-radius: 8rpx;
	transition: all 0.3s ease;
}

.password-toggle:active {
	background-color: rgba(0, 0, 0, 0.05);
}

/* 背景图设置区域 */
.background-section {
	margin-top: 20rpx;
	padding-top: 20rpx;
	border-top: 2rpx solid #f0f0f0;
}

.background-preview-wrapper {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: flex-end;
	gap: 20rpx;
}

.background-preview {
	width: 120rpx;
	height: 80rpx;
	border-radius: 12rpx;
	overflow: hidden;
	position: relative;
	border: 2rpx solid rgba(155, 89, 182, 0.2);
	box-shadow: 0 2rpx 8rpx rgba(155, 89, 182, 0.15);
}

.background-image {
	width: 100%;
	height: 100%;
}

.background-overlay {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.3);
	display: flex;
	align-items: center;
	justify-content: center;
	opacity: 0;
	transition: opacity 0.3s ease;
}

.background-preview:active .background-overlay {
	opacity: 1;
}

.background-placeholder {
	width: 120rpx;
	height: 80rpx;
	border-radius: 12rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
	background: linear-gradient(135deg, rgba(155, 89, 182, 0.1) 0%, rgba(155, 89, 182, 0.05) 100%);
	border: 2rpx dashed rgba(155, 89, 182, 0.3);
}

.placeholder-text {
	font-size: 20rpx;
	color: #999;
}

.password-tips {
	padding: 20rpx 30rpx;
	background: linear-gradient(135deg, rgba(39, 174, 96, 0.05) 0%, rgba(39, 174, 96, 0.02) 100%);
	margin: 10rpx 30rpx 30rpx;
	border-radius: 12rpx;
	border: 1rpx solid rgba(39, 174, 96, 0.1);
}

.tips-text {
	display: block;
	font-size: 24rpx;
	color: #666;
	line-height: 1.5;
	margin-bottom: 8rpx;
}

.tips-text:last-child {
	margin-bottom: 0;
}

/* 动画定义 */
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
</style>
