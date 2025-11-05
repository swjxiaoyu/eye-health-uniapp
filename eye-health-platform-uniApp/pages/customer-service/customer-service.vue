<template>
	<view class="container">
		<!-- 头部 -->
		<view class="header">
			<view class="header-left" @click="goBack">
				<component :is="renderIcon(ArrowLeft, 32, '#333')" />
			</view>
			<text class="title">客服中心</text>
			<view class="header-right"></view>
		</view>
		
		<!-- 在线客服入口 -->
		<view class="online-service-section">
			<view class="service-card" @click="startOnlineChat">
				<view class="service-icon-wrapper">
					<component :is="renderIcon(ChatDotRound, 48, '#3498db')" />
				</view>
				<view class="service-info">
					<text class="service-title">在线客服</text>
					<text class="service-desc">7×24小时在线服务</text>
				</view>
				<view class="service-status">
					<view class="status-dot online"></view>
					<text class="status-text">在线</text>
				</view>
			</view>
		</view>
		
		<!-- 联系方式 -->
		<view class="contact-section">
			<view class="section-header">
				<component :is="renderIcon(Phone, 28, '#3498db')" class="section-icon" />
				<text class="section-title">联系方式</text>
			</view>
			<view class="contact-list">
				<view class="contact-item" @click="makePhoneCall">
					<view class="contact-icon-wrapper">
						<component :is="renderIcon(Phone, 28, '#3498db')" />
					</view>
					<view class="contact-info">
						<text class="contact-title">客服热线</text>
						<text class="contact-desc">400-888-8888</text>
					</view>
					<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="contact-arrow" style="transform: rotate(180deg);" />
				</view>
				
				<view class="contact-item" @click="sendEmail">
					<view class="contact-icon-wrapper">
						<component :is="renderIcon(Message, 28, '#3498db')" />
					</view>
					<view class="contact-info">
						<text class="contact-title">邮箱客服</text>
						<text class="contact-desc">service@eyehealth.com</text>
					</view>
					<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="contact-arrow" style="transform: rotate(180deg);" />
				</view>
				
				<view class="contact-item" @click="openWechat">
					<view class="contact-icon-wrapper">
						<component :is="renderIcon(ChatDotRound, 28, '#3498db')" />
					</view>
					<view class="contact-info">
						<text class="contact-title">微信客服</text>
						<text class="contact-desc">扫码添加客服微信</text>
					</view>
					<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="contact-arrow" style="transform: rotate(180deg);" />
				</view>
			</view>
		</view>
		
		<!-- 常见问题 -->
		<view class="faq-section">
			<view class="section-header">
				<component :is="renderIcon(QuestionFilled, 28, '#3498db')" class="section-icon" />
				<text class="section-title">常见问题</text>
			</view>
			<view class="faq-list">
				<view 
					class="faq-item" 
					v-for="(faq, index) in faqList" 
					:key="index"
					@click="toggleFaq(index)"
				>
					<view class="faq-question">
						<text class="question-text">{{ faq.question }}</text>
						<component :is="renderIcon(ArrowLeft, 20, '#999')" class="question-arrow" :class="{ active: faq.expanded }" style="transform: rotate(90deg);" />
					</view>
					<view class="faq-answer" v-if="faq.expanded">
						<text class="answer-text">{{ faq.answer }}</text>
					</view>
				</view>
			</view>
		</view>
		
		<!-- 服务时间 -->
		<view class="service-time-section">
			<view class="section-header">
				<component :is="renderIcon(Clock, 28, '#3498db')" class="section-icon" />
				<text class="section-title">服务时间</text>
			</view>
			<view class="time-card">
				<view class="time-item">
					<text class="time-label">在线客服</text>
					<text class="time-value">7×24小时</text>
				</view>
				<view class="time-item">
					<text class="time-label">电话客服</text>
					<text class="time-value">9:00-21:00</text>
				</view>
				<view class="time-item">
					<text class="time-label">邮箱客服</text>
					<text class="time-value">24小时内回复</text>
				</view>
			</view>
		</view>
		
		<!-- 意见反馈 -->
		<view class="feedback-section">
			<view class="feedback-card" @click="openFeedback">
				<view class="feedback-icon-wrapper">
					<component :is="renderIcon(Edit, 32, '#3498db')" />
				</view>
				<view class="feedback-info">
					<text class="feedback-title">意见反馈</text>
					<text class="feedback-desc">您的建议是我们改进的动力</text>
				</view>
				<component :is="renderIcon(ArrowLeft, 20, '#ccc')" class="feedback-arrow" style="transform: rotate(180deg);" />
			</view>
		</view>
		
		<!-- 微信二维码弹窗 -->
		<view class="wechat-modal" v-if="showWechatModal" @click="closeWechatModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">微信客服</text>
					<view class="modal-close" @click="closeWechatModal">
						<component :is="renderIcon(CircleClose, 40, '#999')" />
					</view>
				</view>
				<view class="modal-body">
					<image class="qr-code" src="/static/images/wechat-qr.jpg" mode="aspectFit"></image>
					<text class="qr-desc">扫码添加客服微信</text>
					<text class="qr-tip">客服微信号：eyehealth_service</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, h } from 'vue'
