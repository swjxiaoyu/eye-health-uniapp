/**
 * 认证工具类
 * 提供登录状态检查、登录跳转等功能
 */

/**
 * 检查用户是否已登录
 * @returns {boolean} 是否已登录
 */
export function isLoggedIn() {
	const token = uni.getStorageSync('token')
	const userInfo = uni.getStorageSync('userInfo')
	return !!(token && userInfo)
}

/**
 * 获取当前用户信息
 * @returns {object|null} 用户信息
 */
export function getCurrentUser() {
	const userInfo = uni.getStorageSync('userInfo')
	return userInfo
}

/**
 * 检查登录状态，未登录则跳转到登录页
 * @param {boolean} showTip 是否显示提示
 * @param {string} message 自定义提示信息
 * @returns {boolean} 是否已登录
 */
export async function checkLoginAndRedirect(showTip = true, message = '请先登录') {
	const token = uni.getStorageSync('token')
	const userInfo = uni.getStorageSync('userInfo')
	
	console.log('checkLoginAndRedirect - token:', !!token, 'userInfo:', !!userInfo)
	
	// 获取当前页面路径的辅助函数
	const getCurrentRoute = () => {
		const pages = getCurrentPages()
		const currentPage = pages[pages.length - 1]
		return currentPage ? currentPage.route : ''
	}
	
	// 检查当前页面路径，如果已经在登录页，就不需要再跳转
	const currentRoute = getCurrentRoute()
	console.log('当前页面路径:', currentRoute)
	
	// 如果已经在登录页，直接返回 false，不进行跳转
	if (currentRoute === 'pages/login/login') {
		console.log('当前已在登录页，不进行重复跳转')
		return false
	}
	
	// 如果都没有，直接返回未登录
	if (!token && !userInfo) {
		console.log('用户未登录（无token和userInfo），准备跳转到登录页')
		if (showTip) {
			uni.showToast({
				title: message,
				icon: 'none',
				duration: 2000
			})
		}
		setTimeout(() => {
			uni.navigateTo({
				url: '/pages/login/login',
				success: () => console.log('成功跳转到登录页'),
				fail: (err) => console.error('跳转到登录页失败:', err)
			})
		}, showTip ? 1000 : 0)
		return false
	}
	
	// 如果有 token 但没有 userInfo，尝试获取用户信息
	if (token && !userInfo) {
		console.log('有token但无userInfo，尝试获取用户信息...')
		try {
			// 动态导入 api 避免循环依赖
			const { api } = await import('./api.js')
			const response = await api.user.getUserInfo()
			if (response && response.data) {
				uni.setStorageSync('userInfo', response.data)
				console.log('成功获取并保存用户信息')
				return true
			}
		} catch (error) {
			console.error('获取用户信息失败:', error)
			// 如果获取失败，清除 token 并跳转登录
			uni.removeStorageSync('token')
			
			// 检查当前是否已在登录页
			const currentRoute = getCurrentRoute()
			
			if (currentRoute === 'pages/login/login') {
				console.log('当前已在登录页，不进行重复跳转')
				return false
			}
			
			if (showTip) {
				uni.showToast({
					title: '登录已过期，请重新登录',
					icon: 'none',
					duration: 2000
				})
			}
			setTimeout(() => {
				uni.navigateTo({
					url: '/pages/login/login',
					success: () => console.log('成功跳转到登录页'),
					fail: (err) => console.error('跳转到登录页失败:', err)
				})
			}, showTip ? 1000 : 0)
			return false
		}
	}
	
	// 如果都有，返回已登录
	if (token && userInfo) {
		console.log('用户已登录')
		return true
	}
	
	// 其他情况，返回未登录
	console.log('用户未登录，准备跳转到登录页')
	
	// 再次检查当前是否已在登录页
	const finalRoute = getCurrentRoute()
	
	if (finalRoute === 'pages/login/login') {
		console.log('当前已在登录页，不进行重复跳转')
		return false
	}
	
	if (showTip) {
		uni.showToast({
			title: message,
			icon: 'none',
			duration: 2000
		})
	}
	setTimeout(() => {
		uni.navigateTo({
			url: '/pages/login/login',
			success: () => console.log('成功跳转到登录页'),
			fail: (err) => console.error('跳转到登录页失败:', err)
		})
	}, showTip ? 1000 : 0)
	return false
}

/**
 * 需要登录的操作（未登录则跳转）
 * @param {Function} callback 需要执行的操作
 * @param {string} message 未登录提示信息
 */
export function requireLogin(callback, message = '此操作需要登录，请先登录') {
	if (!isLoggedIn()) {
		uni.showToast({
			title: message,
			icon: 'none',
			duration: 2000
		})
		
		setTimeout(() => {
			uni.navigateTo({
				url: '/pages/login/login'
			})
		}, 1500)
		return
	}
	
	callback && callback()
}

/**
 * 退出登录
 */
export async function logout() {
	// 清除本地存储
	uni.removeStorageSync('token')
	uni.removeStorageSync('userInfo')
	
	// 清除钱包相关数据
	uni.removeStorageSync('walletAddress')
	uni.removeStorageSync('loginType')
	
	// #ifdef H5
	// 断开 WalletConnect 连接并清除浏览器缓存
	try {
		const { walletConnection } = await import('./wallet-connection-uniapp.js')
		if (walletConnection) {
			await walletConnection.disconnect()
			console.log('✅ WalletConnect 连接已断开')
		}
	} catch (error) {
		console.warn('断开 WalletConnect 连接失败:', error)
	}
	
	// 清除浏览器 localStorage 中的 WalletConnect 缓存
	try {
		if (typeof window !== 'undefined' && window.localStorage) {
			// 清除 WalletConnect v1 和 v2 的缓存
			window.localStorage.removeItem('walletconnect')
			window.localStorage.removeItem('walletconnect@2')
			// 清除 Wagmi 的缓存
			const wagmiKeys = Object.keys(window.localStorage).filter(key => 
				key.startsWith('wagmi') || key.startsWith('wc@')
			)
			wagmiKeys.forEach(key => {
				window.localStorage.removeItem(key)
			})
			console.log('✅ WalletConnect 浏览器缓存已清除')
		}
	} catch (error) {
		console.warn('清除 WalletConnect 浏览器缓存失败:', error)
	}
	// #endif
	
	// 跳转到登录页
	uni.reLaunch({
		url: '/pages/login/login'
	})
}

/**
 * 保存登录信息
 * @param {string} token 用户token
 * @param {object} userInfo 用户信息
 */
export function saveLoginInfo(token, userInfo) {
	uni.setStorageSync('token', token)
	uni.setStorageSync('userInfo', userInfo)
}

