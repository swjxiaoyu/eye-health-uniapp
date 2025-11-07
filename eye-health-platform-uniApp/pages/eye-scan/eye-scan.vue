<template>
	<view class="container">
		<!-- 自定义头部 -->
		<view class="header">
			<view class="header-content">
				<view class="header-left">
					<view class="logo-circle">
						<component :is="renderIcon(Camera, 40, '#ffffff')" />
					</view>
					<text class="header-title">眼健康分析</text>
				</view>
				<view class="header-right">
					<button class="header-btn" @click="goToHistory">
						<component :is="renderIcon(QuestionFilled, 32, '#3498db')" />
					</button>
					<button class="header-btn" @click="goBack">
						<component :is="renderIcon(User, 32, '#3498db')" />
					</button>
				</view>
			</view>
		</view>

		<!-- 顶部概览：眼部健康智能分析 -->
		<view class="card overview-card">
			<view class="card-title">眼部健康智能分析</view>
			<view class="card-subtitle">通过先进的图像识别技术，快速分析您的眼部健康状况，提供专业建议和初步筛查。</view>
			<view class="feature-grid">
				<view class="feature-item">
					<view class="feature-icon-wrapper">
						<component :is="renderIcon(MagicStick, 36, '#3498db')" />
					</view>
					<text class="feature-text">快速分析</text>
				</view>
				<view class="feature-item">
					<view class="feature-icon-wrapper">
						<component :is="renderIcon(Lock, 36, '#3498db')" />
					</view>
					<text class="feature-text">安全可靠</text>
				</view>
				<view class="feature-item">
					<view class="feature-icon-wrapper">
						<component :is="renderIcon(Document, 36, '#3498db')" />
					</view>
					<text class="feature-text">健康跟踪</text>
				</view>
			</view>
		</view>

		<!-- 选择分析方式 -->
		<view class="card select-card">
			<view class="card-title">选择分析方式</view>
			<view class="method-grid">
				<!-- 相机拍摄 -->
				<view class="method-option" @click="openLiveCamera">
					<view class="method-icon-circle">
						<component :is="renderIcon(Camera, 48, '#3498db')" />
					</view>
					<view class="method-title">相机拍摄</view>
					<view class="method-subtitle">使用手机相机拍摄眼部照片进行分析</view>
					<button class="method-btn primary" @click.stop="openLiveCamera">开始拍摄</button>
				</view>
				<!-- 相册选择 -->
				<view class="method-option" @click="chooseFromAlbum">
					<view class="method-icon-circle">
						<component :is="renderIcon(Picture, 48, '#3498db')" />
					</view>
					<view class="method-title">相册选择</view>
					<view class="method-subtitle">从手机相册中选择眼部照片进行分析</view>
					<button class="method-btn secondary" @click.stop="chooseFromAlbum">选择照片</button>
				</view>
			</view>
		</view>

		<!-- 拍摄指南 -->
		<view class="card guide-card">
			<view class="card-title">拍摄指南</view>
			<view class="guide-list">
				<view class="guide-item">
					<view class="guide-index">1</view>
					<view class="guide-content">
						<view class="guide-title">良好光线</view>
						<view class="guide-desc">确保拍摄环境光线充足，避免强光直射</view>
					</view>
				</view>
				<view class="guide-item">
					<view class="guide-index">2</view>
					<view class="guide-content">
						<view class="guide-title">清晰对焦</view>
						<view class="guide-desc">保持眼睛与相机距离30-50厘米，确保眼部清晰对焦</view>
					</view>
				</view>
				<view class="guide-item">
					<view class="guide-index">3</view>
					<view class="guide-content">
						<view class="guide-title">正视前方</view>
						<view class="guide-desc">保持自然姿势，正视前方，避免眨眼或斜视</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 分析历史预览 -->
		<view class="card history-card">
			<view class="history-header">
				<view class="card-title">分析历史</view>
				<text class="view-all" @click="goToHistory">查看全部</text>
			</view>
			<view v-if="isLoadingHistory" class="loading-state"><text class="loading-text">加载中...</text></view>
			<view v-else>
				<view v-if="historyRecords.length === 0" class="empty-history">暂无记录</view>
				<view v-else class="history-list">
					<view v-for="item in historyRecords.slice(0,2)" :key="item.id" class="history-item" @click="openHistoryItem(item)">
						<image :src="item.imageUrl" class="history-thumb" mode="aspectFill"></image>
						<view class="history-info">
							<view class="history-header-item">
								<view class="history-title">{{ formatHistoryTitle(item) }}</view>
								<view class="history-time">{{ formatHistoryTime(item.createdTime) }}</view>
							</view>
							<view class="history-desc">{{ formatHistoryDesc(item) }}</view>
						</view>
						<view class="history-status" :class="getStatusClass(item.riskLevel)">
							<text class="status-icon">{{ getStatusIcon(item.riskLevel) }}</text>
							<text class="status-text">{{ riskLabel(item.riskLevel) }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 拍照预览卡片（仅在拍照后显示） -->
		<view v-if="capturedImage" class="card preview-card">
			<view class="card-title">照片预览</view>
			<view class="image-preview">
				<image :src="capturedImage" mode="aspectFill" class="preview-image"></image>
				<view class="preview-actions">
					<button class="action-btn retake" @click="retakePhoto">重新拍照</button>
					<button class="action-btn analyze" @click="analyzeImage" :disabled="isAnalyzing">
						{{ isAnalyzing ? '分析中...' : '开始分析' }}
					</button>
				</view>
			</view>
		</view>

		<!-- 分析结果卡片 -->
		<view v-if="analysisResult" class="card result-card">
			<view class="result-header">
				<text class="result-title">分析结果</text>
				<view class="score-badge" :class="getScoreClass()">
					<text class="score-text">{{ analysisResult.healthScore }}分</text>
				</view>
			</view>

			<view class="result-content">
				<!-- 风险等级 -->
				<view class="risk-section">
					<text class="section-label">风险等级</text>
					<view class="risk-badge" :class="getRiskClass()">
						<text class="risk-text">{{ getRiskText() }}</text>
					</view>
				</view>

				<!-- 症状 -->
				<view v-if="analysisResult.symptoms" class="symptom-section">
					<text class="section-label">识别症状</text>
					<view class="symptom-content">
						<mp-html :content="getRenderedContent(analysisResult.symptoms)" :tag-style="tagStyle"></mp-html>
					</view>
				</view>

				<!-- 分析详情 -->
				<view class="analysis-section">
					<text class="section-label">详细分析</text>
					<view class="analysis-content">
						<mp-html :content="getRenderedContent(analysisResult.analysisResult)" :tag-style="tagStyle"></mp-html>
					</view>
				</view>

				<!-- 建议 -->
				<view v-if="analysisResult.recommendations" class="recommendation-section">
					<text class="section-label">改善建议</text>
					<view class="recommendation-content">
						<mp-html :content="getRenderedContent(analysisResult.recommendations)" :tag-style="tagStyle"></mp-html>
					</view>
				</view>
			</view>

			<view class="result-actions">
				<button class="result-btn secondary" @click="goToChat">与AI进一步咨询</button>
				<button class="result-btn primary" @click="saveResult">保存记录</button>
			</view>
		</view>

		<!-- H5 摄像头弹层 -->
		<!-- #ifdef H5 -->
		<uni-popup ref="h5CameraPopup" type="fullscreen" background-color="#000000" v-if="showH5Camera">
			<view class="live-camera-modal">
				<view class="camera-nav">
					<button class="camera-nav-btn" @click="closeH5Camera">
						<text class="nav-icon">←</text>
					</button>
					<text class="camera-nav-title">眼部拍摄</text>
					<button class="camera-nav-btn" @click="switchH5Camera">
						<text class="nav-icon">🔄</text>
					</button>
				</view>
				<view class="camera-preview-area">
					<video ref="h5VideoElement" id="h5-camera-video" class="h5-camera-video" autoplay playsinline></video>
					<view class="camera-guide">
						<view class="guide-circle-outer">
							<view class="guide-circle-inner"></view>
						</view>
						<view class="guide-text-badge">将眼睛对准圆圈内</view>
					</view>
				</view>
				<view class="camera-controls">
					<button class="control-btn" @click="chooseFromAlbum">
						<component :is="renderIcon(Picture, 40, '#ffffff')" />
					</button>
					<button class="capture-btn" @click="takePhotoH5">
						<view class="capture-btn-inner"></view>
					</button>
					<button class="control-btn" @click="closeH5Camera">
						<component :is="renderIcon(Close, 40, '#ffffff')" />
					</button>
				</view>
			</view>
		</uni-popup>
		<!-- #endif -->

		<!-- 实时相机弹层（App/小程序支持） -->
		<!-- #ifndef H5 -->
		<uni-popup ref="cameraPopup" type="fullscreen" background-color="#000000">
			<view v-if="showLiveCamera" class="live-camera-modal">
				<view class="camera-nav">
					<button class="camera-nav-btn" @click="closeLiveCamera">
						<text class="nav-icon">←</text>
					</button>
					<text class="camera-nav-title">眼部拍摄</text>
					<button class="camera-nav-btn" @click="switchCamera">
						<text class="nav-icon">🔄</text>
					</button>
				</view>
				<view class="camera-preview-area">
					<camera class="live-camera" :device-position="devicePosition" flash="off"></camera>
					<view class="camera-guide">
						<view class="guide-circle-outer">
							<view class="guide-circle-inner"></view>
						</view>
						<view class="guide-text-badge">将眼睛对准圆圈内</view>
					</view>
				</view>
				<view class="camera-controls">
					<button class="control-btn" @click="chooseFromAlbum">
						<component :is="renderIcon(Picture, 40, '#ffffff')" />
					</button>
					<button class="capture-btn" @click="takePhotoByCamera">
						<view class="capture-btn-inner"></view>
					</button>
					<button class="control-btn" @click="toggleFlash">
						<text class="control-icon">💡</text>
					</button>
				</view>
			</view>
		</uni-popup>
		<!-- #endif -->

		<!-- 加载遮罩 -->
		<view v-if="isAnalyzing" class="loading-mask">
			<view class="loading-content">
				<view class="loading-spinner"></view>
				<text class="loading-text">AI正在分析中...</text>
				<text class="loading-desc">请稍候，这可能需要几秒钟</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, h } from 'vue'