import { navigation } from '@/utils/navigation.js'
// ElementPlus 图标
import { ArrowLeft, ChatDotRound, Phone, Message, QuestionFilled, Clock, Edit, CircleClose } from '@element-plus/icons-vue'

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
const showWechatModal = ref(false)

// 常见问题数据
const faqList = ref([
	{
		question: '如何查看我的订单状态？',
		answer: '您可以在"我的订单"页面查看所有订单的详细状态，包括待支付、已支付、已发货、已完成等状态。',
		expanded: false
	},
	{
		question: '如何修改收货地址？',
		answer: '在"个人中心"页面点击"收货地址"，可以添加、编辑或删除收货地址，也可以设置默认地址。',
		expanded: false
	},
	{
		question: '如何申请退款？',
		answer: '在订单详情页面点击"申请退款"，填写退款原因，我们会在1-3个工作日内处理您的退款申请。',
		expanded: false
	},
	{
		question: '如何查看健康档案？',
		answer: '在"健康档案"页面可以查看您的所有健康记录，包括视力、眼压等数据，也可以添加新的档案记录。',
		expanded: false
	},
	{
		question: '如何联系客服？',
		answer: '您可以通过在线客服、客服热线400-888-8888、邮箱service@eyehealth.com或微信客服联系我们。',
		expanded: false
	},
	{
		question: '如何获得优惠券？',
		answer: '您可以通过签到、完成任务、参与活动等方式获得优惠券，也可以在"优惠券"页面查看可领取的优惠券。',
		expanded: false
	}
])

// 方法
const startOnlineChat = () => {
	console.log('开始在线客服对话')
	// 跳转到AI对话页面
	navigation.navigateTo('/pages/multimodal-chat/multimodal-chat')
}

const makePhoneCall = () => {
	console.log('拨打客服电话')
	uni.makePhoneCall({
		phoneNumber: '400-888-8888',
		success: () => {
			console.log('拨打电话成功')
		},
		fail: (err) => {
			console.error('拨打电话失败:', err)
			uni.showToast({
				title: '拨打电话失败',
				icon: 'none'
			})
		}
	})
}

const sendEmail = () => {
	console.log('发送邮件')
	uni.showModal({
		title: '邮箱客服',
		content: '是否要发送邮件到 service@eyehealth.com？',
		success: (res) => {
			if (res.confirm) {
				// 这里可以调用系统邮件应用
				uni.showToast({
					title: '请使用邮件应用发送',
					icon: 'none'
				})
			}
		}
	})
}

const openWechat = () => {
	console.log('打开微信客服')
	showWechatModal.value = true
}

const closeWechatModal = () => {
	showWechatModal.value = false
}

const toggleFaq = (index) => {
	faqList.value[index].expanded = !faqList.value[index].expanded
}

const openFeedback = () => {
	console.log('打开意见反馈')
	uni.showModal({
		title: '意见反馈',
		content: '感谢您的反馈！您可以通过以下方式联系我们：\n\n1. 在线客服\n2. 客服热线：400-888-8888\n3. 邮箱：feedback@eyehealth.com',
		showCancel: false,
		confirmText: '知道了'
	})
}

