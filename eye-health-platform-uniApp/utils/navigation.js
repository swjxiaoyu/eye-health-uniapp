// 导航工具函数
export const navigation = {
	// tabbar页面列表
	tabbarPages: [
		'/pages/index/index',
		'/pages/mall/mall', 
		'/pages/health-record/health-record',
		'/pages/profile/profile'
	],
	
	// 智能导航函数
	navigateTo(url) {
		if (this.tabbarPages.includes(url)) {
			uni.switchTab({ url })
		} else {
			uni.navigateTo({ url })
		}
	},
	
	// 跳转到tabbar页面
	switchTab(url) {
		uni.switchTab({ url })
	},
	
	// 普通页面跳转
	navigate(url) {
		uni.navigateTo({ url })
	},
	
	// 返回上一页
	goBack() {
		uni.navigateBack()
	},
	
	// 返回上一页（别名）
	navigateBack() {
		uni.navigateBack()
	},
	
	// 重定向
	redirectTo(url) {
		uni.redirectTo({ url })
	},
	
	// 重新加载
	reLaunch(url) {
		uni.reLaunch({ url })
	}
}
