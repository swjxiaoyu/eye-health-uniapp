<template>
	<view class="container">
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
						<text class="action-text">编辑</text>
					</view>
					<view class="action-btn" @click.stop="deleteAddress(address.id)">
						<text class="action-text">删除</text>
					</view>
					<view v-if="address.isDefault !== 1" class="action-btn" @click.stop="setDefault(address.id)">
						<text class="action-text">设为默认</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 空状态 -->
		<view v-else class="empty-state">
			<text class="empty-icon">📍</text>
			<text class="empty-text">暂无收货地址</text>
			<text class="empty-desc">请添加收货地址以便正常下单</text>
		</view>

		<!-- 添加地址按钮 -->
		<view class="add-address-btn" @click="addAddress">
			<text class="add-btn-text">+ 添加新地址</text>
		</view>
	</view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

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
		
		// 如果没有数据，添加一些测试数据
		if (addressList.value.length === 0) {
			console.log('没有地址数据，添加测试数据')
			addressList.value = [
				{
					id: 1,
					name: '张三',
					phone: '13800138000',
					province: '北京市',
					city: '北京市',
					district: '朝阳区',
					address: '建国路88号',
					isDefault: 1
				},
				{
					id: 2,
					name: '李四',
					phone: '13900139000',
					province: '上海市',
					city: '上海市',
					district: '浦东新区',
					address: '陆家嘴环路1000号',
					isDefault: 0
				}
			]
		}
		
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
	loadAddressList()
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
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
	border: 2rpx solid #27ae60;
	border-radius: 50rpx;
	background-color: white;
}

.action-text {
	font-size: 24rpx;
	color: #27ae60;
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
}

.empty-text {
	font-size: 32rpx;
	color: #333;
	margin-bottom: 15rpx;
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
	background-color: #27ae60;
	border-radius: 50rpx;
	padding: 30rpx;
	text-align: center;
	box-shadow: 0 8rpx 20rpx rgba(39, 174, 96, 0.3);
}

.add-btn-text {
	font-size: 32rpx;
	color: white;
	font-weight: bold;
}
</style>