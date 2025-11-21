/**
 * 导航工具类
 * 统一处理页面跳转逻辑
 */

/**
 * 判断是否为 tabBar 页面
 */
const isTabBarPage = (url) => {
	const tabBarPages = [
		'/pages/index/index',
		'/pages/mall/mall',
		'/pages/ai-assistant/ai-assistant',
		'/pages/health-record/health-record',
		'/pages/profile/profile'
	]
	
	// 移除查询参数
	const path = url.split('?')[0]
	return tabBarPages.includes(path)
}

/**
 * 导航到指定页面
 * 自动判断使用 switchTab 还是 navigateTo
 */
const navigate = (url) => {
	if (!url) {
		console.warn('导航地址为空')
		return
	}
	
	// 移除开头的斜杠（如果有）
	if (url.startsWith('/')) {
		url = url.substring(1)
	}
	
	// 判断是否为 tabBar 页面
	if (isTabBarPage('/' + url)) {
		switchTab('/' + url)
	} else {
		navigateTo('/' + url)
	}
}

/**
 * 切换到 tabBar 页面
 */
const switchTab = (url) => {
	if (!url) {
		console.warn('switchTab: URL 为空')
		return
	}
	
	// 确保 URL 格式正确（以 / 开头）
	if (!url.startsWith('/')) {
		url = '/' + url
	}
	
	// 确保是 tabBar 页面
	if (!isTabBarPage(url)) {
		console.warn('switchTab 只能用于 tabBar 页面，URL:', url)
		// 如果不是 tabBar 页面，尝试使用 navigateTo
		navigateTo(url)
		return
	}
	
	console.log('switchTab 跳转到:', url)
	uni.switchTab({
		url: url,
		success: () => {
			console.log('switchTab 成功:', url)
		},
		fail: (err) => {
			console.error('switchTab 失败:', err, 'URL:', url)
			// switchTab 失败时不应该使用 navigateTo，因为 navigateTo 不能用于 tabBar 页面
			// 只记录错误，不进行其他操作
			uni.showToast({
				title: '页面跳转失败',
				icon: 'none'
			})
		}
	})
}

/**
 * 导航到新页面（保留当前页面）
 */
const navigateTo = (url, params = {}) => {
	// 如果是 tabBar 页面，使用 switchTab
	if (isTabBarPage(url)) {
		switchTab(url)
		return
	}
	
	// 构建查询参数
	let queryString = ''
	if (Object.keys(params).length > 0) {
		const query = Object.keys(params)
			.map(key => `${key}=${encodeURIComponent(params[key])}`)
			.join('&')
		queryString = url.includes('?') ? `&${query}` : `?${query}`
	}
	
	const fullUrl = url + queryString
	
	uni.navigateTo({
		url: fullUrl,
		fail: (err) => {
			console.error('navigateTo 失败:', err)
			// 如果是 tabBar 页面错误，不显示 toast（因为已经尝试 switchTab）
			if (!err.errMsg || !err.errMsg.includes('tabbar')) {
				uni.showToast({
					title: '页面跳转失败',
					icon: 'none'
				})
			}
		}
	})
}

/**
 * 重定向到指定页面（关闭当前页面）
 */
const redirectTo = (url, params = {}) => {
	let queryString = ''
	if (Object.keys(params).length > 0) {
		const query = Object.keys(params)
			.map(key => `${key}=${encodeURIComponent(params[key])}`)
			.join('&')
		queryString = url.includes('?') ? `&${query}` : `?${query}`
	}
	
	const fullUrl = url + queryString
	
	uni.redirectTo({
		url: fullUrl,
		fail: (err) => {
			console.error('redirectTo 失败:', err)
			uni.showToast({
				title: '页面跳转失败',
				icon: 'none'
			})
		}
	})
}

/**
 * 返回上一页
 */
const navigateBack = (delta = 1) => {
	uni.navigateBack({
		delta: delta,
		fail: (err) => {
			console.error('navigateBack 失败:', err)
		}
	})
}

/**
 * 重新加载当前页面
 */
const reload = () => {
	const pages = getCurrentPages()
	if (pages.length > 0) {
		const currentPage = pages[pages.length - 1]
		const url = '/' + currentPage.route
		const options = currentPage.options || {}
		
		// 构建完整路径
		let fullUrl = url
		if (Object.keys(options).length > 0) {
			const query = Object.keys(options)
				.map(key => `${key}=${encodeURIComponent(options[key])}`)
				.join('&')
			fullUrl += '?' + query
		}
		
		uni.redirectTo({
			url: fullUrl
		})
	}
}

export const navigation = {
	navigate,
	switchTab,
	navigateTo,
	redirectTo,
	navigateBack,
	reload
}

