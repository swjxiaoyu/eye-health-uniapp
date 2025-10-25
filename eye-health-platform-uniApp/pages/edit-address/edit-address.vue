<template>
	<view class="container">
		<!-- 表单 -->
		<view class="form-container">
			<view class="form-item">
				<text class="form-label">收货人</text>
				<input 
					v-model="form.name" 
					placeholder="请输入收货人姓名" 
					class="form-input"
					maxlength="20"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">手机号</text>
				<input 
					v-model="form.phone" 
					placeholder="请输入手机号" 
					class="form-input"
					type="number"
					maxlength="11"
				/>
			</view>
			
			<view class="form-item">
				<text class="form-label">所在地区</text>
				<view class="region-selector" @click="showRegionPicker">
					<text class="region-text">{{ regionText }}</text>
					<text class="arrow">></text>
				</view>
			</view>
			
			<view class="form-item">
				<text class="form-label">详细地址</text>
				<textarea 
					v-model="form.detail" 
					placeholder="请输入详细地址（街道、门牌号等）" 
					class="form-textarea"
					maxlength="100"
				/>
			</view>
			
			<view class="form-item">
				<view class="checkbox-item" @click="form.isDefault = !form.isDefault">
					<text :class="['checkbox', { checked: form.isDefault }]">
						{{ form.isDefault ? '✓' : '' }}
					</text>
					<text class="checkbox-text">设为默认地址</text>
				</view>
			</view>
		</view>

		<!-- 保存按钮 -->
		<view class="save-btn" @click="saveAddress">
			<text class="save-btn-text">保存地址</text>
		</view>
		
		<!-- 删除按钮 -->
		<view class="delete-btn" @click="deleteAddress">
			<text class="delete-btn-text">删除地址</text>
		</view>

		<!-- 地区选择弹窗 -->
		<view v-if="showRegionModal" class="region-modal" @click="cancelRegion">
			<view class="region-popup" @click.stop>
				<view class="region-header">
					<text class="cancel-btn" @click="cancelRegion">取消</text>
					<text class="confirm-btn" @click="confirmRegion">完成</text>
				</view>
				
				<view class="region-content">
					<!-- 省份选择 -->
					<view class="region-column">
						<text class="column-title">省份</text>
						<scroll-view class="region-scroll" scroll-y="true">
							<view 
								v-for="province in provinces" 
								:key="province"
								:class="['region-item', { active: selectedProvince === province }]"
								@click="selectProvince(province)"
							>
								<text class="region-item-text">{{ province }}</text>
							</view>
						</scroll-view>
					</view>
					
					<!-- 城市选择 -->
					<view class="region-column" v-if="selectedProvince">
						<text class="column-title">城市</text>
						<scroll-view class="region-scroll" scroll-y="true">
							<view 
								v-for="city in cities[selectedProvince] || []" 
								:key="city"
								:class="['region-item', { active: selectedCity === city }]"
								@click="selectCity(city)"
							>
								<text class="region-item-text">{{ city }}</text>
							</view>
						</scroll-view>
					</view>
					
					<!-- 区县选择 -->
					<view class="region-column" v-if="selectedCity">
						<text class="column-title">区县</text>
						<scroll-view class="region-scroll" scroll-y="true">
							<view 
								v-for="district in districts[selectedProvince]?.[selectedCity] || []" 
								:key="district"
								:class="['region-item', { active: selectedDistrict === district }]"
								@click="selectDistrict(district)"
							>
								<text class="region-item-text">{{ district }}</text>
							</view>
						</scroll-view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { navigation } from '@/utils/navigation.js'
import { api } from '@/utils/api.js'

// 响应式数据
const form = reactive({
	id: null,
	name: '',
	phone: '',
	province: '',
	city: '',
	district: '',
	detail: '',
	isDefault: false
})

const regionValue = ref([])
const showRegionModal = ref(false)

// 地区数据
const provinces = ref([
	'北京市', '上海市', '天津市', '重庆市', '河北省', '山西省', '内蒙古自治区', '辽宁省', '吉林省', '黑龙江省',
	'江苏省', '浙江省', '安徽省', '福建省', '江西省', '山东省', '河南省', '湖北省', '湖南省', '广东省',
	'广西壮族自治区', '海南省', '四川省', '贵州省', '云南省', '西藏自治区', '陕西省', '甘肃省', '青海省', '宁夏回族自治区', '新疆维吾尔自治区'
])