import { api } from '@/utils/api.js'
import { navigation } from '@/utils/navigation.js'
import MarkdownIt from 'markdown-it'
// ElementPlus 图标
import { Camera, Picture, QuestionFilled, User, Lock, MagicStick, CircleCheck, Document, Right, InfoFilled, CircleCheckFilled, Close } from '@element-plus/icons-vue'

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

// Markdown解析器
const md = new MarkdownIt({
	breaks: true, // 自动换行
	html: true, // 支持 <br>、<b> 等标签
	linkify: true // 自动识别链接
})

// Markdown样式配置
const tagStyle = {
	p: 'line-height: 1.7em; margin: 0.4em 0;',
	pre: 'background-color: #f6f8fa; padding: 8px; border-radius: 6px; overflow-x: auto;',
	code: 'background-color: #f6f8fa; padding: 2px 5px; border-radius: 4px; font-size: 24rpx;',
	h1: 'font-size: 32rpx; font-weight: bold; margin: 20rpx 0;',
	h2: 'font-size: 28rpx; font-weight: bold; margin: 16rpx 0;',
	h3: 'font-size: 26rpx; font-weight: bold; margin: 12rpx 0;',
	ul: 'margin: 10rpx 0; padding-left: 40rpx;',
	ol: 'margin: 10rpx 0; padding-left: 40rpx;',
	li: 'margin: 8rpx 0; line-height: 1.6em;',
	strong: 'font-weight: bold;',
	em: 'font-style: italic;',
	blockquote: 'border-left: 4rpx solid #27ae60; padding-left: 20rpx; margin: 16rpx 0; color: #666;'
}

