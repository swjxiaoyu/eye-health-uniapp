// 购物车管理工具
export const cartManager = {
	// 本地存储键名
	CART_KEY: 'eye_health_cart',
	
	// 获取购物车数据
	getCart() {
		try {
			const cartData = uni.getStorageSync(this.CART_KEY)
			return cartData ? JSON.parse(cartData) : []
		} catch (error) {
			console.error('获取购物车数据失败:', error)
			return []
		}
	},
	
	// 保存购物车到本地
	saveCartToLocal(cartItems) {
		try {
			uni.setStorageSync(this.CART_KEY, JSON.stringify(cartItems))
			console.log('购物车已保存到本地')
		} catch (error) {
			console.error('保存购物车到本地失败:', error)
		}
	},
	
	// 同步购物车到服务器
	async syncCartToServer(cartItems) {
		try {
			const response = await api.cart.syncCart(cartItems)
			console.log('购物车已同步到服务器:', response)
			return response
		} catch (error) {
			console.error('同步购物车到服务器失败:', error)
			throw error
		}
	},
	
	// 添加商品到购物车
	async addToCart(productId, quantity = 1, productInfo = null) {
		try {
			// 1. 先尝试调用后端API添加到购物车
			try {
				const response = await api.cart.addToCart({
					goodsId: productId,
					quantity: quantity
				})
				console.log('后端添加购物车成功:', response)
			} catch (apiError) {
				console.log('后端API调用失败，使用本地存储:', apiError)
				// 如果后端API失败，仍然保存到本地
			}
			
			// 2. 获取当前购物车
			let cartItems = this.getCart()
			
			// 3. 检查商品是否已存在
			const existingItem = cartItems.find(item => item.productId === productId)
			
			if (existingItem) {
				// 更新数量
				existingItem.quantity += quantity
				existingItem.updatedAt = new Date().toISOString()
			} else {
				// 添加新商品
				const newItem = {
					id: Date.now().toString(), // 临时ID
					productId,
					quantity,
					addedAt: new Date().toISOString(),
					updatedAt: new Date().toISOString(),
					// 如果提供了商品信息，保存到本地
					productInfo: productInfo || null
				}
				cartItems.push(newItem)
			}
			
			// 4. 保存到本地存储
			this.saveCartToLocal(cartItems)
			
			// 5. 触发购物车更新事件
			uni.$emit('cartUpdated', cartItems)
			
			return {
				success: true,
				message: '已添加到购物车',
				cartItems
			}
			
		} catch (error) {
			console.error('添加商品到购物车失败:', error)
			return {
				success: false,
				message: '添加失败，请重试',
				error
			}
		}
	},
	
	// 更新商品数量
	async updateQuantity(productId, quantity) {
		try {
			let cartItems = this.getCart()
			const item = cartItems.find(item => item.productId === productId)
			
			if (item) {
				if (quantity <= 0) {
					// 删除商品
					return this.removeFromCart(productId)
				} else {
					// 先尝试调用后端API更新数量
					try {
						const response = await api.cart.updateCartQuantity({
							goodsId: productId,
							quantity: quantity
						})
						console.log('后端更新数量成功:', response)
					} catch (apiError) {
						console.log('后端API调用失败，使用本地存储:', apiError)
					}
					
					item.quantity = quantity
					item.updatedAt = new Date().toISOString()
				}
				
				// 保存到本地
				this.saveCartToLocal(cartItems)
				
				// 触发更新事件
				uni.$emit('cartUpdated', cartItems)
				
				return {
					success: true,
					message: '数量已更新',
					cartItems
				}
			}
			
			return {
				success: false,
				message: '商品不存在'
			}
			
		} catch (error) {
			console.error('更新商品数量失败:', error)
			return {
				success: false,
				message: '更新失败，请重试',
				error
			}
		}
	},
	
	// 从购物车移除商品
	async removeFromCart(productId) {
		try {
			// 先尝试调用后端API删除商品
			try {
				const response = await api.cart.removeFromCart(productId)
				console.log('后端删除商品成功:', response)
			} catch (apiError) {
				console.log('后端API调用失败，使用本地存储:', apiError)
			}
			
			let cartItems = this.getCart()
			cartItems = cartItems.filter(item => item.productId !== productId)
			
			// 保存到本地
			this.saveCartToLocal(cartItems)
			
			// 触发更新事件
			uni.$emit('cartUpdated', cartItems)
			
			return {
				success: true,
				message: '已从购物车移除',
				cartItems
			}
			
		} catch (error) {
			console.error('移除商品失败:', error)
			return {
				success: false,
				message: '移除失败，请重试',
				error
			}
		}
	},
	
	// 清空购物车
	async clearCart() {
		try {
			// 清空本地存储
			this.saveCartToLocal([])
			
			// 同步到服务器
			this.syncCartToServer([]).catch(error => {
				console.log('服务器同步失败')
			})
			
			// 触发更新事件
			uni.$emit('cartUpdated', [])
			
			return {
				success: true,
				message: '购物车已清空'
			}
			
		} catch (error) {
			console.error('清空购物车失败:', error)
			return {
				success: false,
				message: '清空失败，请重试',
				error
			}
		}
	},
	
	// 获取购物车商品总数
	getCartCount() {
		const cartItems = this.getCart()
		return cartItems.reduce((total, item) => total + item.quantity, 0)
	},
	
	// 获取购物车总金额
	getCartTotal() {
		const cartItems = this.getCart()
		return cartItems.reduce((total, item) => {
			const price = item.productInfo?.price || 0
			return total + (price * item.quantity)
		}, 0)
	},
	
	// 检查商品是否在购物车中
	isInCart(productId) {
		const cartItems = this.getCart()
		return cartItems.some(item => item.productId === productId)
	},
	
	// 获取商品在购物车中的数量
	getProductQuantity(productId) {
		const cartItems = this.getCart()
		const item = cartItems.find(item => item.productId === productId)
		return item ? item.quantity : 0
	},
	
	// 从服务器加载购物车数据
	async loadCartFromServer() {
		try {
			const response = await api.cart.getCartList()
			if (response.data) {
				this.saveCartToLocal(response.data)
				uni.$emit('cartUpdated', response.data)
				return response.data
			}
		} catch (error) {
			console.error('从服务器加载购物车失败:', error)
			// 如果服务器加载失败，使用本地数据
			return this.getCart()
		}
	},
	
	// 合并本地和服务器购物车数据
	async mergeCartData(localCart, serverCart) {
		try {
			// 创建合并后的购物车
			const mergedCart = []
			const processedProducts = new Set()
			
			// 优先使用服务器数据（更准确）
			serverCart.forEach(item => {
				mergedCart.push({
					...item,
					source: 'server'
				})
				processedProducts.add(item.productId)
			})
			
			// 添加本地独有的商品
			localCart.forEach(item => {
				if (!processedProducts.has(item.productId)) {
					mergedCart.push({
						...item,
						source: 'local'
					})
				}
			})
			
			// 保存合并后的数据
			this.saveCartToLocal(mergedCart)
			
			// 同步到服务器
			await this.syncCartToServer(mergedCart)
			
			return mergedCart
			
		} catch (error) {
			console.error('合并购物车数据失败:', error)
			return localCart
		}
	}
}

export default cartManager
