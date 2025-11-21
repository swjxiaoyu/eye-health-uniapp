/**
 * 购物车管理器
 * 提供购物车的本地缓存和同步功能
 */
import { api } from './api.js'

class CartManager {
	constructor() {
		this.cartItems = []
		this.cartCount = 0
		this.isLoading = false
	}

	/**
	 * 获取购物车列表
	 */
	async getCartList() {
		try {
			if (this.isLoading) {
				return { data: this.cartItems }
			}

			this.isLoading = true
			const response = await api.cart.getCartList()
			
			if (response && response.data) {
				// 处理响应数据格式
				let items = []
				if (Array.isArray(response.data)) {
					items = response.data
				} else if (response.data.list && Array.isArray(response.data.list)) {
					items = response.data.list
				} else if (response.data.data && Array.isArray(response.data.data)) {
					items = response.data.data
				}

				this.cartItems = items
				this.cartCount = items.reduce((total, item) => total + (item.quantity || 0), 0)
				
				// 缓存到本地
				this.saveToLocal()
				
				return { data: items }
			}
			
			return { data: [] }
		} catch (error) {
			console.error('获取购物车列表失败:', error)
			// 尝试从本地缓存读取
			const localData = this.loadFromLocal()
			if (localData && localData.length > 0) {
				this.cartItems = localData
				this.cartCount = localData.reduce((total, item) => total + (item.quantity || 0), 0)
				return { data: localData }
			}
			return { data: [] }
		} finally {
			this.isLoading = false
		}
	}

	/**
	 * 添加到购物车
	 */
	async addToCart(goodsId, quantity = 1) {
		try {
			const response = await api.cart.addToCart({
				goodsId,
				quantity
			})

			if (response && response.code === 200) {
				// 刷新购物车列表
				await this.getCartList()
				
				// 触发购物车数量变化事件
				uni.$emit('cartCountChanged', this.cartCount)
				
				return { success: true, message: '添加成功' }
			}
			
			return { success: false, message: response?.message || '添加失败' }
		} catch (error) {
			console.error('添加到购物车失败:', error)
			return { success: false, message: error?.message || '添加失败' }
		}
	}

	/**
	 * 更新购物车商品数量
	 */
	async updateQuantity(goodsId, quantity) {
		try {
			const response = await api.cart.updateCartQuantity({
				goodsId,
				quantity
			})

			if (response && response.code === 200) {
				// 刷新购物车列表
				await this.getCartList()
				
				// 触发购物车数量变化事件
				uni.$emit('cartCountChanged', this.cartCount)
				
				return { success: true, message: '更新成功' }
			}
			
			return { success: false, message: response?.message || '更新失败' }
		} catch (error) {
			console.error('更新购物车数量失败:', error)
			return { success: false, message: error?.message || '更新失败' }
		}
	}

	/**
	 * 删除购物车商品
	 */
	async removeFromCart(id) {
		try {
			const response = await api.cart.removeFromCart(id)

			if (response && response.code === 200) {
				// 刷新购物车列表
				await this.getCartList()
				
				// 触发购物车数量变化事件
				uni.$emit('cartCountChanged', this.cartCount)
				
				return { success: true, message: '删除成功' }
			}
			
			return { success: false, message: response?.message || '删除失败' }
		} catch (error) {
			console.error('删除购物车商品失败:', error)
			return { success: false, message: error?.message || '删除失败' }
		}
	}

	/**
	 * 清空购物车
	 */
	async clearCart() {
		try {
			const response = await api.cart.clearCart()

			if (response && response.code === 200) {
				this.cartItems = []
				this.cartCount = 0
				this.saveToLocal()
				
				// 触发购物车数量变化事件
				uni.$emit('cartCountChanged', 0)
				
				return { success: true, message: '清空成功' }
			}
			
			return { success: false, message: response?.message || '清空失败' }
		} catch (error) {
			console.error('清空购物车失败:', error)
			return { success: false, message: error?.message || '清空失败' }
		}
	}

	/**
	 * 获取购物车数量
	 */
	getCartCount() {
		return this.cartCount
	}

	/**
	 * 检查商品是否在购物车中
	 */
	isInCart(goodsId) {
		return this.cartItems.some(item => item.goodsId === goodsId || item.id === goodsId)
	}

	/**
	 * 获取购物车中的商品数量
	 */
	getCartItemQuantity(goodsId) {
		const item = this.cartItems.find(item => item.goodsId === goodsId || item.id === goodsId)
		return item ? (item.quantity || 0) : 0
	}

	/**
	 * 保存到本地缓存
	 */
	saveToLocal() {
		try {
			uni.setStorageSync('cartItems', this.cartItems)
			uni.setStorageSync('cartCount', this.cartCount)
		} catch (error) {
			console.error('保存购物车到本地失败:', error)
		}
	}

	/**
	 * 从本地缓存加载
	 */
	loadFromLocal() {
		try {
			const items = uni.getStorageSync('cartItems')
			return items || []
		} catch (error) {
			console.error('从本地加载购物车失败:', error)
			return []
		}
	}

	/**
	 * 清除本地缓存
	 */
	clearLocal() {
		try {
			uni.removeStorageSync('cartItems')
			uni.removeStorageSync('cartCount')
		} catch (error) {
			console.error('清除本地购物车缓存失败:', error)
		}
	}
}

// 导出单例
export const cartManager = new CartManager()






