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
export function checkLoginAndRedirect(showTip = true, message = '请先登录') {
	if (isLoggedIn()) {
		return true
	}
	
	if (showTip) {
		uni.showToast({
			title: message,
			icon: 'none',
			duration: 2000
		})
	}
	
	// 延迟跳转，让用户看到提示
	setTimeout(() => {
		uni.navigateTo({
			url: '/pages/login/login'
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