// 响应式数据
const capturedImage = ref(null)
const isCapturing = ref(false)
const isAnalyzing = ref(false)
const analysisResult = ref(null)

// 实时相机状态
const showLiveCamera = ref(false)
const devicePosition = ref('front') // front/back
let cameraCtx = null

// H5 摄像头相关
const showH5Camera = ref(false)
let h5VideoStream = null
const h5VideoElement = ref(null)

// 历史记录
const isLoadingHistory = ref(false)
const historyRecords = ref([])

// 闪光灯模式
const flashMode = ref('off')

// Markdown渲染方法
const getRenderedContent = (content) => {
	if (!content) return ''
	try {
		return md.render(content)
	} catch (e) {
		console.error('Markdown渲染失败:', e)
		return content
	}
}

// 方法
const goBack = () => {
	uni.navigateBack()
}

const goToHistory = () => {
	uni.navigateTo({
		url: '/pages/eye-scan-history/eye-scan-history'
	})
}

const takePhoto = () => {
	isCapturing.value = true
	
	// 优先调用系统相机，不包含相册选项
	uni.chooseImage({
		count: 1,
		sourceType: ['camera'], // 只使用相机，不包含相册
		sizeType: ['original'],
		success: (res) => {
			console.log('拍照成功:', res)
			capturedImage.value = res.tempFilePaths[0]
			isCapturing.value = false
		},
		fail: (err) => {
			console.error('拍照失败:', err)
			isCapturing.value = false
			
			// 如果相机不可用，提示用户选择图片
			uni.showModal({
				title: '相机不可用',
				content: '无法调用相机，是否从相册选择图片？',
				success: (modalRes) => {
					if (modalRes.confirm) {
						chooseFromAlbum()
					}
				},
				fail: () => {
					uni.showToast({
						title: '拍照失败，请重试',
						icon: 'none'
					})
				}
			})
		}
	})
}

const openLiveCamera = () => {
	// #ifdef H5
	// H5 平台：使用 getUserMedia API 打开摄像头
	openH5Camera()
	// #endif
	// #ifndef H5
	// App/小程序：优先使用实时相机预览
	showLiveCamera.value = true
	nextTickOpenCameraPopup()
	// #endif
}