const cities = ref({
	'北京市': ['北京市'],
	'上海市': ['上海市'],
	'天津市': ['天津市'],
	'重庆市': ['重庆市'],
	'河北省': ['石家庄市', '唐山市', '秦皇岛市', '邯郸市', '邢台市', '保定市', '张家口市', '承德市', '沧州市', '廊坊市', '衡水市'],
	'山西省': ['太原市', '大同市', '阳泉市', '长治市', '晋城市', '朔州市', '晋中市', '运城市', '忻州市', '临汾市', '吕梁市'],
	'江苏省': ['南京市', '无锡市', '徐州市', '常州市', '苏州市', '南通市', '连云港市', '淮安市', '盐城市', '扬州市', '镇江市', '泰州市', '宿迁市'],
	'浙江省': ['杭州市', '宁波市', '温州市', '嘉兴市', '湖州市', '绍兴市', '金华市', '衢州市', '舟山市', '台州市', '丽水市'],
	'广东省': ['广州市', '韶关市', '深圳市', '珠海市', '汕头市', '佛山市', '江门市', '湛江市', '茂名市', '肇庆市', '惠州市', '梅州市', '汕尾市', '河源市', '阳江市', '清远市', '东莞市', '中山市', '潮州市', '揭阳市', '云浮市']
})

const districts = ref({
	'北京市': {
		'北京市': ['东城区', '西城区', '朝阳区', '丰台区', '石景山区', '海淀区', '门头沟区', '房山区', '通州区', '顺义区', '昌平区', '大兴区', '怀柔区', '平谷区', '密云区', '延庆区']
	},
	'上海市': {
		'上海市': ['黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区', '杨浦区', '闵行区', '宝山区', '嘉定区', '浦东新区', '金山区', '松江区', '青浦区', '奉贤区', '崇明区']
	},
	'广东省': {
		'广州市': ['荔湾区', '越秀区', '海珠区', '天河区', '白云区', '黄埔区', '番禺区', '花都区', '南沙区', '从化区', '增城区'],
		'深圳市': ['罗湖区', '福田区', '南山区', '宝安区', '龙岗区', '盐田区', '龙华区', '坪山区', '光明区', '大鹏新区']
	}
})

const selectedProvince = ref('')
const selectedCity = ref('')
const selectedDistrict = ref('')

// 计算属性
const regionText = computed(() => {
	if (form.province && form.city && form.district) {
		return `${form.province} ${form.city} ${form.district}`
	}
	return '请选择所在地区'
})

// 方法
const showRegionPicker = () => {
	// 设置当前选中的值
	selectedProvince.value = form.province || ''
	selectedCity.value = form.city || ''
	selectedDistrict.value = form.district || ''
	showRegionModal.value = true
}

const selectProvince = (province) => {
	selectedProvince.value = province
	selectedCity.value = ''
	selectedDistrict.value = ''
}

const selectCity = (city) => {
	selectedCity.value = city
	selectedDistrict.value = ''
}

const selectDistrict = (district) => {
	selectedDistrict.value = district
	form.province = selectedProvince.value
	form.city = selectedCity.value
	form.district = district
	showRegionModal.value = false
}

const confirmRegion = () => {
	if (selectedProvince.value && selectedCity.value && selectedDistrict.value) {
		form.province = selectedProvince.value
		form.city = selectedCity.value
		form.district = selectedDistrict.value
		showRegionModal.value = false
	} else {
		uni.showToast({
			title: '请完整选择地区',
			icon: 'none'
		})
	}
}

const cancelRegion = () => {
	showRegionModal.value = false
}

const validateForm = () => {
	if (!form.name.trim()) {
		uni.showToast({
			title: '请输入收货人姓名',
			icon: 'none'
		})
		return false
	}
	
	if (!form.phone.trim()) {
		uni.showToast({
			title: '请输入手机号',
			icon: 'none'
		})
		return false
	}
	
	// 简单的手机号验证
	const phoneRegex = /^1[3-9]\d{9}$/
	if (!phoneRegex.test(form.phone)) {
		uni.showToast({
			title: '请输入正确的手机号',
			icon: 'none'
		})
		return false
	}
	
	if (!form.province || !form.city || !form.district) {
		uni.showToast({
			title: '请选择所在地区',
			icon: 'none'
		})
		return false
	}
	
	if (!form.detail.trim()) {
		uni.showToast({
			title: '请输入详细地址',
			icon: 'none'
		})
		return false
	}
	
	return true
}

const loadAddressDetail = async (addressId) => {
	try {
		console.log('加载地址详情:', addressId)
		
		const response = await api.address.getAddressById(addressId)
		const addressData = response.data
		
		if (addressData) {
			form.id = addressData.id
			form.name = addressData.name
			form.phone = addressData.phone
			form.province = addressData.province
			form.city = addressData.city
			form.district = addressData.district
			form.detail = addressData.address
			form.isDefault = addressData.isDefault === 1
			
			// 设置地区选择器的值
			if (addressData.province && addressData.city && addressData.district) {
				regionValue.value = [addressData.province, addressData.city, addressData.district]
			}
			
			console.log('地址详情加载成功:', form)
		}
		
	} catch (error) {
		console.error('加载地址详情失败:', error)
		uni.showToast({
			title: '加载地址详情失败',
			icon: 'none'
		})
	}
}

