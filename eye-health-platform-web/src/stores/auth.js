import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import http from '@/apis/http'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isAuthenticated = computed(() => !!token.value)

  async function login(username, password) {
    try {
      const response = await http.post('/user/login', {
        username,
        password,
      })
      
      if (response.code === 200 && response.data) {
        // 后端返回的是 token 字符串
        token.value = response.data
        localStorage.setItem('token', token.value)
        
        // 登录成功后获取用户信息
        try {
          const userResponse = await http.get('/user/info')
          if (userResponse.code === 200 && userResponse.data) {
            userInfo.value = userResponse.data
            localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
          }
        } catch (error) {
          console.error('获取用户信息失败:', error)
          // 即使获取用户信息失败，也不影响登录
        }
        
        return { success: true, data: response.data }
      } else {
        return { success: false, message: response.message || '登录失败' }
      }
    } catch (error) {
      const errorMessage = error.response?.data?.message || error.message || '登录失败，请检查网络连接'
      return { success: false, message: errorMessage }
    }
  }

  async function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  async function getCurrentUser() {
    if (!token.value) return null
    
    try {
      const response = await http.get('/user/info')
      if (response.code === 200 && response.data) {
        userInfo.value = response.data
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        return response.data
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
    return null
  }

  return {
    token,
    userInfo,
    isAuthenticated,
    login,
    logout,
    getCurrentUser,
  }
})