// H5 平台打开摄像头
const openH5Camera = async () => {
	try {
		// 检查浏览器是否支持 getUserMedia
		if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
			uni.showModal({
				title: '浏览器不支持',
				content: '您的浏览器不支持摄像头访问，是否使用系统相机拍照？',
				success: (res) => {
					if (res.confirm) {
						takePhoto()
					}
				}
			})
			return
		}

		// 先尝试获取所有可用的摄像头设备
		let devices = []
		try {
			devices = await navigator.mediaDevices.enumerateDevices()
		} catch (e) {
			console.warn('无法枚举设备:', e)
		}

		// 请求摄像头权限（先请求权限，否则设备列表可能为空）
		let stream = null
		const facingMode = devicePosition.value === 'front' ? 'user' : 'environment'
		
		try {
			// 先尝试请求的摄像头类型
			stream = await navigator.mediaDevices.getUserMedia({
				video: {
					facingMode: facingMode,
					width: { ideal: 1280 },
					height: { ideal: 720 }
				}
			})
		} catch (firstError) {
			// 如果是设备未找到错误，尝试另一个摄像头
			if (firstError.name === 'NotFoundError' || firstError.name === 'DevicesNotFoundError') {
				console.log('请求的摄像头不存在，尝试另一个摄像头')
				try {
					const alternativeFacingMode = facingMode === 'user' ? 'environment' : 'user'
					stream = await navigator.mediaDevices.getUserMedia({
						video: {
							facingMode: alternativeFacingMode,
							width: { ideal: 1280 },
							height: { ideal: 720 }
						}
					})
					// 更新设备位置
					devicePosition.value = alternativeFacingMode === 'user' ? 'front' : 'back'
				} catch (secondError) {
					// 如果还是失败，尝试不指定 facingMode，让浏览器自动选择
					try {
						stream = await navigator.mediaDevices.getUserMedia({
							video: {
								width: { ideal: 1280 },
								height: { ideal: 720 }
							}
						})
					} catch (thirdError) {
						throw firstError // 抛出原始错误
					}
				}
			} else {
				throw firstError
			}
		}

		if (!stream) {
			throw new Error('无法获取摄像头流')
		}

		h5VideoStream = stream
		showH5Camera.value = true
		
		// 等待 DOM 更新后设置视频流并打开弹窗
		await nextTick()
		setTimeout(() => {
			// 使用 ref 获取 video 元素
			if (h5VideoElement.value) {
				let videoEl = h5VideoElement.value
				
				// uni-app H5 平台可能需要获取原生 DOM
				// #ifdef H5
				// 尝试多种方式获取原生 video 元素
				if (videoEl.$el) {
					videoEl = videoEl.$el
				} else if (videoEl.$el && videoEl.$el.querySelector) {
					videoEl = videoEl.$el.querySelector('video')
				} else if (typeof videoEl.querySelector === 'function') {
					videoEl = videoEl.querySelector('video')
				}
				
				// 如果还是获取不到，尝试通过 ID 获取
				if (!videoEl || videoEl.tagName !== 'VIDEO') {
					videoEl = document.getElementById('h5-camera-video')
				}
				// #endif
				
				if (videoEl && videoEl.tagName === 'VIDEO') {
					videoEl.srcObject = stream
					if (videoEl.play) {
						videoEl.play().catch(err => {
							console.error('视频播放失败:', err)
						})
					}
				} else {
					console.warn('无法获取 video 元素')
				}
			}
			// 打开弹窗
			// #ifdef H5
			if (uni.$refs && uni.$refs.h5CameraPopup) {
				uni.$refs.h5CameraPopup.open()
			}
			// #endif
		}, 300)

	} catch (error) {
		console.error('打开摄像头失败:', error)
		let errorMsg = '无法访问摄像头'
		
		if (error.name === 'NotAllowedError' || error.name === 'PermissionDeniedError') {
			errorMsg = '摄像头权限被拒绝，请在浏览器设置中允许访问摄像头'
		} else if (error.name === 'NotFoundError' || error.name === 'DevicesNotFoundError') {
			errorMsg = '未找到摄像头设备，请检查设备是否连接了摄像头'
		} else if (error.name === 'NotReadableError' || error.name === 'TrackStartError') {
			errorMsg = '摄像头被其他应用占用，请关闭其他应用后重试'
		}

		uni.showModal({
			title: '摄像头访问失败',
			content: errorMsg + '，是否使用系统相机拍照或从相册选择图片？',
			success: (res) => {
				if (res.confirm) {
					// 先尝试系统相机
					takePhoto()
				}
			}
		})
	}
}

// H5 关闭摄像头
const closeH5Camera = () => {
	if (h5VideoStream) {
		h5VideoStream.getTracks().forEach(track => track.stop())
		h5VideoStream = null
	}
	if (h5VideoElement.value) {
		const video = h5VideoElement.value
		const videoEl = video.$el || video
		if (videoEl && videoEl.srcObject) {
			videoEl.srcObject = null
		} else if (video.srcObject) {
			video.srcObject = null
		}
	}
	showH5Camera.value = false
	// 关闭弹窗
	// #ifdef H5
	if (uni.$refs && uni.$refs.h5CameraPopup) {
		uni.$refs.h5CameraPopup.close()
	}
	// #endif
}

// H5 拍照
const takePhotoH5 = () => {
	if (!h5VideoElement.value) {
		uni.showToast({
			title: '摄像头未就绪',
			icon: 'none'
		})
		return
	}

	try {
		const video = h5VideoElement.value
		const videoEl = video.$el || video
		const actualVideo = videoEl.tagName === 'VIDEO' ? videoEl : video
		
		if (!actualVideo || !actualVideo.videoWidth) {
			uni.showToast({
				title: '视频未就绪，请稍候',
				icon: 'none'
			})
			return
		}

		const canvas = document.createElement('canvas')
		canvas.width = actualVideo.videoWidth || actualVideo.clientWidth
		canvas.height = actualVideo.videoHeight || actualVideo.clientHeight
		
		const ctx = canvas.getContext('2d')
		ctx.drawImage(actualVideo, 0, 0, canvas.width, canvas.height)
		
		// 将 canvas 转换为图片
		canvas.toBlob((blob) => {
			const url = URL.createObjectURL(blob)
			capturedImage.value = url
			closeH5Camera()
			uni.showToast({
				title: '拍照成功',
				icon: 'success'
			})
		}, 'image/jpeg', 0.9)

	} catch (error) {
		console.error('H5 拍照失败:', error)
		uni.showToast({
			title: '拍照失败: ' + error.message,
			icon: 'none'
		})
	}
}

// H5 切换前后摄像头
const switchH5Camera = async () => {
	devicePosition.value = devicePosition.value === 'front' ? 'back' : 'front'
	
	// 关闭当前摄像头
	closeH5Camera()
	
	// 重新打开摄像头
	setTimeout(() => {
		openH5Camera()
	}, 300)
}

const nextTickOpenCameraPopup = () => {
	setTimeout(() => {
		if (uni.$refs && uni.$refs.cameraPopup) {
			uni.$refs.cameraPopup.open()
		}
		try {
			cameraCtx = uni.createCameraContext()
		} catch (e) {
			console.warn('创建相机上下文失败，回退到系统拍照')
			openLiveCameraFallback()
		}
	}, 50)
}

