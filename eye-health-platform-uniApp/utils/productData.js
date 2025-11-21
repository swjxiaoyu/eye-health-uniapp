/**
 * 产品数据工具函数
 * 用于解析和处理产品溯源数据
 */

/**
 * 格式化 Unix 时间戳
 * @param {number|string} timestamp Unix 时间戳（秒）
 * @returns {string} 格式化后的时间字符串
 */
export const formatUnixTimestamp = (timestamp) => {
  if (!timestamp) return '未知时间'
  
  try {
    // 如果是字符串，转换为数字
    const ts = typeof timestamp === 'string' ? parseInt(timestamp) : timestamp
    
    // 如果是毫秒时间戳，转换为秒
    const seconds = ts > 10000000000 ? Math.floor(ts / 1000) : ts
    
    const date = new Date(seconds * 1000)
    
    // 格式化为中文日期时间
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
  } catch (error) {
    console.error('格式化时间戳失败:', error)
    return '未知时间'
  }
}

/**
 * 解析产品数据
 * @param {any} data 原始产品数据
 * @returns {object} 解析后的产品信息
 */
export const parseProductData = (data) => {
  if (!data) {
    return {
      productId: '',
      productName: '未知产品',
      productionDate: '未知',
      batchNumber: '',
      manufacturer: '未知',
      isVerified: false
    }
  }
  
  try {
    // 如果数据是字符串，尝试解析为 JSON
    let productInfo = data
    if (typeof data === 'string') {
      try {
        productInfo = JSON.parse(data)
      } catch (e) {
        // 如果不是 JSON，直接使用字符串
        productInfo = { productName: data }
      }
    }
    
    return {
      productId: productInfo.productId || productInfo.id || '',
      productName: productInfo.productName || productInfo.name || '未知产品',
      productionDate: productInfo.productionDate 
        ? formatUnixTimestamp(productInfo.productionDate) 
        : (productInfo.productionDate || '未知'),
      batchNumber: productInfo.batchNumber || productInfo.batch || '',
      manufacturer: productInfo.manufacturer || productInfo.factory || '未知',
      isVerified: productInfo.isVerified !== false // 默认为 true
    }
  } catch (error) {
    console.error('解析产品数据失败:', error)
    return {
      productId: '',
      productName: '未知产品',
      productionDate: '未知',
      batchNumber: '',
      manufacturer: '未知',
      isVerified: false
    }
  }
}

/**
 * 解析示例数据（用于测试）
 * @returns {object} 示例产品信息和供应链数据
 */
export const parseExampleData = () => {
  const now = Math.floor(Date.now() / 1000)
  const oneMonthAgo = now - 30 * 24 * 60 * 60
  const twoWeeksAgo = now - 14 * 24 * 60 * 60
  const oneWeekAgo = now - 7 * 24 * 60 * 60
  
  return {
    productInfo: {
      productId: 'PROD001',
      productName: '护眼蓝光眼镜',
      productionDate: oneMonthAgo,
      batchNumber: 'BATCH-2024-001',
      manufacturer: '眼健康科技有限公司',
      isVerified: true
    },
    supplyChainSteps: [
      {
        stepName: '原材料采购',
        location: '深圳',
        timestamp: oneMonthAgo,
        operator: '供应商A',
        notes: '采购优质镜片材料'
      },
      {
        stepName: '生产制造',
        location: '东莞工厂',
        timestamp: twoWeeksAgo,
        operator: '生产部门',
        notes: '完成镜框和镜片组装'
      },
      {
        stepName: '质量检测',
        location: '质检中心',
        timestamp: oneWeekAgo,
        operator: '质检部门',
        notes: '通过所有质量检测标准'
      },
      {
        stepName: '包装发货',
        location: '仓库',
        timestamp: now - 3 * 24 * 60 * 60,
        operator: '物流部门',
        notes: '完成包装并准备发货'
      }
    ]
  }
}