const saveAddress = async () => {
	if (!validateForm()) {
		return
	}
	
	try {
		const addressData = {
			id: form.id,
			name: form.name.trim(),
			phone: form.phone.trim(),
			province: form.province,
			city: form.city,
			district: form.district,
			address: form.detail.trim(),  // 修改字段名为address
			isDefault: form.isDefault ? 1 : 0
		}
		
		console.log('更新地址数据:', addressData)
		
		await api.address.updateAddress(addressData)
		
		uni.showToast({
			title: '保存成功',
			icon: 'success'
		})
		
		// 触发地址更新事件，通知其他页面刷新
		uni.$emit('addressUpdated')
		
		// 延迟跳转，让用户看到成功提示
		setTimeout(() => {
			navigation.goBack()
		}, 1500)
		
	} catch (error) {
		console.error('保存地址失败:', error)
		uni.showToast({
			title: error.message || '保存失败，请重试',
			icon: 'none'
		})
	}
}

// 生命周期
onLoad((options) => {
	console.log('编辑地址页面onLoad参数:', options)
	
	if (options.id) {
		loadAddressDetail(options.id)
	} else {
		uni.showToast({
			title: '地址ID缺失',
			icon: 'none'
		})
		navigation.goBack()
	}
})

onMounted(() => {
	// 页面挂载后的初始化
})
</script>

<style scoped>
.container {
	min-height: 100vh;
	background-color: #f5f5f5;
	padding-bottom: 120rpx;
}

/* 表单容器 */
.form-container {
	background-color: white;
	margin: 20rpx;
	border-radius: 20rpx;
	padding: 30rpx;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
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
	font-weight: bold;
	display: block;
	margin-bottom: 20rpx;
}

.form-input {
	width: 100%;
	padding: 24rpx 30rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	font-size: 28rpx;
	background-color: #fafafa;
}

.form-input:focus {
	border-color: #27ae60;
	background-color: white;
}

.form-textarea {
	width: 100%;
	padding: 24rpx 30rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	font-size: 28rpx;
	background-color: #fafafa;
	min-height: 120rpx;
}

.form-textarea:focus {
	border-color: #27ae60;
	background-color: white;
}

/* 地区选择器 */
.region-selector {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 24rpx 30rpx;
	border: 2rpx solid #eee;
	border-radius: 10rpx;
	background-color: #fafafa;
}

.region-text {
	font-size: 28rpx;
	color: #333;
}

.arrow {
	font-size: 24rpx;
	color: #999;
}

/* 复选框 */
.checkbox-item {
	display: flex;
	align-items: center;
}

.checkbox {
	width: 40rpx;
	height: 40rpx;
	border: 2rpx solid #ddd;
	border-radius: 8rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	font-size: 24rpx;
	color: white;
}

.checkbox.checked {
	background-color: #27ae60;
	border-color: #27ae60;
}

.checkbox-text {
	font-size: 28rpx;
	color: #333;
}

/* 保存按钮 */
.save-btn {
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

.save-btn-text {
	font-size: 32rpx;
	color: white;
	font-weight: bold;
}

/* 地区选择弹窗样式 */
.region-modal {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.5);
	z-index: 9999;
	display: flex;
	align-items: flex-end;
}

.region-popup {
	background: #fff;
	border-radius: 20px 20px 0 0;
	max-height: 60vh;
	width: 100%;
}

.region-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20px;
	border-bottom: 1px solid #f0f0f0;
}

.cancel-btn {
	color: #666;
	font-size: 16px;
}

.confirm-btn {
	color: #007aff;
	font-size: 16px;
	font-weight: 500;
}

.region-content {
	display: flex;
	height: 300px;
}

.region-column {
	flex: 1;
	border-right: 1px solid #f0f0f0;
}

.region-column:last-child {
	border-right: none;
}

.column-title {
	display: block;
	padding: 15px 20px;
	background: #f8f8f8;
	font-size: 14px;
	color: #666;
	text-align: center;
}

.region-scroll {
	height: calc(100% - 50px);
}

.region-item {
	padding: 15px 20px;
	border-bottom: 1px solid #f0f0f0;
	transition: background-color 0.2s;
}

.region-item.active {
	background: #e3f2fd;
}

.region-item-text {
	font-size: 16px;
	color: #333;
}
</style>