const openLiveCameraFallback = () => {
	// 实时相机失败，回退到系统相机
	closeLiveCamera()
	takePhoto()
}

const closeLiveCamera = () => {
	showLiveCamera.value = false
	if (uni.$refs && uni.$refs.cameraPopup) {
		uni.$refs.cameraPopup.close()
	}
}

const switchCamera = () => {
	devicePosition.value = devicePosition.value === 'front' ? 'back' : 'front'
}

const takePhotoByCamera = () => {
	try {
		if (!cameraCtx) cameraCtx = uni.createCameraContext()
		cameraCtx.takePhoto({
			quality: 'high',
			success: (res) => {
				capturedImage.value = res.tempImagePath
				closeLiveCamera()
			},
			fail: (err) => {
				console.error('实时相机拍照失败:', err)
				closeLiveCamera()
				// 实时相机失败，提示用户使用系统相机或选择图片
				uni.showModal({
					title: '相机拍照失败',
					content: '实时相机不可用，是否使用系统相机拍照？',
					success: (modalRes) => {
						if (modalRes.confirm) {
							takePhoto()
						}
					}
				})
			}
		})
	} catch (e) {
		console.error('调用实时相机失败:', e)
		closeLiveCamera()
		// 异常情况，提示用户使用系统相机或选择图片
		uni.showModal({
			title: '相机异常',
			content: '实时相机异常，是否使用系统相机拍照？',
			success: (modalRes) => {
				if (modalRes.confirm) {
					takePhoto()
				}
			}
		})
	}
}

const retakePhoto = () => {
	capturedImage.value = null
	analysisResult.value = null
}

const analyzeImage = async () => {
	if (!capturedImage.value) {
		uni.showToast({
			title: '请先拍照',
			icon: 'none'
		})
		return
	}

	const userInfo = uni.getStorageSync('userInfo')
	if (!userInfo || !userInfo.id) {
		uni.showToast({
			title: '请先登录',
			icon: 'none'
		})
		setTimeout(() => {
			uni.navigateTo({
				url: '/pages/login/login'
			})
		}, 1500)
		return
	}

	try {
		isAnalyzing.value = true
		analysisResult.value = null

		// 上传图片并分析
		const response = await api.scan.scanEye(userInfo.id, capturedImage.value)
		
		if (response.code === 200 && response.data) {
			analysisResult.value = response.data
			uni.showToast({
				title: '分析完成',
				icon: 'success'
			})
		} else {
			throw new Error(response.message || '分析失败')
		}
	} catch (error) {
		console.error('分析失败:', error)
		uni.showToast({
			title: error.message || '分析失败，请重试',
			icon: 'none',
			duration: 3000
		})
	} finally {
		isAnalyzing.value = false
	}
}

const saveResult = () => {
	if (!analysisResult.value) {
		return
	}

	uni.showToast({
		title: '记录已保存',
		icon: 'success'
	})

	// 结果已经通过API保存，这里只是提示
	setTimeout(() => {
		goToHistory()
	}, 1500)
}

const goToChat = () => {
	if (!analysisResult.value || !analysisResult.value.sessionId) {
		uni.showToast({
			title: '会话信息缺失',
			icon: 'none'
		})
		return
	}

	// 跳转到AI对话页面，并带上会话ID
	uni.navigateTo({
		url: `/pages/multimodal-chat/multimodal-chat?sessionId=${analysisResult.value.sessionId}`
	})
}

const getScoreClass = () => {
	if (!analysisResult.value) return ''
	const score = analysisResult.value.healthScore || 0
	if (score >= 80) return 'score-good'
	if (score >= 60) return 'score-normal'
	return 'score-poor'
}

const getRiskClass = () => {
	if (!analysisResult.value) return ''
	const risk = analysisResult.value.riskLevel || 'medium'
	return `risk-${risk}`
}

const getRiskText = () => {
	if (!analysisResult.value) return '未知'
	const risk = analysisResult.value.riskLevel || 'medium'
	const riskMap = {
		low: '低风险',
		medium: '中等风险',
		high: '高风险'
	}
	return riskMap[risk] || '未知'
}

// 历史 - 辅助展示
const riskLabel = (risk) => {
	const map = { low: '正常', medium: '轻度异常', high: '异常' }
	return map[risk] || '未知'
}

const riskChipClass = (risk) => {
	return `chip-${risk || 'medium'}`
}

const formatHistoryTitle = (item) => {
	return item.title || '全面眼部检查'
}

const formatHistorySub = (item) => {
	const score = item.healthScore != null ? `${item.healthScore}分` : '—'
	return `评分 ${score}`
}

const formatHistoryTime = (time) => {
	if (!time) return ''
	const date = new Date(time)
	const now = new Date()
	const diff = now - date
	
	if (diff < 60000) {
		return '刚刚'
	} else if (diff < 3600000) {
		return `${Math.floor(diff / 60000)}分钟前`
	} else if (diff < 86400000) {
		return `${Math.floor(diff / 3600000)}小时前`
	} else if (diff < 604800000) {
		const days = Math.floor(diff / 86400000)
		if (days === 1) return '昨天'
		if (days === 2) return '2天前'
		return `${days}天前`
	} else if (diff < 2592000000) {
		return `${Math.floor(diff / 604800000)}周前`
	} else {
		return `${Math.floor(diff / 2592000000)}个月前`
	}
}

