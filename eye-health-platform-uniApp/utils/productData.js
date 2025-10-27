/**
 * 产品数据解析工具
 * 用于解析产品验证结果数据
 */

/**
 * 解析产品数据字符串
 * 格式: productId,name,manufacturer,batchNumber,productionDate,expiryDate,isValid,owner,stepName1,location1,timestamp1,operator1,notes1,...
 */
export function parseProductData(dataString) {
  const parts = dataString.split(',')
  
  if (parts.length < 8) {
    throw new Error('数据格式不正确，至少需要8个字段')
  }
  
  // 解析基本信息
  const productInfo = {
    productId: parts[0],
    productName: parts[1],
    manufacturer: parts[2],
    batchNumber: parts[3],
    productionDate: parseInt(parts[4]),
    expiryDate: parseInt(parts[5]),
    isValid: parts[6] === 'true',
    owner: parts[7]
  }
  
  // 解析供应链步骤（每组5个字段）
  const supplyChainSteps = []
  const stepCount = (parts.length - 8) / 5
  
  for (let i = 0; i < stepCount; i++) {
    const startIndex = 8 + (i * 5)
    supplyChainSteps.push({
      stepName: parts[startIndex],
      location: parts[startIndex + 1],
      timestamp: parseInt(parts[startIndex + 2]),
      operator: parts[startIndex + 3],
      notes: parts[startIndex + 4]
    })
  }
  
  return {
    productInfo,
    supplyChainSteps
  }
}

/**
 * 格式化Unix时间戳为日期字符串
 */
export function formatUnixTimestamp(timestamp) {
  const date = new Date(timestamp * 1000)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

/**
 * 解析示例数据并返回格式化的结果
 */
export function parseExampleData() {
  const dataString = `PROD001,叶黄素护眼胶囊,健康制药有限公司,BATCH-2025-001,1761378558,1792914558,true,0x2a1a0f3E9FE021b7C838c3B66f5588c22165b8F9,原料采购,健康制药有限公司原料基地,1761378597,采购员张三,原料采购完成，天然叶黄素提取，护眼效果显著,生产制造,健康制药有限公司生产车间,1761378603,生产主管李四,生产制造完成，天然叶黄素提取，护眼效果显著,质量检测,健康制药有限公司质检中心,1761378609,质检员王五,质量检测完成，天然叶黄素提取，护眼效果显著,包装入库,健康制药有限公司仓库,1761378615,仓管员赵六,包装入库完成，天然叶黄素提取，护眼效果显著,出厂检验,健康制药有限公司质检部门,1761378621,质检主管钱七,出厂检验完成，天然叶黄素提取，护眼效果显著`
  
  return parseProductData(dataString)
}

