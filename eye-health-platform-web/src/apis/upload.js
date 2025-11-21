import axios from 'axios'

// 创建专门用于文件上传的axios实例，不使用默认的http实例
// 因为需要直接处理FormData，并且需要设置正确的Content-Type
const uploadHttp = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8080/api',
  timeout: 30000, // 文件上传超时时间更长
})

// 请求拦截器 - 添加token
uploadHttp.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  // FormData会自动设置Content-Type，不需要手动设置
  return config
}, (error) => {
  return Promise.reject(error)
})

// 响应拦截器
uploadHttp.interceptors.response.use(
  (response) => {
    // 如果后端返回的是标准格式 { code, data, message }
    if (response.data && typeof response.data === 'object') {
      return response.data
    }
    return response
  },
  (error) => {
    if (error.response) {
      if (error.response.status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      }
      return Promise.reject(error.response.data || error.response)
    }
    return Promise.reject(error)
  }
)

const uploadApi = {
  // 上传单个图片
  uploadImage(file, folder = 'images') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('folder', folder)
    
    return uploadHttp.post('/upload/image', formData)
  },

  // 批量上传图片
  uploadImages(files, folder = 'images') {
    const formData = new FormData()
    files.forEach(file => {
      formData.append('files', file)
    })
    formData.append('folder', folder)
    
    return http.post('/upload/images', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 删除图片
  deleteImage(url) {
    return http.delete('/upload/image', {
      params: { url }
    })
  }
}

export default uploadApi