const formatHistoryDesc = (item) => {
	if (item.symptoms) {
		return item.symptoms.length > 40 ? item.symptoms.substring(0, 40) + '...' : item.symptoms
	}
	return '双眼视力正常，眼压正常，无明显异常'
}

const getStatusClass = (risk) => {
	const map = {
		low: 'status-success',
		medium: 'status-warning',
		high: 'status-danger'
	}
	return map[risk] || 'status-warning'
}

const getStatusIcon = (risk) => {
	const map = {
		low: '✓',
		medium: '⚠',
		high: '✕'
	}
	return map[risk] || '⚠'
}

const chooseFromAlbum = () => {
	// 如果相机打开，先关闭
	if (showLiveCamera.value) {
		closeLiveCamera()
	}
	// #ifdef H5
	if (showH5Camera.value) {
		closeH5Camera()
	}
	// #endif
	
	uni.chooseImage({
		count: 1,
		sourceType: ['album'],
		sizeType: ['original'],
		success: (res) => {
			capturedImage.value = res.tempFilePaths[0]
		},
		fail: (err) => {
			console.error('选择照片失败:', err)
			uni.showToast({
				title: '选择照片失败',
				icon: 'none'
			})
		}
	})
}

const toggleFlash = () => {
	flashMode.value = flashMode.value === 'off' ? 'on' : 'off'
}

const openHistoryItem = (item) => {
	uni.navigateTo({ url: `/pages/eye-scan-history/eye-scan-history` })
}

const loadHistory = async () => {
	try {
		isLoadingHistory.value = true
		const userInfo = uni.getStorageSync('userInfo')
		if (!userInfo || !userInfo.id) return
		const res = await api.scan.getScanHistory(userInfo.id)
		if (res && res.code === 200 && Array.isArray(res.data)) {
			historyRecords.value = res.data
		}
	} catch (e) {
		console.error('加载扫描历史失败', e)
	} finally {
		isLoadingHistory.value = false
	}
}

onMounted(() => {
	loadHistory()
})

// 组件卸载时清理 H5 摄像头资源
onUnmounted(() => {
	// #ifdef H5
	if (h5VideoStream) {
		h5VideoStream.getTracks().forEach(track => track.stop())
		h5VideoStream = null
	}
	if (h5VideoElement.value) {
		const video = h5VideoElement.value
		const videoEl = video.$el || video
		if (videoEl && videoEl.srcObject) {
			videoEl.srcObject = null
		} else if (video.srcObject) {
			video.srcObject = null
		}
	}
	// #endif
})
</script>

<style scoped>
/* 配色变量 - 参考HTML设计 */
:root {
	--primary: #165DFF;
	--secondary: #36CFC9;
	--success: #00B42A;
	--warning: #FF7D00;
	--danger: #F53F3F;
	--neutral: #F5F7FA;
	--light: #F2F3F5;
	--dark: #1D2129;
	--gray-light: #C9CDD4;
	--gray-medium: #86909C;
	--gray-dark: #4E5969;
}

.container {
	min-height: 100vh;
	background: var(--neutral);
}

/* 头部样式 - 参考HTML白色背景设计 */
.header {
	background: #fff;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
	padding: 24rpx 32rpx;
	position: sticky;
	top: 0;
	z-index: 100;
}

