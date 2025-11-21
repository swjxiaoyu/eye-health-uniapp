/**
 * 应用配置
 * 支持动态配置 API 地址，适配不同环境（开发、生产、内网穿透等）
 */

// 默认配置
const defaultConfig = {
  // 开发环境
  development: {
    baseUrl: 'http://localhost:8080/api'
  },
  // 生产环境（打包时使用）
  production: {
    // 使用内网穿透地址（frp-ski.com:63635）
    // 注意：后端未配置 HTTPS，使用 HTTP
    baseUrl: 'http://frp-ski.com:63635/api',
    
    // 如果地址变化，可以在 App 的"API 配置"页面中动态修改
  }
}

// 获取当前环境
const getEnv = () => {
  // #ifdef APP-PLUS
  // App 环境，默认使用生产配置
  return 'production'
  // #endif
  
  // #ifdef H5
  try {
    return process.env.NODE_ENV || 'development'
  } catch (e) {
    return 'development'
  }
  // #endif
  
  return 'development'
}

// 获取配置（延迟执行，避免在模块导入时访问 uni API）
export const getConfig = () => {
  try {
    const env = getEnv()
    const config = defaultConfig[env] || defaultConfig.development
    
    // 允许从本地存储动态设置（用于测试）
    // 这样可以在 App 中动态修改 API 地址，无需重新打包
    // #ifdef APP-PLUS
    try {
      // 延迟访问 uni API，确保应用已初始化
      if (typeof uni !== 'undefined' && uni.getStorageSync) {
        const customBaseUrl = uni.getStorageSync('API_BASE_URL')
        if (customBaseUrl) {
          console.log('[Config] 使用自定义 API 地址:', customBaseUrl)
          return {
            ...config,
            baseUrl: customBaseUrl
          }
        }
      }
    } catch (e) {
      console.warn('[Config] 读取自定义 API 地址失败:', e)
    }
    // #endif
    
    return config
  } catch (e) {
    console.warn('[Config] 获取配置失败，使用默认值:', e)
    return defaultConfig.production
  }
}

// 延迟获取 BASE_URL，避免在模块导入时执行可能失败的操作
let _BASE_URL = null
export const BASE_URL = (() => {
  if (_BASE_URL === null) {
    try {
      _BASE_URL = getConfig().baseUrl
    } catch (e) {
      console.warn('[Config] 获取配置失败，使用默认值:', e)
      _BASE_URL = 'http://frp-ski.com:63635/api'
    }
  }
  return _BASE_URL
})()

// 导出完整配置（延迟获取）
let _defaultConfig = null
const getDefaultConfig = () => {
  if (_defaultConfig === null) {
    try {
      _defaultConfig = getConfig()
    } catch (e) {
      console.warn('[Config] 获取配置失败，使用默认值:', e)
      _defaultConfig = defaultConfig.production
    }
  }
  return _defaultConfig
}
export default getDefaultConfig()

