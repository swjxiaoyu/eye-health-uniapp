// API请求工具
// 导入配置（支持动态配置和不同环境）
import { BASE_URL as CONFIG_BASE_URL } from './config.js'

// 使用配置的 BASE_URL，如果没有配置则使用默认值
const BASE_URL = CONFIG_BASE_URL || 'http://localhost:8080/api'

// 开发环境配置
let isDev = false
try {
  // #ifdef H5
  isDev = process.env.NODE_ENV === 'development'
  // #endif
} catch (e) {
  isDev = false
}

// 获取当前用户ID
const getCurrentUserId = () => {
	const userInfo = uni.getStorageSync('userInfo')
	return userInfo ? userInfo.id : null
}

// 请求拦截器（导出供其他模块使用）
export const request = (options) => {
	return new Promise((resolve, reject) => {
		let loadingShown = false
		
		// 添加loading
		if (options.loading !== false) {
			try {
				uni.showLoading({
					title: options.loadingText || '请求中...',
					mask: true
				})
				loadingShown = true
			} catch (e) {
				console.warn('showLoading 失败:', e)
			}
		}
		
		// 确保 hideLoading 总是被调用
		const hideLoadingSafe = () => {
			if (loadingShown) {
				try {
					uni.hideLoading()
					loadingShown = false
				} catch (e) {
					// 忽略 hideLoading 错误
				}
			}
		}
		
		// 构建完整URL
		const url = options.url.startsWith('http') ? options.url : BASE_URL + options.url
		
		// 构建请求头
		const header = {
			'Content-Type': 'application/json',
			'ngrok-skip-browser-warning': 'true', // 跳过 ngrok 浏览器警告（如果使用 ngrok）
			...options.header
		}
		
		// 添加token
		const token = uni.getStorageSync('token')
		if (token) {
			header['Authorization'] = `Bearer ${token}`
		}
		
		// 开发环境打印请求信息
		if (isDev) {
			console.log('API请求:', {
				url,
				method: options.method || 'GET',
				data: options.data,
				header
			})
		}
		
		// 发起请求
		uni.request({
			url,
			method: options.method || 'GET',
			data: options.data,
			header,
			timeout: options.timeout || 15000, // 增加超时时间到15秒
			success: (res) => {
				hideLoadingSafe()
				
				// 开发环境打印响应信息
				if (isDev) {
					console.log('API响应:', res)
				}
				
				// 处理响应
				if (res.statusCode === 200) {
					if (res.data && res.data.code === 200) {
						resolve(res.data)
					} else if (res.data && res.data.code !== undefined && res.data.code !== 200) {
						// 业务错误（有code但不是200）
						const errorMsg = res.data?.message || '系统异常，请联系管理员'
						// 如果设置了 showError: false，则不显示错误提示
						if (options.showError !== false) {
							uni.showToast({
								title: errorMsg,
								icon: 'none',
								duration: 3000
							})
						}
						reject(new Error(errorMsg))
					} else {
						// 没有code字段，可能是直接返回数据
						resolve(res.data)
					}
				} else if (res.statusCode === 401) {
					// 未授权，清除token并跳转登录
					uni.removeStorageSync('token')
					uni.removeStorageSync('userInfo')
					uni.showToast({
						title: '登录已过期，请重新登录',
						icon: 'none'
					})
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login'
						})
					}, 1500)
					reject(new Error('未授权'))
				} else {
					// 网络错误
					const errorMsg = `网络错误 (${res.statusCode})`
					uni.showToast({
						title: errorMsg,
						icon: 'none',
						duration: 3000
					})
					reject(new Error(errorMsg))
				}
			},
			fail: (err) => {
				hideLoadingSafe()
				
				// 开发环境打印错误信息
				if (isDev) {
					console.error('API请求失败:', err)
				}
				
				let errorMsg = '网络连接失败'
				
				// 根据错误类型提供更具体的错误信息
				if (err.errMsg) {
					if (err.errMsg.includes('CORS')) {
						errorMsg = '跨域请求被阻止，请检查后端CORS配置'
					} else if (err.errMsg.includes('timeout')) {
						errorMsg = '请求超时，请重试'
					} else if (err.errMsg.includes('fail') || err.errMsg.includes('ERR_CONNECTION_REFUSED')) {
						errorMsg = '无法连接到服务器，请检查后端服务是否运行'
					}
				}
				
				// 如果设置了 showError: false，则不显示错误提示
				if (options.showError !== false) {
					uni.showToast({
						title: errorMsg,
						icon: 'none',
						duration: 3000
					})
				}
				reject(new Error(errorMsg))
			},
			complete: () => {
				// 确保在请求完成时关闭 loading
				hideLoadingSafe()
			}
		})
	})
}