.header-content {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.header-left {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.logo-circle {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 4rpx 12rpx rgba(52, 152, 219, 0.3);
}

.logo-icon {
	font-size: 40rpx;
}

.header-title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
}

.header-right {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.header-btn {
	width: 72rpx;
	height: 72rpx;
	border-radius: 50%;
	background: #EBF5FB;
	display: flex;
	align-items: center;
	justify-content: center;
	border: none;
	transition: all 0.3s ease;
}

.header-btn:active {
	transform: scale(0.95);
	background: rgba(52, 152, 219, 0.2);
}

.btn-icon {
	font-size: 32rpx;
	color: var(--gray-dark);
}

/* 通用卡片 */
.card {
	background: #fff;
	border-radius: 48rpx;
	padding: 48rpx;
	margin: 24rpx 32rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.card-title {
	font-size: 36rpx;
	font-weight: bold;
	color: var(--dark);
	margin-bottom: 24rpx;
}

.card-subtitle {
	font-size: 26rpx;
	color: var(--gray-medium);
	line-height: 1.6;
	margin-bottom: 32rpx;
}

/* 概览特性 */
.feature-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 24rpx;
}

.feature-item {
	background: #fff;
	border-radius: 32rpx;
	padding: 32rpx 24rpx;
	text-align: center;
	border: 2rpx solid #f0f0f0;
	transition: all 0.3s ease;
}

.feature-item:active {
	transform: scale(0.98);
	border-color: #3498db;
}

.feature-icon-wrapper {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: #EBF5FB;
	display: flex;
	align-items: center;
	justify-content: center;
	margin: 0 auto 16rpx;
	transition: all 0.3s ease;
}

.feature-icon-wrapper .icon-svg {
	color: #3498db;
}

.feature-text {
	font-size: 24rpx;
	font-weight: 500;
	color: #333;
}

/* 选择分析方式 */
.method-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 32rpx;
}

.method-option {
	border: 2rpx dashed var(--gray-light);
	border-radius: 32rpx;
	padding: 32rpx;
	text-align: center;
	transition: all 0.3s;
}

.method-icon-circle {
	width: 128rpx;
	height: 128rpx;
	border-radius: 50%;
	background: #EBF5FB;
	display: flex;
	align-items: center;
	justify-content: center;
	margin: 0 auto 32rpx;
	transition: all 0.3s ease;
}

.method-icon-circle .icon-svg {
	color: #3498db;
}

.method-option:active .method-icon-circle {
	transform: scale(1.05);
	background: rgba(52, 152, 219, 0.15);
}

.method-icon {
	font-size: 64rpx;
}

.method-title {
	font-weight: bold;
	font-size: 28rpx;
	color: var(--dark);
	margin-bottom: 12rpx;
}

.method-subtitle {
	font-size: 24rpx;
	color: var(--gray-medium);
	margin-bottom: 24rpx;
}

.method-btn {
	border-radius: 50rpx;
	padding: 18rpx 36rpx;
	border: none;
	font-size: 24rpx;
	font-weight: 500;
}

.method-btn.primary {
	background: #3498db;
	color: #fff;
	transition: all 0.3s ease;
}

.method-btn.primary:active {
	background: #2980b9;
	transform: scale(0.98);
}

.method-btn.secondary {
	background: #fff;
	color: #3498db;
	border: 2rpx solid #3498db;
	transition: all 0.3s ease;
}

.method-btn.secondary:active {
	background: #EBF5FB;
	transform: scale(0.98);
}

/* 拍摄指南 */
.guide-list {
	display: flex;
	flex-direction: column;
	gap: 32rpx;
}

.guide-item {
	display: flex;
	gap: 24rpx;
	align-items: flex-start;
}

.guide-index {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	background: rgba(22, 93, 255, 0.1);
	color: var(--primary);
	display: flex;
	align-items: center;
	justify-content: center;
	font-weight: bold;
	font-size: 28rpx;
	flex-shrink: 0;
}

.guide-content {
	flex: 1;
}

.guide-title {
	font-size: 28rpx;
	font-weight: 600;
	color: var(--dark);
	margin-bottom: 8rpx;
}

.guide-desc {
	font-size: 24rpx;
	color: var(--gray-medium);
	line-height: 1.6;
}

/* 历史预览 */
.history-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 24rpx;
}

.view-all {
	color: var(--primary);
	font-size: 24rpx;
	font-weight: 500;
}

.history-list {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.history-item {
	display: flex;
	align-items: center;
	padding: 32rpx;
	border: 2rpx solid rgba(201, 205, 212, 0.5);
	border-radius: 32rpx;
	gap: 24rpx;
}

.history-thumb {
	width: 128rpx;
	height: 128rpx;
	border-radius: 24rpx;
	flex-shrink: 0;
	background: var(--light);
}

.history-info {
	flex: 1;
	min-width: 0;
}

.history-header-item {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	margin-bottom: 12rpx;
}

.history-title {
	font-size: 28rpx;
	font-weight: 500;
	color: var(--dark);
}

.history-time {
	font-size: 22rpx;
	color: var(--gray-medium);
}

.history-desc {
	font-size: 24rpx;
	color: var(--gray-medium);
	line-height: 1.5;
}

.history-status {
	font-size: 24rpx;
	font-weight: 500;
	display: flex;
	align-items: center;
	gap: 8rpx;
	flex-shrink: 0;
}

.status-icon {
	font-size: 28rpx;
}

.status-success {
	color: var(--success);
}

.status-warning {
	color: var(--warning);
}

.status-danger {
	color: var(--danger);
}

.status-text {
	font-size: 24rpx;
}

/* 加载状态 */
.loading-state {
	padding: 60rpx 0;
	text-align: center;
}

.loading-text {
	font-size: 28rpx;
	color: var(--gray-medium);
}

.empty-history {
	padding: 60rpx 0;
	text-align: center;
	font-size: 28rpx;
	color: var(--gray-medium);
}

/* 预览卡片 */
.preview-card {
	margin-bottom: 24rpx;
}

/* 实时相机弹层样式 */
.live-camera-modal {
	position: relative;
	height: 100%;
	display: flex;
	flex-direction: column;
	background: #000;
}

.camera-nav {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 32rpx;
	z-index: 10;
}

.camera-nav-btn {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.3);
	backdrop-filter: blur(8rpx);
	display: flex;
	align-items: center;
	justify-content: center;
	border: none;
}

.nav-icon {
	font-size: 36rpx;
	color: #fff;
}

.camera-nav-title {
	font-size: 32rpx;
	font-weight: 500;
	color: #fff;
}

.camera-preview-area {
	flex: 1;
	position: relative;
	display: flex;
	align-items: center;
	justify-content: center;
}

.live-camera {
	width: 100%;
	height: 100%;
	background: #000;
}

/* H5 视频样式 */
.h5-camera-video {
	width: 100%;
	height: 100%;
	object-fit: cover;
	background-color: #000;
	transform: scaleX(-1); /* 镜像翻转，使预览更自然 */
}

.camera-guide {
	position: absolute;
	pointer-events: none;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}

.guide-circle-outer {
	width: 512rpx;
	height: 512rpx;
	border-radius: 50%;
	border: 4rpx solid rgba(255, 255, 255, 0.8);
	display: flex;
	align-items: center;
	justify-content: center;
}

