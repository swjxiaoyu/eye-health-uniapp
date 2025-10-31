import axios from 'axios'

// 真实后端 HTTP 客户端，仅供需要接入后端的模块使用（如用户管理）
const httpReal = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8080',
  timeout: 15000,
})

httpReal.interceptors.request.use((config) => {
  const token = localStorage.getItem('admin_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

httpReal.interceptors.response.use(
  (resp) => resp.data ?? resp,
  (err) => Promise.reject(err)
)

export default httpReal


