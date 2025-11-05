<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">收货地址</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 地址列表 -->
		<view v-if="addressList.length > 0" class="address-list">
			<view 
				v-for="address in addressList" 
				:key="address.id" 
				class="address-item"
				@click="selectAddress(address)"
			>
				<view class="address-content">
					<view class="address-header">
						<text class="address-name">{{ address.name }}</text>
						<text class="address-phone">{{ address.phone }}</text>
						<view v-if="address.isDefault === 1" class="default-tag">默认</view>
					</view>
					<view class="address-detail">
						<text class="address-text">{{ address.province }}{{ address.city }}{{ address.district }}{{ address.address }}</text>
					</view>
				</view>
				<view class="address-actions">
					<view class="action-btn" @click.stop="editAddress(address)">
						<component :is="renderIcon(Edit, 20, '#3498db')" class="action-icon" />
						<text class="action-text">编辑</text>
					</view>
					<view class="action-btn" @click.stop="deleteAddress(address.id)">
						<component :is="renderIcon(Delete, 20, '#e74c3c')" class="action-icon" />
						<text class="action-text">删除</text>
					</view>
					<view v-if="address.isDefault !== 1" class="action-btn" @click.stop="setDefault(address.id)">
						<component :is="renderIcon(Star, 20, '#f39c12')" class="action-icon" />
						<text class="action-text">设为默认</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view v-else class="empty-state">
			<view class="empty-icon-wrapper">
				<component :is="renderIcon(Location, 120, '#ccc')" />
			</view>
			<text class="empty-text">暂无收货地址</text>
			<text class="empty-desc">请添加收货地址以便正常下单</text>
		</view>

		<!-- 添加地址按钮 -->
		<view class="add-address-btn" @click="addAddress">
			<component :is="renderIcon(Plus, 32, '#ffffff')" class="add-icon" />
			<text class="add-btn-text">添加新地址</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted, onUnmounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'
// ElementPlus 图标
import { ArrowLeft, Edit, Delete, Star, Location, Plus } from '@element-plus/icons-vue'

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
const addressList = ref([])
const isLoading = ref(false)

// 方法
const loadAddressList = async () => {
	try {
		isLoading.value = true
		console.log('开始加载地址列表...')
		
		const response = await api.address.getAddressList()
		console.log('地址列表API响应:', response)
		
		addressList.value = response.data || []
		console.log('地址列表数据:', addressList.value)
		
	} catch (error) {
		console.error('加载地址列表失败:', error)
		uni.showToast({
			title: '加载失败，请重试',
			icon: 'none'
		})
	} finally {
		isLoading.value = false
	}
}

const selectAddress = (address) => {
	// 如果是从订单确认页面跳转过来的，选择地址后返回
	const pages = getCurrentPages()
	const currentPage = pages[pages.length - 1]
	const options = currentPage.options || {}
	
	if (options.select === 'true') {
		// 返回选中的地址
		const pages = getCurrentPages()
		if (pages.length > 1) {
			const prevPage = pages[pages.length - 2]
			// 通过事件总线或其他方式传递选中的地址
			uni.$emit('addressSelected', address)
			uni.navigateBack()
		}
	}
}

const addAddress = () => {
	navigation.navigate('/pages/add-address/add-address')
}

const editAddress = (address) => {
	console.log('编辑地址 - 地址对象:', address)
	console.log('编辑地址 - 地址ID:', address.id)
	navigation.navigate(`/pages/edit-address/edit-address?id=${address.id}`)
}

const deleteAddress = (addressId) => {
	uni.showModal({
		title: '确认删除',
		content: '确定要删除这个地址吗？',
		success: async (res) => {
			if (res.confirm) {
				try {
					await api.address.deleteAddress(addressId)
					
					// 从列表中移除
					const index = addressList.value.findIndex(addr => addr.id === addressId)
					if (index > -1) {
						addressList.value.splice(index, 1)
					}
					
					uni.showToast({
						title: '删除成功',
						icon: 'success'
					})
					
					// 触发地址更新事件，通知其他页面刷新
					uni.$emit('addressUpdated')
				} catch (error) {
					console.error('删除地址失败:', error)
					uni.showToast({
						title: '删除失败，请重试',
						icon: 'none'
					})
				}
			}
		}
	})
}

const setDefault = async (addressId) => {
	try {
		await api.address.setDefaultAddress(addressId)
		
		// 更新本地数据
		addressList.value.forEach(addr => {
			addr.isDefault = addr.id === addressId ? 1 : 0
		})
		
		uni.showToast({
			title: '设置成功',
			icon: 'success'
		})
	} catch (error) {
		console.error('设置默认地址失败:', error)
		uni.showToast({
			title: '设置失败，请重试',
			icon: 'none'
		})
	}
}

// 生命周期
onMounted(() => {
	console.log('地址管理页面已挂载')
	loadAddressList()
	
	// 监听地址更新事件
	uni.$on('addressUpdated', () => {
		console.log('收到地址更新事件，重新加载地址列表')
		loadAddressList()
	})
})

onUnmounted(() => {
	// 移除事件监听
	uni.$off('addressUpdated')
})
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

/* 地址列表 */
.address-list {
	padding: 20rpx;
}

.address-item {
	background-color: white;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
	padding: 30rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.address-content {
	margin-bottom: 20rpx;
}

.address-header {
	display: flex;
	align-items: center;
	margin-bottom: 15rpx;
}

.address-name {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
	margin-right: 20rpx;
}

.address-phone {
	font-size: 28rpx;
	color: #666;
	margin-right: 20rpx;
}

.default-tag {
	background-color: #27ae60;
	color: white;
	font-size: 20rpx;
	padding: 8rpx 16rpx;
	border-radius: 20rpx;
}

.address-detail {
	margin-bottom: 10rpx;
}

.address-text {
	font-size: 28rpx;
	color: #666;
	line-height: 1.5;
}

.address-actions {
	display: flex;
	gap: 20rpx;
}

.action-btn {
	padding: 16rpx 24rpx;
	border: 2rpx solid #3498db;
	border-radius: 50rpx;
	background-color: white;
	display: flex;
	align-items: center;
	gap: 8rpx;
	transition: all 0.3s ease;
}

.action-btn:active {
	background-color: rgba(52, 152, 219, 0.1);
	transform: scale(0.95);
}

.action-icon {
	flex-shrink: 0;
}

.action-text {
	font-size: 24rpx;
	color: #3498db;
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
	font-size: 32rpx;
	color: #333;
	margin-bottom: 15rpx;
	font-weight: 600;
}

.empty-desc {
	font-size: 26rpx;
	color: #999;
	text-align: center;
}

/* 添加地址按钮 */
.add-address-btn {
	position: fixed;
	bottom: 40rpx;
	left: 40rpx;
	right: 40rpx;
	background: linear-gradient(135deg, #3498db 0%, #5dade2 100%);
	border-radius: 50rpx;
	padding: 30rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	box-shadow: 0 8rpx 20rpx rgba(52, 152, 219, 0.3);
	transition: all 0.3s ease;
}

.add-address-btn:active {
	transform: translateY(-2rpx);
	box-shadow: 0 10rpx 24rpx rgba(52, 152, 219, 0.4);
}

.add-icon {
	flex-shrink: 0;
}

.add-btn-text {
	font-size: 32rpx;
	color: white;
	font-weight: 600;
}
</style>