.guide-circle-inner {
	width: 384rpx;
	height: 384rpx;
	border-radius: 50%;
	border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.guide-text-badge {
	position: absolute;
	bottom: -80rpx;
	left: 50%;
	transform: translateX(-50%);
	color: #fff;
	font-size: 24rpx;
	background: rgba(0, 0, 0, 0.5);
	padding: 12rpx 24rpx;
	border-radius: 50rpx;
	backdrop-filter: blur(8rpx);
}

.camera-controls {
	display: flex;
	justify-content: center;
	align-items: center;
	padding: 48rpx 32rpx;
	gap: 80rpx;
	z-index: 10;
}

.control-btn {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.2);
	backdrop-filter: blur(8rpx);
	display: flex;
	align-items: center;
	justify-content: center;
	border: none;
}

.control-icon {
	font-size: 40rpx;
	color: #fff;
}

.capture-btn {
	width: 128rpx;
	height: 128rpx;
	border-radius: 50%;
	background: #fff;
	border: 8rpx solid rgba(0, 0, 0, 0.3);
	display: flex;
	align-items: center;
	justify-content: center;
	border: none;
}

.capture-btn-inner {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	background: #fff;
	box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.3);
}

/* 图片预览 */
.image-preview {
	display: flex;
	flex-direction: column;
	align-items: center;
}

.preview-image {
	width: 100%;
	max-width: 600rpx;
	height: 600rpx;
	border-radius: 48rpx;
	margin-bottom: 32rpx;
	box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.1);
}

.preview-actions {
	display: flex;
	gap: 24rpx;
	width: 100%;
}

.action-btn {
	flex: 1;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	font-weight: 500;
	border: none;
}

.action-btn.retake {
	background: var(--light);
	color: var(--gray-dark);
	border: 2rpx solid var(--gray-light);
}

.action-btn.analyze {
	background: var(--primary);
	color: white;
}

.action-btn:disabled {
	opacity: 0.6;
}

/* 分析结果 */
.result-area {
	background: white;
	border-radius: 48rpx;
	padding: 48rpx;
	margin: 24rpx 32rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.result-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 40rpx;
	padding-bottom: 30rpx;
	border-bottom: 2rpx solid var(--light);
}

.result-title {
	font-size: 36rpx;
	font-weight: bold;
	color: var(--dark);
}

.score-badge {
	padding: 12rpx 24rpx;
	border-radius: 50rpx;
	font-weight: bold;
	font-size: 28rpx;
}

.score-badge.score-good {
	background: rgba(0, 180, 42, 0.1);
	color: var(--success);
}

.score-badge.score-normal {
	background: rgba(255, 125, 0, 0.1);
	color: var(--warning);
}

.score-badge.score-poor {
	background: rgba(245, 63, 63, 0.1);
	color: var(--danger);
}

.score-text {
	font-size: 32rpx;
}

.result-content {
	margin-bottom: 40rpx;
}

.risk-section, .symptom-section, .analysis-section, .recommendation-section {
	margin-bottom: 32rpx;
}

.section-label {
	display: block;
	font-size: 28rpx;
	font-weight: bold;
	color: var(--dark);
	margin-bottom: 20rpx;
}

.risk-badge {
	display: inline-block;
	padding: 12rpx 24rpx;
	border-radius: 50rpx;
	font-size: 26rpx;
	font-weight: 500;
}

.risk-badge.risk-low {
	background: rgba(0, 180, 42, 0.1);
	color: var(--success);
}

.risk-badge.risk-medium {
	background: rgba(255, 125, 0, 0.1);
	color: var(--warning);
}

.risk-badge.risk-high {
	background: rgba(245, 63, 63, 0.1);
	color: var(--danger);
}

.symptom-content, .analysis-content, .recommendation-content {
	font-size: 26rpx;
	color: var(--gray-medium);
	line-height: 1.8;
	word-wrap: break-word;
}

.result-actions {
	display: flex;
	gap: 20rpx;
	margin-top: 40rpx;
}

.result-btn {
	flex: 1;
	padding: 24rpx;
	border-radius: 50rpx;
	font-size: 28rpx;
	border: none;
	font-weight: 500;
}

.result-btn.secondary {
	background: var(--light);
	color: var(--gray-dark);
	border: 2rpx solid var(--gray-light);
}

.result-btn.primary {
	background: var(--primary);
	color: white;
}

/* 加载遮罩 */
.loading-mask {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.7);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 999;
	backdrop-filter: blur(4rpx);
}

.loading-content {
	background: white;
	border-radius: 48rpx;
	padding: 60rpx;
	text-align: center;
	max-width: 500rpx;
	margin: 0 40rpx;
}

.loading-spinner {
	width: 80rpx;
	height: 80rpx;
	border: 4rpx solid rgba(22, 93, 255, 0.2);
	border-top-color: var(--primary);
	border-radius: 50%;
	animation: spin 1s linear infinite;
	margin: 0 auto 30rpx;
}

@keyframes spin {
	to { transform: rotate(360deg); }
}

.loading-text {
	display: block;
	font-size: 32rpx;
	font-weight: bold;
	color: var(--dark);
	margin-bottom: 20rpx;
}

.loading-desc {
	display: block;
	font-size: 24rpx;
	color: var(--gray-medium);
}

</style>