// 生命周期
onMounted(() => {
	console.log('客服中心页面加载完成')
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

.container {
	min-height: 100vh;
	background-color: #f5f5f5;
}

.online-service-section {
	padding: 20rpx;
}

.service-card {
	background-color: white;
	border-radius: 16rpx;
	padding: 30rpx;
	display: flex;
	align-items: center;
	box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.service-icon-wrapper {
	width: 100rpx;
	height: 100rpx;
	border-radius: 20rpx;
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(52, 152, 219, 0.05) 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
}

.service-status {
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.status-dot {
	width: 16rpx;
	height: 16rpx;
	border-radius: 8rpx;
}

.status-dot.online {
	background-color: #27ae60;
}

.status-text {
	font-size: 24rpx;
	color: #27ae60;
	font-weight: 500;
}

.contact-section, .faq-section, .service-time-section, .feedback-section {
	padding: 20rpx;
}

.section-header {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 20rpx;
}

.section-icon {
	flex-shrink: 0;
}

.section-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
}

.contact-list {
	background-color: white;
	border-radius: 16rpx;
	overflow: hidden;
}

.contact-item {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.contact-item:last-child {
	border-bottom: none;
}

.contact-icon-wrapper {
	width: 60rpx;
	height: 60rpx;
	border-radius: 12rpx;
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(52, 152, 219, 0.05) 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.contact-arrow {
	flex-shrink: 0;
}

.question-arrow {
	flex-shrink: 0;
	transition: transform 0.3s ease;
}

.question-arrow.active {
	transform: rotate(270deg);
}

.faq-list {
	background-color: white;
	border-radius: 16rpx;
	overflow: hidden;
}

.faq-item {
	border-bottom: 1rpx solid #f0f0f0;
}

.faq-item:last-child {
	border-bottom: none;
}

.faq-question {
	display: flex;
	align-items: center;
	padding: 30rpx;
}

.question-text {
	flex: 1;
	font-size: 28rpx;
	color: #333;
	font-weight: 500;
}

.faq-answer {
	padding: 0 30rpx 30rpx;
	background-color: #f8f8f8;
}

.answer-text {
	font-size: 26rpx;
	color: #666;
	line-height: 1.6;
}

.time-card {
	background-color: white;
	border-radius: 16rpx;
	padding: 30rpx;
}

.time-item {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 20rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.time-item:last-child {
	border-bottom: none;
}

.time-label {
	font-size: 26rpx;
	color: #666;
}

.time-value {
	font-size: 26rpx;
	color: #333;
	font-weight: bold;
}

.feedback-card {
	background-color: white;
	border-radius: 16rpx;
	padding: 30rpx;
	display: flex;
	align-items: center;
}

.feedback-icon-wrapper {
	width: 60rpx;
	height: 60rpx;
	border-radius: 12rpx;
	background: linear-gradient(135deg, rgba(52, 152, 219, 0.1) 0%, rgba(52, 152, 219, 0.05) 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.feedback-arrow {
	flex-shrink: 0;
}

.modal-close {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.05);
	transition: all 0.3s ease;
}

.modal-close:active {
	background: rgba(0, 0, 0, 0.1);
	transform: scale(0.95);
}

.wechat-modal {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 1000;
}

.modal-content {
	background-color: white;
	border-radius: 20rpx;
	width: 600rpx;
	overflow: hidden;
}

.modal-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
	font-size: 32rpx;
	font-weight: bold;
	color: #333;
}

.modal-close {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.05);
	transition: all 0.3s ease;
}

.modal-close:active {
	background: rgba(0, 0, 0, 0.1);
	transform: scale(0.95);
}

.modal-body {
	padding: 40rpx;
	text-align: center;
}

.qr-code {
	width: 400rpx;
	height: 400rpx;
	margin-bottom: 20rpx;
}

.qr-desc {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	display: block;
	margin-bottom: 10rpx;
}

.qr-tip {
	font-size: 24rpx;
	color: #666;
}
</style>