// API方法
export const api = {
	// 统一请求方法（导出供其他模块使用）
	request,
	// 用户相关
	user: {
		// 用户登录
		login(data) {
			return request({
				url: '/user/login',
				method: 'POST',
				data,
				loadingText: '登录中...'
			})
		},
		
		// 用户注册
		register(data) {
			return request({
				url: '/user/register',
				method: 'POST',
				data,
				loadingText: '注册中...'
			})
		},
		
		// 获取用户信息
		getUserInfo(options = {}) {
			return request({
				url: '/user/info',
				method: 'GET',
				...options
			})
		},
		
		// 更新用户信息
		updateUserInfo(data) {
			return request({
				url: '/user/info',
				method: 'PUT',
				data,
				loadingText: '更新中...'
			})
		},
		
		// 获取用户统计数据
		getUserStats(options = {}) {
			return request({
				url: '/user/stats',
				method: 'GET',
				...options
			})
		},
		
		// 修改密码
		changePassword(data) {
			return request({
				url: '/user/password',
				method: 'PUT',
				data,
				loadingText: '修改中...'
			})
		}
	},
	
	// 钱包登录
	walletLogin(data) {
		return request({
			url: '/user/wallet-login',
			method: 'POST',
			data,
			loadingText: '钱包登录中...',
			loading: false // 已经在外层显示loading了
		})
	},
	
	// 轮播图相关
	banner: {
		// 获取轮播图列表
		getBannerList() {
			return request({
				url: '/banner/list',
				method: 'GET'
			})
		},
		
		// 获取轮播图详情
		getBannerDetail(id) {
			return request({
				url: `/banner/${id}`,
				method: 'GET'
			})
		},
		
		// 点击轮播图
		clickBanner(id) {
			return request({
				url: `/banner/click/${id}`,
				method: 'POST'
			})
		}
	},
	
	// 商品相关
	goods: {
		// 获取商品列表
		getGoodsList(params) {
			return request({
				url: '/goods/list',
				method: 'GET',
				data: params
			})
		},
		
		// 获取商品详情
		getGoodsDetail(id) {
			return request({
				url: `/goods/${id}`,
				method: 'GET'
			})
		},
		
		// 获取推荐商品
		getRecommendGoods() {
			return request({
				url: '/goods/recommend',
				method: 'GET'
			})
		},
		
		// 搜索商品
		searchGoods(params) {
			return request({
				url: '/goods/search',
				method: 'GET',
				data: params
			})
		},
		
		// 获取商品分类
		getGoodsCategories() {
			return request({
				url: '/goods/categories/list',
				method: 'GET',
				showError: false // 分类列表加载失败时不显示错误提示
			})
		},
		
		// 收藏商品
		addToFavorites(goodsId) {
			return request({
				url: `/goods/favorites/${goodsId}`,
				method: 'POST',
				loadingText: '收藏中...'
			})
		},
		
		// 取消收藏商品
		removeFromFavorites(goodsId) {
			return request({
				url: `/goods/favorites/${goodsId}`,
				method: 'DELETE',
				loadingText: '取消收藏中...'
			})
		},
		
		// 获取用户收藏商品列表
		getUserFavorites() {
			return request({
				url: '/goods/favorites',
				method: 'GET'
			})
		},
		
		// 检查商品是否已收藏
		checkFavoriteStatus(goodsId) {
			return request({
				url: `/goods/favorites/${goodsId}/status`,
				method: 'GET',
				showError: false, // 收藏状态检查失败时不显示错误提示
				loading: false // 不显示loading
			})
		},
		
		// 提交商品评价
		submitReview(data) {
			return request({
				url: '/goods/review/submit',
				method: 'POST',
				data,
				loadingText: '提交评价中...'
			})
		},
		
		// 获取订单的评价列表
		getReviewsByOrder(orderId) {
			return request({
				url: `/goods/review/order/${orderId}`,
				method: 'GET'
			})
		},
		
		// 获取商品的评价列表
		getReviewsByGoods(goodsId, current, size) {
			return request({
				url: `/goods/review/goods/${goodsId}?current=${current || 1}&size=${size || 10}`,
				method: 'GET'
			})
		},
		
		// 获取用户的评价列表
		getMyReviews() {
			return request({
				url: '/goods/review/my',
				method: 'GET'
			})
		},
		
		// 获取评价详情
		getReviewDetail(reviewId) {
			return request({
				url: `/goods/review/${reviewId}`,
				method: 'GET'
			})
		},
		
		// 删除评价
		deleteReview(reviewId) {
			return request({
				url: `/goods/review/${reviewId}`,
				method: 'DELETE',
				loadingText: '删除中...'
			})
		}
	},
	
	// 订单相关
	order: {
		// 获取订单列表
		getOrderList(params) {
			return request({
				url: '/order/list',
				method: 'GET',
				data: params
			})
		},
		
		// 获取订单详情
		getOrderDetail(id) {
			return request({
				url: `/order/${id}`,
				method: 'GET'
			})
		},
		
		// 创建订单
		createOrder(data) {
			return request({
				url: '/order/create',
				method: 'POST',
				data,
				loadingText: '创建订单中...'
			})
		},
		
		// 取消订单
		cancelOrder(id, reason) {
			return request({
				url: `/order/${id}/cancel?reason=${encodeURIComponent(reason)}`,
				method: 'PUT',
				loadingText: '取消订单中...'
			})
		},
		
		// 确认收货
		confirmOrder(id) {
			return request({
				url: `/order/${id}/confirm`,
				method: 'PUT',
				loadingText: '确认收货中...'
			})
		},
		
		// 更新订单支付状态
		updateOrderPaymentStatus(id, paymentData) {
			return request({
				url: `/order/${id}/payment-status`,
				method: 'PUT',
				data: paymentData,
				loading: false // 已在外部显示loading
			})
		}
	},
	
	// 支付相关
	payment: {
		// 创建支付
		createPayment(data) {
			return request({
				url: '/payment/create',
				method: 'POST',
				data,
				loadingText: '创建支付中...'
			})
		},
		
		// 查询支付状态
		queryPayment(id) {
			return request({
				url: `/payment/query/${id}`,
				method: 'GET'
			})
		},
		
		// 申请退款
		refund(data) {
			return request({
				url: '/payment/refund',
				method: 'POST',
				data,
				loadingText: '申请退款中...'
			})
		}
	},
	
	// 购物车相关
	// 退款相关
	refund: {
		// 发起退款请求
		requestRefund(data) {
			return request({
				url: '/refund/request',
				method: 'POST',
				data,
				loadingText: '提交退款请求中...',
				loading: false // 已在外部显示loading
			})
		},
		
		// 更新退款请求的区块链信息
		updateRefundBlockchain(refundRequestId, data) {
			return request({
				url: `/refund/${refundRequestId}/blockchain`,
				method: 'PUT',
				data,
				loading: false
			})
		},
		
		// 获取退款请求详情
		getRefundDetail(refundRequestId) {
			return request({
				url: `/refund/${refundRequestId}`,
				method: 'GET'
			})
		},
		
		// 根据订单ID获取退款请求
		getRefundByOrderId(orderId) {
			return request({
				url: `/refund/order/${orderId}`,
				method: 'GET'
			})
		},
		
		// 获取用户的退款请求列表
		getUserRefunds(params) {
			return request({
				url: '/refund/list',
				method: 'GET',
				data: params
			})
		}
	},
	
	cart: {
		// 添加到购物车
		addToCart(data) {
			return request({
				url: `/cart/add?goodsId=${data.goodsId}&quantity=${data.quantity || 1}`,
				method: 'POST',
				loadingText: '添加中...'
			})
		},
		
		// 获取购物车列表
		getCartList() {
			return request({
				url: '/cart/list',
				method: 'GET'
			})
		},
		
		// 同步购物车数据
		syncCart(cartItems) {
			return request({
				url: '/cart/sync',
				method: 'POST',
				data: { cartItems },
				loadingText: '同步中...'
			})
		},
		
		// 更新购物车商品数量
		updateCartQuantity(data) {
			return request({
				url: `/cart/update?goodsId=${data.goodsId}&quantity=${data.quantity}`,
				method: 'PUT',
				loadingText: '更新中...'
			})
		},
		
		// 删除购物车商品
		removeFromCart(id) {
			return request({
				url: `/cart/remove/${id}`,
				method: 'DELETE',
				loadingText: '删除中...'
			})
		},
		
		// 清空购物车
		clearCart() {
			return request({
				url: '/cart/clear',
				method: 'DELETE',
				loadingText: '清空中...'
			})
		},
		
		// 批量操作购物车
		batchUpdate(cartItems) {
			return request({
				url: '/cart/batch-update',
				method: 'PUT',
				data: { cartItems },
				loadingText: '批量更新中...'
			})
		}
	},
	
	// 地址相关
	address: {
		// 获取地址列表
		getAddressList() {
			return request({
				url: '/address/list',
				method: 'GET'
			})
		},
		
		// 获取默认地址
		getDefaultAddress() {
			return request({
				url: '/address/default',
				method: 'GET'
			})
		},
		
		// 根据ID获取地址详情
		getAddressById(id) {
			return request({
				url: `/address/${id}`,
				method: 'GET'
			})
		},
		
		// 添加地址
		addAddress(data) {
			return request({
				url: '/address/add',
				method: 'POST',
				data,
				loadingText: '添加中...'
			})
		},
		
		// 更新地址
		updateAddress(data) {
			return request({
				url: '/address/update',
				method: 'PUT',
				data,
				loadingText: '更新中...'
			})
		},
		
		// 删除地址
		deleteAddress(id) {
			return request({
				url: `/address/delete/${id}`,
				method: 'DELETE',
				loadingText: '删除中...'
			})
		},
		
		// 设置默认地址
		setDefaultAddress(id) {
			return request({
				url: `/address/set-default/${id}`,
				method: 'PUT',
				loadingText: '设置中...'
			})
		}
	},
	
	// 优惠券相关
	coupon: {
		// 获取优惠券列表
		getCouponList(params) {
			return request({
				url: '/coupon/list',
				method: 'GET',
				data: params
			})
		},
		
		// 获取用户优惠券列表
		getUserCoupons(status) {
			return request({
				url: '/coupon/my',
				method: 'GET',
				data: status ? { status } : {}
			})
		},
		
		// 获取可用优惠券
		getAvailableCoupons(amount) {
			return request({
				url: `/coupon/available?amount=${amount}`,
				method: 'GET'
			})
		},
		
		// 领取优惠券
		receiveCoupon(id) {
			return request({
				url: `/coupon/receive/${id}`,
				method: 'POST',
				loadingText: '领取中...'
			})
		}
	},
	
	// 健康档案相关
	health: {
		// 获取健康档案统计
		getHealthStats() {
			return request({
				url: '/health/stats',
				method: 'GET'
			})
		},
		
		// 获取健康趋势数据
		getHealthTrends(days = 30) {
			return request({
				url: '/health/trends',
				method: 'GET',
				data: { days }
			})
		},
		
		// 添加区块链健康记录到数据库
		addBlockchainHealthRecord(data) {
			return request({
				url: '/health/blockchain/record',
				method: 'POST',
				data,
				loadingText: '保存中...',
				loading: false // 已在外部显示loading
			})
		},
		
		// 获取区块链健康记录列表
		getBlockchainHealthRecords() {
			return request({
				url: '/health/blockchain/records',
				method: 'GET'
			})
		},
		
		// 添加区块链数据授权到数据库
		addBlockchainAuthorization(data) {
			return request({
				url: '/health/blockchain/authorization',
				method: 'POST',
				data,
				loadingText: '保存中...',
				loading: false // 已在外部显示loading
			})
		},
		
		// 获取区块链数据授权列表
		getBlockchainAuthorizations() {
			return request({
				url: '/health/blockchain/authorizations',
				method: 'GET'
			})
		},
		
		// 撤销区块链数据授权
		revokeBlockchainAuthorization(data) {
			return request({
				url: '/health/blockchain/authorization/revoke',
				method: 'POST',
				data,
				loadingText: '撤销中...',
				loading: false // 已在外部显示loading
			})
		}
	},
	
	// 用户统计相关
	userStats: {
		// 获取用户统计数据
		getUserStats() {
			return request({
				url: '/user/stats',
				method: 'GET'
			})
		}
	},
	
	// AI相关
	ai: {
		// 创建SSE流式连接（支持可选 fileIds 和 sessionId）
		createStreamConnection(userId, message, fileIds, sessionId) {
			const token = uni.getStorageSync('token')
			let url = `${BASE_URL}/ai/chat-stream?userId=${userId}&message=${encodeURIComponent(message)}`
			if (Array.isArray(fileIds) && fileIds.length) {
				const ids = fileIds.join(',')
				url += `&fileIds=${encodeURIComponent(ids)}`
			}
			if (sessionId) {
				url += `&sessionId=${sessionId}`
			}
			const eventSource = new EventSource(url, {
				headers: token ? { 'Authorization': `Bearer ${token}` } : {}
			})
			return eventSource
		},
		
		// 多模态聊天
		multimodalChat(data) {
			return request({
				url: '/ai/multimodal-chat',
				method: 'POST',
				data,
				loadingText: 'AI处理中...'
			})
		},
		
		// 获取聊天历史
		getChatHistory(params) {
			return request({
				url: '/ai/chat-history',
				method: 'GET',
				data: params
			})
		},
		
		// 获取聊天会话列表
		getChatSessions(params) {
			return request({
				url: '/ai/chat-sessions',
				method: 'GET',
				data: params
			})
		},
		
		// 创建聊天会话
		createChatSession(data) {
			return request({
				url: '/ai/chat-session/create',
				method: 'POST',
				data,
				loadingText: '创建中...'
			})
		},
		
		// 语音识别接口（通过音频URL，已废弃，统一使用voiceRecognitionUpload）
		voiceRecognition(data) {
			return request({
				url: '/ai/voice-recognition',
				method: 'POST',
				data,
				loadingText: '识别中...'
			})
		},
		
		// 语音识别接口（直接上传音频文件并识别，一步到位）
		voiceRecognitionUpload(filePath, fileName) {
			return new Promise((resolve, reject) => {
				const token = uni.getStorageSync('token')
				uni.uploadFile({
					url: BASE_URL + '/ai/voice-recognition-upload',
					filePath: filePath,
					name: 'file',
					formData: {
						fileName: fileName || `voice_${Date.now()}.mp3`
					},
					header: {
						'Authorization': token ? `Bearer ${token}` : ''
					},
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							if (data.code === 200) {
								resolve(data)
							} else {
								reject(new Error(data.message || '识别失败'))
							}
						} catch (e) {
							reject(new Error('响应解析失败'))
						}
					},
					fail: (err) => {
						reject(new Error(err.errMsg || '识别失败'))
					}
				})
			})
		}
	},
	
	// 眼睛扫描相关
	scan: {
		// 扫描眼睛并分析
		scanEye(userId, filePath) {
			return new Promise((resolve, reject) => {
				const token = uni.getStorageSync('token')
				
				uni.uploadFile({
					url: BASE_URL + '/scan/eye',
					filePath: filePath,
					name: 'file',
					formData: {
						userId: userId
					},
					header: {
						'Authorization': token ? `Bearer ${token}` : ''
					},
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							if (data.code === 200) {
								resolve(data)
							} else {
								reject(new Error(data.message || '扫描失败'))
							}
						} catch (e) {
							reject(new Error('响应解析失败'))
						}
					},
					fail: (err) => {
						reject(new Error(err.errMsg || '扫描失败'))
					}
				})
			})
		},
		
		// 获取扫描历史
		getScanHistory(userId) {
			return request({
				url: '/scan/eye/history',
				method: 'GET',
				data: { userId }
			})
		},
		
		// 获取扫描记录详情
		getScanRecord(id) {
			return request({
				url: `/scan/eye/${id}`,
				method: 'GET'
			})
		}
	},
	
	// 文件上传相关
	upload: {
		// 上传图片
		uploadImage(filePath, folder = 'images') {
			return new Promise((resolve, reject) => {
				const token = uni.getStorageSync('token')
				
				uni.uploadFile({
					url: BASE_URL + '/upload/image',
					filePath: filePath,
					name: 'file',
					formData: {
						folder: folder
					},
					header: {
						'Authorization': token ? `Bearer ${token}` : ''
					},
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							if (data.code === 200) {
								resolve({
									url: data.data || data.url,
									fileId: data.data || data.url, // 使用URL作为fileId
									size: data.size
								})
							} else {
								reject(new Error(data.message || '上传失败'))
							}
						} catch (e) {
							reject(new Error('解析响应失败'))
						}
					},
					fail: (err) => {
						reject(err)
					}
				})
			})
		},
		
		// 上传文件（通用接口，支持图片和文档）
		uploadFile(filePath, fileName, folder = 'files') {
			return new Promise((resolve, reject) => {
				const token = uni.getStorageSync('token')
				// 根据文件类型选择不同的上传接口
				const isImage = /\.(png|jpg|jpeg|gif|bmp|webp)$/i.test(fileName || '')
				const uploadUrl = isImage ? BASE_URL + '/upload/image' : BASE_URL + '/upload/file'
				const uploadFolder = isImage ? 'images' : folder
				
				uni.uploadFile({
					url: uploadUrl,
					filePath: filePath,
					name: 'file',
					formData: {
						folder: uploadFolder
					},
					header: {
						'Authorization': token ? `Bearer ${token}` : ''
					},
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							if (data.code === 200) {
								resolve({
									url: data.data || data.url,
									fileId: data.data || data.url, // 使用URL作为fileId
									size: data.size
								})
							} else {
								reject(new Error(data.message || '上传失败'))
							}
						} catch (e) {
							reject(new Error('解析响应失败'))
						}
					},
					fail: (err) => {
						reject(err)
					}
				})
			})
		},
		
		// 批量上传图片
		uploadImages(filePaths, folder = 'images') {
			const uploadPromises = filePaths.map(filePath => this.uploadImage(filePath, folder))
			return Promise.all(uploadPromises)
		},
		
		// 删除图片
		deleteImage(url) {
			return request({
				url: '/upload/image',
				method: 'DELETE',
				data: { url }
			})
		}
	}
}

export default api
